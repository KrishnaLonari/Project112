/*
 * @(#)RGUser.java	01-Jan-2012
 *
 * Copyright 2012 Avenues. All Rights Reserved.
 * 
 * This software is the proprietary information of Avenues.
 * Use is subject to license terms.
 * 
 */

package com.api.remitGuru.component.domain;

import java.io.IOException;
import java.io.Serializable;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.StringTokenizer;
import javax.crypto.Mac;
import java.io.UnsupportedEncodingException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import javax.crypto.spec.SecretKeySpec;

import com.api.remitGuru.component.environment.Constants;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.EventHandler;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGSequence;
import com.api.remitGuru.component.util.RGUserDataObj;
import com.api.remitGuru.component.util.UserInfo;
import com.api.remitGuru.component.util.dao.SQLRepository;

import java.io.File;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;

import com.maxmind.geoip2.DatabaseReader;
import com.maxmind.geoip2.model.CityResponse;
import com.maxmind.geoip2.record.Continent;
import com.maxmind.geoip2.record.Country;
import com.maxmind.geoip2.record.Location;
import com.maxmind.geoip2.record.Subdivision;
import com.maxmind.geoip2.exception.AddressNotFoundException;

/**
*  Class Name:			RGUser

*  Class Description:	This class use to manage country details.

*  Methods List:         

   public UserInfo doLogin(String strUser, String strPassword, UserInfo userObj);
	
	public ArrayList checkPageAccess(String userId, String groupId, String activityId);
	
	public boolean checkforGroupAdminIPAccess(String groupId, String hostAddress);
	
	public boolean isUserExists(String groupId, String loginId);
	
	public ArrayList getLastLoginDetails(String groupId, String loginId);
	
	public int createUser(ArrayList userInfo);
	
	public int modifyPassword(ArrayList formData);
	
	public ArrayList<String[]> getAccessFlagsForSender(String groupId, String userId, String loginId);
	
	public ArrayList<String[]> getSenderSSNDetail(String groupId, String userId, String loginId);
	
	public ArrayList getRegistrationCountry(String groupId, String loginId);
	
	public ArrayList getUserDetails(String groupId, String loginId);
	
	public int modifyUser(ArrayList formData);
	
	public int modifyProfile(ArrayList formData);
	
	public String getUserId(String groupId, String loginId);
	
	public ArrayList getSenderDetails(String groupId, String loginId, String userId);
	
	public int lockUserAccount(String groupId, String loginId);
	
	public boolean isUserLocked(String groupId, String loginId);

	public ArrayList getLoginDetails(String groupId, String enteredLoginId);
	
	public int forgotPassword(ArrayList userInfo);
	
	public ArrayList getCustomerAccountDetails(String strGroupId, String strLoginId,String roleType);
	
	public int modifygroupActiveRegistration(ArrayList grpActiveInfo);
	
	public ArrayList getQuestionsList(String loginId, String strGroupId);
	
	public int checkQuestionAnswerExists(String questionNo,String answer, String strGroupId);
	
	public ArrayList getAnswerDetails(String loginId);
	
	public ArrayList getQuestionsList(String strGroupId);
	
	public int addQuestionAnswer(ArrayList AnswerInfo);
	
	public int deleteQuestionAnswer(String loginId);
	
	public int addQuestionAnswerDetails(ArrayList AnswerInfo);
	
	public int addfeedBack(ArrayList feedBackForm);
	
	public boolean isGroupExists(String groupId);
	
	public int updateLanguage(String groupId, String loginId, String locale);
	
	public int updateTimeZone(String groupId, String loginId, String timeZoneVal);
	
	public int logoutUser(String ulId, UserInfo userObj);
	
	public ArrayList getIPCountryStateCityZipData(long ipNumber);
	
	public int tempUpdateRegistrationData(ArrayList regData);
	
	public int addRegistrationData(ArrayList regData);
	
	public int modifygroupActiveSenderRegistration(ArrayList grpActiveInfo);
	
	public ArrayList getRepositoryItemsFromFile(String queryName,ArrayList params,ArrayList paramTypes);
	
	public ArrayList getRepositoryItemsFromFileWithoutHeader(String queryName,ArrayList params,ArrayList paramTypes);
	
	public ArrayList getRegistrationReportDetails(ArrayList regDetails);
	
	getLeadsRegistrationDetails(String dateFrom,String dateTo,String lpId,String countrySelected,String regFlag);
	
	getLeadsRegistrationDetailsWithIP(String dateFrom,String dateTo,String lpId,String countrySelected,String regFlag);

	public ArrayList getLeadsLpId(String groupId);

	public ArrayList contactUsDetails(String dateFrom, String dateTo, String groupId);

	public ArrayList feedbackReportDetails(String dateFrom, String dateTo, String groupId);

	public int updateRecordSender(ArrayList recordList);
	
	public ArrayList selectUserDataSender(String selectedGroupId, String selLoginId);

	public int addmktIdBannerTracker(ArrayList bannerTracker)
	
	public ArrayList getTopLoginIds(String groupId, String loginId);
	
	public int pageFlowTracker(ArrayList pageInfo);
	
	public int pageFlowTrackerSecure(ArrayList pageInfo);

	public int insertCallbackRequest(ArrayList requestData);
	
	public ArrayList getPageFlowData(String sessionId, String isSecure, String groupId);
	
	public int unlockAccount(ArrayList userInfo);
	
	private ArrayList canUnlock(ArrayList userInfo);
	
	public int insertFriendForwardDetails(ArrayList referralInfo);
	
	public int updatePersonalDetails(ArrayList personalDetails);
	
	public String getTodaysDate()
	
	public ArrayList getHolidays(String countryCode, String groupId);

*  Method Description:	

*  List of JSPs associated with this class:	

*  Version:				1.00, 01-Jan-2012

*  Author:				Shankar
*/

public class RGUser implements Serializable {
	

	SQLRepository repository;

	public RGUser(){

		repository = new SQLRepository();
	}

	public UserInfo doLogin(String strUser, String strPassword, UserInfo userObj)
	{	
		doLogout(userObj);
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result				= new ArrayList();
		StringBuffer selQuery 			=  new StringBuffer();
		StringBuffer insQry 			= new StringBuffer();
		boolean loginResult				= false;
		
		try 
		{
			selQuery =  new StringBuffer();
			
			selQuery.append(" SELECT								");
			selQuery.append(" 	a.groupId,							");//0 	
			selQuery.append(" 	a.userId,							"); 
			selQuery.append(" 	a.roleId,							"); 
			selQuery.append(" 	b.roleName,							"); 
			selQuery.append(" 	b.roleType,							"); 
			selQuery.append(" 	a.loginId,							");	//5
			selQuery.append(" 	a.password,							"); 
			selQuery.append(" 	a.emailId,							"); 
			selQuery.append(" 	a.registrationDate,					"); 
			selQuery.append(" 	a.firstName,						"); 
			selQuery.append(" 	a.middleName,						"); //10
			selQuery.append(" 	a.lastName,							");	
			selQuery.append(" 	a.gender,           				"); 
			selQuery.append(" 	CONVERT(VARCHAR(10),a.dob,120),		"); 
			selQuery.append(" 	a.mobile,							"); 
			selQuery.append(" 	a.forceChangePassword,				"); //15
			selQuery.append(" 	a.isActive,							"); 
			selQuery.append(" 	a.isLocked,                			"); 
			selQuery.append(" 	c.groupName,                		"); //18
			selQuery.append(" 	a.version,                			"); //19
			selQuery.append(" 	a.BranchCode                		"); //20
			selQuery.append(" FROM									");
			selQuery.append(" 	UserMaster a,						");
			selQuery.append(" 	role_mst b,							");
			selQuery.append(" 	GroupMaster c						");
			selQuery.append(" WHERE									");
			selQuery.append("		a.roleId		= b.roleId		");
			selQuery.append(" AND	a.groupId		= c.groupId		");
			selQuery.append(" AND	a.groupId		= ?				");							
			selQuery.append(" AND	a.loginId		= ?				");
			//selQuery.append(" AND	a.password		= ?				");
			selQuery.append(" AND	a.isActive		= 'Y'			");
			selQuery.append(" AND	b.isActive		= 'Y'			");
			selQuery.append(" AND	c.isActive		= 'Y'			");
			
			params.add(userObj.getGroupId());
			paramTypes.add(0);
			params.add(strUser.toUpperCase());
			paramTypes.add(0);
			//params.add(encryptPassword(strPassword));
			//paramTypes.add(0);			
			
			//Logger.log("doLogin "+selQuery, "RGUser.java", "User", null, Logger.INFO);

			result = repository.getRepositoryItems(selQuery, params, paramTypes,userObj.getGroupId());

			if(result != null &&  result.size() > 0)
			{
				String [] data = (String[]) result.get(0);
				
				if(checkUserPassword(strPassword, data[6], data[1], data[19]))
				{				
					if(data[19].equals("0"))
					{
						int updaterRsult = updatePassword(strPassword,data[1],userObj.getGroupId(), data[5]);
						Logger.log("updaterRsult : "+updaterRsult + " data[1] : "+ data[1], "RGUser.java", "User", null, Logger.INFO);
					}

					loginResult	= true;
					//Logger.log("data "+data.toString(), "RGUser.java", "User", null, Logger.INFO);
	
					userObj.setGroupId(data[0]);
					userObj.setGroupName(data[18]);
					userObj.setUserId(data[1]);			
					userObj.setRoleId(data[2]);
	
					userObj.setRoleName(data[3]);
					userObj.setRoleType(data[4]);
	
					userObj.setLoginId(data[5]);
					
					userObj.setEmailId(data[7]);			
					userObj.setRegistrationDate(data[8]);
					userObj.setFirstName(data[9]);		
					userObj.setMiddleName(data[10]);		
					userObj.setLastName(data[11]);		
					userObj.setGender(data[12]);           	
					userObj.setDob(data[13]);  
					
					userObj.setMobile(data[14]);
	
					if(data[15].equals("Y"))
					{
						userObj.setForceChangePassword(true);	
					}
					else
					{
						userObj.setForceChangePassword(false);
					}
	
					userObj.setIsActive(data[16]);		
					userObj.setIsLocked(data[17]);                
					userObj.setBranchCode(data[20]);                
					
					userObj.setIsLoggedIn(true);
					userObj.setIsRegistered(true);				
					userObj.setIsVerified(true);
	
					//add login time in login detail table
					int insertResult	= -1;
					insQry 				= new StringBuffer();
					params				= new ArrayList<Object>();
					paramTypes			= new ArrayList<Integer>();
					
					insQry.append(" INSERT INTO UserLoginDetails (		");
					insQry.append("		groupId,						");
					insQry.append("		userId,							");
					insQry.append("		loginId,						");
					//insQry.append("		password,						");
					insQry.append("		hostAddress,					");
					insQry.append("		loginTime,       				");
					insQry.append("		ulStatus,						");
					insQry.append("		webName,						");
					insQry.append("		userAgent,						");
					insQry.append("		accept,							");
					insQry.append("		acceptLanguage,  				");
					insQry.append("		acceptCharSet,   				");
					insQry.append("		acceptEncoding,  				");
					insQry.append("		connection,						");
					insQry.append("		host,							");
					insQry.append("		referer,						");
					insQry.append("		sessionId) VALUES (				");
					insQry.append(" ? ,			");
					insQry.append(" ? ,			");
					insQry.append(" ? ,			");
					//insQry.append(" ? ,			");
					insQry.append(" ? ,			");
					insQry.append(" GETDATE(),	");
					insQry.append(" 'A',		");	
					insQry.append(" ? ,			");
					insQry.append(" ? ,			");
					insQry.append(" ? ,			");
					insQry.append(" ? ,			");
					insQry.append(" ? ,			");
					insQry.append(" ? ,			");
					insQry.append(" ? ,			");
					insQry.append(" ? ,			");
					insQry.append(" ? ,			");
					insQry.append(" ? )			");	
					
					params.add(userObj.getGroupId());
					paramTypes.add(0);
					params.add(data[1]);
					paramTypes.add(0);
					params.add(data[5]);
					paramTypes.add(0);
					//params.add(data[6]);
					//paramTypes.add(0);
					params.add(userObj.getHostAddress());
					paramTypes.add(0);
					params.add(userObj.getWebName());
					paramTypes.add(0);
					params.add(userObj.getUserAgent());
					paramTypes.add(0);
					params.add(userObj.getAccept());
					paramTypes.add(0);
					params.add(userObj.getAcceptLanguage());
					paramTypes.add(0);
					params.add(userObj.getAcceptCharSet());
					paramTypes.add(0);
					params.add(userObj.getAcceptEncoding());
					paramTypes.add(0);
					params.add(userObj.getConnection());
					paramTypes.add(0);
					params.add(userObj.getHost());
					paramTypes.add(0);
					params.add(userObj.getReferer());
					paramTypes.add(0);
					params.add(userObj.getSessionId());
					paramTypes.add(0);
	
					try 
					{
						//Logger.log("UserLoginDetails : "+insQry.toString(), "RGUser.java", "User", null, Logger.INFO);
						insertResult = repository.retrieveIdentity(insQry, params, paramTypes,userObj.getGroupId());
	
						userObj.setLoginulId("" + insertResult);
					}
					catch (Throwable t) 
					{
						Logger.log("Error in doLogin for ading login dtl : ", "RGUser.java", "User", t, Logger.CRITICAL);
						insertResult = -1;
						userObj.setLoginulId("" + insertResult);
					}
					
					data = null;
					//end add of login detail table
				}
				else
				{
					loginResult	= false;					
				}
				
			} // end main if
			else
			{
				loginResult	= false;
			}
			
			if(!loginResult)
			{
				userObj.setIsLoggedIn(false);
				userObj.setIsRegistered(false);
				userObj.setIsVerified(false);
				userObj.setUserId(null);
				
				//add login time in login detail table
				int insertResult	= -1;
				insQry 				= new StringBuffer();
				params				= new ArrayList<Object>();
				paramTypes			= new ArrayList<Integer>();
				
				insQry.append(" INSERT INTO UserFailLoginAttempts (	");
				insQry.append("		groupId,						");
				insQry.append("		loginId,						");
				//insQry.append("		password,						");
				insQry.append("		hostAddress,					");
				insQry.append("		loginFailTime,     				");
				insQry.append("		webName,						");
				insQry.append("		userAgent,						");
				insQry.append("		accept,							");
				insQry.append("		acceptLanguage,  				");
				insQry.append("		acceptCharSet,   				");
				insQry.append("		acceptEncoding,  				");
				insQry.append("		connection,						");
				insQry.append("		host,							");
				insQry.append("		referer,						");
				insQry.append("		sessionId) VALUES (				");
				insQry.append(" ?,		");
				insQry.append(" ?,		");
				//insQry.append(" ?,		");
				insQry.append(" ?,		");
				insQry.append(" GETDATE(),							");
				insQry.append(" ?,		");
				insQry.append(" ?,		");
				insQry.append(" ?,		");
				insQry.append(" ?,		");
				insQry.append(" ?,		");
				insQry.append(" ?,		");
				insQry.append(" ?,		");
				insQry.append(" ?,		");
				insQry.append(" ?,		");
				insQry.append(" ?)		");
					
				params.add(userObj.getGroupId());
				paramTypes.add(0);
				params.add(strUser.toUpperCase());
				paramTypes.add(0);
				//params.add(encryptDBPassword(strPassword));
				//paramTypes.add(0);
				params.add(userObj.getHostAddress());
				paramTypes.add(0);
				params.add(userObj.getWebName());
				paramTypes.add(0);
				params.add(userObj.getUserAgent());
				paramTypes.add(0);
				params.add(userObj.getAccept());
				paramTypes.add(0);
				params.add(userObj.getAcceptLanguage());
				paramTypes.add(0);
				params.add(userObj.getAcceptCharSet());
				paramTypes.add(0);
				params.add(userObj.getAcceptEncoding());
				paramTypes.add(0);
				params.add(userObj.getConnection());
				paramTypes.add(0);
				params.add(userObj.getHost());
				paramTypes.add(0);
				params.add(userObj.getReferer());
				paramTypes.add(0);
				params.add(userObj.getSessionId());
				paramTypes.add(0);
				
				try 
				{
					Logger.log("UserFailLoginAttempts : params : "+params, "RGUser.java", "User", null, Logger.INFO);
					insertResult = repository.executeQuery(insQry, params, paramTypes,userObj.getGroupId());
				}
				catch (Throwable t) 
				{
					insertResult = -1;
					Logger.log("Error in doLogin for adding Login Fail Detail params : "+params, "RGUser.java", "User", t, Logger.CRITICAL);					
				}
				//end add of login Fail detail table
			}
		} // end try
		catch(Throwable t) {
			Logger.log("Exception  in Login ", "RGUser.java", "User", t, Logger.CRITICAL);
		}
		finally
		{
			params      = null;
			paramTypes  = null;
			result      = null;
			selQuery    = null;
			insQry      = null;
		}

		return userObj;
	} // end method
	
	public int logoutUser(String ulId, UserInfo userObj, String groupId)
	{     
		int insertResult				= -1;
		StringBuffer insQry				= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		try
		{
			insQry.append(" UPDATE UserLoginDetails SET	  ");
			insQry.append("		logoutTime = GETDATE(),	  ");
			insQry.append("		ulStatus = 'I'			  ");
			insQry.append(" WHERE						  ");
			insQry.append("		ulId = ?				  ");
			
			params.add(ulId);
			paramTypes.add(0);
			
			try 
			{
				//Logger.log("logoutUser : "+insQry.toString(), "RGUser.java", "User", null, Logger.INFO);
				insertResult = repository.executeQuery(insQry, params, paramTypes, groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in logoutUser", "RGUser.java", "User", t, Logger.CRITICAL);
				insertResult = -1;
			}			
		}
		catch(Throwable t)
		{
			Logger.log("Error in logoutUser", "RGUser.java", "User", t, Logger.CRITICAL);
			insertResult = -1;
		}
		finally
		{
			params     = null;
			paramTypes = null;
			insQry     = null;
		}
		
		doLogout(userObj);

		return insertResult;
	} 
	
	public int logoutUser(String ulId, String groupId)
	{     
		int insertResult		= -1;
		StringBuffer insQry		= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		try
		{
			insQry.append(" UPDATE UserLoginDetails SET				");
			insQry.append("		logoutTime = GETDATE(),				");
			insQry.append("		ulStatus = 'I'						");
			insQry.append(" WHERE									");
			insQry.append("		ulId = ?							");
			
			params.add(ulId);
			paramTypes.add(0);
			
			try 
			{
				//Logger.log("logoutUser : "+insQry.toString(), "RGUser.java", "RGUser", null, Logger.INFO);
				insertResult = repository.executeQuery(insQry, params, paramTypes, groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in logoutUser", "RGUser.java", "RGUser", t, Logger.CRITICAL);
				insertResult = -1;
			}			
		}
		catch(Throwable t)
		{
			Logger.log("Error in logoutUser", "RGUser.java", "RGUser", t, Logger.CRITICAL);
			insertResult = -1;
		}
		finally
		{
			params = null;
			paramTypes = null;
			insQry = null;
		}

		return insertResult;
	} 
	
	public boolean doLogout(UserInfo userObj) {

		//userObj.setGroupId(null);			
		userObj.setUserId(null);
		userObj.setRoleId(null);
		userObj.setRoleType(null);
		userObj.setRoleName(null);
		userObj.setLoginId(null);		
		userObj.setEmailId(null);
		userObj.setRegistrationDate(null);
		userObj.setFirstName(null);
		userObj.setMiddleName(null);
		userObj.setLastName(null);
		userObj.setGender(null);
		userObj.setDob(null);
		userObj.setForceChangePassword(true);
		userObj.setLoginulId(null);

		userObj.setIsActive(null);
		userObj.setIsLocked(null);
		userObj.setMobile(null);
		userObj.setState(null);
		userObj.setCountryCode(null);
		userObj.setMarketingRef(null);
		userObj.setTheme(null);
		userObj.setLanguage(null);

		userObj.setIsLoggedIn(false);
		userObj.setIsRegistered(false);				
		userObj.setIsVerified(false);

		return true;
	}
	
	public ArrayList checkPageAccess(String userId, String groupId, String activityId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		

		query.append(" SELECT									");
		query.append(" 	a.activityId, 							");
		query.append(" 	a.activityName, 						");
		query.append(" 	a.activityDesc, 						");
		query.append(" 	a.activityURL 							");
		query.append(" FROM 									");
		query.append(" 	activity_mst a, 						");
		query.append(" 	workset_activity_map b, 				");
		query.append(" 	role_workset_map c, 					");
		query.append(" 	userMaster d 							");
		query.append(" WHERE 									");
		query.append(" 		a.activityId = b.activityId 		");
		query.append(" AND	b.worksetId = c.worksetId 			");
		query.append(" AND	c.roleId = d.roleId 				");
		query.append(" AND	d.userId		= ?					");
		query.append(" AND	b.groupId		= ?					");
		query.append(" AND	c.groupId		= ?					");
		query.append(" AND	a.activityId	= ?					");
		query.append(" AND a.isActive = 'Y'						");	

		params.add(userId);
		paramTypes.add(0);
		params.add(groupId.toUpperCase());
		paramTypes.add(0);
		params.add(groupId.toUpperCase());
		paramTypes.add(0);
		params.add(activityId);
		paramTypes.add(0);

		try
		{
			//Logger.log("checkPageAccess : "+query, "RGUser.java", "User", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId.toUpperCase());
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkPageAccess", "RGUser.java", "User", t, Logger.CRITICAL);
			result = null;
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}
		
		return result;
	}

	public boolean checkforGroupAdminIPAccess(String groupId, String hostAddress)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();
		boolean grpAdmIPAccess 			= false;

		query.append(" SELECT									");
		query.append(" 		hostAddress							");
		query.append(" FROM 									");
		query.append(" 		GroupIPAddress	 					");
		query.append(" WHERE 									");
		query.append("		groupId		= ?						");
		query.append(" AND 	(hostAddress = ? OR	hostAddress = ?) ");
		query.append(" AND	isActive = 'Y'						");	
		
		params.add(groupId.toUpperCase());
		paramTypes.add(0);
		params.add(hostAddress);
		paramTypes.add(0);
		params.add(((hostAddress).substring(0,(hostAddress).lastIndexOf(".")+1)) + "*");
		paramTypes.add(0);

		try
		{
			//Logger.log("checkforGroupAdminIPAccess : "+query, "RGUser.java", "User", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId.toUpperCase());
			
			//Logger.log("checkforGroupAdminIPAccess result : "+result.size() +  " - " + params + " - " + paramTypes, "RGUser.java", "User", null, Logger.INFO);
			if(result != null &&  result.size() > 0)
			{
				grpAdmIPAccess = true;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkforGroupAdminIPAccess", "RGUser.java", "User", t, Logger.CRITICAL);
			grpAdmIPAccess = false;
		}
		finally
		{
			params     = null;
			paramTypes = null;
			result     = null;
			query      = null;
		}

		return grpAdmIPAccess;
	}
	
	private String encryptDBPassword(String password) 
	{
		String encPassword = "";
	  
		try 
		{
			MessageDigest digest = MessageDigest.getInstance("Md5");
			byte[] pwd_bytes     = password.getBytes();
			digest.update(pwd_bytes);
			byte[] hash_value   = digest.digest();
			encPassword         = fnConvertByteArrayToString(hash_value);
		}
		catch(Exception e)
		{
			Logger.log("Error in encryptDBPassword", "RGUser.java", "User", e, Logger.CRITICAL);
		}
		
		return encPassword;
	}
	
//	private String encryptPassword(String password) 
//	{
//		String encPassword = "";
//	  
//		try 
//		{
//			MessageDigest digest = MessageDigest.getInstance("Md5");
//			byte[] pwd_bytes     = password.getBytes();
//			digest.update(pwd_bytes);
//			byte[] hash_value   = digest.digest();
//			encPassword         = fnConvertByteArrayToString(hash_value);
//			
//			String saltPass = addSalt(encPassword,10);
//			encPassword = shuffleEncrypt(saltPass);			
//		}
//		catch(Exception e)
//		{
//			Logger.log("Error in encryptPassword", "RGUser.java", "User", e, Logger.CRITICAL);
//		}
//		
//		return encPassword;
//	}

	private String encryptPassword(String plainMsg) 
	{
		try
		{
			MessageDigest digest 	= MessageDigest.getInstance("SHA-256");
			byte[] encodedhash 		= digest.digest(plainMsg.getBytes(StandardCharsets.UTF_8));
			
		    StringBuilder hexString = new StringBuilder(2 * encodedhash.length);
		   
		    for(int i = 0; i < encodedhash.length; i++) 
		    {
		        String hex = Integer.toHexString(0xff & encodedhash[i]);
		        if(hex.length() == 1)
		        {
		            hexString.append('0');
		        }
		        
		        hexString.append(hex);
		    }
		    
		    String saltPass 	= addSalt(hexString.toString(),10);
			String encPassword 	= shuffleEncrypt(saltPass, 1);
		    
		    return encPassword;
		}
		catch (Exception e) 
		{
			Logger.log("Error in encryptPassword >>", "User.java", "User", e, Logger.CRITICAL);
			return "";
		}
	}

	private String fnConvertByteArrayToString(byte[] b) 
	{
		String[] nos = {"0","1","2","3","4","5","6","7","8","9","A","B","C","D","E","F"};
		StringBuffer buff = new StringBuffer();
		int i=0, lower=0, upper=0;

		while (i < b.length)
		{
			upper = (b[i] >> 4) & 0x0F;
			lower = b[i] & 0x0F;

			buff.append(nos[upper]);
			buff.append(nos[lower]);
			i++;
		}

		return buff.toString();
	} 
	
	private String addSalt(String input, int saltRange)
	{
		String result = "";

		if(input==null || input.equals("")){
			return result;
		}

		java.security.SecureRandom random = new java.security.SecureRandom();
		int ran = random.nextInt(saltRange);//ran

		result = input.substring(0, 56)+ ran + input.substring(56);

		return result;
	}
	
	private String shuffleEncrypt(String encryptPass)
	{
		return shuffleEncrypt(encryptPass, 0);
	}
	
	private String shuffleEncrypt(String encryptPass, int type)
	{
		String result = "";
		String[] temp = null;
		
		if(encryptPass==null || encryptPass.equals("")){
			return result;			
		}
		
		if(type == 0)
			temp = divideInput(encryptPass);
		else
			temp = divideInputSHA256(encryptPass);

		String part0 = temp[0];//part0
		String part1 = temp[1];//part1
		String part2 = temp[2];//part2
		String part3 = temp[3];//part3
		String part4 = temp[4];//part4
		String part5 = temp[5];//part5
		String part6 = temp[6];//part6
		String part7 = temp[7];//part7
		String strSalt = temp[8];//salt
		
		int salt =100;
		salt  = Integer.parseInt(strSalt);
		
		switch(salt)
		{			
			case 0: // part 0 swapped with 1 & 2 swapped with 3 & 4 swapped with 7
				result = part1+part0+part3+part2+part7+part5+part6+strSalt+part4;
				break;
			case 1: // part 0 swapped with 2 & 1 swapped with 3 & 4 swapped with 5
				result = part2+part3+part0+part1+part5+part4+part6+strSalt+part7;
				break;
			case 2: // part 0 swapped with 3 & 1 swapped with 2 & 4 swapped with 6
				result = part3+part2+part1+part0+part6+part5+part4+strSalt+part7;
				break;	
			case 3: // part 1 swapped with 2 & 3 swapped with 4 & 6 swapped with 7
				result = part0+part2+part1+part4+part3+part5+part7+strSalt+part6;
				break;	
			case 4: // part 1 swapped with 3 & 2 swapped with 4 & 5 swapped with 6
				result = part0+part3+part4+part1+part2+part6+part5+strSalt+part7;
				break;					
			case 5: // part 2 swapped with 3 & 0 swapped with 4 & 1 swapped with 7
				result = part4+part7+part3+part2+part0+part5+part6+strSalt+part1;
				break;	
			case 6: // part 0 swapped with 7 and 3 swapped with 6  //
				result = part7+part1+part2+part6+part4+part5+part3+strSalt+part0;
				break;		
			case 7: // part 0 swapped with 5 and 3 swapped with 7 //
				result = part5+part1+part2+part7+part4+part0+part6+strSalt+part3;
				break;	
			case 8: // part 2 swapped with 7 and 1 swapped with 6 //
				result = part0+part6+part7+part3+part4+part5+part1+strSalt+part2;
				break;
			case 9: // part 2 swapped with 6 and 5 swapped with 7 //
				result = part0+part1+part6+part3+part4+part7+part2+strSalt+part5;
				break;				
		}
		
		//System.out.println("shuffEnrypt   "+result);
		
		return result;
	}
	
	private String[] divideInput(String input)
	{
		String[] result = new String[9];
		
		if(input==null || input.equals("")){
			return result;			
		}

		result[0] = input.substring(0, 4);//part0
		result[1] = input.substring(4, 8);//part1
		result[2] = input.substring(8,12);//part2
		result[3] = input.substring(12,16);//part3
		result[4] = input.substring(16,20);//part4
		result[5] = input.substring(20,24);//part5
		result[6] = input.substring(24,28);//part6
		result[7] = input.substring(29,33);//part7
		result[8] = input.substring(28,29);//salt	
		
		return result;
	}
	
	public String getEncryptPassword(String data)
	{
		return encryptPassword(data);
	}
	
	private String encryptWithSHA256(String plainMsg) 
	{
		try
		{
			MessageDigest digest 	= MessageDigest.getInstance("SHA-256");
			byte[] encodedhash 		= digest.digest(plainMsg.getBytes(StandardCharsets.UTF_8));
			
		    StringBuilder hexString = new StringBuilder(2 * encodedhash.length);
		   
		    for(int i = 0; i < encodedhash.length; i++) 
		    {
		        String hex = Integer.toHexString(0xff & encodedhash[i]);
		        if(hex.length() == 1)
		        {
		            hexString.append('0');
		        }
		        
		        hexString.append(hex);
		    }
		    
		    return hexString.toString();
		}
		catch (Exception e) 
		{
			Logger.log("Error in encryptWithSHA256 >>", "User.java", "User", e, Logger.CRITICAL);
		}
		
	    return "";
	}
	
	private String shuffleDecrypt(String decryptPass, int type)
	{
		String result = "";
		try
		{
			if(decryptPass==null || decryptPass.equals("")){
				return result;
			}
			String[] temp = null;
			
			if(type == 0)
				temp = divideInputSHA256(decryptPass);
			else
				temp = divideInput(decryptPass);

			String part0 = temp[0];//part0
			String part1 = temp[1];//part1
			String part2 = temp[2];//part2
			String part3 = temp[3];//part3
			String part4 = temp[4];//part4
			String part5 = temp[5];//part5
			String part6 = temp[6];//part6
			String part7 = temp[7];//part7
			String strSalt = temp[8];//salt

			int salt 	= 100;
			salt  		= Integer.parseInt(strSalt);

			switch(salt)
			{
				case 0: // part 0 swapped with 1 & 2 swapped with 3 & 4 swapped with 7
					result = part1+part0+part3+part2+part7+part5+part6+part4;
					break;
				case 1: // part 0 swapped with 2 & 1 swapped with 3 & 4 swapped with 5
					result = part2+part3+part0+part1+part5+part4+part6+part7;
					break;
				case 2: // part 0 swapped with 3 & 1 swapped with 2 & 4 swapped with 6
					result = part3+part2+part1+part0+part6+part5+part4+part7;
					break;
				case 3: // part 1 swapped with 2 & 3 swapped with 4 & 6 swapped with 7
					result = part0+part2+part1+part4+part3+part5+part7+part6;
					break;
				case 4: // part 1 swapped with 3 & 2 swapped with 4 & 5 swapped with 6
					result = part0+part3+part4+part1+part2+part6+part5+part7;
					break;
				case 5: // part 2 swapped with 3 & 0 swapped with 4 & 1 swapped with 7
					result = part4+part7+part3+part2+part0+part5+part6+part1;
					break;
				case 6: // part 0 swapped with 7 and 3 swapped with 6  //
					result = part7+part1+part2+part6+part4+part5+part3+part0;
					break;
				case 7: // part 0 swapped with 5 and 3 swapped with 7 //
					result = part5+part1+part2+part7+part4+part0+part6+part3;
					break;
				case 8: // part 2 swapped with 7 and 1 swapped with 6 //
					result = part0+part6+part7+part3+part4+part5+part1+part2;
					break;
				case 9: // part 2 swapped with 6 and 5 swapped with 7 //
					result = part0+part1+part6+part3+part4+part7+part2+part5;
					break;
			}
		}
		catch (Exception e) 
		{
			Logger.log("Error in shuffleDecrypt >>", "User.java", "User", e, Logger.CRITICAL);
		}

		return result;
	}
	
	private String[] divideInputSHA256(String input)
	{
		String[] result = new String[9];

		if(input==null || input.equals("")){
			return result;
		}

		result[0] = input.substring(0, 8);//part0
		result[1] = input.substring(8, 16);//part1
		result[2] = input.substring(16,24);//part2
		result[3] = input.substring(24,32);//part3
		result[4] = input.substring(32,40);//part4
		result[5] = input.substring(40,48);//part5
		result[6] = input.substring(48,56);//part6
		result[7] = input.substring(57,65);//part7
		result[8] = input.substring(56,57);//salt

		return result;
	}

	private String shuffleDecrypt(String decryptPass)
	{
		String result = "";
		
		if(decryptPass==null || decryptPass.equals("")){
			return result;			
		}
		
		String[] temp = divideInput(decryptPass);
		
		String part0 = temp[0];//part0
		String part1 = temp[1];//part1
		String part2 = temp[2];//part2
		String part3 = temp[3];//part3
		String part4 = temp[4];//part4
		String part5 = temp[5];//part5
		String part6 = temp[6];//part6
		String part7 = temp[7];//part7
		String strSalt = temp[8];//salt
		
		int salt =100;
		salt  = Integer.parseInt(strSalt);
					
		switch(salt)
		{			
			case 0: // part 0 swapped with 1 & 2 swapped with 3 & 4 swapped with 7
				result = part1+part0+part3+part2+part7+part5+part6+part4;
				break;
			case 1: // part 0 swapped with 2 & 1 swapped with 3 & 4 swapped with 5
				result = part2+part3+part0+part1+part5+part4+part6+part7;
				break;
			case 2: // part 0 swapped with 3 & 1 swapped with 2 & 4 swapped with 6
				result = part3+part2+part1+part0+part6+part5+part4+part7;
				break;	
			case 3: // part 1 swapped with 2 & 3 swapped with 4 & 6 swapped with 7
				result = part0+part2+part1+part4+part3+part5+part7+part6;
				break;	
			case 4: // part 1 swapped with 3 & 2 swapped with 4 & 5 swapped with 6
				result = part0+part3+part4+part1+part2+part6+part5+part7;
				break;					
			case 5: // part 2 swapped with 3 & 0 swapped with 4 & 1 swapped with 7
				result = part4+part7+part3+part2+part0+part5+part6+part1;
				break;	
			case 6: // part 0 swapped with 7 and 3 swapped with 6  //
				result = part7+part1+part2+part6+part4+part5+part3+part0;
				break;		
			case 7: // part 0 swapped with 5 and 3 swapped with 7 //
				result = part5+part1+part2+part7+part4+part0+part6+part3;
				break;	
			case 8: // part 2 swapped with 7 and 1 swapped with 6 //
				result = part0+part6+part7+part3+part4+part5+part1+part2;
				break;
			case 9: // part 2 swapped with 6 and 5 swapped with 7 //
				result = part0+part1+part6+part3+part4+part7+part2+part5;
				break;			
		}
		
		//System.out.println("shuffDecrypt  "+result);
		
		return result;
	}
	
	/*public boolean checkUserPassword(String password, String password_hash) 
	{ 
		String userEncryptPwd = encryptDBPassword(password);
		String decryptPassword = shuffleDecrypt(password_hash);
		return decryptPassword.equals(userEncryptPwd);
	}*/
	
	public boolean checkUserPassword(String password, String password_hash, String userId, String version) 
	{ 
		boolean result = false;
		String userEncryptPwd = "";

//		Logger.log("inside checkUserPassword : "+userId+"\n version : "+version, "RGUser.java", "User", null, Logger.INFO);
		if(version.equals("0"))
		{
			userEncryptPwd = encryptDBPassword(password);
			String decryptPassword = shuffleDecrypt(password_hash);
			result = decryptPassword.equals(userEncryptPwd);
		}
		if(version.equals("1"))
		{
//			userEncryptPwd = getEncryptedPassword(password,userId);
//			Logger.log("user Encrypted password :  : " + userEncryptPwd + " password_hash : " + password_hash , "RGUser.java", "User", null, Logger.INFO);
//			result = password_hash.equals(userEncryptPwd);
			
			userEncryptPwd 			= encryptWithSHA256(password);
			String decryptPassword 	= shuffleDecrypt(password_hash,0);
			result 					= decryptPassword.equals(userEncryptPwd);
		}

		Logger.log("outside checkUserPassword : userId : " + userId + " result : " + result , "RGUser.java", "User", null, Logger.INFO);
		return result;
	}
	
	public String getReceiverPassword(String data)
	{
		return encryptPassword(data + "@1");//password hard coded as data + @1
	}
	
	/**
	 * This method provides functionality to check if user exists in UserMaster Table
	 * 
	 */
	public boolean isUserExists(String groupId, String loginId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData 			= new ArrayList();
		boolean result 					= false;

		StringBuffer selectRecordQry = new StringBuffer("SELECT groupId FROM UserMaster WHERE upper(groupId) = upper( ? ) and upper(loginId) = upper( ? ) ");    

		params.add(groupId.toUpperCase());
		paramTypes.add(0);
		params.add(loginId.toUpperCase());
		paramTypes.add(0);

		try
		{
			//Logger.log("isUserExists : "+selectRecordQry.toString(), "RGUser.java", "User", null, Logger.INFO);
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes,groupId.toUpperCase());		

			if(recordData != null && recordData.size() > 0)
			{	
				result = true;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in isUserExists", "RGUser.java", "User", t, Logger.CRITICAL);
			recordData = null;
		}
		finally
		{
			params          = null;
			paramTypes      = null;
			recordData      = null;
			selectRecordQry = null;
		}	

		return result;
	}
	
	public boolean isUserActive(String groupId, String loginId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData 			= new ArrayList();
		boolean result 					= false;

		StringBuffer selectRecordQry = new StringBuffer("SELECT groupId FROM UserMaster WHERE upper(groupId) = upper( ? ) and upper(loginId) = upper( ? ) and isActive = 'Y' ");    

		params.add(groupId.toUpperCase());
		paramTypes.add(0);
		params.add(loginId.toUpperCase());
		paramTypes.add(0);

		try
		{
			//Logger.log("isUserActive : "+selectRecordQry.toString() + "  groupId "  + groupId +  " loginId : " + loginId, "RGUser.java", "User", null, Logger.INFO);
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes,groupId.toUpperCase());		

			if(recordData != null && recordData.size() > 0)
			{	
				result = true;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in isUserActive", "RGUser.java", "User", t, Logger.CRITICAL);
			recordData = null;
		}
		finally
		{
			params          = null;
			paramTypes      = null;
			recordData      = null;
			selectRecordQry = null;
		}	

		return result;
	}
	
	public ArrayList getLastLoginDetails(String groupId, String loginId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		

		query.append(" SELECT					");
		query.append(" 		TOP 3				");
		query.append(" 		ulid, 				");
		query.append(" 		CONVERT(VARCHAR(20),loginTime, 100), 			");
		query.append(" 		loginTime, 			");
		query.append(" 		logoutTime, 		");
		query.append(" 		hostAddress, 		");
		query.append(" 		groupId, 			");
		query.append(" 		loginid 			");
		query.append(" FROM 					");
		query.append(" 		UserLoginDetails 	");
		query.append(" WHERE 					");
		query.append("		groupId		= ?		");
		query.append(" AND	loginId		= ?		");
		query.append(" ORDER BY loginTime DESC	");	
		
		params.add(groupId.toUpperCase());
		paramTypes.add(0);
		params.add(loginId.toUpperCase());
		paramTypes.add(0);		

		try
		{
			//Logger.log("getLastLoginDetails : "+query, "RGUser.java", "User", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId.toUpperCase());

		}
		catch(Throwable t)
		{
			Logger.log("Error in getLastLoginDetails", "RGUser.java", "User", t, Logger.CRITICAL);
			result = null;
		}
		finally
		{
			params      = null;
			paramTypes  = null;
			query       = null;
		}
		
		return result;
	}
	
	public int createUser(RGUserDataObj regDataObj)
	{     
		ArrayList quries								= new ArrayList();
		ArrayList<ArrayList<Object>> paramsList 		= new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList 	= new ArrayList<ArrayList<Integer>>();
		StringBuffer insQry								= new StringBuffer();
		StringBuffer updQry								= new StringBuffer();
		ArrayList<Object> params						= null;
		ArrayList<Integer> paramTypes					= null;
		String userId          							= "";
		int insertResult								= -1;
		Referral refCntrl								= new Referral();
		ArrayList referralQueries						= new ArrayList();
		String forceChangePwd 							= "N";

		try
		{
			Logger.log("In createUser(): password :: " + regDataObj.getPassword(), "RGUser.java", "RGUserAJ", null, Logger.INFO);
			
			boolean result = isUserExists(regDataObj.getGroupId(), regDataObj.getLoginId());

			if (result == false)
			{
				RGSequence rgSeq = new RGSequence();
				userId = rgSeq.getNextUserId(regDataObj.getGroupId());
				rgSeq = null;
				
				if(regDataObj.getRoleType().equals("ADM") || regDataObj.getRoleType().equals("MERCH"))
				{
					forceChangePwd = "N";
				}

				insQry.append(" INSERT INTO UserMaster (						");
				insQry.append("		groupId,									");   
				insQry.append("		userId,										");   
				insQry.append("		roleId,										");    
				insQry.append("		loginId,									");  
                insQry.append("		password,									");  
				insQry.append("		emailId,									");  
				insQry.append("		alternateEmailId,							");  
				insQry.append("		registrationDate,							");   
				insQry.append("		firstName,									"); 
				insQry.append("		middleName,									");   
				insQry.append("		lastName,									");  
				insQry.append("		gender,										");   
				insQry.append("		dob,										");  
				insQry.append("		telNo,										");  
				insQry.append("		fax,										");  
				insQry.append("		mobile,										");  
				insQry.append("		forceChangePassword,						"); 
				insQry.append("		lastPasswordChangeDate,						");  
				insQry.append("		nextPasswordChangeDate,						");   
				insQry.append("		isActive,									");  
				insQry.append("		isLocked,									");  
				insQry.append("     eventType,									");                  
				insQry.append("     ipAddress,									");                
				insQry.append("     createdBy,									");                
				insQry.append("     createdDate,								");   
				insQry.append("     updatedBy,									");    
				insQry.append("     updatedDate,			                    ");  
				insQry.append("     BranchCode,         		                ");
				insQry.append("     tellerLoginId,   		                        ");
				insQry.append("     Channel)   VALUES (                      ");
				insQry.append(" ? ,				");
				insQry.append(" ? ,				");
				insQry.append(" ? ,				");		
				insQry.append(" ? ,				");
				insQry.append(" ? ,				");
				insQry.append(" ? ,				");
				insQry.append(" ? ,				");
				insQry.append(" GETDATE(),		");
				insQry.append(" ? ,				");
				insQry.append(" ? ,				");
				insQry.append(" ? ,				");
				insQry.append(" ? ,				");
				insQry.append(" '' ,				");//dob
				insQry.append(" ? ,				");
				insQry.append(" ? ,				");
				insQry.append(" ? ,				");
				insQry.append(" ? ,				");	//force change pwd			
				insQry.append(" GETDATE(),		");
				insQry.append(" DATEADD(day, " + (EnvProperties.getValue(regDataObj.getRoleType() + "_FORCE_PASSWORD_CHANGE_DAYS") == null ? EnvProperties.getValue("_FORCE_PASSWORD_CHANGE_DAYS") : EnvProperties.getValue(regDataObj.getRoleType() + "_FORCE_PASSWORD_CHANGE_DAYS")) + ", GETDATE()), ");
				insQry.append(" 'Y',			");
				insQry.append(" 'N',			");
				insQry.append(" 'Registration',	");
				insQry.append(" ? ,				");
				insQry.append(" ? ,				");
				insQry.append(" GETDATE(),		");
				insQry.append(" ? ,				");
				insQry.append(" GETDATE(),		");
				insQry.append(" ?,				");
				insQry.append(" ?,				");
				insQry.append(" ?)				");
				
				quries.add(insQry.toString());
				
				if(EnvProperties.getValue(regDataObj.getRoleType() + "_FORCE_PASSWORD_CHANGE_DAYS") == null)
					Logger.log("In createUser(): Value not found in globalremit.xml for " + regDataObj.getRoleType() + "_FORCE_PASSWORD_CHANGE_DAYS", "RGUser.java", "MissingKeys", null, Logger.INFO);

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add(regDataObj.getGroupId() != null ? regDataObj.getGroupId().toUpperCase() : "");
				paramTypes.add(0);
				params.add(userId);
				paramTypes.add(0);
				params.add(regDataObj.getRoleId());
				paramTypes.add(0);
				params.add(regDataObj.getLoginId() != null ? regDataObj.getLoginId().toUpperCase() : "");
				paramTypes.add(0);
				params.add(encryptPassword(regDataObj.getPassword()));
//				params.add(getEncryptedPassword(regDataObj.getPassword(), userId));
				paramTypes.add(0);
				params.add(regDataObj.getEmailId());
				paramTypes.add(0);
				params.add(regDataObj.getAlternateEmailId());
				paramTypes.add(0);
				params.add(regDataObj.getFirstName());
				paramTypes.add(0);
				params.add(regDataObj.getMiddleName());
				paramTypes.add(0);
				params.add(regDataObj.getLastName());
				paramTypes.add(0);
				params.add(regDataObj.getGender());
				paramTypes.add(0);
				//params.add(regDataObj.getDob());  //DOB
				//paramTypes.add(2);
				params.add(regDataObj.getTelNo());   
				paramTypes.add(0);
				params.add(regDataObj.getFax());
				paramTypes.add(0);
				params.add(regDataObj.getMobile());
				paramTypes.add(0);
				params.add(forceChangePwd);
				paramTypes.add(0);				
				params.add(regDataObj.getHostAddress());
				paramTypes.add(0);
				params.add(regDataObj.getLoggedInEmailId() != null ? regDataObj.getLoggedInEmailId().toUpperCase() : "");
				paramTypes.add(0);
				params.add(regDataObj.getLoggedInEmailId() != null ? regDataObj.getLoggedInEmailId().toUpperCase() : "");
				paramTypes.add(0);
				params.add(regDataObj.getBranchCode());
				paramTypes.add(0);
				params.add(regDataObj.getTellerLoginId());
				paramTypes.add(0);
				params.add(regDataObj.getChannel());
				paramTypes.add(0);

				paramsList.add(params);
				paramTypesList.add(paramTypes);

				if(regDataObj.getRoleType() != null)
				{
				
					if(regDataObj.getRoleType().equals("ADM"))	{
						
					}
					else if(regDataObj.getRoleType().equals("SEND")){
						
						updQry		= new StringBuffer();						

						updQry.append(" UPDATE Leads_Registration SET	");
						updQry.append("		registrationFlag	= 'R'	");
						updQry.append(" WHERE	groupId 		= ?	 	");
						updQry.append(" AND		emailId 		= ?		");

						quries.add(updQry.toString());
	
						params		= new ArrayList<Object>();
						paramTypes	= new ArrayList<Integer>();

						params.add(regDataObj.getGroupId());
						paramTypes.add(0);
						params.add(regDataObj.getEmailId());
						paramTypes.add(0);

						paramsList.add(params);
						paramTypesList.add(paramTypes);
						
						insQry		= new StringBuffer();
						insQry.append(" INSERT INTO Sender	");
						insQry.append(" (    				");
						insQry.append(" 	groupId,    	");
						insQry.append(" 	userId,    		");
						insQry.append(" 	loginId,    	");
						insQry.append(" 	roleId,    		");
						insQry.append(" 	emailId,    	");
						insQry.append(" 	telNo,    		");
						insQry.append(" 	fax,    		");
						insQry.append(" 	mobile,    		");
						insQry.append(" 	address1,    	");
						insQry.append(" 	address2,    	");
						insQry.append(" 	address3,    	");
						insQry.append(" 	address4,    	");
						insQry.append(" 	address5,    	");
						insQry.append(" 	street,    		");
						insQry.append(" 	city,    		");
						insQry.append(" 	countryCode,    ");
						insQry.append(" 	state,    		");
						insQry.append(" 	zip,    		");
						insQry.append(" 	education,    	");
						insQry.append(" 	industry,    	");
						insQry.append(" 	income,    		");
						insQry.append(" 	marketingRef,   ");
						insQry.append(" 	theme,    		");
						insQry.append(" 	language,    	");
						insQry.append(" 	timeZone,    	");
						insQry.append(" 	ssn,   			");
						insQry.append(" 	nin,   			");
						insQry.append(" 	sin,   			");
						insQry.append(" 	txnBounced,    	");
						insQry.append(" 	passportNo,    	");
						insQry.append(" 	passportIssuePlace, ");
						insQry.append(" 	passportExpiryDt, 	");
						
						insQry.append(" 	nationality, 		");
						insQry.append(" 	mrzLine2, 			");
						insQry.append(" 	passportPersonalNo, ");
						insQry.append(" 	drivingLicenseNo, 	");
						
						insQry.append(" 	periodicUpdatesFlag,");
						insQry.append(" 	smsFlag,    	");
						insQry.append(" 	recvAddFlag,    ");
						insQry.append(" 	accAddFlag,    	");
						insQry.append(" 	txnBlockFlag,   ");
						insQry.append(" 	regAuthStatus,  ");
						insQry.append(" 	regRecordStatus,    ");
						insQry.append(" 	regMakerRemarks,    ");
						insQry.append(" 	regCheckerRemarks,  ");
						insQry.append(" 	txnAuthStatus,    	");
						insQry.append(" 	txnRecordStatus,    ");
						insQry.append(" 	txnMakerRemarks,    ");
						insQry.append(" 	txnCheckerRemarks,  ");
						insQry.append(" 	createdDate,    ");
						insQry.append(" 	firstName,    	");
						insQry.append(" 	middleName,    	");
						insQry.append(" 	lastName,    	");
						insQry.append(" 	registrationDate,    ");
						insQry.append(" 	uniqueIdentifierType,    ");
						insQry.append(" 	uniqueIdentifierValue,    ");
						insQry.append(" 	pageReferer,    ");
						insQry.append(" 	recvCountryCode  ");
						insQry.append(" )    				");
						insQry.append(" VALUES    ");
						insQry.append(" (    	  ");
						insQry.append(" 	?     ");
						insQry.append(" 	,?    ");
						insQry.append(" 	,?    ");
						insQry.append(" 	,?    ");
						insQry.append(" 	,?    ");
						insQry.append(" 	,?    ");
						insQry.append(" 	,?    ");
						insQry.append(" 	,?    ");
						insQry.append(" 	,?    ");
						insQry.append(" 	,?    ");
						insQry.append(" 	,?    ");
						insQry.append(" 	,?    ");
						insQry.append(" 	,?    ");
						insQry.append(" 	,?    ");
						insQry.append(" 	,?    ");
						insQry.append(" 	,?    ");
						insQry.append(" 	,?    ");
						insQry.append(" 	,?    ");
						insQry.append(" 	,?    ");
						insQry.append(" 	,?    ");
						insQry.append(" 	,?    ");
						insQry.append(" 	,?    ");
						insQry.append(" 	,?    ");
						insQry.append(" 	,?    ");
						insQry.append(" 	,?    ");
						insQry.append(" 	,?    ");
						insQry.append(" 	,?    ");
						insQry.append(" 	,?    ");
						insQry.append(" 	,?    ");
						insQry.append(" 	,?    ");
						insQry.append(" 	,?    ");
						insQry.append(" 	,?    ");
						insQry.append(" 	,?    ");
						insQry.append(" 	,?    ");
						insQry.append(" 	,?    ");
						insQry.append(" 	,?    ");
						insQry.append(" 	,?    ");
						insQry.append(" 	,?    ");
						
						insQry.append(" 	,?    ");
						insQry.append(" 	,?    ");
						insQry.append(" 	,?    ");
						insQry.append(" 	,?    ");
						
						insQry.append(" 	,?    ");
						insQry.append(" 	,?    ");
						insQry.append(" 	,?    ");
						insQry.append(" 	,?    ");
						insQry.append(" 	,?    ");
						insQry.append(" 	,?    ");
						insQry.append(" 	,?    ");
						insQry.append(" 	,GETDATE()    ");
						insQry.append(" 	,?    ");
						insQry.append(" 	,?    ");
						insQry.append(" 	,?    ");
						insQry.append(" 	,GETDATE()    ");
						insQry.append(" 	,?    ");
						insQry.append(" 	,?    ");
						insQry.append(" 	,?    ");						
						insQry.append(" 	,?    ");						
						insQry.append(" )	     ");
	
						quries.add(insQry.toString());
	
						params		= new ArrayList<Object>();
						paramTypes	= new ArrayList<Integer>();
						
						params.add(regDataObj.getGroupId());
						paramTypes.add(0);
						params.add(userId);
						paramTypes.add(0);
						params.add(regDataObj.getLoginId() != null ? regDataObj.getLoginId().toUpperCase() : "");
						paramTypes.add(0);
						params.add(regDataObj.getRoleId());
						paramTypes.add(0);
						params.add(regDataObj.getEmailId());
						paramTypes.add(0);
						params.add(regDataObj.getTelNo());
						paramTypes.add(0);
						params.add(regDataObj.getFax());
						paramTypes.add(0);
						params.add(regDataObj.getMobile());
						paramTypes.add(0);
						params.add(regDataObj.getAddress1());
						paramTypes.add(0);
						params.add(regDataObj.getAddress2());
						paramTypes.add(0);
						params.add(regDataObj.getAddress3());
						paramTypes.add(0);
						
						params.add(regDataObj.getAddress4()); //address4
						paramTypes.add(0);
						params.add(regDataObj.getAddress5()); //address5
						paramTypes.add(0);					
						
						params.add(regDataObj.getStreet());
						paramTypes.add(0);
						params.add(regDataObj.getCity());
						paramTypes.add(0);
						params.add(regDataObj.getCountryCode());
						paramTypes.add(0);
						params.add(regDataObj.getState());
						paramTypes.add(0);
						params.add(regDataObj.getZip());
						paramTypes.add(0);
						params.add(regDataObj.getEducation());
						paramTypes.add(0);
						params.add(regDataObj.getIndustry());
						paramTypes.add(0);
						params.add(regDataObj.getIncome());
						paramTypes.add(0);
						params.add(regDataObj.getMarketingRef());
						paramTypes.add(0);	
						
						params.add(regDataObj.getTheme());
						paramTypes.add(0);
						params.add(regDataObj.getLanguage());
						paramTypes.add(0);
						params.add(regDataObj.getTimeZone());
						paramTypes.add(0);
						params.add(regDataObj.getSsn());
						paramTypes.add(0);
						params.add(regDataObj.getNin());
						paramTypes.add(0);
						params.add(regDataObj.getSin());
						paramTypes.add(0);
						params.add(regDataObj.getTxnBounced());
						paramTypes.add(0);
											
						params.add(regDataObj.getPassportNo());//passportNo
						paramTypes.add(0);
						params.add(regDataObj.getPassportIssuePlace());//passportIssuePlace
						paramTypes.add(0);
						params.add(regDataObj.getPassportExpiryDt());//passportExpiryDt
						paramTypes.add(0);
						params.add(regDataObj.getPassportNationality());//nationality
						paramTypes.add(0);
						
						params.add(regDataObj.getMrzNo()); //mrzLine2
						paramTypes.add(0);
						params.add(regDataObj.getPassportPersonalNo());//passportPersonalNo
						paramTypes.add(0);
						params.add(regDataObj.getDrivingLicenseNo()); //drivingLicenseNo
						paramTypes.add(0); 					
						
						params.add(regDataObj.getPeriodicUpdates());    	 
						paramTypes.add(0);
						params.add(regDataObj.getSmsFlag());    	 
						paramTypes.add(0);
						params.add(regDataObj.getRecvAddFlag());		
						paramTypes.add(0);
						params.add(regDataObj.getAccAddFlag());    		
						paramTypes.add(0);
						params.add(regDataObj.getTxnBlockFlag());		
						paramTypes.add(0);
						params.add(regDataObj.getRegAuthStatus());		
						paramTypes.add(0);
						params.add(regDataObj.getRegRecordStatus());  
						paramTypes.add(0);
						params.add(regDataObj.getRegMakerRemarks());  
						paramTypes.add(0);
						params.add(regDataObj.getRegCheckerRemarks());
						paramTypes.add(0);
						params.add(regDataObj.getTxnAuthStatus());    
						paramTypes.add(0);
						params.add(regDataObj.getTxnRecordStatus());  
						paramTypes.add(0);
						params.add(regDataObj.getTxnMakerRemarks());  
						paramTypes.add(0);
						params.add(regDataObj.getTxnCheckerRemarks());
						paramTypes.add(0);
						
						params.add(regDataObj.getFirstName());
						paramTypes.add(0);
						params.add(regDataObj.getMiddleName());
						paramTypes.add(0);
						params.add(regDataObj.getLastName());
						paramTypes.add(0);
						params.add(regDataObj.getUniqueIdentifierType());
						paramTypes.add(0);
						params.add(regDataObj.getUniqueIdentifierValue());
						paramTypes.add(0);
						params.add(regDataObj.getPageReferer());
						paramTypes.add(0);
						params.add(regDataObj.getRecvCountryCode());
						paramTypes.add(0);
	
	
						paramsList.add(params);
						paramTypesList.add(paramTypes);
	
						//Logger.log("SEND params " + params + " \n insQry : " + insQry, "RGUser.java", "User", null, Logger.INFO);					
	
						//If user is a referral						
						if(regDataObj.getMarketingRef() != null)
						{
							if((regDataObj.getMarketingRef().split("~")[0]).equals("ReferFriend"))
							{
								referralQueries = refCntrl.generateReferFriendQueries(regDataObj,userId);
		
								if(referralQueries != null &&  referralQueries.size() > 0)
								{
									for(int j=0;j<referralQueries.size();j++)
									{
										ArrayList tempQuery = (ArrayList)referralQueries.get(j);				
										quries.add((StringBuffer)tempQuery.get(0));
										
										paramsList.add((ArrayList)tempQuery.get(1));
										paramTypesList.add((ArrayList)tempQuery.get(2));	
										
										tempQuery = null;
									}
								}
							}
						}
					}
					else if(regDataObj.getRoleType().equals("RECV")){
						
					}
					else if(regDataObj.getRoleType().equals("MERCH")){
						
					}
				}

				try 
				{
					insertResult = repository.executeBatch(quries, paramsList, paramTypesList,regDataObj.getGroupId());
					
					//if(insertResult >= 0)
					//	insertResult = Integer.parseInt(userId);
					
					if(insertResult >= 0)
					{
						EventHandler eh = new EventHandler();
						eh.setGroupId(regDataObj.getGroupId());
						eh.setLoginId(regDataObj.getLoginId() != null ? regDataObj.getLoginId().toUpperCase() : "");
						//Send Registration Mail
						eh.setEventName((regDataObj.getCountryCode() !=null ? regDataObj.getCountryCode().toUpperCase() +"_"+"IN"+"_" : "")+Constants.REGISTRATION_MAIL);					
						eh.raiseEvent();		

						//Send Registration SMS
						eh.setEventName((regDataObj.getCountryCode() !=null ? regDataObj.getCountryCode().toUpperCase() +"_"+"IN"+"_" : "")+Constants.REGISTRATION_SMS);						
						eh.raiseEvent();
					}
				}
				catch (Throwable t) 
				{
					Logger.log("Error in createUser. Inner catch", "RGUser.java", "User", t, Logger.CRITICAL);
					insertResult = -1;
				}			
			}
			else
			{
				insertResult = -9;
			}	
		}
		catch(Throwable t)
		{
			Logger.log("Error in createUser", "RGUser.java", "User", t, Logger.CRITICAL);
			insertResult = -1;
		}
		finally
		{
			userId 			= null;
			insQry 			= null;
			quries 			= null;
			params 			= null;
			paramTypes 		= null;
			paramsList 		= null;
			paramTypesList 	= null;		
		}

		return insertResult;
	}
	
	public int modifyPassword(ArrayList formData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();

		boolean matchPassword 	= false; 
		boolean isNotLastFivePassword = false;
		int updateResult 		= -1;
		String typeValue = (formData.size() > 6) ? (String) formData.get(7) : null;
		Logger.log("ArrayList Size : "+formData.toString()+"\n typeValue : "+typeValue, "RGUser.java", "User", null, Logger.INFO);
 
		try
		{
			if("resetPass".equals(typeValue)){
				isNotLastFivePassword = matchLastFiveDBPassword((String)formData.get(0), (String)formData.get(1), (String)formData.get(2), (String)formData.get(5));
				matchPassword = true;
			}
			else{
				matchPassword = matchDBPassword((String)formData.get(0), (String)formData.get(1), (String)formData.get(2), (String)formData.get(4));
				isNotLastFivePassword = matchLastFiveDBPassword((String)formData.get(0), (String)formData.get(1), (String)formData.get(2), (String)formData.get(5));
			}
			
			Logger.log("matchPassword : "+matchPassword+"\n isNotLastFivePassword : "+isNotLastFivePassword, "RGUser.java", "User", null, Logger.INFO);
			
			if(matchPassword && isNotLastFivePassword)
			{
				updQry = new StringBuffer();
				updQry.append(" UPDATE	UserMaster  SET			");
				updQry.append("		password		= ?	,		");
				updQry.append("		lastPasswordChangeDate		= GETDATE(),			");
				updQry.append("		nextPasswordChangeDate		= DATEADD(day, " + (EnvProperties.getValue(((String)formData.get(3)) + "_FORCE_PASSWORD_CHANGE_DAYS") == null ? EnvProperties.getValue("_FORCE_PASSWORD_CHANGE_DAYS") : EnvProperties.getValue(((String)formData.get(3)) + "_FORCE_PASSWORD_CHANGE_DAYS")) + ", GETDATE()),	");
				updQry.append("		eventType 		= 'Change Password',	");
				updQry.append("		forceChangePassword	= 'N',	");				
				updQry.append("		updatedBy		= ?,		");
				updQry.append("		version			= 1,		");
				updQry.append("		updatedDate		= GETDATE()	");
				updQry.append(" WHERE							");
				updQry.append(" 	groupId	= ?					");
				updQry.append(" AND	userId	= ?					");
				updQry.append(" AND	loginId	= ?					");
				
				if(EnvProperties.getValue(((String)formData.get(3)) + "_FORCE_PASSWORD_CHANGE_DAYS") == null)
					Logger.log("In modifyPassword(): Value not found in globalremit.xml for " + ((String)formData.get(3)) + "_FORCE_PASSWORD_CHANGE_DAYS", "RGUser.java", "MissingKeys", null, Logger.INFO);
				
				//params.add(getEncryptedPassword((String)formData.get(5),(String)formData.get(1)));
				//encryptPassword(String plainMsg) 
				
				params.add(encryptPassword((String) formData.get(5)));
				paramTypes.add(0);

				params.add((String)formData.get(2));
				paramTypes.add(0);
				params.add(((String)formData.get(0)).toUpperCase());
				paramTypes.add(0);
				params.add((String)formData.get(1));
				paramTypes.add(0);
				params.add(((String)formData.get(2)).toUpperCase());
				paramTypes.add(0);
				
				try
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,((String)formData.get(0)).toUpperCase());	
					
					if(updateResult >= 0)
					{
						//Send Password Change Mail
						EventHandler eh = new EventHandler();
						eh.setGroupId((String)formData.get(0));
						eh.setLoginId((String)formData.get(2));
						eh.setEventName(Constants.PASSWORDCHANGE_MAIL);
						eh.raiseEvent();
						
						//Send Registration SMS
						eh.setEventName(Constants.PASSWORDCHANGE_SMS);
						eh.raiseEvent();
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error in modifyPassword   ", "RGUser.java", "User", t, Logger.CRITICAL);
					updateResult = -1;
				}
			}	
			else
			{
				if (!isNotLastFivePassword) // if isNotLastFivePassword is false
				{
					updateResult = -7;
				}
				else
				{
					updateResult = -9;			
				}			
			}						
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyPassword   ", "RGUser.java", "User", t, Logger.CRITICAL);
			updateResult = -1;
		}
		finally
		{
			updQry 		= null;
			params 		= null;
			paramTypes 	= null;
		}

		return updateResult;
	}


	/**This method returns the matchLastFiveDBPassword for the userId from the database*/
	private boolean matchLastFiveDBPassword(String groupId, String userId, String loginId, String newPassword)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData 			= new ArrayList();
		StringBuffer selectRecordQry 	= new StringBuffer();    
		boolean result = true;

		selectRecordQry.append(" SELECT Top " + EnvProperties.getValue("CHECK_NO_OF_RECENT_PASSWORDS"));
		selectRecordQry.append("		password,			");
		selectRecordQry.append("		version				");
		selectRecordQry.append(" FROM 						");
		selectRecordQry.append("		UserMasterHistory	");
		selectRecordQry.append(" WHERE						");
		selectRecordQry.append(" eventType in ('Change Password','Registration')");
		selectRecordQry.append(" AND	groupId = ?			");
		selectRecordQry.append(" AND	userId	= ?			");
		selectRecordQry.append(" AND	loginId = ?			");
		selectRecordQry.append(" order by updatedDate DESC	");	

		params.add(groupId.toUpperCase());
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);
		params.add(loginId.toUpperCase());
		paramTypes.add(0);

		try
		{
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes,groupId.toUpperCase());
			Logger.log("size of matchLastFiveDBPassword  : " + recordData.size() , "RGUser.java", "User", null, Logger.INFO);

			if(recordData != null &&  recordData.size() > 0)
			{
				for (int i=0;i<recordData.size();i++ )
				{
					String [] data = (String[]) recordData.get(i);
		
					//String userEncryptPwd = encryptDBPassword(newPassword);
					//String decryptPassword = shuffleDecrypt(data[0]);
			
					if(checkUserPassword(newPassword, data[0],userId,data[1]))
					{				
						result = false;
						break;
					}
					
				}
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in matchLastFiveDBPassword", "RGUser.java", "User", t, Logger.CRITICAL);
			recordData = null;
			result = false;
		}	
		finally
		{
			selectRecordQry  = null;
			recordData       = null;
			params           = null;
			paramTypes       = null;
		}

		return result;
	}



	/**This method returns the encrypted password for the userId from the database*/

	private boolean matchDBPassword(String groupId, String userId, String loginId, String password)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData 			= new ArrayList();
		StringBuffer selectRecordQry 	= new StringBuffer();    
		boolean result = false;

		selectRecordQry.append(" SELECT 			");
		selectRecordQry.append("		password,	");
		selectRecordQry.append("		version		");
		selectRecordQry.append(" FROM 				");
		selectRecordQry.append("		UserMaster	");
		selectRecordQry.append(" WHERE				");
		selectRecordQry.append("		groupId = ?	");
		selectRecordQry.append(" AND	userId	= ? ");
		selectRecordQry.append(" AND	loginId = ? ");		
		//selectRecordQry.append(" AND	password = ? ");		

		params.add(groupId.toUpperCase());
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);
		params.add(loginId.toUpperCase());
		paramTypes.add(0);
		//params.add(encryptPassword(password));
		//paramTypes.add(0);

		try
		{
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes,groupId.toUpperCase());		
			
			if(recordData != null &&  recordData.size() > 0)
			{
				String [] data = (String[]) recordData.get(0);
				
				if(checkUserPassword(password, data[0],userId,data[1]))
				{				
					result = true;
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getEncryptedPasswordForUser", "RGUser.java", "User", t, Logger.CRITICAL);
			recordData = null;
			result = false;
		}	
		finally
		{
			selectRecordQry  = null;
			recordData       = null;
			params           = null;
			paramTypes       = null;
		}

		return result;
	}
	
	/**
	 * This method provides functionality to check various flags from sender table.
	 * 
	 */
	public ArrayList<String[]> getAccessFlagsForSender(String groupId, String userId, String loginId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectRecordQry	= new StringBuffer();
		ArrayList result				= new ArrayList();
		
		selectRecordQry.append(" SELECT 				");
		selectRecordQry.append("	smsFlag,			"); //0
		selectRecordQry.append("	recvAddFlag,		");	//1
		selectRecordQry.append("	accAddFlag,			");	//2
		selectRecordQry.append("	txnBlockFlag,		");	//3
		selectRecordQry.append("	regAuthStatus, 		");	//4
		selectRecordQry.append("	regRecordStatus, 	");	//5
		selectRecordQry.append("	txnAuthStatus,		");	//6
		selectRecordQry.append("	txnRecordStatus 	");	//7
		selectRecordQry.append(" FROM 					");
		selectRecordQry.append("	Sender 				");
		selectRecordQry.append(" WHERE					");
		selectRecordQry.append("		groupId = ?		");
		selectRecordQry.append(" AND	userId	= ? 	");
		selectRecordQry.append(" AND	loginId = ? 	");
		
		params.add(groupId.toUpperCase());
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);
		params.add(loginId.toUpperCase());
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(selectRecordQry, params, paramTypes,groupId.toUpperCase());
		}
		catch(Throwable t)
		{
			Logger.log("Error in getAccessFlagsForSender", "RGUser", "User", t, Logger.CRITICAL);
			result = null;
		}
		finally
		{
			params          = null;
			paramTypes      = null;
			selectRecordQry = null;
		}
		
		return result;
	}
	
	/**
	 * This method provides functionality to get sender's SSN number in case of US 
	 * from sender table.
	 */
	public ArrayList<String[]> getSenderSSNDetail(String groupId, String userId, String loginId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectRecordQry	= new StringBuffer();
		ArrayList result				= new ArrayList();
		
		selectRecordQry.append(" SELECT 				");
		selectRecordQry.append("	ssn,				"); //0
		selectRecordQry.append("	countryCode,		");	//1
		selectRecordQry.append("	state,				");	//2
		selectRecordQry.append("	sin					");	//3
		selectRecordQry.append(" FROM 					");
		selectRecordQry.append("	Sender 				");
		selectRecordQry.append(" WHERE					");
		selectRecordQry.append("		groupId = ?		");
		selectRecordQry.append(" AND	userId	= ? 	");
		selectRecordQry.append(" AND	loginId = ? 	");
		
		params.add(groupId.toUpperCase());
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);
		params.add(loginId.toUpperCase());
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(selectRecordQry, params, paramTypes,groupId.toUpperCase());
		}
		catch(Throwable t)
		{
			Logger.log("Error in getSenderSSNDetail", "RGUser.jsp", "User", t, Logger.CRITICAL);
			result = null;
		}
		finally
		{
			params          = null;
			paramTypes      = null;
			selectRecordQry = null;
		}
		
		return result;
	}
	
	public ArrayList getRegistrationCountry(String groupId, String loginId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		query.append(" SELECT						");
		query.append("		a.groupId, 				");
		query.append("		a.userId, 				");
		query.append("		a.loginId, 				");
		query.append("		a.roleId, 				");
		query.append("		a.city, 				");
		query.append("		a.zip, 					");
		query.append("		a.language, 			");
		query.append("		b.countryCode, 			");
		query.append("		b.country, 				");
		query.append("		b.isoCountryCode, 		");
		query.append("		b.countryPhoneCode, 	");
		query.append("		b.numericCode,			");
		query.append("		b.isNegativeCountry, 	");
		query.append("		b.isActive, 			");
		query.append("		c.state, 				");
		query.append("		c.stateCode, 			");
		query.append("		c.isActive,	 			");
		query.append("		a.timeZone	 			");
		query.append(" FROM							");
		query.append("		Sender a 				");
		query.append("		LEFT JOIN Country b		");
		query.append("			ON a.countryCode	= b.countryCode 	");			
		query.append("		LEFT JOIN State c							");
		query.append("			ON a.countryCode	= c.countryCode		");
		query.append("				AND	a.state		= c.state	 		");
		query.append(" WHERE						");
		query.append("		groupId = ?				");
		query.append(" AND	loginId = ?				");

		params.add(groupId.toUpperCase());
		paramTypes.add(0);
		params.add(loginId.toUpperCase());
		paramTypes.add(0);

		try
		{
			//Logger.log("getTransactionCountry"+query + " \n  params : " + params, "RGUser.java", "User", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId.toUpperCase());
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionCountry", "RGUser.java", "User", t, Logger.CRITICAL);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getUserDetails(String groupId, String loginId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		query.append(" SELECT						");
		query.append("		groupId,			    ");
		query.append("		userId,					"); 
		query.append("		roleId,					"); 
		query.append("		loginId,			    "); 
		query.append("		password,			    "); 
		query.append("		emailId,			    ");
		query.append("		alternateEmailId,		"); 
		query.append("		registrationDate,		"); 
		query.append("		firstName,			    ");  
		query.append("		middleName,			    ");  
		query.append("		lastName,			    "); 
		query.append("		gender,					");  
		query.append("		CONVERT(VARCHAR, dob, 101),		");//12 
		query.append("		telNo,					");
		query.append("		fax,					");
		query.append("		mobile,					");
		query.append("		isActive,				"); 
		query.append("		isLocked,				");
		query.append("		eventType,				"); 
		query.append("		ipAddress,				"); 
		query.append("		createdBy,				"); 
		query.append("		createdDate,			"); 
		query.append("		updatedBy,				"); 
		query.append("		updatedDate				");
		query.append(" FROM							");
		query.append("		UserMaster				");
		query.append(" WHERE					    ");
		query.append("		groupId = ?				");
		query.append(" AND	loginId = ?				");	
		
		params.add(groupId.toUpperCase());
		paramTypes.add(0);
		params.add(loginId.toUpperCase());
		paramTypes.add(0);

		try
		{
			//Logger.log("getUserDetails"+query, "RGUser.java", "User", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId.toUpperCase());
		}
		catch(Throwable t)
		{
			Logger.log("Error in getUserDetails", "RGUser.java", "User", t, Logger.CRITICAL);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public int modifyUser(ArrayList formData)
	{    
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;

		try
		{		
			updQry.append(" UPDATE	UserMaster  SET 						");
			updQry.append("		emailId			= ?,						");   //2
			updQry.append("		alternateEmailId= ?,						"); //3
			updQry.append("		firstName		= ?,						");  //4
			updQry.append("		middleName		= ?,						");  //5 
			updQry.append("		lastName		= ?,						");  //6
			updQry.append("		gender			= ?,						");   //7
			updQry.append("		dob				= ?,						");  //8
			updQry.append("		telNo			= ?,						");  //9
			updQry.append("		fax				= ?,						");   //10
			updQry.append("		mobile			= ?,						"); // 11
			updQry.append("		updatedBy		= ?,						"); // 12
			updQry.append("		updatedDate		= GETDATE(),				"); // 13			
			updQry.append("		roleId			= ?							");
			updQry.append(" WHERE	groupId		= ?							"); //0
			updQry.append("	AND		loginId		= ?							"); //1
			updQry.append("	AND		roleId		= ?							");
	
			params.add((String)formData.get(2));
			paramTypes.add(0);   
			params.add((String)formData.get(3));
			paramTypes.add(0);   
			params.add((String)formData.get(4));
			paramTypes.add(0);  
			params.add((String)formData.get(5));
			paramTypes.add(0);
			params.add((String)formData.get(6));
			paramTypes.add(0);
			params.add((String)formData.get(7));
			paramTypes.add(0);
			params.add((String)formData.get(8));
			paramTypes.add(0);
			params.add((String)formData.get(9));
			paramTypes.add(0);
			params.add((String)formData.get(10));
			paramTypes.add(0);
			params.add((String)formData.get(11));
			paramTypes.add(0);			
			params.add(((String)formData.get(12)).toUpperCase());//updatedBy
			paramTypes.add(0);			
			params.add((String)formData.get(13));
			paramTypes.add(0);
			params.add(((String)formData.get(0)).toUpperCase());
			paramTypes.add(0); 
			params.add(((String)formData.get(1)).toUpperCase());
			paramTypes.add(0);
			params.add(((String)formData.get(14)).toUpperCase());
			paramTypes.add(0);
						
			//Logger.log("modifyUserAction: "+updQry + "params : " + params, "RGUser.java", "User", null, Logger.INFO);
			updateResult = repository.executeQuery(updQry, params, paramTypes,((String)formData.get(0)).toUpperCase());		
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyUserAction", "RGUser.java", "User", t, Logger.CRITICAL);
			
			updateResult = -1;
		}
		finally
		{
			updQry     = null;
			params     = null;
			paramTypes = null;	
		}
			
		return updateResult;
	}

	public int modifyProfile(ArrayList formData)
	{    
		
		StringBuffer updQry 							= new StringBuffer();
		ArrayList quries								= new ArrayList();
		ArrayList<ArrayList<Object>> paramsList 		= new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList 	= new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params						= null;
		ArrayList<Integer> paramTypes					= null;
		int updateResult 								= -1;

		try
		{			
			updQry.append(" UPDATE	Sender  SET				");
			updQry.append("		telNo		= ?,			"); 
			updQry.append("		mobile		= ?,			");	
			updQry.append("		industry	= ?,			");	
			updQry.append("		income		= ?,			");	
			updQry.append("		updatedBy	= ?,			");	
			updQry.append("		updatedDate	= GETDATE()		");	
			updQry.append(" WHERE							");
			updQry.append("			groupId	= ?				");
			updQry.append(" AND		loginId	= ?				");
			updQry.append(" AND		userId	= ?				");

			quries.add(updQry.toString());

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)formData.get(3));
			paramTypes.add(0);
			params.add((String)formData.get(4));
			paramTypes.add(0);
			params.add((String)formData.get(5));
			paramTypes.add(0);
			params.add((String)formData.get(6));
			paramTypes.add(0);
			params.add(((String)formData.get(1)).toUpperCase());
			paramTypes.add(0);//updatedBy : login id

			params.add(((String)formData.get(0)).toUpperCase());
			paramTypes.add(0);
			params.add(((String)formData.get(1)).toUpperCase());
			paramTypes.add(0);
			params.add((String)formData.get(2));
			paramTypes.add(0);

			paramsList.add(params);
			paramTypesList.add(paramTypes);


			updQry = new StringBuffer();
			updQry.append(" UPDATE	UserMaster  SET			");
			updQry.append("		telNo		= ?,			"); 
			updQry.append("		mobile		= ?,			");	
			updQry.append("		eventType	= ?,			");
			updQry.append("		updatedBy	= ?,			");	
			updQry.append("		updatedDate	= GETDATE()		");
			updQry.append(" WHERE							");
			updQry.append("			groupId	= ?				");
			updQry.append(" AND		loginId	= ?				");
			updQry.append(" AND		userId	= ?				");

			quries.add(updQry.toString());

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			params.add((String)formData.get(3));
			paramTypes.add(0);
			params.add((String)formData.get(4));
			paramTypes.add(0);
			params.add("Profile Change");
			paramTypes.add(0);
			params.add(((String)formData.get(1)).toUpperCase());
			paramTypes.add(0);//updatedBy

			params.add(((String)formData.get(0)).toUpperCase());
			paramTypes.add(0);
			params.add(((String)formData.get(1)).toUpperCase());
			paramTypes.add(0);
			params.add((String)formData.get(2));
			paramTypes.add(0);

			paramsList.add(params);
			paramTypesList.add(paramTypes);
			
			updateResult = repository.executeBatch(quries, paramsList, paramTypesList,((String)formData.get(0)).toUpperCase());
			
			if(updateResult >= 0) 
			{
				//Send Profile Change Mail
				EventHandler eh = new EventHandler();
				eh.setGroupId((String)formData.get(0));
				eh.setLoginId((String)formData.get(1));
				eh.setEventName(Constants.PROFILECHANGE_MAIL);
				//eh.setSubject("Your Profile has been Changed");
				eh.raiseEvent();
				
				//Send Registration SMS
				eh.setEventName(Constants.PROFILECHANGE_SMS);
				eh.raiseEvent();
			}
		}				
		catch(Throwable t)
		{
			Logger.log("Error in modifyProfile", "RGUser.java", "User", t, Logger.CRITICAL);
			updateResult = -1;
		}
		finally
		{
			updQry 			= null;
			quries 			= null;
			params 			= null;
			paramTypes 		= null;			
			paramsList 		= null;
			paramTypesList 	= null;
		}

		return updateResult;
	}	
	
	public String getUserId(String groupId, String loginId)
	{
		ArrayList result 				= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		String userId 					= "";
		
		query.append(" SELECT				  ");
		query.append("		userId			  ");
		query.append("	FROM				  ");	
		query.append("		UserMaster	 	  ");
		query.append("	WHERE				  ");
		query.append("		groupId = ?		  ");
		query.append("	AND	loginId = ?		  ");

		params.add(groupId.toUpperCase());//0 groupId
		paramTypes.add(0);
		params.add(loginId.toUpperCase()); //1 loginId
		paramTypes.add(0);
						
		try
		{
			//Logger.log("getUserId"+query, "RGUser.java", "User", null, Logger.INFO);
			result = repository.getRepositoryItems(query,params,paramTypes,groupId.toUpperCase()); 
			if(result != null && result.size()>0)
			{
				String[] userIdData = (String[]) result.get(0);
				userId = userIdData[0];
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getUserId", "RGUser.java", "User", t, Logger.CRITICAL);
		}
		finally
		{
             params        = null;
			 paramTypes    = null;
			 query         = null;
		}

		return userId;
	}

	public ArrayList getSenderDetails(String groupId, String loginId, String userId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();

		query.append(" SELECT						");
		query.append("		 a.firstName,			"); 
		query.append("		 a.middleName,			"); 
		query.append("		 a.lastName,			"); 
		query.append("		 a.gender,				"); 
		query.append("		 CONVERT(VARCHAR, a.dob, 106),	"); 
		query.append("		 b.emailId,			    "); 
		query.append("		 b.telNo,			    "); 
		query.append("		 b.mobile,				"); 
		query.append("		 b.address1,			"); 
		query.append("		 b.city,			    "); 
		query.append("		 b.state,			    "); 
		query.append("		 b.zip,					"); 
		query.append("		 b.countryCode,			"); 
		query.append("		 c.country,				"); 
		query.append("	     b.industry,			"); 
		query.append("		 b.income,				");
		query.append("		 b.marketingRef,		");//16
		query.append("		 CONVERT(VARCHAR,a.registrationDate,106), ");//17
		query.append("		 b.pageReferer,			");//18
		query.append("		 b.address5,			");
		query.append("		 b.address2,			");	
		query.append("		 b.address3				");
		query.append(" FROM							");
		query.append("		UserMaster a,			");
		query.append("		Sender b,				");
		query.append("		Country c				");
		query.append(" WHERE					    ");
		query.append("		a.groupId	= b.groupId 		");
		query.append("	AND a.userId	= b.userId 			");
		query.append("	AND	a.loginId	= b.loginId 		");
		query.append("	AND	b.countryCode = c.countryCode	");
		query.append("	AND	a.groupId =	?			");
		query.append("	AND	a.loginId =	?			");
		query.append("	AND	a.userId  =	?			");
		
		params.add(groupId.toUpperCase());
		paramTypes.add(0);
		params.add(loginId.toUpperCase());
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId.toUpperCase());
		}
		catch(Throwable t)
		{
			Logger.log("Error in getSenderDetails", "RGUser.java", "User", t, Logger.CRITICAL);
		}
		finally
		{
			query 		= null;
			params 		= null;
			paramTypes 	= null;
		}

		return result;
	}	
	
	// update query for locking the user
	public int lockUserAccount(String groupId, String loginId)
	{    
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;

		try
		{
			updQry.append(" UPDATE	UserMaster  SET	");
			updQry.append("			isLocked  = ?,	");  
			updQry.append("			eventType = ?,	");  
			updQry.append("			updatedBy = ?,	");  
			updQry.append("			updatedDate = GETDATE()	");  
			updQry.append(" WHERE	groupId	= ?		"); //0 
			updQry.append(" AND		loginId	= ?		");  //2

			params.add("Y");			
			paramTypes.add(0);
			params.add("System");			
			paramTypes.add(0);
			params.add(loginId.toUpperCase());
			paramTypes.add(0);
			params.add(groupId.toUpperCase());
			paramTypes.add(0);
			params.add(loginId.toUpperCase());
			paramTypes.add(0);
			
			//Logger.log("lockUserAccount: "+updQry.toString(), "RGUser.java", "User", null, Logger.INFO);
			updateResult = repository.executeQuery(updQry, params, paramTypes,groupId.toUpperCase());		
						
			if(updateResult > 0)
			{
				//Send User Account Locked Mail
				EventHandler eh = new EventHandler();
				eh.setGroupId(groupId.toUpperCase());
				eh.setLoginId(loginId.toUpperCase());
				eh.setEventName(Constants.USER_ACCOUNT_LOCKED_MAIL);
				eh.raiseEvent();
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in lockUserAccount", "RGUser.java", "User", t, Logger.CRITICAL);
			updateResult = -1;
		}
		finally
		{
			updQry 		= null;
			params 		= null;
			paramTypes 	= null;
		}

		return updateResult;
	}
	
	public boolean isUserLocked(String groupId, String loginId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData 			= new ArrayList();
		boolean result 					= false;

		StringBuffer selectRecordQry = new StringBuffer("SELECT isLocked FROM UserMaster WHERE upper(groupId) = upper( ? ) and upper(loginId) = upper( ? ) ");    

		params.add(groupId.toUpperCase());
		paramTypes.add(0);
		params.add(loginId.toUpperCase());
		paramTypes.add(0);

		try
		{
			//Logger.log("isUserLocked : "+selectRecordQry.toString(), "RGUser.java", "User", null, Logger.INFO);
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes,groupId.toUpperCase());		

			if(recordData != null && recordData.size() > 0)
			{	
				String [] temp	= (String [])recordData.get(0);

				if(temp[0].equalsIgnoreCase("Y"))
					result = true;
				else
					result = false;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in isUserLocked", "RGUser.java", "User", t, Logger.CRITICAL);
			recordData = null;
		}
		finally
		{
			params          = null;
			paramTypes      = null;
			recordData      = null;
			selectRecordQry = null;
		}	

		return result;
	}
	
	public ArrayList getUserDetailsList(String groupId, String loginId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result                = new ArrayList();
		StringBuffer query              = new StringBuffer();

		query.append(" SELECT						");
		query.append("		groupId,			    ");
		query.append("		roleId,					"); 
		query.append("		loginId,			    "); 
		query.append("		userId			        "); 
		query.append(" FROM							");
		query.append("		Sender				    ");
		query.append(" WHERE					    ");
		query.append("		groupId = ?				");
		query.append("	AND	loginId = ?				");
	
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(loginId);
		paramTypes.add(0);

		try
		{
			//Logger.log("getUserDetailsList"+query, "RGUser.java", "User", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getUserDetailsList", "RGUser.java", "User", t, Logger.CRITICAL);
		}

		return result;
	}

	public ArrayList getLoginDetails(String groupId, String enteredLoginId)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{		
			selectQry.append(" SELECT				"); 
			selectQry.append("  	loginId		    "); // 0 
			selectQry.append(" FROM					");
			selectQry.append("  	UserMaster	    ");
			selectQry.append(" WHERE				");
			selectQry.append("  	groupId = ?    ");
			selectQry.append(" AND 	loginId = ?    ");
			
			params.add(groupId.toUpperCase());
			paramTypes.add(0);
			params.add(enteredLoginId.toUpperCase()); 
			paramTypes.add(0);
						
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId.toUpperCase());
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getLoginDetails", "RGUser.java", "User", t, Logger.CRITICAL);				
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getLoginDetails", "RGUser.java", "User", t, Logger.CRITICAL);			
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		
		return result;
	}
	
	public int forgotPassword(ArrayList userInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		String userIdDB 				= "";
		ArrayList result 				= new ArrayList();
		int updateResult 				= -1;

		try
		{
			result = matchEmailAndDob((String)userInfo.get(0), (String)userInfo.get(1),(String)userInfo.get(3));
			
			if (result != null && result.size() > 0)
			{
				String[] temp = (String[]) result.get(0);
				userIdDB = temp[2] == null ? "" : temp[2] ;
				
				updQry = new StringBuffer();
				updQry.append(" UPDATE	UserMaster  SET			");
				updQry.append("		password		= ?	,		");
				updQry.append("		lastPasswordChangeDate		= GETDATE(),			");
				updQry.append("		nextPasswordChangeDate		= DATEADD(day, " + (EnvProperties.getValue(((String)userInfo.get(2)) + "_FORCE_PASSWORD_CHANGE_DAYS") == null ? EnvProperties.getValue("_FORCE_PASSWORD_CHANGE_DAYS") : EnvProperties.getValue(((String)userInfo.get(2)) + "_FORCE_PASSWORD_CHANGE_DAYS")) + ", GETDATE()),		");
				updQry.append("		eventType 		= 'Forgot Password',	");
				updQry.append("		forceChangePassword	= 'Y',	");				
				updQry.append("		updatedBy		= ?,		");
				updQry.append("		updatedDate		= GETDATE(),");
				updQry.append("		version		= 1				");
				updQry.append(" WHERE							");
				updQry.append(" 	groupId	= ?					");
				updQry.append(" AND	userId	= ?					");
				updQry.append(" AND	loginId	= ?					");						

				String newRandomPassword = randomString(9);

				Logger.log("forgotPassword groupId "+(String)userInfo.get(3)+" loginId "+(String)userInfo.get(0)+" newRandomPassword= "+newRandomPassword, "RGUser.java", "User", null, Logger.INFO);
				
				if(EnvProperties.getValue(((String)userInfo.get(2)) + "_FORCE_PASSWORD_CHANGE_DAYS") == null)
					Logger.log("In forgotPassword(): Value not found in globalremit.xml for " + ((String)userInfo.get(2)) + "_FORCE_PASSWORD_CHANGE_DAYS", "RGUser.java", "MissingKeys", null, Logger.INFO);
				
				params.add(getEncryptedPassword(newRandomPassword,userIdDB)); //password
				paramTypes.add(0);
				params.add((String)userInfo.get(0)); //updatedBy
				paramTypes.add(0);
				params.add((String)userInfo.get(3)); //groupId
				paramTypes.add(0);
				params.add(userIdDB); //userId
				paramTypes.add(0);
				params.add(((String)userInfo.get(0)).toUpperCase()); //loginId
				paramTypes.add(0);
				
				try
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)userInfo.get(3));	
					
					if(updateResult >= 0)
					{
						//Send Password Change Mail
						EventHandler eh = new EventHandler();
						eh.setGroupId((String)userInfo.get(3));
						eh.setLoginId((String)userInfo.get(0));
						eh.setSendPass(newRandomPassword);
						eh.setEventName(Constants.FORGOTPASSWORD_MAIL);
						eh.raiseEvent();
						
						//Send Forgot Password SMS
						eh.setEventName(Constants.FORGOTPASSWORD_SMS);
						eh.raiseEvent();
					}
				}
				catch(Throwable t)
				{
					Logger.log("forgotPassword", "RGUser.java", "User", t, Logger.CRITICAL);
					updateResult = -1;
				}
			}	
			else
			{
				updateResult = -9;			
			}						
		}
		catch(Throwable t)
		{
			Logger.log("Error in forgotPassword result.size()   ", "RGUser.java", "User", t, Logger.CRITICAL);
			updateResult = -1;
		}
		finally
		{
			result 		= null;
			updQry 		= null;
			params 		= null;
			paramTypes 	= null;
		}

		return updateResult;
	}

	
	private ArrayList matchEmailAndDob(String loginId, String dob,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer selectRecordQry 	= new StringBuffer();    
		
		try
		{
			selectRecordQry.append(" SELECT 						");
			selectRecordQry.append("		dob,					");
			selectRecordQry.append("		emailId,				");
			selectRecordQry.append("		userId					");
			selectRecordQry.append(" FROM 							");
			selectRecordQry.append("		UserMaster				");		
			selectRecordQry.append(" WHERE							");
			selectRecordQry.append(" 		loginId = ?				");		
//			selectRecordQry.append(" AND	dob     = ?				");		
			selectRecordQry.append(" AND	groupId = ?				");		
	
			params.add(loginId.toUpperCase());
			paramTypes.add(0);
//			params.add(dob);
//			paramTypes.add(2);
			params.add(groupId.toUpperCase());
			paramTypes.add(0);
		
			result = repository.getRepositoryItems(selectRecordQry, params, paramTypes,groupId.toUpperCase());
		}
		catch(Throwable t)
		{
			Logger.log("Error in matchEmailAndDob selectRecordQry : " + selectRecordQry + " params : " + params + " paramTypes : " + paramTypes, "RGUser.java", "User", t, Logger.CRITICAL);
			result = null;
		}	
		finally
		{
			selectRecordQry  = null;
			params           = null;
			paramTypes       = null;
		}

		return result;
	}
	
	public String randomString(int len) 
	{
		//	Capital O and small l  and 0 and 1 removed to avoid confusion for user						
		String ranAlphabets 	= "ABCDEFGHIJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz";
		// Capital O and small l and 0 and 1 removed to avoid confusion for user
		String ranAlphabetsNum 	= "ABCDEFGHIJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789";
		String ranSpecial 		= "([@#$%^&+=])";
		String ranNum 			= "23456789";
		
		java.util.Random random = new java.util.Random();
		
		StringBuilder finalRanString=new StringBuilder(len);
		
		for(int i=0; i<len; i++)
		{
			 
			switch(i)
			{ 
				case 0: // ranAlphabets
					finalRanString.append( ranAlphabets.charAt( random.nextInt(ranAlphabets.length()) ) );
					break;
				case 1: // ranNum
					finalRanString.append( ranNum.charAt( random.nextInt(ranNum.length()) ) );
					break;
				case 2: // ranAlphabets
					finalRanString.append( ranAlphabets.charAt( random.nextInt(ranAlphabets.length()) ) );
					break;	
				case 3: // ranAlphabets
					finalRanString.append( ranAlphabets.charAt( random.nextInt(ranAlphabets.length()) ) );
					break;	
				case 4: // ranAlphabets
					finalRanString.append( ranAlphabets.charAt( random.nextInt(ranAlphabets.length()) ) );
					break;					
				case 5: // ranAlphabetsNum
					finalRanString.append( ranAlphabetsNum.charAt( random.nextInt(ranAlphabetsNum.length()) ) );
					break;	
				case 6: // ranSpecial
					finalRanString.append( ranSpecial.charAt( random.nextInt(ranSpecial.length()) ) );
					break;		
				case 7: // ranAlphabetsNum
					finalRanString.append( ranAlphabetsNum.charAt( random.nextInt(ranAlphabetsNum.length()) ) );
					break;	
				case 8: // ranAlphabets
					finalRanString.append( ranAlphabets.charAt( random.nextInt(ranAlphabets.length()) ) );
					break;
			}	
		
		}	 
		
		return finalRanString.toString();
	}
	
	public ArrayList getCustomerAccountDetails(String strGroupId, String strLoginId,String roleType)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		query.append(" SELECT							");
		query.append("		 a.groupId,					");//0
		query.append("		 a.userId,					");//1
		query.append("		 a.roleId,					");//2
		query.append("		 a.firstName,				");//3
		query.append("		 a.lastName,				");//4
		query.append("		 a.gender,					");//5
		query.append("		 CONVERT(VARCHAR(19),a.dob,120), ");//6 
		query.append("		 a.loginId,					");//7
		query.append("		 a.registrationDate,		");//8
		query.append("		 a.forceChangePassword,		");//9
		query.append("		 b.periodicUpdatesFlag,		");//10
		query.append("		 b.smsFlag,					");//11
		query.append("		 b.recvAddFlag,				");//12
		query.append("		 b.accAddFlag,				");//13
		query.append("		 b.txnBlockFlag,			");//14
		query.append("		 a.isActive,				");//15
		query.append("		 a.isLocked,				");//16
		query.append("		 a.comments,				");//17
		query.append("		 c.roleType					");//18
		query.append(" FROM								");
		query.append("		UserMaster a	 			");
		query.append("		LEFT JOIN Sender b ON a.userId = b.userId,	 ");
		query.append("		role_mst c 	 						");
		query.append(" WHERE									");
		query.append("  		a.groupId	= ?					");
		query.append("  AND		a.loginId	= ?					");
		query.append("  AND		c.roleType	= ?					");
		query.append("  AND		a.roleId = c.roleId				");
		
        params.add(strGroupId);
		paramTypes.add(0);
		params.add(strLoginId);
		paramTypes.add(0);
		params.add(roleType);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query,params,paramTypes,strGroupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCustomerAccountDetails", "getCustomerAccountDetails.java", "getCustomerAccountDetails", t, Logger.CRITICAL);
		}
		finally
		{
			query 		= null;
			params 		= null;
			paramTypes  = null;
		}

		return result;
	}
	
	public int modifygroupActiveRegistration(ArrayList grpActiveInfo)
	{  
		ArrayList quries	                          = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList       = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList  = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		              = null;
		ArrayList<Integer> paramTypes	              = null;
		StringBuffer updQry		                      = new StringBuffer();
		int insertResult		                      = -1;

		try
		{
			for(int x=1; x < grpActiveInfo.size(); x = x+6)
			{
				updQry		= new StringBuffer();

				updQry.append(" UPDATE  UserMaster SET		    ");
				updQry.append("		isActive	= ?,			");
				updQry.append("		isLocked	= ?,			");
				updQry.append("		comments	= ?,			");
				updQry.append("		forceChangePassword	= ?,	");
				updQry.append("		updatedBy	= ? ,			");
				updQry.append("		updatedDate	= GETDATE()		");	
				updQry.append("	WHERE 							");
				updQry.append("		groupId		= ?				");
				updQry.append("	AND	loginId		= ?				");

				quries.add(updQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();


				params.add((String)grpActiveInfo.get(x+2));//isActive
				paramTypes.add(0);
				params.add((String)grpActiveInfo.get(x+3));//isLocked
				paramTypes.add(0);
				params.add((String)grpActiveInfo.get(x+4));//comments
				paramTypes.add(0);
				params.add((String)grpActiveInfo.get(x+5));//forceChangePassword
				paramTypes.add(0);
				params.add((String)grpActiveInfo.get(0));//updatedBy
				
				paramTypes.add(0);
				params.add((String)grpActiveInfo.get(x));//groupId
				paramTypes.add(0);
				params.add((String)grpActiveInfo.get(x+1));//loginId
				paramTypes.add(0);

				paramsList.add(params);
				paramTypesList.add(paramTypes);
			}	

			try 
			{
				//Logger.log("modifygroupActiveRegistration : "+updQry.toString(), "RgUser.java", "RgUser", null, Logger.INFO);
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)grpActiveInfo.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in modifygroupActiveRegistration", "RgUser.java", "RgUser", t, Logger.CRITICAL);
				insertResult = -1;
			}
			finally
			{
				updQry 			= null;
				params 			= null;
				paramTypes 		= null;
				paramsList 		= null;
				paramTypesList 	= null;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifygroupActiveRegistration", "RgUser.java", "RgUser", t, Logger.CRITICAL);
			insertResult = -1;
		}
		finally
		{
			updQry 			= null;
			params 			= null;
			paramTypes 		= null;
			paramsList 		= null;
			paramTypesList  = null;
		}

		return insertResult;
	}
	
	public ArrayList getQuestionsList(String loginId, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result   				= new ArrayList();
		StringBuffer query 				= new StringBuffer();


		query.append(" SELECT TOP 5								");
		query.append(" 		questionNo,							");
		query.append(" 		questionName						");	
		query.append(" FROM 									");
		query.append(" 		question 							");
		query.append(" 	WHERE	questionNo IN( 					");
		query.append(" 		SELECT TOP 1 						");
		query.append(" 		questionNo 							");
		query.append(" 	FROM	 								");
		query.append(" 		answer 								");
		query.append(" WHERE									");
		query.append("		loginId = ?							");
		query.append(" 		ORDER BY 							");
		query.append(" 		NEWID()) 							");

		params.add(loginId);
		paramTypes.add(0);


		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);

		}
		catch(Throwable t)
		{
			Logger.log("Error in getQuestionsList", "Question.java", "Question", t, Logger.CRITICAL);
		}
		finally
		{
			query 		= null;
			params 		= null;
			paramTypes 	= null;
			
		}

		return result;
	}
	
	public int checkQuestionAnswerExists(String questionNo,String answer, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		int result 						= 1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT questionNo FROM answer WHERE upper(questionNo) = upper( ? ) and upper(answer) = upper( ? )");   
		
		params.add(questionNo);
		paramTypes.add(0);
		params.add(answer);
		paramTypes.add(0);

		ArrayList qsnData = new ArrayList();

		try
		{
			//Logger.log("checkQuestionAnswerExists : "+selectRecordQry.toString(), "Question.java", "Question", null, Logger.INFO);
			qsnData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);		
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkQuestionAnswerExists", "Question.java", "Question", t, Logger.CRITICAL);
			qsnData = null;
		}
		if(qsnData != null && qsnData.size() > 0)
		{	
			result = -9;
		}
		else
		{
			result = -1;
		}

		return result;
	}
	
	public ArrayList getAnswerDetails(String loginId, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result				= new ArrayList();
		StringBuffer query				= new StringBuffer();

		query.append(" SELECT					");	
		query.append("		a.questionNo,		"); 
		query.append("		b.questionName,		"); 
		query.append("		a.answer			"); 
		query.append(" FROM						");
		query.append("		answer a,question b	");
		query.append(" WHERE					");
		query.append("		loginId = ?			");
		query.append("	AND a.questionNo = b.questionNo		");
		query.append("		ORDER BY			");
		query.append("		NEWID()				");

		params.add(loginId);
		paramTypes.add(0);

		try
		{
			//Logger.log("getAnswerDetails"+query, "Answer.java", "Answer", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getAnswerDetails", "Answer.java", "Answer", t, Logger.CRITICAL);
		}
		finally
		{
			query 		= null;
			params 		= null;
			paramTypes 	= null;	
		}

		return result;
	}
	
	public ArrayList getQuestionsList(String groupId)
	{
		ArrayList result   = new ArrayList();
		StringBuffer query = new StringBuffer();

		query.append(" SELECT 						");
		query.append(" 		questionNo,				");
		query.append(" 		questionName 			");
		query.append(" FROM 						");
		query.append(" 		question 				");
		query.append(" 		ORDER BY 				");
		query.append(" 		NEWID() 				");

		try
		{
			//Logger.log("getQuestionsList"+query, "Question.java", "Question", null, Logger.INFO);
			result = repository.getRepositoryItems(query, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getQuestionsList", "Question.java", "Question", t, Logger.CRITICAL);
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	public int addQuestionAnswer(ArrayList AnswerInfo)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;
		try
		{
				for(int x=1; x < AnswerInfo.size(); x = x+4)
				{
					insQry.append(" INSERT INTO answer(						");
					insQry.append("		groupId,							");
					insQry.append("		loginId,							");			
					insQry.append("		questionNo,							");
					insQry.append("		answer ) VALUES (					");
					insQry.append("		? , ? , ? ,?)						");


					params.add(((String)AnswerInfo.get(0)).toUpperCase());
					paramTypes.add(0);
					params.add((String)AnswerInfo.get(x));
					paramTypes.add(0);
					params.add(((String)AnswerInfo.get(x+1)));
					paramTypes.add(0);
					params.add(((String)AnswerInfo.get(x+2)));
					paramTypes.add(0);
				}
				try 
				{
					//Logger.log("addQuestionAnswer : "+insQry.toString(), "Question.java", "Question", null, Logger.INFO);
					insertResult = repository.executeQuery(insQry, params, paramTypes,((String)AnswerInfo.get(0)).toUpperCase());
				}
				catch (Throwable t) 
				{
					Logger.log("Error in addQuestionAnswer", "Question.java", "Question", t, Logger.CRITICAL);
					insertResult = -1;
				}
				finally
				{
					insQry 		= null;
					params 		= null;
					paramTypes 	= null;
				}

		}
		catch(Throwable t)
		{
			Logger.log("Error in addQuestionAnswer main catch", "Question.java", "Question", t, Logger.CRITICAL);
			insertResult = -1;
		}
		finally
		{
			insQry 		= null;
			params 		= null;
			paramTypes 	= null;
		}

		return insertResult;
	}


	public int deleteQuestionAnswer(String loginId, String groupId)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer delQry				= new StringBuffer();
		int deleteResult				= -1;
		try
		{
					delQry.append(" DELETE  FROM	answer  	");	
					delQry.append(" WHERE	loginId	= ?	        "); 
					
					params.add(loginId);
					paramTypes.add(0);
				try 
				{
					//Logger.log("addQuestionAnswer : "+delQry.toString(), "Question.java", "Question", null, Logger.INFO);
					deleteResult = repository.executeQuery(delQry, params, paramTypes, groupId);
				}
				catch (Throwable t) 
				{
					Logger.log("Error in addQuestionAnswer", "Question.java", "Question", t, Logger.CRITICAL);
					deleteResult = -1;
				}
				finally
				{
					delQry 		= null;
					params 		= null;
					paramTypes 	= null;
				}
		}
		catch(Throwable t)
		{
			Logger.log("Error in addQuestionAnswer main catch", "Question.java", "Question", t, Logger.CRITICAL);
			deleteResult = -1;
		}
		finally
		{
			delQry 		= null;
			params 		= null;
			paramTypes 	= null;
		}

		return deleteResult;
	}
	
	public int addQuestionAnswerDetails(ArrayList AnswerInfo)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;
		try
		{
				int result = checkUserExists((String)AnswerInfo.get(0),(String)AnswerInfo.get(1));
				if (result != -9)
				{
				for(int x=1; x < AnswerInfo.size(); x = x+4)
				{
					insQry.append(" INSERT INTO answer(						");
					insQry.append("		groupId,							");
					insQry.append("		loginId,							");			
					insQry.append("		questionNo,							");
					insQry.append("		answer ) VALUES (					");
					insQry.append("		? , ? , ? ,?)						");

					params.add(((String)AnswerInfo.get(0)).toUpperCase());
					paramTypes.add(0);
					params.add((String)AnswerInfo.get(x));
					paramTypes.add(0);
					params.add(((String)AnswerInfo.get(x+1)));
					paramTypes.add(0);
					params.add(((String)AnswerInfo.get(x+2)));
					paramTypes.add(0);
				}
				try 
				{
					//Logger.log("addQuestionAnswerDetails : "+insQry.toString(), "Question.java", "Question", null, Logger.INFO);
					insertResult = repository.executeQuery(insQry, params, paramTypes,((String)AnswerInfo.get(0)).toUpperCase());
				}
				catch (Throwable t) 
				{
					Logger.log("Error in addQuestionAnswerDetails", "Question.java", "Question", t, Logger.CRITICAL);
					insertResult = -1;
				}
				finally
				{
					insQry 		= null;
					params 		= null;
					paramTypes  = null;
				}
			}
			else
			{
				insertResult = result;
			}	

		}
		catch(Throwable t)
		{
			Logger.log("Error in addQuestionAnswerDetails main catch", "Question.java", "Question", t, Logger.CRITICAL);
			insertResult = -1;
		}
		finally
		{
			insQry 		= null;
			params 		= null;
			paramTypes  = null;
		}

		return insertResult;
	}

	//Check for User Exists for the Answer table

	public int checkUserExists(String groupId,String loginId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		int result 						= 1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT loginId FROM answer WHERE upper(groupId) = upper( ? ) and upper(loginId) = upper( ? )");    

		params.add(groupId);
		paramTypes.add(0);
		params.add(loginId);
		paramTypes.add(0);

		ArrayList QSNData = new ArrayList();

		try
		{
			
			if(QSNData != null && QSNData.size() > 0)
			{	
				result = -9;
			}
			//Logger.log("checkQuestionAnswerExists : "+selectRecordQry.toString(), "Question.java", "Question", null, Logger.INFO);
			QSNData = repository.getRepositoryItems(selectRecordQry, params, paramTypes,groupId);		
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkQuestionAnswerExists", "Question.java", "Question", t, Logger.CRITICAL);
			QSNData = null;
		}
		finally
		{
			selectRecordQry = null;
			params 			= null;
			paramTypes 		= null;
			
		}
		return result;
	}
	
	public int addfeedBack(ArrayList feedBackForm)
	{  
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;
		
		try
		{
			insQry.append(" INSERT INTO FeedBack(		");
			insQry.append("		 groupId,     				");	//0      
			insQry.append("		 userId,      				");	//1      
			insQry.append("		 loginId,     				");	//2      
			insQry.append("		 firstName,   				");	//3      
			insQry.append("		 countryCode, 				");	//4      
			insQry.append("		 emailId,     				");	//5      
			insQry.append("		 mobile,       				");	//6      
			insQry.append("		 contactYou,  			    ");	//7      
			insQry.append("		 feedBack,    				");	//8      
			insQry.append("		 answers,     				");	//9      
			insQry.append("		 comments,    				");	//10      
			insQry.append("		 createdBy,   		        "); //11      
			insQry.append("		 createdDate) 			    ");	//12
			insQry.append("		values(						");
			insQry.append("		?,							");//0  
			insQry.append("		?,							");//1  
			insQry.append("		?,							");//2  
			insQry.append("		?,							");//3  
			insQry.append("		?,							");//4  
			insQry.append("		?,							");//5  
			insQry.append("		?,							");//6  
			insQry.append("		?,							");//7  
			insQry.append("		?,							");//8  
			insQry.append("		?,							");//9  
			insQry.append("		?,							");//10 
			insQry.append("		?,							");//11 
			insQry.append("		GETDATE())					");
			
			params.add((String)feedBackForm.get(0));
			paramTypes.add(0);
			params.add((String)feedBackForm.get(1));
			paramTypes.add(0);
			params.add((String)feedBackForm.get(2));
			paramTypes.add(0);
			params.add((String)feedBackForm.get(3));
			paramTypes.add(0);
			params.add((String)feedBackForm.get(4));
			paramTypes.add(0);
			params.add((String)feedBackForm.get(5));
			paramTypes.add(0);
			params.add((String)feedBackForm.get(6));
			paramTypes.add(0);
			params.add((String)feedBackForm.get(7));
			paramTypes.add(0);
			params.add((String)feedBackForm.get(8));
			paramTypes.add(0);
			params.add((String)feedBackForm.get(9));
			paramTypes.add(0);
			params.add((String)feedBackForm.get(10));
			paramTypes.add(0);
			params.add((String)feedBackForm.get(11));
			paramTypes.add(0);
			
			try 
			{				
				insertResult = repository.executeQuery(insQry, params, paramTypes,(String)feedBackForm.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in feedBackForm()() inner", "FeedBackForm.java", "FeedBackForm", t, Logger.CRITICAL);
				insertResult = -1;
			}		
		}
		catch(Throwable t)
		{
			Logger.log("Error in feedBackForm()()", "FeedBackForm.java", "FeedBackForm", t, Logger.CRITICAL);
			insertResult = -1;
		}

		finally
		{
			params       = null;
			paramTypes   = null;
			insQry       = null;
		}	
		return insertResult;
	}
	
	public boolean isGroupExists(String groupId)
	{
		boolean result = false;
		boolean isGroupIdProper = true;

		String validStrGroup = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
		int strLenGroup = groupId.length();		
		char charArrayGroup[] = groupId.toCharArray();
		
		if(strLenGroup <= 12)
		{
			for(int i=0;i<strLenGroup;i++) 
			{		
				if((validStrGroup.indexOf(charArrayGroup[i]))== -1) 
				{
					isGroupIdProper = false;
					break;
				}
			}
		}
		else
		{
			isGroupIdProper = false;
		}
		
		validStrGroup= null;
		
		if(isGroupIdProper)
		{		
			ArrayList<Object> params		= new ArrayList<Object>();
			ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
			ArrayList recordData = new ArrayList();			
	
			StringBuffer selectRecordQry = new StringBuffer("SELECT groupId FROM GroupMaster WHERE upper(groupId) = upper( ? ) and isActive = 'Y' ");    
	
			params.add(groupId.toUpperCase());
			paramTypes.add(0);
			
			try
			{
				//Logger.log("isGroupExists : "+selectRecordQry.toString() + "  groupId "  + groupId, "UserInfo.java", "User", null, Logger.INFO);
				recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes,groupId);		
	
				if(recordData != null && recordData.size() > 0)
				{	
					result = true;
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in isGroupExists", "UserInfo.java", "User", t, Logger.CRITICAL);
				recordData = null;
			}
			finally
			{
				params          = null;
				paramTypes      = null;
				recordData      = null;
				selectRecordQry = null;
			}	
		}

		return result;
	}
	
	public int updateLanguage(String groupId, String loginId, String locale)
	{     
		int insertResult		= -1;
		StringBuffer insQry		= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		try
		{	
			insQry.append(" UPDATE Sender SET				");
			insQry.append("		language = ?				");			
			insQry.append(" WHERE							");
			insQry.append("		upper(groupId) = upper( ? ) ");
			insQry.append(" AND upper(loginId) = upper( ? ) ");
			
			params.add(locale);
			paramTypes.add(0);
			params.add(groupId);
			paramTypes.add(0);
			params.add(loginId);
			paramTypes.add(0);
			
			try 
			{
				//Logger.log("updateLanguage : "+insQry.toString(), "UserInfo.java", "User", null, Logger.INFO);
				insertResult = repository.executeQuery(insQry, params, paramTypes,groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateLanguage", "UserInfo.java", "User", t, Logger.CRITICAL);
				insertResult = -1;
			}			
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateLanguage", "UserInfo.java", "User", t, Logger.CRITICAL);
			insertResult = -1;
		}
		finally
		{
			params = null;
			paramTypes = null;
			insQry = null;
		}

		return insertResult;
	}
	
	public int updateTimeZone(String groupId, String loginId, String timeZoneVal)
	{     
		int insertResult				= -1;
		StringBuffer insQry				= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		try
		{	
			insQry.append(" UPDATE Sender SET				");
			insQry.append("		timeZone = ?				");			
			insQry.append(" WHERE							");
			insQry.append("		upper(groupId) = upper( ? ) ");
			insQry.append(" AND upper(loginId) = upper( ? ) ");
			
			params.add(timeZoneVal);
			paramTypes.add(0);
			params.add(groupId);
			paramTypes.add(0);
			params.add(loginId);
			paramTypes.add(0);
			
			try 
			{
				insertResult = repository.executeQuery(insQry, params, paramTypes,groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateTimeZone", "UserInfo.java", "User", t, Logger.CRITICAL);
				insertResult = -1;
			}			
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateTimeZone", "UserInfo.java", "User", t, Logger.CRITICAL);
			insertResult = -1;
		}
		finally
		{
			params = null;
			paramTypes = null;
			insQry = null;
		}

		return insertResult;
	}
	
	/**
	* This method is used to pick up the all the Mails Data from the mail pool table which are not send and put in ArrayList
	*
	*/		
	public ArrayList getMailData(String groupId)
	{
		ArrayList mailVec = null;
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query = new StringBuffer(50);

		query.append(" SELECT               ");
		query.append("		a.mail_id,		"); //0 
		query.append("		a.mail_to,		");  
		query.append("		a.mail_from,	");  
		query.append("		a.mail_reply,	");
		query.append("		a.cc,			"); 
		query.append("		a.subject,		"); //5
		query.append("		a.msg,			");
		query.append("		b.eventType,	"); //7
		query.append("		a.groupId,		"); //8		
		query.append("		a.attachmentFlag,		"); //9
		query.append("		a.attachmentContent,	"); //10
		query.append("		a.attachmentFileName	"); //11		
		query.append(" FROM					");
		query.append("		mail_pool a,	");
		query.append("		EventMaster	b	");
		query.append(" WHERE				");
		query.append("	a.eventId=b.eventId	");
		query.append("	AND a.send_flag = 'N'	");
		query.append("	AND a.groupId = ?	");
		
		params.add(groupId);
		paramTypes.add(0);
	
		try
		{
			mailVec = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			mailVec = null;
			Logger.log("Error in getEventMasterDetails", "RGUser.java", "RGUser", t, Logger.CRITICAL);
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;
		}

		return mailVec;
	}
	
	
	public int updateMailPool(String mailId,String flag, String groupId)
	{
		StringBuffer bufferUpd = new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		bufferUpd = new StringBuffer();		
		int output = 0 ;
		
		if(flag.equals("Y"))
		{
			bufferUpd.append(" UPDATE mail_pool				");
			bufferUpd.append(" SET send_flag = 'Y',			");
			bufferUpd.append("	   send_date = GETDATE()	");
			bufferUpd.append(" WHERE mail_id = ?			");
		}
		else if(flag.equals("F"))
		{
			bufferUpd.append(" UPDATE mail_pool				");
			bufferUpd.append(" SET send_flag = 'F',			");
			bufferUpd.append("	   send_date = GETDATE()	");
			bufferUpd.append(" WHERE mail_id = ?			");
		}
		params.add(mailId);
		paramTypes.add(0);
		
		try
		{	
			output = repository.executeQuery(bufferUpd, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("RGUser.java :  generateMail() ->  Update the send flags " +  bufferUpd.toString() + " mailId : " + mailId, "RGUser.java", "RGUser", null, Logger.INFO);
		}
		return output;		
	}		
	
	/**
	* This method will pick up the all the sms from the sms pool table which are not sent.
	*/	
	public ArrayList getSMSData(String groupId)
	{
		ArrayList smsVec = null;
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query = new StringBuffer();

		query.append(" SELECT               ");
		query.append("		groupId,		");  
		query.append("		sms_id,			");  
		query.append("		sms_to,			");  
		query.append("		sms_from,		");  
		query.append("		msg,			"); 
		query.append("		smsProviderId	"); 
		query.append(" FROM					");
		query.append("		SMS_POOL		");
		query.append(" WHERE				");
		query.append("		send_flag = 'N'	");		

		try
		{
			smsVec = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			smsVec = null;
			Logger.log("Error in getSMSData", "RGUser.java", "RGUser", t, Logger.CRITICAL);
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;
		}

		return smsVec;
	}
	
	
	public ArrayList getSmsProviderDtls(String smsProvider, String smsProviderName, String groupId) 
	{
		ArrayList smsVec = null;
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query = new StringBuffer();

		query.append(" SELECT					");
		query.append("		smsProviderName,	");  //0
		query.append("		smsUserId,			");  
		query.append("		smsUserPassword,	"); 
		query.append("		smsPostingURL,		");
		query.append("		smsTextLength,		"); //4
		query.append("		smsResponseURL,		"); //5
		query.append("		smsProviderId		"); //6
		query.append(" FROM						");
		query.append("		SMSServiceProvider	");
		query.append(" WHERE					");
		query.append("		isActive = 'Y'		");
		
		if(smsProvider!=null && !smsProvider.equals(""))
		{
			query.append("	AND	smsProviderId = ?	");
			params.add(smsProvider); 
			paramTypes.add(0);
		}
		else if(smsProviderName!=null && !smsProviderName.equals(""))
		{
			query.append("	AND	smsProviderName = ?	");
			params.add(smsProviderName); 
			paramTypes.add(0);
		}

		try
		{
			smsVec = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			smsVec = null;
			Logger.log("Error in getSmsProviderDtls", "RGUser.java", "RGUser", t, Logger.CRITICAL);
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;
		}

		return smsVec;
	}
	
	public int updateSmsPool(String response,String smsId,String flag, String groupId)
	{
		StringBuffer bufferUpd = new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		bufferUpd = new StringBuffer();		
		int output = 0 ;
		
		if(flag.equals("Y"))
		{
			bufferUpd.append(" UPDATE SMS_POOL				");
			bufferUpd.append(" SET send_flag = 'Y',			");
			bufferUpd.append("	   response =	?,			");
			bufferUpd.append("	   send_date = GETDATE()	");
			bufferUpd.append(" WHERE sms_id = ?				");
		}
		else if(flag.equals("F"))
		{
			bufferUpd.append(" UPDATE SMS_POOL				");
			bufferUpd.append(" SET send_flag = 'F',			");
			bufferUpd.append("	   response =	?,			");
			bufferUpd.append("	   send_date = GETDATE()	");
			bufferUpd.append(" WHERE sms_id = ?				");
		}

		params.add(response);
		paramTypes.add(0);
		params.add(smsId);
		paramTypes.add(0);
		
		try
		{	
			output = repository.executeQuery(bufferUpd, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("RGUser.java  -->  generateSMS()  : unable Update the send flags to Y "+  bufferUpd.toString()+ " smsId : " + smsId, "RGUser.java", "RGUser", t, Logger.CRITICAL);
		}
		return output;		
	}
	
	public ArrayList getIPCountryStateCityZipData_old(ArrayList ipData) {

		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
		String groupId = "";
		boolean ipQueryFlag = false;
		try
		{
			String dbGroupId = EnvProperties.getPropertyValue("COMMON_UNIQUE_SEQUENCE") == null ? "" : EnvProperties.getPropertyValue("COMMON_UNIQUE_SEQUENCE");
			if(dbGroupId.contains(","+((String)ipData.get(1)).trim()+","))
			{
				groupId = "RG";
			}
			else
			{
				groupId = ((String)ipData.get(1)).trim();
			}
			
			try
			{
				if(ipData.get(2) != null)
				{
					ArrayList userInfoIpData = (ArrayList)ipData.get(2);
					if(userInfoIpData.size() > 0)
					{
						Logger.log("userInfoIpData : "+userInfoIpData, "RGUser.java", "RGUser", null, Logger.INFO);
						String hostAddress = ((String [])userInfoIpData.get(0))[15] == null ? "" : ((String [])userInfoIpData.get(0))[15];
						if(hostAddress.equals((String)ipData.get(0)))
						{
							ipQueryFlag = true;
						}
					}
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in getIPCountryStateCityZipData while checking hostAddress", "RGUser.java", "RGUser", t, Logger.CRITICAL);
			}
			
			if(ipQueryFlag == false)
			{
				StringTokenizer ipAddress = new StringTokenizer((String)ipData.get(0)+ ".",".");
		
				int w = Integer.parseInt(ipAddress.nextToken());
				int x = Integer.parseInt(ipAddress.nextToken());
				int y = Integer.parseInt(ipAddress.nextToken());
				int z = Integer.parseInt(ipAddress.nextToken());
		
				long ipNumber = (16777216 * Long.parseLong("" + w)) + (65536 * x) + (256 * y) + z;
				
				query.append(" SELECT					");   
				query.append("		ip_from,			");//0
				query.append("		ip_to,				");//1
				query.append("		country_code,		");//2
				query.append("		country_name,		");//3
				query.append("		region,				");//4
				query.append("		city,				");//5
				query.append("		latitude,			");//6
				query.append("		longitude,			");//7
				query.append("		zipcode,			");//8
				query.append("		time_zone,			");//9
				query.append("		isp_name,			");//10
				query.append("		domain_name,		");//11
				query.append("		netspeed,			");//12
				query.append("		idd_code,			");//13
				query.append("		area_code,			");//14
				query.append(" '" + (String)ipData.get(0) +"'	");//15				
				query.append(" FROM 					"); 
				query.append(" 		IPLocation WITH(INDEX(IDX_IP_range))		"); 
				query.append(" WHERE 					"); 
				query.append("		?					"); 
				query.append(" BETWEEN ip_from AND ip_to	");
					
				params.add(Double.parseDouble(""+ipNumber));
				paramTypes.add(4);
						
				//Logger.log("getIPCountryStateCityZipData params:  " + params.toString() , "RGUser.java", "RGUser", null, Logger.INFO);
				result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			}
			else
			{
				result = (ArrayList)ipData.get(2);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getIPCountryStateCityZipData : " + ipData, "RGUser.java", "RGUser", t, Logger.CRITICAL);
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}
		
		return result;
	}
	
	public ArrayList getIPCountryStateCityZipData(ArrayList ipData) 
	{
		ArrayList result 				= new ArrayList();	
		DatabaseReader reader			= null;
		String groupId 					= "";
		boolean ipQueryFlag				= false;

		try
		{
			String dbGroupId = EnvProperties.getPropertyValue("COMMON_UNIQUE_SEQUENCE") == null ? "" : EnvProperties.getPropertyValue("COMMON_UNIQUE_SEQUENCE");
			if(dbGroupId.contains(","+((String)ipData.get(1)).trim()+","))
			{
				groupId = "RG";
			}
			else
			{
				groupId = ((String)ipData.get(1)).trim();
			}

			try
			{
				if(ipData.get(2) != null)
				{
					ArrayList userInfoIpData = (ArrayList)ipData.get(2);
					if(userInfoIpData.size() > 0)
					{
						Logger.log("userInfoIpData : "+userInfoIpData, "RGUser.java", "RGUser", null, Logger.INFO);
						String hostAddress = ((String [])userInfoIpData.get(0))[15] == null ? "" : ((String [])userInfoIpData.get(0))[15];
						if(hostAddress.equals((String)ipData.get(0)))
						{
							ipQueryFlag = true;
						}
					}
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in getIPCountryStateCityZipData while checking hostAddress", "RGUser.java", "RGUser", t, Logger.CRITICAL);
			}
			
			if(ipQueryFlag == false)
			{
				Logger.log("getIPCountryStateCityZipData : ipQueryFlag  : " + ipQueryFlag + " - "  + ipData + " - " + groupId, "RGUser.java", "RGUser", null, Logger.INFO);
				
				File geoIpDB = new File(Constants.configFileRootPath  + "GeoData/GeoIP2-City.mmdb");
				if(geoIpDB.exists()) 
				{
					Logger.log("getIPCountryStateCityZipData :geoIpDB.exists() : " + geoIpDB.exists(), "RGUser.java", "RGUser", null, Logger.INFO);	
					reader = new DatabaseReader.Builder(geoIpDB).build();
					Logger.log("getIPCountryStateCityZipData :file read success  : " + ipData + " - " + groupId, "RGUser.java", "RGUser", null, Logger.INFO);
				}
				else 
				{
					Logger.log("file not exists : " + ipData + " - " + groupId, "RGUser.java", "RGUser", null, Logger.CRITICAL);
				}
				
				if(((String)ipData.get(0)).length() > 0 && reader != null) 
				{
					Logger.log("getIPCountryStateCityZipData :Ip Address : " + ((String)ipData.get(0)) + " - " + groupId, "RGUser.java", "RGUser", null, Logger.INFO);
					InetAddress ipAddr 		= InetAddress.getByName(((String)ipData.get(0)).trim());

					CityResponse response 	= reader.city(ipAddr);
					Country country 		= response.getCountry();
					Subdivision subdiv 		= response.getLeastSpecificSubdivision();
					Location location 		= response.getLocation();
					
					Logger.log("IP Add : " + (String)ipData.get(0) + " country.getIsoCode() : " + country.getIsoCode() + " - " + country.getName() + " - " + subdiv.getName() + " - " + response.getCity().getName() + " - " +location.getLatitude() + " - " + location.getLongitude() + " - " + response.getPostal().getCode() + " - " + response.getLocation().getTimeZone() + " - " +location.getMetroCode(), "RGUser.java", "RGUser", null, Logger.INFO);
					
					String [] temp	= new String[16];
					temp[0] = "";                                  			//1 from 
					temp[1] = "";                                   		//2 to
					temp[2] = (country.getIsoCode() == null ? "" : country.getIsoCode().toString());        		//3 country code
					temp[3] = (country.getName() == null ? "" : country.getName().toString());					//4 country name
					temp[4] = (subdiv.getName() == null ? "" : subdiv.getName().toString()); 					//5 region // as subDivision
					temp[5] = (response.getCity().getName() == null ? "" : response.getCity().getName().toString());		//6  city
					temp[6] = (location.getLatitude() == null ? "" : location.getLatitude().toString());				//7  latitude
					temp[7] = (location.getLongitude() == null ? "" : location.getLongitude().toString());				//8 longitude
					temp[8] = (response.getPostal().getCode() == null ? "" : response.getPostal().getCode().toString());		//9  zip code
					temp[9] = (response.getLocation().getTimeZone() == null ? "" : response.getLocation().getTimeZone().toString());//10 time zone
					temp[10] = "";											//11 isp_name
					temp[11] = "";											//12  domain name
					temp[12] = "";											//13 netspeed
					temp[13] = "";											//14 idd_code
					temp[14] = (location.getMetroCode() == null ? "" : location.getMetroCode().toString());	//15 area_code as metro code 
					temp[15] = ((String)ipData.get(0));							//16 IP address
					
					result.add(temp);

					Logger.log(" getIPCountryStateCityZipData :result : " + result, "RGUser.java", "RGUser", null, Logger.INFO);
				}	
				else
				{
					System.out.println("this IP Address not available in records");
					Logger.log("In getIPCountryStateCityZipData : this IP Address not available in records : Ip Address  : " + ipData + " - " + groupId, "RGUser.java", "RGUser", null, Logger.INFO);
				}				
			}
			else
			{
				result = (ArrayList)ipData.get(2);
			}
		} 
		catch (AddressNotFoundException e1) 
		{
			Logger.log("WARNING in getIPCountryStateCityZipData AddressNotFoundException : " + e1.getMessage() + "\nThe address : " + ipData + " is not in the database.", "RGUser.java", "IPNotFound", e1, Logger.WARNING);
		}
		catch (Throwable t) 
		{
			Logger.log("Error in getIPCountryStateCityZipData : ipData " + ipData, "RGUser.java", "RGUser", t, Logger.CRITICAL);
		}			
		finally 
		{
			try 
			{
				if(reader != null)
					reader.close();
			} 
			catch (IOException e) 
			{
				Logger.log("Error in finally block at reader.close(): " , "RGUser.java", "RGUser", e, Logger.CRITICAL);
			}
		}

		return result;
	}
	
	public ArrayList checkForIPMismatch(ArrayList ipData)
	{
		ArrayList ipResult = new ArrayList();
		String reason	= "", countryName = "", isNegative = "";
		boolean ipMismatchFlag = false;

		ArrayList ipDataAl = new ArrayList();
		ipDataAl.add((String)ipData.get(2));
		ipDataAl.add((String)ipData.get(0));
		ipDataAl.add((ArrayList)ipData.get(6));
		try
		{
			ipResult = getIPCountryStateCityZipData(ipDataAl);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getIPCountryStateCityZipData for ipData : " +ipData, "RGUser.java", "RGUser", t, Logger.CRITICAL);
		}
		finally
		{
			ipDataAl = null;
		}

		try
		{
			String ipCountryCode = "AB", ipCountry = "AB", ipState = "AB", ipCity = "AB", latitude = "0", longtitude = "0", zipCode = "AB", time_zone = "AB", isp_name = "AB", domain_name = "AB", netspeed = "AB",	idd_code = "AB", area_code = "AB";

			if(ipResult != null && ipResult.size() > 0)
			{
				String [] temp	= (String[]) ipResult.get(0);
				ipCountryCode	= (temp[2] == null ? "" : temp[2]).trim();
				ipCountry		= (temp[3] == null ? "" : temp[3]).trim();
				ipState			= (temp[4] == null ? "" : temp[4]).trim();
				ipCity			= (temp[5] == null ? "" : temp[5]).trim();
				latitude		= (temp[6] == null ? "" : temp[6]).trim();
				longtitude		= (temp[7] == null ? "" : temp[7]).trim();
				zipCode			= (temp[8] == null ? "" : temp[8]).trim();				
				time_zone		= (temp[9] == null ? "" : temp[9]).trim();	
				isp_name		= (temp[10] == null ? "" : temp[10]).trim();	
				domain_name		= (temp[11] == null ? "" : temp[11]).trim();	
				netspeed		= (temp[12] == null ? "" : temp[12]).trim();	
				idd_code		= (temp[13] == null ? "" : temp[13]).trim();	
				area_code		= (temp[14] == null ? "" : temp[14]).trim();	

				ArrayList countryData = new ArrayList();
				
				com.api.remitGuru.component.domain.Country country = new com.api.remitGuru.component.domain.Country();
				try
				{
					if(ipCountryCode.equals("UK"))
						ipCountryCode = "GB";
					
					countryData = country.getCountryDetails(ipCountryCode,(String)ipData.get(0));
				}
				catch(Throwable t)
				{
					Logger.log("Error in getCountryDetails for ipCountryCode : " +ipCountryCode, "RGUser.java", "RGUser", t, Logger.CRITICAL);
				}
				
				if(countryData != null && countryData.size() > 0)
				{
					String [] tempCountry	= (String[]) countryData.get(0);
					countryName	= tempCountry[1] == null ?"":tempCountry[1];
					isNegative	= tempCountry[6] == null ?"":tempCountry[6];
				}

				if(isNegative.equals("Y"))
				{
					reason = "Negative Country";
				}				

				if(!(((String)ipData.get(3)).equals(countryName)))
				{
					if(reason.equals(""))
						reason = "IP Mismatch-" + countryName;
					else
						reason = reason + "," + "IP Mismatch-" + countryName;
				}

				if(!reason.equals(""))
				{
					ipMismatchFlag = true;
				}

				StringBuffer insQry		        = new StringBuffer();
				ArrayList<Object> params		= new ArrayList<Object>();
				ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
				int insertResult				= -1;

				insQry.append(" INSERT INTO IPAuditTrailDetail (		");
				insQry.append("  	groupId,			");
				insQry.append("  	trnId,				");
				insQry.append("  	ipAddress,			");
				insQry.append("  	country_code,		");
				insQry.append("  	country_name,		");
				insQry.append("  	region,				");
				insQry.append("  	city,				");
				insQry.append("  	latitude,			");
				insQry.append("  	longitude,			");
				insQry.append("  	zipcode,			");				
				insQry.append("  	time_zone,			");	
				insQry.append("  	isp_name,			");	
				insQry.append("  	domain_name,		");	
				insQry.append("  	netspeed,			");	
				insQry.append("  	idd_code,			");	
				insQry.append("  	area_code,			");
				insQry.append("  	eventType,			");
				insQry.append(" 	reason,				");
				insQry.append("  	createdDate) VALUES (				");
				insQry.append("		? , ? , ? , ? , ? , ? ,				");
				insQry.append("		? , ? , ? , ? , ? , ? ,				");
				insQry.append("		? , ? , ? , ? , ? , ? , GETDATE())	");

				params.add((String)ipData.get(0)); //groupId,	
				paramTypes.add(0);
				params.add((String)ipData.get(1)); //trnId = rgtn /userId
				paramTypes.add(0);
				params.add((String)ipData.get(2)); //ipAddress,
				paramTypes.add(0);
				params.add(ipCountryCode); //ipCountryCode,
				paramTypes.add(0);
				params.add(ipCountry); //ipCountry,
				paramTypes.add(0);
				params.add(ipState); //ipState,
				paramTypes.add(0);
				params.add(ipCity); //ipCity,
				paramTypes.add(0);
				params.add(latitude); //latitude,
				paramTypes.add(0);
				params.add(longtitude); //longtitude,
				paramTypes.add(0);
				params.add(zipCode); //zipCode,
				paramTypes.add(0);		
				params.add(time_zone); //time_zone,	
				paramTypes.add(0);
				params.add(isp_name); //isp_name,
				paramTypes.add(0);
				params.add(domain_name); //domain_name,	
				paramTypes.add(0);
				params.add(netspeed); //netspeed,	
				paramTypes.add(0);
				params.add(idd_code); //idd_code,	
				paramTypes.add(0);
				params.add(area_code); //area_code,	
				paramTypes.add(0);
				params.add((String)ipData.get(5)); //eventType,
				paramTypes.add(0);
				params.add(reason); //reason,
				paramTypes.add(0);

				try 
				{
					//Logger.log("checkForIPMismatch : "+insQry.toString(), "RGUser.java", "RGUser", null, Logger.INFO);
					insertResult = repository.executeQuery(insQry, params, paramTypes,(String)ipData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in checkForIPMismatch", "RGUser.java", "RGUser", t, Logger.CRITICAL);
					insertResult = -1;
				}
				finally
				{
					insQry		=	null;
					params		=	null;
					paramTypes	=	null;					
				}
				//}
					
				ipResult = new ArrayList();
				
				ipResult.add(ipMismatchFlag);
				ipResult.add(reason);
				ipResult.add(ipCountryCode);
				ipResult.add(ipCountry);
				ipResult.add(ipState);
				ipResult.add(ipCity);
				ipResult.add(latitude);
				ipResult.add(longtitude);
				ipResult.add(zipCode);
				ipResult.add(time_zone);	
				ipResult.add(isp_name);	
				ipResult.add(domain_name);	
				ipResult.add(netspeed);	
				ipResult.add(idd_code);	
				ipResult.add(area_code);
				
				ipCountryCode 	= null; 
				ipCountry 		= null; 
				ipState 		= null;
				ipCity 			= null;
				latitude 		= null;
				longtitude 		= null;
				zipCode 		= null;
				countryData 	= null;
				country 		= null;
				time_zone		= null;	
				isp_name		= null;
				domain_name		= null;
				netspeed		= null;
				idd_code		= null;
				area_code		= null;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkForIPMismatch for ipData : " +ipData, "RGUser.java", "RGUser", t, Logger.CRITICAL);
		}
		finally
		{
			ipDataAl 	= null;
			reason	 	= null; 
			countryName = null;
			isNegative 	= null;
		}
		
		return ipResult;
	}
	
	public int tempUpdateRegistrationData(ArrayList regData)
	{
		StringBuffer updateQry			= new StringBuffer();	
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		int updateResult				= -1;
		
		try
		{
			updateQry.append("	UPDATE Leads_Registration   SET	 "); 
			if(!((String)regData.get(0)).equals(""))
			{
				updateQry.append("	 firstName	 = ?	");//0
			}
			if(!((String)regData.get(1)).equals(""))
			{
				if(!((String)regData.get(0)).equals(""))
				{
					updateQry.append(",");
				}
				updateQry.append("	 lastName	 = ?	");//1 
			}
			if(!((String)regData.get(2)).equals(""))
			{
				if(!((String)regData.get(1)).equals("")|| !((String)regData.get(0)).equals(""))
				{
					updateQry.append(",");
				}
				updateQry.append("	  emailId	 = ?	");//2 
			}
			if(!((String)regData.get(3)).equals(""))
			{
				if(!((String)regData.get(2)).equals("")
					|| !((String)regData.get(1)).equals("")
					|| !((String)regData.get(0)).equals(""))
				{
					updateQry.append(",");
				}
				updateQry.append("	  telNo		 = ?	");//3
			}
			if(!((String)regData.get(4)).equals(""))
			{
				if(!((String)regData.get(2)).equals("")  
	                                || !((String)regData.get(1)).equals("")  
	                                || !((String)regData.get(0)).equals("")                       
	                                || !((String)regData.get(3)).equals(""))
	                    
				{
					updateQry.append(",");
				}
				updateQry.append("	  mobile     = ?    "); //4 
			}

			updateQry.append("	WHERE					"); 

			updateQry.append("	 sessionId  = ?			"); //5 
			 

			if(!((String)regData.get(0)).equals(""))
			{		              
				params.add((String)regData.get(0)); 
				paramTypes.add(0);                  
			}
			if(!((String)regData.get(1)).equals(""))
			{
				params.add((String)regData.get(1)); 
				paramTypes.add(0);                  
			}
			if(!((String)regData.get(2)).equals(""))
			{
				params.add((String)regData.get(2)); 
				paramTypes.add(0);                  
			}
			if(!((String)regData.get(3)).equals(""))
			{	
				params.add((String)regData.get(3)); 
				paramTypes.add(0); 
			}
			
			if(!((String)regData.get(4)).equals(""))
			{	
				params.add((String)regData.get(4)); 
				paramTypes.add(0); 
			}
				
			params.add((String)regData.get(5)); 
			paramTypes.add(0); 		
				
			try
			{
				//Logger.log(" tempUpdateRegistrationData :updateQry : "+updateQry + " params : " + params, "RGUser.java", "RGUser", null, Logger.INFO);
				updateResult = repository.executeQuery(updateQry, params, paramTypes, (String)regData.get(9));
				
			}
			catch (Throwable t) 
			{
				Logger.log("Error in tempUpdateRegistrationData query outer try"+t, "RGUser.java", "RGUser", t, Logger.CRITICAL);
				updateResult = -1;
			}
		}
		catch(Exception e)
		{
			updateResult = -1;
			Logger.log("Exception in  tempUpdateRegistrationData " + e, "RGUser.java","RGUser", null, Logger.INFO);
		}
		finally
		{
			params         = null;
			paramTypes     = null;
			updateQry      = null;
		}
		return updateResult;
	}

	public int addRegistrationData(ArrayList regData)
	{
		StringBuffer insQry				= new StringBuffer();	
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		int insertResult				= -1;

		try
		{
			insQry.append("	INSERT INTO Leads_Registration(		"); 
			insQry.append("		      firstName,       			"); //0 
			insQry.append("	          lastName,          		");	//1 
			insQry.append("	          emailId,           		"); //2 
			insQry.append("	          telNo,             		"); //3 
			insQry.append("	          mobile,            		"); //5 
			insQry.append("	          sessionId,	        	"); //6 
			insQry.append("	          country,            		"); //7 
			insQry.append("	          lpID,		           		"); //8 
			insQry.append("	          ipAddress,           		"); //9 
			insQry.append("	          createdDate,		        ");
			insQry.append("	          registrationFlag,	        ");
			insQry.append("	          groupId,					");
			insQry.append("	          referer)					");
			insQry.append("			 VALUES(					");
			insQry.append(" 			  ?,   					"); //0
			insQry.append("				  ?,   					");	//1
			insQry.append(" 			  ?,   					"); //2
			insQry.append(" 			  ?,   					"); //3
			insQry.append(" 			  ?,   					"); //5
			insQry.append(" 			  ?,   					"); //6
			insQry.append(" 			  ?,   					"); //7
			insQry.append(" 			  ?,					"); //8
			insQry.append(" 			  ?,					");	//9
			insQry.append(" 			  GETDATE(),			");	//10
			insQry.append(" 			  'P',					");//11
			insQry.append(" 			  ?,					");//12
			insQry.append(" 			  ?)					");//13
			

			params.add((String)regData.get(0));
			paramTypes.add(0);
			params.add((String)regData.get(1));
			paramTypes.add(0);
			params.add((String)regData.get(2));
			paramTypes.add(0);
			params.add((String)regData.get(3));
			paramTypes.add(0);
			params.add((String)regData.get(4));
			paramTypes.add(0);
			params.add((String)regData.get(5));
			paramTypes.add(0);
			params.add((String)regData.get(6));
			paramTypes.add(0);
			params.add((String)regData.get(7));
			paramTypes.add(0);
			params.add((String)regData.get(8));
			paramTypes.add(0);
			params.add((String)regData.get(9));
			paramTypes.add(0);
			params.add((String)regData.get(10));
			paramTypes.add(0);
			
			try 
			{	
				//Logger.log(" addRegistrationData :insQry : "+insQry + " params : " + params, "RGUser.jsp", "RGUser.jsp", null, Logger.INFO);		
				insertResult = repository.executeQuery(insQry, params, paramTypes,(String)regData.get(9));
				
			}
			catch (Throwable t) 
			{
				Logger.log("Error in addRegistrationData query outer try"+t, "RGUser.java", "RGUser", t, Logger.CRITICAL);
				insertResult = -1;
			}
		}
		catch(Exception e)
		{
			insertResult = -1;
			Logger.log("Exception in  addRegistrationData " + e, "RGUser.java","RGUser", null, Logger.INFO);
		}
		finally
		{
			params         = null;
			paramTypes     = null;
			insQry         = null;
		}
		return insertResult;
	}
	
	public int createSmsResponseList(ArrayList smsData)
	{  
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;
		
		insQry.append(" INSERT INTO valuefirst_SmsResponse (			");
		insQry.append("		sms_id,										");   
		insQry.append("		smsStatusCode,								");   
		insQry.append("		smsDeliveryDate,							");  
		insQry.append("		reasonCode	,								");   
		insQry.append("		ipAddress,									"); 
		insQry.append("		createdDate									");  
		insQry.append("		)   VALUES (								"); 
		insQry.append(" ?,												");
		insQry.append("	?,												");
		insQry.append(" ?,												");
		insQry.append(" ?,												");
		insQry.append(" ?,												");
		insQry.append(" GETDATE())										");
		
		params		= new ArrayList<Object>();
		paramTypes	= new ArrayList<Integer>();
		
		params.add((String)smsData.get(0)); 
		paramTypes.add(0);
		params.add((String)smsData.get(1)); 
		paramTypes.add(0);
		params.add((String)smsData.get(2)); 
		paramTypes.add(0);
		params.add((String)smsData.get(3)); 
		paramTypes.add(0);
		params.add((String)smsData.get(4)); 
		paramTypes.add(0);
		
		try 
		{
			insertResult = repository.executeQuery(insQry, params, paramTypes, (String)smsData.get(5));		
		}
		catch (Throwable t) 
		{
			Logger.log("Error in createSmsResponse", "RGUser.java", "RGUser", t, Logger.CRITICAL);
			insertResult = -1;
		}
		finally
		{
			params     = null;
			paramTypes = null;
			insQry     = null;
		}
		
		return insertResult;
	}
	
	public int modifygroupActiveSenderRegistration(ArrayList grpActiveInfo)
	{  
		ArrayList quries	                          = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList       = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList  = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		              = null;
		ArrayList<Integer> paramTypes	              = null;
		StringBuffer updQry		                      = new StringBuffer();
		int insertResult		                      = -1;

		try
		{
			for(int x=1; x < grpActiveInfo.size(); x = x+7)
			{
				//Logger.log("values : "+(String)grpActiveInfo.get(0)+"2>>"+(String)grpActiveInfo.get(x+1)+"3>>"+(String)grpActiveInfo.get(x+2), "RgUser.java", "Values", null, Logger.INFO);
				updQry		= new StringBuffer();

				updQry.append(" UPDATE  Sender SET					");
				updQry.append("		periodicUpdatesFlag	= ?,		");		
				updQry.append("		smsFlag				= ?,		");
				updQry.append("		recvAddFlag			= ?,		");
				updQry.append("		accAddFlag			= ?,		");
				updQry.append("		txnBlockFlag		= ?,		");
				updQry.append("		updatedBy			= ?,		");
				updQry.append("		updatedDate	= GETDATE()			");	
				updQry.append("	WHERE 								");
				updQry.append("		groupId				= ?			");
				updQry.append("	AND	loginId				= ?			");

				quries.add(updQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();


				params.add((String)grpActiveInfo.get(x+2));//smsFlag
				paramTypes.add(0);
				params.add((String)grpActiveInfo.get(x+3));//recvAddFlag
				paramTypes.add(0);
				params.add((String)grpActiveInfo.get(x+4));//accAddFlag
				paramTypes.add(0);
				params.add((String)grpActiveInfo.get(x+5));//txnBlockFlag
				paramTypes.add(0);
				params.add((String)grpActiveInfo.get(x+6));//updatedBy
				paramTypes.add(0);
				params.add((String)grpActiveInfo.get(0));//groupId
				paramTypes.add(0);
				params.add((String)grpActiveInfo.get(x));//loginId
				paramTypes.add(0);
				params.add((String)grpActiveInfo.get(x+1));//periodicUpdatesFlag
				paramTypes.add(0);
				
				
				
				paramsList.add(params);
				paramTypesList.add(paramTypes);
			}	

			try 
			{
				//Logger.log("modifygroupActiveSenderRegistration : "+updQry.toString(), "RgUser.java", "RgUser", null, Logger.INFO);
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)grpActiveInfo.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in modifygroupActiveSenderRegistration", "RgUser.java", "RgUser", t, Logger.CRITICAL);
				insertResult = -1;
			}
			finally
			{
				updQry 			= null;
				params 			= null;
				paramTypes 		= null;
				paramsList 		= null;
				paramTypesList 	= null;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifygroupActiveSenderRegistration", "RgUser.java", "RgUser", t, Logger.CRITICAL);
			insertResult = -1;
		}
		finally
		{
			updQry 			= null;
			params 			= null;
			paramTypes 		= null;
			paramsList 		= null;
			paramTypesList  = null;
		}

		return insertResult;
	}
	
	public ArrayList getRepositoryItemsFromFile(String queryName,ArrayList params,ArrayList paramTypes,String groupId)
	{
		
		ArrayList result 	=  new ArrayList();	

		try
		{
			result = repository.getRepositoryItemsFromFile(queryName, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{	
			Logger.log("Error in getRepositoryItemsFromFile", "RGUser.java", "RGUser", t, Logger.CRITICAL);
		}	

		return result;
	}
	
	public ArrayList getRepositoryItemsFromFileWithoutHeader(String queryName,ArrayList params,ArrayList paramTypes,String groupId)
	{
		
		ArrayList result 	=  new ArrayList();	

		try
		{
			result = repository.getRepositoryItemsFromFileWithoutHeader(queryName, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{	
			Logger.log("Error in getRepositoryItemsFromFile", "RGUser.java", "RGUser", t, Logger.CRITICAL);
		}	

		return result;
	}
	
	public ArrayList getRegistrationReportDetails(ArrayList regDetails)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{	
			selectQry.append(" SELECT					");  
			selectQry.append(" 	 groupId,				");//0
			selectQry.append(" 	 userId,				");//1   
			selectQry.append(" 	 loginId,				");//2   
			selectQry.append(" 	 firstName,				");//3   
			selectQry.append(" 	 middleName,			");//4   
			selectQry.append(" 	 registrationDate,		");//5   
			selectQry.append(" 	 lastName,				");//6   
			selectQry.append(" 	 emailId,				");//7   
			selectQry.append(" 	 telNo,					");//8   
			selectQry.append(" 	 mobile,				");//9   
			selectQry.append(" 	 address1,				");//10  
			selectQry.append(" 	 state,					");//11  
			selectQry.append(" 	 city,					");//12  
			selectQry.append(" 	 zip,					");//13  
			selectQry.append(" 	 countryCode,			");//14
			selectQry.append(" 	 marketingRef,			");//15  
			selectQry.append(" 	 periodicUpdatesFlag,	");//16  
			selectQry.append(" 	 pageReferer,			");//17
			selectQry.append(" 	 address5				");//18
			selectQry.append(" FROM						");  
			selectQry.append("		Sender				"); 
			selectQry.append(" WHERE					");
			selectQry.append("		groupId=?			");
			selectQry.append(" AND	countryCode=?		");
			
			if(!((String)regDetails.get(1)).equals("") && !((String)regDetails.get(4)).equals(""))
			{	
				selectQry.append("  AND					");			
				selectQry.append("  marketingRef = ? 	");
				
			}  
			else if(!((String)regDetails.get(1)).equals(""))
			{	
				selectQry.append("  AND					");			
				selectQry.append("  marketingRef LIKE ? ");			
			}
			
			selectQry.append(" AND						");
			selectQry.append(" registrationDate BETWEEN CONVERT(datetime, ? + ' 00:00',104) AND CONVERT(datetime, ? + ' 23:59',104)");
			selectQry.append("    ORDER BY registrationDate desc  ");

			params.add((String)regDetails.get(0));
			paramTypes.add(0);	
			params.add((String)regDetails.get(5));
			paramTypes.add(0);	

			if(!((String)regDetails.get(1)).equals("") && !((String)regDetails.get(4)).equals(""))
			{
				params.add(((String)regDetails.get(1)) + "~" + (String)regDetails.get(4));
				paramTypes.add(0);
			}
			else if(!((String)regDetails.get(1)).equals(""))
			{
				params.add(((String)regDetails.get(1)) + "~%");
				paramTypes.add(0);
			}			

			params.add((String)regDetails.get(2)); 
			paramTypes.add(0);	
			params.add((String)regDetails.get(3)); 
			paramTypes.add(0);	

			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,(String)regDetails.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getRegistrationReportDetails() ", "RGUser.java", "RGUser", t, Logger.CRITICAL);				
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in getRegistrationReportDetails() ", "RGUser.java", "RGUser", t, Logger.CRITICAL);
			
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		return result;
	}
	
	public ArrayList getLeadsRegistrationDetails(ArrayList leads)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		query.append("	SELECT							   ");               
		query.append("		regId,				           ");//0                                                                  
		query.append("		firstName,			           ");//1                                                                  
		query.append("		lastName,			           ");//2                                                                  
		query.append("		emailId	,			           ");//3  
		query.append("		telNo,				           ");//4
		query.append("		mobile,				           ");//5
		query.append("      sessionId,					   ");//6
		query.append("		country,				       ");//7   
		query.append("		lpId,				           ");//8
		query.append("		ipAddress,			           ");//9   
		query.append("		createdDate,			       ");//10   
		query.append("		registrationFlag,		       ");//11 
		query.append("      groupId,					    ");//12	
		query.append("		referer				           ");//13   
		query.append("	FROM	Leads_Registration         ");                                                                      
		query.append("	WHERE	createdDate BETWEEN CONVERT(datetime, ? + ' 00:00',104) AND CONVERT(datetime,? + ' 23:59',104)  ");
		
		params.add((String)leads.get(0));
		paramTypes.add(0);
		params.add((String)leads.get(1));
		paramTypes.add(0);
		
		if (!((String)leads.get(2)).equals(""))	
		{
			query.append(" AND	lpId	= ?		");
			params.add((String)leads.get(2));
			paramTypes.add(0);
		}

		if (!((String)leads.get(3)).equals(""))	
		{
			if(((String)leads.get(3)).equals("Eurozone"))
			{
				String euroCountries = EnvProperties.getValue("EURO_COUNTRIES") == null ? "EU" : EnvProperties.getValue("EURO_COUNTRIES");
				query.append(" AND	country IN ('EU','DE','" + euroCountries.replaceAll("," ,"','") + "')	"); 
			}
			else
			{
				query.append(" AND	country	= ?		");
				params.add((String)leads.get(3));
				paramTypes.add(0);
			}
		}

		if (!((String)leads.get(4)).equals(""))	
		{
			query.append(" AND	registrationFlag	= ?	");
			params.add((String)leads.get(4));
			paramTypes.add(0);
		}

		query.append(" AND	groupId	= ?		");
		params.add((String)leads.get(5));
		paramTypes.add(0);

		query.append("ORDER BY createdDate desc");

		try
		{
			result = repository.getRepositoryItems(query,params,paramTypes,(String)leads.get(5));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getLeadsRegistrationDetails", "RGUser.java", "RGUser", t, Logger.CRITICAL);
		}
		finally
		{
			query 		= null;
			params 		= null;
			paramTypes  = null;
		}
		return result;
	}

	public ArrayList getLeadsRegistrationDetailsWithIP(String dateFrom,String dateTo,String lpId,String countrySelected,String regFlag,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		query.append("	SELECT							   	   ");               
		query.append("		regId,				           	   ");//0                                                                  
		query.append("		firstName,			           	   ");//1                                                                  
		query.append("		lastName,			           	   ");//2                                                                  
		query.append("		emailId	,			          	   ");//3  
		query.append("		telNo,				          	   ");//4
		query.append("		mobile,				           	   ");//5
		query.append("      sessionId,					   	   ");//6
		query.append("		country,				       	   ");//7   
		query.append("		lpId,				           	   ");//8
		query.append("		ipAddress,			           	   ");//9   
		query.append("		createdDate,			       	   ");//10   
		query.append("		registrationFlag,		       	   ");//11 
		query.append("      groupId,					   	   ");//12	
		query.append("		referer,			           	   ");//13
		query.append("		country_name,		           	   ");//14   
		query.append("		region		    	           	   ");//15   
		query.append("	FROM	Leads_Registration LEFT JOIN IPLocation ");                                                                      
		query.append("	ON  (16777216 * CAST(PARSENAME(ipAddress, 4) AS float) + 65536 * CAST(PARSENAME(ipAddress, 3) AS float) ");
		query.append("	    + 256 * CAST(PARSENAME(ipAddress, 2) AS float) + CAST(PARSENAME(ipAddress, 1) AS float)) BETWEEN ip_from and ip_to");
		query.append("	WHERE	createdDate BETWEEN CONVERT(datetime, ? + ' 00:00',104) AND CONVERT(datetime,? + ' 23:59',104)  ");
		
		params.add(dateFrom);
		paramTypes.add(0);
		params.add(dateTo);
		paramTypes.add(0);

		if (!lpId.equals(""))	
		{
			query.append(" AND	lpId	= ?		");
			params.add(lpId);
			paramTypes.add(0);
		}

		if (!countrySelected.equals(""))	
		{
			query.append(" AND	country	= ?		");
			params.add(countrySelected);
			paramTypes.add(0);
		}

		if (!regFlag.equals(""))	
		{
			query.append(" AND	registrationFlag	= ?	");
			params.add(regFlag);
			paramTypes.add(0);
		}

		query.append("ORDER BY createdDate desc");

		try
		{
			result = repository.getRepositoryItems(query,params,paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getLeadsRegistrationDetails", "RGUser.java", "RGUser", t, Logger.CRITICAL);
		}
		finally
		{
			query 		= null;
			params 		= null;
			paramTypes  = null;
		}
		return result;
	}
	
	public int pageFlowTracker(String url,String uri,String sessionId,String previousPgUrl,String QString,String ipAddress, String groupId) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		int insertResult = -1;

		query.append("	INSERT INTO	pageFlowTracker(	");
		query.append("      URL,					");
		query.append("      URI,					");
		query.append("      sessionId,				");
		query.append("      previousPgUrl,			");
		query.append("      queryString,			");
		query.append("      ipAddress)				");
		query.append("      VALUES(					");
		query.append("      ?,						");//url
		query.append("      ?,						");//uri
		query.append("      ?,						");//sessionId
		query.append("      ?,						");//previousPgUrl
		query.append("      ?,						");//queryString
		query.append("      ?)						");//ipAddress
				
		params.add(url); //url
		paramTypes.add(0);	
		params.add(uri); //uri
		paramTypes.add(0);
		params.add(sessionId); //sessionId
		paramTypes.add(0);
		params.add(previousPgUrl); //previousPgUrl
		paramTypes.add(0);
		params.add(QString); //queryString
		paramTypes.add(0);
		params.add(ipAddress); //ipAddress
		paramTypes.add(0);

		try 
		{
			insertResult = repository.retrieveIdentity(query, params, paramTypes, groupId);
		}
		catch (Throwable t) 
		{
			Logger.log("Error in pageFlowTracker ", "RGUser.java", "User", t, Logger.CRITICAL);
			insertResult = -1;		
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;			
		}

		return insertResult;
	}

	public int addCustomerData(ArrayList custData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		int insertResult 				= -1;
		StringBuffer insQry 			= new StringBuffer();
		
		try
		{
			insQry.append("	INSERT INTO ContactUs (		"); 
			insQry.append("		groupId,         		"); 
			insQry.append("		fullName,  			    "); 
			insQry.append("		siteUrl,    			"); 
			insQry.append("	    emailId,    			"); 
			insQry.append("	    telNo,    			    "); 
			insQry.append("	    comments,    			"); 
			insQry.append("	  createdDate,   			"); 
			insQry.append("	  ipAddress 	)  			");
			insQry.append("		 VALUES               	"); 
			insQry.append("		   (?,              	"); 
			insQry.append("		    ?,					"); 
			insQry.append("		    ?,					"); 
			insQry.append("			?, 					"); 
			insQry.append("		    ?, 					"); 
			insQry.append("		    ?, 					"); 
			insQry.append("	    GETDATE(),		        ");
			insQry.append("			?	)		        ");
			
			params.add(((String)custData.get(0)));
			paramTypes.add(0);
			params.add((String)custData.get(1));
			paramTypes.add(0);
			params.add((String)custData.get(2));
			paramTypes.add(0);
			params.add((String)custData.get(3));
			paramTypes.add(0);
			params.add((String)custData.get(4));
			paramTypes.add(0);	
			params.add((String)custData.get(5));
			paramTypes.add(0);
			params.add((String)custData.get(6));
			paramTypes.add(0);

			try 
			{				
				insertResult = repository.executeQuery(insQry, params, paramTypes,((String)custData.get(0)));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in contactUs", "RGUser.java", "RGUser", t, Logger.CRITICAL);
				insertResult = -1;
			}		
		}
		catch(Throwable t)
		{
			Logger.log("Error in contactUs", "RGUser.java", "RGUser", t, Logger.CRITICAL);
			insertResult = -1;
		}
		finally
		{
			insQry 		= null;
			params 		= null;
			paramTypes 	= null;			
		}	
		return insertResult;
	}
	
	public int insertFeedback(ArrayList feedBackRes)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		            = -1;

		try
		{
			insQry.append(" INSERT INTO FeedBack (		");
			insQry.append("		groupId,				");//0
			insQry.append("		firstName,				");//1
			insQry.append("		countryCode,			");//2
			insQry.append("		emailId,				");//3
			insQry.append("		mobile,					");//4
			insQry.append("		feedBack,				");//5
			insQry.append("		answers,				");//6
			insQry.append("		createdDate,			");
			insQry.append("		ipAddress	)			");//7
			insQry.append("	VALUES (					");
			insQry.append("		?,						");//0   
			insQry.append("		?,						");//1   
			insQry.append("		?,						");//2   
			insQry.append("		?,						");//3   
			insQry.append("		?,						");//4   
			insQry.append("		?,						");//5   
			insQry.append("		?,						");//6   
			insQry.append("	  	getdate(),				");
			insQry.append("	  	?			)			");

			params.add((String)feedBackRes.get(0));
			paramTypes.add(0);
			params.add((String)feedBackRes.get(1));
			paramTypes.add(0);
			params.add((String)feedBackRes.get(2));
			paramTypes.add(0);
			params.add((String)feedBackRes.get(3));
			paramTypes.add(0);
			params.add((String)feedBackRes.get(4));
			paramTypes.add(0);
			params.add((String)feedBackRes.get(5));
			paramTypes.add(0);
			params.add((String)feedBackRes.get(6));
			paramTypes.add(0);
			params.add((String)feedBackRes.get(7));
			paramTypes.add(0);

			try 
			{
				insertResult = repository.executeQuery(insQry, params, paramTypes,(String)feedBackRes.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in insertFeedback", "RGUser.java", "RGUser", t, Logger.CRITICAL);
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertFeedback", "RGUser.java", "RGUser", t, Logger.CRITICAL);
			insertResult = -1;
		}
		finally
		{
			params     = null;
			paramTypes = null;
			insQry     = null;
		}

		return insertResult;
	}

	public ArrayList getLeadsLpId(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		query.append("	SELECT							   ");               
		query.append("		Distinct			           ");                                                                      
		query.append("		lpId				           ");                                                                      
		query.append("		 FROM Leads_Registration       ");                                                                      
		query.append("		WHERE groupId=?		           ");           
		
		params.add(groupId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query,params,paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getLeads_LpId", "RGUser.java", "RGUser", t, Logger.CRITICAL);
		}
		finally
		{
			query 		= null;
			params 		= null;
			paramTypes  = null;
		}
		return result;
	}

	public ArrayList contactUsDetails(String dateFrom, String dateTo, String groupId)
	{
		ArrayList result				=  new ArrayList();
		StringBuffer query				=  new StringBuffer();
		ArrayList<Object> params		=  new ArrayList<Object>();
		ArrayList<Integer> paramTypes   =  new ArrayList<Integer>();

		query.append(" SELECT								");
		query.append("		contactUsId,					");
		query.append("		fullName,						");
		query.append("		siteUrl,						");
		query.append("		emailId,						");
		query.append("		telNo,							");
		query.append("		comments,						");
		query.append("		createdDate						");
		query.append(" FROM									");
		query.append("		ContactUs						");
		query.append(" WHERE	createdDate BETWEEN CONVERT(datetime, ? + ' 00:00',104) AND CONVERT(datetime,? + '  23:59',104)  ");	
		
		params.add(dateFrom);
		paramTypes.add(0);
		params.add(dateTo);
		paramTypes.add(0);	

		try
		{
			result = repository.getRepositoryItems(query,params,paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getContactUsReport", "RGUser.java", "RGUser", t, Logger.CRITICAL);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	public ArrayList feedbackReportDetails(String dateFrom, String dateTo, String groupId)
	{
		ArrayList result				=  new ArrayList();
		StringBuffer query				=  new StringBuffer();
		ArrayList<Object> params		=  new ArrayList<Object>();
		ArrayList<Integer> paramTypes   =  new ArrayList<Integer>();

		query.append(" SELECT								");
		query.append("		feedBackId,						");
		query.append("		firstName,						");
		query.append("		countryCode,					");
		query.append("		emailId,						");
		query.append("		mobile,							");
		query.append("		feedBack,						");
		query.append("		answers,						");
		query.append("		createdDate						");
		query.append(" FROM									");
		query.append("		FeedBack						");
		query.append("	WHERE	createdDate BETWEEN CONVERT(datetime, ? + ' 00:00',104) AND CONVERT(datetime,? + '  23:59',104)  ");	
		
		params.add(dateFrom);
		paramTypes.add(0);
		params.add(dateTo);
		paramTypes.add(0);	

		try
		{
			result = repository.getRepositoryItems(query,params,paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getfeedbackReport", "RGUser.java", "RGUser", t, Logger.CRITICAL);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}

	public int updateRecordSender(ArrayList recordList)
	{  
		ArrayList queries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer updQry		                     = new StringBuffer();
		StringBuffer delQry		                     = new StringBuffer();
		int insertResult		                     = -1;
		String strName								 = null;

		try
		{
			updQry		= new StringBuffer();

			updQry.append(" UPDATE Sender					");
			updQry.append(" SET								");
			updQry.append("		passportNo = ?,				");
			updQry.append("		passportExpiryDt = ?,		");
			updQry.append("		passportIssuePlace = ?,		");
			updQry.append("		mrzLine2 = ?,				");
			updQry.append("		passportPersonalNo = ?,		");
			updQry.append("		nationality = ?,			");
			updQry.append("		address1 = ?,				");
			updQry.append("		address2 = ?,				"); 
			updQry.append("		address3 = ?,				");
			updQry.append("		address4 = ?,				");
			updQry.append("		address5 = ?,				");
			updQry.append("		street = ?,					");
			updQry.append("		city = ?,					"); 
			updQry.append("		countryCode = ?,			");
			updQry.append("		state = ?,					");
			updQry.append("		zip = ?,					");
			updQry.append("		ssn = ?,					");
			updQry.append("		nin = ?,					");
			updQry.append("		sin = ?,					");
			updQry.append("	    drivingLicenseNo = ?,		");
			updQry.append("	    updatedBy = ?,				");
			updQry.append("	    updatedDate = GETDATE(),	");
			updQry.append("	    emailId = ?,				");
			
			if(!(recordList.get(22).equals("")))
			{
				updQry.append("	    uniqueIdentifierType = ?,	");
				updQry.append("	    uniqueIdentifierValue = ?,	");
			}
			if((boolean)recordList.get(31).equals(true))
			{
				updQry.append("	    firstName = ?, 	");
				updQry.append("	    middleName = ?, ");
				updQry.append("	    lastName = ?,	");
			}
			updQry.append("	    	mobile  = ?		");

			updQry.append(" WHERE							");
			updQry.append("		groupId = ?					");
			updQry.append("	AND								");
			updQry.append("		loginId = ?					");
			updQry.append("	AND								");
			updQry.append("		userId = ?					");

			queries.add(updQry.toString());

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)recordList.get(3));
			paramTypes.add(0);
			params.add((String)recordList.get(4));
			paramTypes.add(0);
			params.add((String)recordList.get(5));
			paramTypes.add(0);
			params.add((String)recordList.get(6));
			paramTypes.add(0);
			params.add((String)recordList.get(7));
			paramTypes.add(0);
			params.add((String)recordList.get(24));
			paramTypes.add(0);
			params.add((String)recordList.get(8));
			paramTypes.add(0);
			params.add((String)recordList.get(9));
			paramTypes.add(0);
			params.add((String)recordList.get(10));
			paramTypes.add(0);
			params.add((String)recordList.get(11));
			paramTypes.add(0);
			params.add((String)recordList.get(12));
			paramTypes.add(0);
			params.add((String)recordList.get(13));
			paramTypes.add(0);
			params.add((String)recordList.get(14));
			paramTypes.add(0);
			params.add((String)recordList.get(15));
			paramTypes.add(0);
			params.add((String)recordList.get(16));
			paramTypes.add(0);
			params.add((String)recordList.get(17));
			paramTypes.add(0);
			params.add((String)recordList.get(18));
			paramTypes.add(0);
			params.add((String)recordList.get(19));
			paramTypes.add(0);
			params.add((String)recordList.get(20));
			paramTypes.add(0);
			params.add((String)recordList.get(21));
			paramTypes.add(0);
			params.add((String)recordList.get(2));
			paramTypes.add(0);
			params.add((String)recordList.get(25));
			paramTypes.add(0);			

			if(!(recordList.get(22).equals("")))
			{
				params.add((String)recordList.get(22));
				paramTypes.add(0);
				params.add((String)recordList.get(23));
				paramTypes.add(0);
			}
			if((boolean)recordList.get(31).equals(true))
			{
				params.add((String)recordList.get(28));//firstName
				paramTypes.add(0);
				params.add((String)recordList.get(29));//middleName
				paramTypes.add(0);
				params.add((String)recordList.get(30));//lastName
				paramTypes.add(0);
			}
			params.add((String)recordList.get(32));//32
			paramTypes.add(0);
			params.add((String)recordList.get(0));
			paramTypes.add(0);
			params.add((String)recordList.get(1));
			paramTypes.add(0);
			params.add((String)recordList.get(26));
			paramTypes.add(0);
			

			paramsList.add(params);
			paramTypesList.add(paramTypes);

			/*****************/

			updQry		= new StringBuffer();

			updQry.append(" UPDATE UserVerificationRequest ");
			updQry.append(" SET 						 ");
			updQry.append("		postedFlag = 'F',		 ");
			updQry.append("	    postedDate = GETDATE(),	 ");
			updQry.append("	    dateOfBirth = ?			 ");
			updQry.append(" WHERE						 ");
			updQry.append("		postedFlag = 'P'		 ");
			updQry.append("	AND	groupId = ?				 ");
			updQry.append("	AND	loginId = ?				 ");
			updQry.append("	AND	country = ?				 ");

			queries.add(updQry.toString());

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)recordList.get(27));
			paramTypes.add(0);
			params.add((String)recordList.get(0));
			paramTypes.add(0);
			params.add((String)recordList.get(1));
			paramTypes.add(0);
			params.add((String)recordList.get(15));
			paramTypes.add(0);

			paramsList.add(params);
			paramTypesList.add(paramTypes);			

			/*****************/

			updQry		= new StringBuffer();

			updQry.append(" UPDATE UserMaster		 ");
			updQry.append(" SET 					 ");
			updQry.append("		emailId	= ?			 ");
			updQry.append(" WHERE					 ");
			updQry.append("		groupId = ?			 ");
			updQry.append("	AND						 ");
			updQry.append("		loginId = ?			 ");
			updQry.append("	AND						 ");
			updQry.append("		userId = ?			 ");
			updQry.append("	AND						 ");
			updQry.append("		emailId <> ?		 ");

			queries.add(updQry.toString());

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)recordList.get(25));
			paramTypes.add(0);
			params.add((String)recordList.get(0));
			paramTypes.add(0);
			params.add((String)recordList.get(1));
			paramTypes.add(0);
			params.add((String)recordList.get(26));
			paramTypes.add(0);
			params.add((String)recordList.get(25));
			paramTypes.add(0);

			paramsList.add(params);
			paramTypesList.add(paramTypes);
			
			/*****************/

			updQry		= new StringBuffer();

			updQry.append(" UPDATE UserMaster		 ");
			updQry.append(" SET 					 ");
			updQry.append("		mobile	= ?			 ");
			updQry.append(" WHERE					 ");
			updQry.append("		groupId = ?			 ");
			updQry.append("	AND						 ");
			updQry.append("		loginId = ?			 ");
			updQry.append("	AND						 ");
			updQry.append("		userId = ?			 ");
			updQry.append("	AND						 ");
			updQry.append("		mobile <> ?		 	 ");

			queries.add(updQry.toString());

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)recordList.get(32));//32
			paramTypes.add(0);			
			params.add((String)recordList.get(0));
			paramTypes.add(0);
			params.add((String)recordList.get(1));
			paramTypes.add(0);
			params.add((String)recordList.get(26));
			paramTypes.add(0);
			params.add((String)recordList.get(32));//32
			paramTypes.add(0);
			
			
			
			
			paramsList.add(params);
			paramTypesList.add(paramTypes);

			/*****************/

			updQry		= new StringBuffer();

			updQry.append(" UPDATE UserMaster		 ");
			updQry.append(" SET 					 ");
			updQry.append("		dob	= ?				 ");
			updQry.append(" WHERE					 ");
			updQry.append("		groupId = ?			 ");
			updQry.append("	AND	loginId = ?			 ");
			updQry.append("	AND	userId = ?			 ");
			updQry.append("	AND	dob <> ?			 ");

			queries.add(updQry.toString());

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)recordList.get(27));
			paramTypes.add(0);
			params.add((String)recordList.get(0));
			paramTypes.add(0);
			params.add((String)recordList.get(1));
			paramTypes.add(0);
			params.add((String)recordList.get(26));
			paramTypes.add(0);
			params.add((String)recordList.get(27));
			paramTypes.add(0);

			paramsList.add(params);
			paramTypesList.add(paramTypes);

			/*****************/
			if((boolean)recordList.get(31).equals(true))
			{
				updQry		= new StringBuffer();

				updQry.append(" UPDATE UserMaster		 ");
				updQry.append(" SET 					 ");
				updQry.append("		firstName	= ?	,	 ");
				updQry.append("		middleName	= ?	,	 ");
				updQry.append("		lastName	= ?		 ");
				updQry.append(" WHERE					 ");
				updQry.append("		groupId = ?			 ");
				updQry.append("	AND	loginId = ?			 ");
				updQry.append("	AND	userId = ?			 ");			

				queries.add(updQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)recordList.get(28));//firstName
				paramTypes.add(0);
				params.add((String)recordList.get(29));//middleName
				paramTypes.add(0);
				params.add((String)recordList.get(30));//lastName
				paramTypes.add(0);
				params.add((String)recordList.get(0));
				paramTypes.add(0);
				params.add((String)recordList.get(1));
				paramTypes.add(0);
				params.add((String)recordList.get(26));
				paramTypes.add(0);			

				paramsList.add(params);
				paramTypesList.add(paramTypes);
			

				/*****************/								
			
				updQry		= new StringBuffer();

				updQry.append(" UPDATE UserVerificationDetails	");
				updQry.append(" SET 					 ");
				updQry.append("		firstName	= ?	,	 ");
				updQry.append("		middleName	= ?	,	 ");
				updQry.append("		lastName	= ?		 ");
				updQry.append(" WHERE					 ");
				updQry.append("		groupId = ?			 ");
				updQry.append("	AND	loginId = ?			 ");
				updQry.append("	AND	userId = ?			 ");

				queries.add(updQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)recordList.get(28));//firstName
				paramTypes.add(0);
				params.add((String)recordList.get(29));//middleName
				paramTypes.add(0);
				params.add((String)recordList.get(30));//lastName
				paramTypes.add(0);
				params.add((String)recordList.get(0));
				paramTypes.add(0);
				params.add((String)recordList.get(1));
				paramTypes.add(0);
				params.add((String)recordList.get(26));
				paramTypes.add(0);			

				paramsList.add(params);
				paramTypesList.add(paramTypes);

				/*****************/

				updQry		= new StringBuffer();

				updQry.append(" UPDATE UserVerificationRequest ");
				updQry.append(" SET 						 ");
				updQry.append("		forename = ? ,  		 ");
				updQry.append("		middleName = ? ,  		 ");
				updQry.append("	    surname = ?				 ");
				updQry.append(" WHERE						 ");
				updQry.append("		groupId = ?				 ");
				updQry.append("	AND	loginId = ?				 ");
				updQry.append("	AND	userId = ?				 ");

				queries.add(updQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)recordList.get(28));//firstName
				paramTypes.add(0);
				params.add((String)recordList.get(29));//middleName
				paramTypes.add(0);
				params.add((String)recordList.get(30));//lastName
				paramTypes.add(0);
				params.add((String)recordList.get(0));
				paramTypes.add(0);
				params.add((String)recordList.get(1));
				paramTypes.add(0);
				params.add((String)recordList.get(26));//userId
				paramTypes.add(0);

				paramsList.add(params);
				paramTypesList.add(paramTypes);
				
				/*****************/

				updQry		= new StringBuffer();

				updQry.append(" UPDATE Leads_Registration	");
				updQry.append(" SET 						");
				updQry.append("		firstName	= ?	,		");
				updQry.append("		lastName	= ?			");
				updQry.append(" WHERE						");
				updQry.append("		groupId = ?				");
				updQry.append("	AND	emailId = ?				");			
				
				queries.add(updQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)recordList.get(28));//firstName
				paramTypes.add(0);
				params.add((String)recordList.get(30));//lastName
				paramTypes.add(0);
				params.add((String)recordList.get(0));
				paramTypes.add(0);
				params.add((String)recordList.get(25));//emailId
				paramTypes.add(0);				

				paramsList.add(params);
				paramTypesList.add(paramTypes);

				/*****************/

				updQry		= new StringBuffer();

				updQry.append(" UPDATE MerchantTransactionResponse	");
				updQry.append(" SET 								");
				updQry.append("		senderFirstName	= ?	,			");
				updQry.append("		senderMiddleName	= ?	,		");
				updQry.append("		senderLastName	= ?				");
				updQry.append(" WHERE								");
				updQry.append("		senderEmailId = ?				");						

				queries.add(updQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)recordList.get(28));//firstName
				paramTypes.add(0);
				params.add((String)recordList.get(29));//middleName
				paramTypes.add(0);
				params.add((String)recordList.get(30));//lastName
				paramTypes.add(0);
				params.add((String)recordList.get(1));//loginId
				paramTypes.add(0);
				
				paramsList.add(params);
				paramTypesList.add(paramTypes);

				/*****************/
				
				updQry		= new StringBuffer();

				updQry.append(" UPDATE CallBackRequests	");
				updQry.append(" SET 					");
				updQry.append("		name	= ?			");
				updQry.append(" WHERE					");
				updQry.append("		groupId = ?			");
				updQry.append("	AND	emailId = ?			");			

				queries.add(updQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
				
				strName = (String)recordList.get(28) + " " + (String)recordList.get(30);

				params.add(strName);//firstName
				paramTypes.add(0);			
				params.add((String)recordList.get(0));
				paramTypes.add(0);
				params.add((String)recordList.get(25));//emailId
				paramTypes.add(0);				
				
				paramsList.add(params);
				paramTypesList.add(paramTypes);

				/*****************/
				
				updQry		= new StringBuffer();

				updQry.append(" UPDATE FeedBack		");
				updQry.append(" SET 				");
				updQry.append("		firstName	= ?	");
				updQry.append(" WHERE				");
				updQry.append("		groupId = ?		");
				updQry.append("	AND	emailId = ?		");			

				queries.add(updQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
				
				strName = (String)recordList.get(28) + " " + (String)recordList.get(30);

				params.add(strName);//firstName
				paramTypes.add(0);			
				params.add((String)recordList.get(0));
				paramTypes.add(0);
				params.add((String)recordList.get(25));//emailId
				paramTypes.add(0);
				
				paramsList.add(params);
				paramTypesList.add(paramTypes);
			}

			/*****************/
			updQry		= new StringBuffer();

			updQry.append(" UPDATE UserVerificationDetails	");
			updQry.append(" SET 					 ");
			updQry.append("		dob	= ?				 ");
			updQry.append(" WHERE					 ");
			updQry.append("		groupId = ?			 ");
			updQry.append("	AND	loginId = ?			 ");
			updQry.append("	AND	userId = ?			 ");
			updQry.append("	AND	dob <> ?			 ");

			queries.add(updQry.toString());

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)recordList.get(27));
			paramTypes.add(0);
			params.add((String)recordList.get(0));
			paramTypes.add(0);
			params.add((String)recordList.get(1));
			paramTypes.add(0);
			params.add((String)recordList.get(26));
			paramTypes.add(0);
			params.add((String)recordList.get(27));
			paramTypes.add(0);

			paramsList.add(params);
			paramTypesList.add(paramTypes);

			/*****************/

			delQry		= new StringBuffer();

			delQry.append(" DELETE FROM TxnRiskScoreDetails						"); 
			delQry.append(" WHERE rgtn IN (										");
			delQry.append("		SELECT											");
			delQry.append("			a.rgtn										");
			delQry.append("		FROM											");
			delQry.append("			Transactions a, TransactionStatusDetails b	");
			delQry.append("		WHERE											");
			delQry.append(" 		a.rgtn = b.rgtn								");	
			delQry.append(" 	AND												");	
			delQry.append("			a.sendGroupId = ?							");
			delQry.append("		AND												");
			delQry.append("			a.sendLoginId = ?							");
			delQry.append("		AND												");
			delQry.append("			a.sendUserId = ?							");
			delQry.append("		AND												");
			delQry.append("			b.statusCode < 152 )						");

			queries.add(delQry.toString());

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)recordList.get(0));
			paramTypes.add(0);
			params.add((String)recordList.get(1));
			paramTypes.add(0);
			params.add((String)recordList.get(26));
			paramTypes.add(0);

			paramsList.add(params);
			paramTypesList.add(paramTypes);

			try 
			{
				insertResult = repository.executeBatch(queries, paramsList, paramTypesList,(String)recordList.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in updateRecordSender inner catch", "RGUser.java", "RGUser", t, Logger.CRITICAL);
			}
		}
		catch(Throwable t)
		{
			insertResult = -1;
			Logger.log("Error in updateRecordSender outer catch", "RGUser.java", "RGUser", t, Logger.CRITICAL);
		}
		finally
		{
			updQry         = null;
			delQry		   = null;
			queries	       = null;
			params         = null;
			paramTypes     = null;
			paramsList     = null;
			paramTypesList = null;
		}

		return insertResult;
	}
	
	public ArrayList selectUserDataSender(String selectedGroupId, String selLoginId)
	{
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer query	= new StringBuffer();
		ArrayList result	= new ArrayList();
		try
		{
			query.append(" SELECT    																						");
			query.append("		a.passportNo, CONVERT(VARCHAR, a.passportExpiryDt, 101), a.passportIssuePlace, a.mrzLine2,	");
			query.append("		a.PassportPersonalNo, a.address1, a.address2, a.address3, a.address4,	a.address5,			");
			query.append("		a.street, a.city, a.countryCode, a.state, a.zip,											");
			query.append("		a.ssn, a.nin, a.sin, a.drivingLicenseNo,													");
			query.append("		a.uniqueIdentifierType, a.uniqueIdentifierValue, a.nationality, a.emailId, a.userId,		");
			query.append("		CONVERT(VARCHAR, dob, 101),a.firstName, a.middleName, a.lastName,							");
			query.append(" 		a.mobile																				    ");
			query.append(" FROM																								");
			query.append("		Sender a, UserMaster b																		");
			query.append(" WHERE																							");
			query.append("		a.groupId = ?																				");
			query.append(" AND	a.loginId = ?																				");
			query.append(" AND 	a.groupId = b.groupId																		");
			query.append(" AND 	a.userId = b.userId																			");
			query.append(" AND 	a.loginId = b.loginId																		");

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add(selectedGroupId);
			paramTypes.add(0);
			params.add(selLoginId);
			paramTypes.add(0);

			try 
			{
				result = repository.getRepositoryItems(query,params,paramTypes,selectedGroupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in Select updateUserAddress inner catch", "updateUserAddress.jsp", "RGUser", t, Logger.CRITICAL);
			}
		}
		catch(Exception e)
		{
			Logger.log("Error in Select updateUserAddress outer catch", "updateUserAddress.jsp", "RGUser",e, Logger.CRITICAL);
		}
		finally
		{
			query = null;
		}

		return result;
	}

	public int updatePageFlowTracker(String sessionId,String bannerId,String pageId, String groupId) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry              = new StringBuffer();
		int updateResult = -1;

		updQry.append("	UPDATE pageFlowTracker SET	");
		updQry.append("      mktId 	= ?,			");
		updQry.append("      pageId = ?				");
		updQry.append(" WHERE						");
		updQry.append("      sessionId = ?			");
		updQry.append(" AND CONVERT(VARCHAR, createdDate, 106)  ");
		updQry.append("	between  GETDATE()-2 and GETDATE()+2   	");
				
		params.add(bannerId); 
		paramTypes.add(0);	
		params.add(pageId); 
		paramTypes.add(0);
		params.add(sessionId);
		paramTypes.add(0);
		
		try 
		{
			updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);
		}
		catch (Throwable t) 
		{
			Logger.log("Error in UpdatePageFlowTracker ", "RGUser.java", "RGUser", t, Logger.CRITICAL);
			updateResult = -1;		
		}
		finally
		{
			updQry      = null;
			params     = null;
			paramTypes = null;			
		}

		return updateResult;
	}
	
	public ArrayList getRgtnForRiskCalculate(String userId, String groupId, String loginId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		


		query.append(" SELECT											");			
		query.append("		a.rgtn										");						
		query.append(" FROM												");		
		query.append("		Transactions a, TransactionStatusDetails b	");			
		query.append(" WHERE											");		
		query.append(" 		a.rgtn = b.rgtn								");	
		query.append(" AND												");	
		query.append("		a.sendGroupId = ?							");					
		query.append(" AND												");						
		query.append("		a.sendLoginId = ?							");				
		query.append(" AND												");				
		query.append("		a.sendUserId = ?							");					
		query.append(" AND												");			
		query.append("		b.statusCode < 152							");	

		params.add(groupId);
		paramTypes.add(0);
		params.add(loginId);
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRgtnForRiskCalculate", "RGUser.java", "updateUserAddresConfirmation", t, Logger.CRITICAL);
			result = null;
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}	
		return result;
	}
	
	public ArrayList getTopLoginIds(String groupId, String loginId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		query.append(" SELECT					");
		query.append("		TOP 20 loginId, firstName, lastName 	");
		query.append(" FROM						");
		query.append("		UserMaster			");
		query.append(" WHERE					");
		query.append("		groupId = ?			");
		query.append(" AND						");
		query.append("	    (loginId LIKE ? OR firstName LIKE ? OR lastName like ?)	");
		query.append(" AND 						");
		query.append("      roleId = 2	 		");
		query.append(" ORDER BY loginId			");
		
		params.add(groupId.toUpperCase());
		paramTypes.add(0);
		params.add(loginId.toUpperCase().replace("_","[_]") + "%");
		paramTypes.add(0);
		params.add("%" + loginId.toUpperCase().replace("_","[_]") + "%");
		paramTypes.add(0);
		params.add("%" + loginId.toUpperCase().replace("_","[_]") + "%");
		paramTypes.add(0);

		try
		{
			//Logger.log("getUserDetails"+query, "RGUser.java", "User", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId.toUpperCase());
		}
		catch(Throwable t)
		{
			Logger.log("Error in getUserDetails", "RGUser.java", "User", t, Logger.CRITICAL);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public int userAccountActiveInactive(ArrayList userData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult    			= -1;

		updQry.append("	UPDATE UserMaster SET		");
		updQry.append("		isLocked = ?,			");
		updQry.append("		updatedBy = ?,			");
		updQry.append("		updatedDate	= GETDATE(),");
		updQry.append("		eventType	= ?			");
		updQry.append("	WHERE						");
		updQry.append("		groupId = ?				");
		updQry.append("	AND loginId = ?				");
		
		params.add((String)userData.get(0));
		paramTypes.add(0);
		params.add((String)userData.get(1));
		paramTypes.add(0);
		params.add((String)userData.get(4));
		paramTypes.add(0);
		params.add((String)userData.get(2));
		paramTypes.add(0);
		params.add((String)userData.get(3));
		paramTypes.add(0);
		
		try
		{
			updateResult = repository.executeQuery(updQry, params, paramTypes,(String)userData.get(2));			
		}
		catch(Throwable t)
		{
			Logger.log("Error in userAccountActiveInactive", "RGUser.java", "RGUser", t, Logger.CRITICAL);
			updateResult = -1;
		}
		finally
		{
			params      = null;
			paramTypes  = null;
			updQry      = null;
		}
		return updateResult;
	}

	public String resetPassword(ArrayList userInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String newRandomPassword		= "";

		try
		{
			updQry.append(" UPDATE	UserMaster  SET			");
			updQry.append("		password		= ?	,		");
			updQry.append("		lastPasswordChangeDate	= GETDATE(),	");
			updQry.append("		nextPasswordChangeDate	= DATEADD(day, " + (EnvProperties.getValue(((String)userInfo.get(3)) + "_FORCE_PASSWORD_CHANGE_DAYS") == null ? EnvProperties.getValue("_FORCE_PASSWORD_CHANGE_DAYS") : EnvProperties.getValue(((String)userInfo.get(3)) + "_FORCE_PASSWORD_CHANGE_DAYS")) + ", GETDATE()),	");
			updQry.append("		eventType 		= 'Reset Password',	");
			updQry.append("		forceChangePassword	= 'Y',	");				
			updQry.append("		updatedBy		= ?,		");
			updQry.append("		version			= 1,		");
			updQry.append("		updatedDate		= GETDATE()	");
			updQry.append(" WHERE							");
			updQry.append(" 	groupId	= ?					");
			updQry.append(" AND	loginId	= ?					");	
			updQry.append(" AND	userId	= ?					");						

			newRandomPassword = randomString(9);

			Logger.log("ForgotPasswordINDB \ngroupId "+(String)userInfo.get(1)+" loginId "+((String)userInfo.get(2)).toUpperCase()+" newRandomPassword= "+newRandomPassword, "RGUser.java", "User", null, Logger.INFO);
			
			if(EnvProperties.getValue(((String)userInfo.get(3)) + "_FORCE_PASSWORD_CHANGE_DAYS") == null)
				Logger.log("In resetPassword(): Value not found in globalremit.xml for " + ((String)userInfo.get(3)) + "_FORCE_PASSWORD_CHANGE_DAYS", "RGUser.java", "MissingKeys", null, Logger.INFO);

			params.add(getEncryptedPassword(newRandomPassword, (String)userInfo.get(4))); //password
			paramTypes.add(0);
			params.add((String)userInfo.get(0)); //updatedBy
			paramTypes.add(0);
			params.add((String)userInfo.get(1)); //groupId
			paramTypes.add(0);
			params.add(((String)userInfo.get(2)).toUpperCase()); //loginId
			paramTypes.add(0);
			params.add((String)userInfo.get(4)); //userId
			paramTypes.add(0);
			
			try
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)userInfo.get(1));

				if(updateResult >= 0)
				{
					//Send Password Change Mail
					EventHandler eh = new EventHandler();
					eh.setGroupId((String)userInfo.get(1));
					eh.setLoginId((String)userInfo.get(2));
					eh.setSendPass(newRandomPassword);
					eh.setEventName(Constants.FORGOTPASSWORD_MAIL);
					eh.raiseEvent();
				}
			}
			catch(Throwable t)
			{
				updateResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in resetPassword", "RGUser.java", "RGUser", t, Logger.CRITICAL);
			updateResult = -1;
		}
		finally
		{
			updQry 		= null;
			params 		= null;
			paramTypes 	= null;
		}

		if(updateResult != -9 && updateResult != -1)
			return newRandomPassword;
		else
			return "-1";
	}
	
	public ArrayList getAdminUserDetails(ArrayList roleData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		query.append(" SELECT						");
		query.append("		groupId,			    ");
		query.append("		userId,					"); 
		query.append("		roleId,					"); 
		query.append("		loginId,			    "); 
		query.append("		password,			    "); 
		query.append("		emailId,			    ");
		query.append("		alternateEmailId,		"); 
		query.append("		registrationDate,		"); 
		query.append("		firstName,			    ");  
		query.append("		middleName,			    ");  
		query.append("		lastName,			    "); 
		query.append("		gender,					");  
		query.append("		CONVERT(VARCHAR, dob, 101),		"); 
		query.append("		telNo,					");
		query.append("		fax,					");
		query.append("		mobile,					");
		query.append("		isActive,				"); 
		query.append("		isLocked,				");
		query.append("		eventType,				"); 
		query.append("		ipAddress,				"); 
		query.append("		createdBy,				"); 
		query.append("		createdDate,			"); 
		query.append("		updatedBy,				"); 
		query.append("		updatedDate				");
		query.append(" FROM							");
		query.append("		UserMaster				");
		query.append(" WHERE					    ");
		query.append("		groupId = ?				");
		query.append(" AND	loginId = ?				");	
		query.append(" AND	roleId	= ?				");	
		
		params.add(((String)roleData.get(0)).toUpperCase());
		paramTypes.add(0);
		params.add(((String)roleData.get(1)).toUpperCase());
		paramTypes.add(0);
		params.add((String)roleData.get(2));
		paramTypes.add(0);
		try
		{
			//Logger.log("getUserDetails"+query, "RGUser.java", "User", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,((String)roleData.get(0)).toUpperCase());
		}
		catch(Throwable t)
		{
			Logger.log("Error in getAdminUserDetails", "RGUser.java", "User", t, Logger.CRITICAL);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}

	public int addDND(ArrayList dndInfo)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;		

		try
		{
			int result = checkDNDExists((String)dndInfo.get(1),(String)dndInfo.get(0));

			if (result != -9)
			{
				insQry.append(" INSERT INTO DND(			");
				insQry.append("		groupId,				");
				insQry.append("		emailId,				");
				insQry.append("		createdBy,				");
				insQry.append("		createdDate,			");
				insQry.append("		reason,					");
				insQry.append("		comments,				");
				insQry.append("		marketingRef,			");
				insQry.append("		dndType) VALUES (		");
				insQry.append("		?,?,?,GETDATE(),?,?,?,?)");

				params.add(((String)dndInfo.get(0)).toUpperCase());
				paramTypes.add(0);
				params.add(((String)dndInfo.get(1)).toUpperCase());
				paramTypes.add(0);
				params.add((String)dndInfo.get(2));
				paramTypes.add(0);
				params.add((String)dndInfo.get(3));
				paramTypes.add(0);
				params.add((String)dndInfo.get(4));
				paramTypes.add(0);
				params.add((String)dndInfo.get(5));
				paramTypes.add(0);
				params.add((String)dndInfo.get(6));
				paramTypes.add(0);

				try
				{
					insertResult = repository.executeQuery(insQry, params, paramTypes,((String)dndInfo.get(0)).toUpperCase());
				}
				catch (Throwable t)
				{
					Logger.log("Error in addDND", "RGUser.java", "RGUser", t, Logger.CRITICAL);
					insertResult = -1;
				}
			}
			else
			{
				insertResult = result;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in addDND", "RGUser.java", "RGUser", t, Logger.CRITICAL);
			insertResult = -1;
		}
		finally
		{	
			insQry	   = null;
			params     = null;
			paramTypes = null;
		}
		return insertResult;
	}
	
	public int checkDNDExists(String emailId, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData            = new ArrayList();
		int result 						= 1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT emailId FROM DND WHERE upper(emailId) = upper(?) AND groupId = ? ");

		params.add(emailId);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);
		
		try
		{
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes,groupId);		
			
			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkDNDExists", "RGUser.java", "RGUser", t, Logger.CRITICAL);
			recordData = null;
		}
		finally
		{	
			recordData 		= null;
			selectRecordQry = null;
			params     		= null;
			paramTypes 		= null;
		}
		return result;
	}
	
	public ArrayList getDNDDetails(ArrayList dndData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();		

		query.append(" SELECT                ");
		query.append("		srNo,		     ");
		query.append("		emailId,		 ");
		query.append("		createdBy,		 ");
		query.append("		createdDate,     ");
		query.append("		reason,		 	 ");
		query.append("		comments,     	 ");
		query.append("		marketingRef,  	 ");
		query.append("		dndType   		 ");
		query.append(" FROM					 ");
		query.append("		DND			     ");
		query.append(" WHERE				 ");
		query.append("		groupId = ?	     ");

		params.add((String)dndData.get(0));
		paramTypes.add(0);

		if(!((String)dndData.get(1)).equals("") && !((String)dndData.get(2)).equals(""))
		{
			query.append(" AND createdDate BETWEEN CONVERT(datetime, ? + ' 00:00',104) AND CONVERT(datetime, ? + ' 23:59',104) ");

			params.add((String)dndData.get(1));
			paramTypes.add(0);
			params.add((String)dndData.get(2));
			paramTypes.add(0);
		}
		
		if(!((String)dndData.get(3)).equals(""))
		{
			query.append("AND	emailId = ?	    ");

			params.add((String)dndData.get(3));
			paramTypes.add(0);
		}
		
		try
		{
			result = repository.getRepositoryItems(query,params, paramTypes,(String)dndData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getDNDDetails", "RGUser.java", "RGUser", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public int pageFlowTracker(ArrayList pageInfo) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		int insertResult = -1;

		query.append("	INSERT INTO	pageFlowTracker(	");
		query.append("      URL,					");//0
		query.append("      URI,					");
		query.append("      sessionId,				");
		query.append("      previousPgUrl,			");
		query.append("      queryString,			");
		query.append("      ipAddress,				");//5
		query.append("      userAgent,				");
		query.append("      accept,					");
		query.append("      acceptLanguage,			");
		query.append("      acceptCharSet,			");
		query.append("      acceptEncoding,			");//10
		query.append("      connection,				");
		query.append("      host,					");
		query.append("      pragma,					");
		query.append("      cacheControl,			");
		query.append("      servletName,			");//15		
		query.append("      Method,					");
		query.append("      sessionCreatedDate,		");
		query.append("      sessionLastAccDate,		");
		query.append("      maxAvgSessionTime,		");
		query.append("      isSessionAssign,		");//20
		query.append("      serverIp,				");
		query.append("      recvServerName,			");
		query.append("      reqServerName,			");
		query.append("      reqPortNo,				");
		query.append("      recvPortNo,				");//25
		query.append("      currentPgUrl,			");//26
		query.append("      ipCountry)				");//27
		query.append("      VALUES(					");
		query.append("      ?,						");//URL,				
		query.append("      ?,						");//URI,				
		query.append("      ?,						");//sessionId,			
		query.append("      ?,						");//previousPgUrl,		
		query.append("      ?,						");//queryString,		
		query.append("      ?,						");//ipAddress,			
		query.append("      ?,						");//userAgent,			
		query.append("      ?,						");//accept,				
		query.append("      ?,						");//acceptLanguage,		
		query.append("      ?,						");//acceptCharSet,		
		query.append("      ?,						");//acceptEncoding,		
		query.append("      ?,						");//connection,			
		query.append("      ?,						");//host,				
		query.append("      ?,						");//pragma,				
		query.append("      ?,						");//cacheControl,		
		query.append("      ?,						");//servletName,		
		query.append("      ?,						");//Method,				
		query.append("      convert(datetime, ?,  121),	");//sessionCreatedDate,	
		query.append("      convert(datetime, ?,  121),	");//sessionLastAccDate,	
		query.append("      ?,						");//maxAvgSessionTime,	
		query.append("      ?,						");//isSessionAssign,	
		query.append("      ?,						");//serverIp,			
		query.append("      ?,						");//recvServerName,		
		query.append("      ?,						");//reqServerName,		
		query.append("      ?,						");//reqPortNo,			
		query.append("      ?,						");//recvPortNo			
		query.append("      ?,						");//currentPgUrl			
		query.append("      ?)						");//ipCountry			
		
		params.add((String)pageInfo.get(0)); //url
		paramTypes.add(0);	
		params.add((String)pageInfo.get(1)); //uri
		paramTypes.add(0);
		params.add((String)pageInfo.get(2)); //sessionId
		paramTypes.add(0);
		params.add((String)pageInfo.get(3)); //previousPgUrl
		paramTypes.add(0);
		params.add((String)pageInfo.get(4)); //queryString
		paramTypes.add(0);
		params.add((String)pageInfo.get(5)); //ipAddress
		paramTypes.add(0);
		params.add((String)pageInfo.get(6)); //url
		paramTypes.add(0);	
		params.add((String)pageInfo.get(7)); //uri
		paramTypes.add(0);
		params.add((String)pageInfo.get(8)); //sessionId
		paramTypes.add(0);
		params.add((String)pageInfo.get(9)); //previousPgUrl
		paramTypes.add(0);
		params.add((String)pageInfo.get(10)); //queryString
		paramTypes.add(0);
		params.add((String)pageInfo.get(11)); //ipAddress
		paramTypes.add(0);
		params.add((String)pageInfo.get(12)); //url
		paramTypes.add(0);	
		params.add((String)pageInfo.get(13)); //uri
		paramTypes.add(0);
		params.add((String)pageInfo.get(14)); //sessionId
		paramTypes.add(0);
		params.add((String)pageInfo.get(15)); //previousPgUrl
		paramTypes.add(0);
		params.add((String)pageInfo.get(16)); //queryString
		paramTypes.add(0);
		params.add((String)pageInfo.get(17)); //ipAddress
		paramTypes.add(0);
		params.add((String)pageInfo.get(18)); //url
		paramTypes.add(0);	
		params.add((String)pageInfo.get(19)); //uri
		paramTypes.add(0);
		params.add((String)pageInfo.get(20)); //sessionId
		paramTypes.add(0);
		params.add((String)pageInfo.get(21)); //previousPgUrl
		paramTypes.add(0);
		params.add((String)pageInfo.get(22)); //queryString
		paramTypes.add(0);
		params.add((String)pageInfo.get(23)); //ipAddress
		paramTypes.add(0);
		params.add((String)pageInfo.get(24)); //ipAddress
		paramTypes.add(0);
		params.add((String)pageInfo.get(25)); //ipAddress
		paramTypes.add(0);
		params.add((String)pageInfo.get(26)); //currentPgUrl
		paramTypes.add(0);
		params.add((String)pageInfo.get(27)); //ipCountry
		paramTypes.add(0);

		try 
		{
			insertResult = repository.retrieveIdentity(query, params, paramTypes, (String)pageInfo.get(28));
		}
		catch (Throwable t) 
		{
			Logger.log("Error in pageFlowTracker ", "RGUser.java", "User", t, Logger.CRITICAL);
			insertResult = -1;		
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;			
		}

		return insertResult;
	}
	
	public int pageFlowTrackerSecure(ArrayList pageInfo) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		int insertResult = -1;

		query.append(" INSERT INTO pageFlowTrackerSecure( ");
		query.append("      loginId,				");//0
		query.append("      URL,					");
		query.append("      URI,					");
		query.append("      sessionId,				");
		query.append("      previousPgUrl,			");
		query.append("      queryString,			");//5
		query.append("      sessionCreatedDate,		");
		query.append("      sessionLastAccDate,		");
		query.append("      currentPgUrl)			");
		query.append("      VALUES(					");
		query.append("      ?,						");//loginId
		query.append("      ?,						");//URL
		query.append("      ?,						");//URI
		query.append("      ?,						");//sessionId
		query.append("      ?,						");//previousPgUrl
		query.append("      ?,						");//queryString
		query.append("      convert(datetime, ?,  121),	");//sessionCreatedDate
		query.append("      convert(datetime, ?,  121),	");//sessionLastAccDate
		query.append("      ?)						");//currentPgUrl

		params.add((String)pageInfo.get(8)); //loginId
		paramTypes.add(0);
		params.add((String)pageInfo.get(0)); //url
		paramTypes.add(0);	
		params.add((String)pageInfo.get(1)); //uri
		paramTypes.add(0);
		params.add((String)pageInfo.get(2)); //sessionId
		paramTypes.add(0);
		params.add((String)pageInfo.get(3)); //previousPgUrl
		paramTypes.add(0);
		params.add((String)pageInfo.get(4)); //queryString
		paramTypes.add(0);
		params.add((String)pageInfo.get(5)); //sessionCreatedDate
		paramTypes.add(0);
		params.add((String)pageInfo.get(6)); //sessionLastAccDate
		paramTypes.add(0);
		params.add((String)pageInfo.get(7)); //currentPgUrl
		paramTypes.add(0);

		try 
		{
			insertResult = repository.executeQuery(query, params, paramTypes, (String)pageInfo.get(9));
		}
		catch (Throwable t) 
		{
			Logger.log("Error in pageFlowTrackerSecure ", "RGUser.java", "User", t, Logger.CRITICAL);
			insertResult = -1;
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return insertResult;
	}
	
	public int addOTPPool(ArrayList transferReqDtls)
	{     
		StringBuffer insQry		        = new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		int insertResult				= -1;

		insQry.append(" INSERT INTO otp_pool (					");
		insQry.append("	groupId									");
		insQry.append(",refId									");
		insQry.append(",refModule								");
		insQry.append(",sendTypeFlag							");
		insQry.append(",otp										");
		insQry.append(",validUpto								");
		insQry.append(",noofattempt								");
		insQry.append(",status									");
		insQry.append(",smsMail_id								");
		insQry.append(",send_flag								");
		insQry.append(",createdBy								");		
		insQry.append(",createdDate) VALUES (					");
		insQry.append("		? , ? , ? , ? , ? , DATEADD(MINUTE,?,GETDATE()) ,	");
		insQry.append("		? , ? , ? , ? , ? , GETDATE())		");

		params.add((String)transferReqDtls.get(0)); //groupId
		paramTypes.add(0);
		params.add((Integer)transferReqDtls.get(1)); //refId
		paramTypes.add(1);			
		params.add((String)transferReqDtls.get(2)); //refModule
		paramTypes.add(0);	
		params.add((String)transferReqDtls.get(3)); //sendTypeFlag
		paramTypes.add(0);			
		params.add((String)transferReqDtls.get(4)); //otp
		paramTypes.add(0);			
		params.add((Integer)transferReqDtls.get(5)); //validUpto
		paramTypes.add(1);	
		params.add((Integer)transferReqDtls.get(6)); //noofattempt
		paramTypes.add(1);			
		params.add((String)transferReqDtls.get(7)); //status
		paramTypes.add(0);
		params.add((String)transferReqDtls.get(8)); //smsMail_id
		paramTypes.add(0);
		params.add((String)transferReqDtls.get(9)); //send_flag
		paramTypes.add(0);
		params.add((String)transferReqDtls.get(10)); //createdBy
		paramTypes.add(0);
		
		try 
		{
			//Logger.log("addOTPPool : "+insQry.toString(), "RGUser.java", "RGUser", null, Logger.INFO);
			insertResult = repository.retrieveIdentity(insQry, params, paramTypes,(String)transferReqDtls.get(0));
		}
		catch (Throwable t) 
		{
			Logger.log("Error in addOTPPool java", "RGUser.java", "RGUser", t, Logger.CRITICAL);
			insertResult = -1;
		}
		finally
		{
			insQry 		= null;
			params 		= null;
			paramTypes 	= null;					
		}
		
		return insertResult;
	}

	public ArrayList getOTPPool(String groupId, String refId,String refModule)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		query.append(" SELECT TOP 1					");
		query.append("		otpId,			 		");//0
		query.append("		groupId, 				");//1
		query.append("		refId, 					");//2
		query.append("		refModule, 				");//3
		query.append("		sendTypeFlag, 			");//4
		query.append("		otp,					");//5
		query.append("		validUpto,				");//6
		query.append("		noOfAttempt,			");//7
		query.append("		status,					");//8	
		query.append("		smsMail_Id,				");//9
		query.append("		send_Flag,				");//10
		query.append("		createdBy,				");//11
		query.append("		createdDate,			");//12
		query.append("		updatedBy,				");//13
		query.append("		updatedDate,			");//14
		query.append("		GETDATE()				");//15
		query.append(" FROM							");
		query.append("		otp_pool 				");
		query.append(" WHERE						");
		query.append("		groupId = ?				");
		query.append(" AND	refId = ?				");
		query.append(" AND	refModule = ?			");
		query.append(" AND	status = 'P'			");	

		params.add(groupId.toUpperCase());
		paramTypes.add(0);
		params.add(refId);
		paramTypes.add(0);
		params.add(refModule);
		paramTypes.add(0);

		try
		{
			//Logger.log("getOTPPool"+query + " \n  params : " + params, "RGUser.java", "RGUser", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId.toUpperCase());
		}
		catch(Throwable t)
		{
			Logger.log("Error in getOTPPool", "RGUser.java", "RGUser", t, Logger.CRITICAL);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	private int updateOTPPool(String otpId,String status, String groupId)
	{
		StringBuffer updQry		= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		int updateResult = -1;

		updQry.append(" UPDATE	OTP_Pool	SET					"); 
		updQry.append("		   noOfAttempt = noOfAttempt - 1,	");
		updQry.append("		   status       = ?,  				");
		updQry.append("		   updatedDate	= GETDATE(),		"); 
		updQry.append("		   updatedBy	= 'SYSTEM'			");
		updQry.append(" WHERE									");
		updQry.append("		otpId 	 = ?						");		
		
		params.add(status);
		paramTypes.add(0);
		params.add(otpId);
		paramTypes.add(0);		

		try 
		{
			updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);
		}
		catch (Throwable t) 
		{
			Logger.log("Error in updateOTPPool", "RGUser.java", "RGUser", t, Logger.CRITICAL);
			updateResult = -1;
		}
		
		return updateResult;
	}

	public String matchOTP(String groupId,String userOTP,String refId,String refModule)
	{
		ArrayList result = new ArrayList();
		com.api.remitGuru.component.util.Base64Coder base64  = new com.api.remitGuru.component.util.Base64Coder();
		String status = "";
		
		try
		{
			result = getOTPPool(groupId, refId,refModule);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getOTPPool", "RGUser.java", "RGUser", t, Logger.CRITICAL);
		}
			
		if(result!=null && result.size()>0)
		{
			String[] temp = (String[])result.get(0);			
			String otp = base64.decodeString(temp[5]);
			String validUpto = temp[6];	// valid till date
			String currDate = temp[15];	// getdate

			// Custom date format
			SimpleDateFormat format = new SimpleDateFormat("yyyy-mm-dd HH:mm:ss");

			Date d1 = null;
			Date d2 = null;
			try 
			{
				d1 = format.parse(validUpto);
				d2 = format.parse(currDate);
			} 
			catch (Throwable t) {
				Logger.log("Error in parsing date", "RGUser.java", "RGUser", t, Logger.CRITICAL);
			}    

			// Get msec from each, and subtract.
			long diff = d2.getTime() - d1.getTime();
			long diffSeconds = diff / 1000 % 60;  
			long diffMinutes = diff / (60 * 1000) % 60;         
			long diffHours = diff / (60 * 60 * 1000);    
			
			Logger.log("Ref module : " + refModule + "\tref id :" + refId +"temp[6]>>"+validUpto + "\t\totp>>"+otp+"\t\tuserotp>>"+userOTP, "RGUser.java", "RGUser", null, Logger.INFO);
			try
			{				
				if((Integer.parseInt(temp[7])) > 0 ) //check if no of attempts left is more than 0
				{
					if(diffSeconds<=0 && diffMinutes<=0 && diffHours<=0)
					{
						Logger.log("OTP Valid for otpId : " + temp[0] + "Valid till : " + validUpto + "Reply time of user : " + currDate, "RGUser.java", "RGUser", null, Logger.INFO);
						if(otp.equals(userOTP))
						{
							Logger.log("OTP Match for otpId : " + temp[0], "RGUser.java", "RGUser", null, Logger.INFO);
							status = "Y";
						}
						else
						{
							Logger.log("Mismatch for otpId : " + temp[0], "RGUser.java", "RGUser", null, Logger.INFO);							
							status = "M";
						}						
					}
					else
					{
						Logger.log("Validity Over for otpId : " + temp[0] + "Valid till : " + validUpto + "Reply time of user : " + currDate, "RGUser.java", "RGUser", null, Logger.INFO);
						status = "E";
					}
				}
				else
				{
					Logger.log("Number of attempts over for otpId : " + temp[0], "RGUser.java", "RGUser", null, Logger.INFO);
					status = "E";
				}
				
				try
				{
					int updateResult = updateOTPPool(temp[0],status, groupId);
				}
				catch(Throwable t)
				{
					Logger.log("Error in updateOTPPool", "RGUser.java", "RGUser", t, Logger.CRITICAL);					
				}
				
			}
			catch(Throwable t)
			{
				Logger.log("Error in getOTPPool", "RGUser.java", "RGUser", t, Logger.CRITICAL);
				status = "";
			}			
		}
		else
		{	
			Logger.log("No details found for the user. Ref module : " + refModule + "\tref id :" + refId, "RGUser.java", "RGUser", null, Logger.INFO);
			status = "E";
		}
		
		return status;
	}
	
	public int insertCallbackRequest(ArrayList requestData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		            = -1;

		try
		{
			insQry.append(" INSERT INTO CallBackRequests (	");
			insQry.append("		groupId,					");//0
			insQry.append("		name,						");//1
			insQry.append("		countryCode,				");//2
			insQry.append("		emailId,					");//3
			insQry.append("		contactNo,					");//4
			insQry.append("		cbFlag,						");//4
			insQry.append("		createdDate,				");//5
			insQry.append("		ipAddress,					");//5
			insQry.append("		comments	)				");//6
			insQry.append("	VALUES (?,?,?,?,?,?,GETDATE(),?,?) ");

			params.add((String)requestData.get(0));
			paramTypes.add(0);
			params.add((String)requestData.get(1));
			paramTypes.add(0);
			params.add((String)requestData.get(2));
			paramTypes.add(0);
			params.add((String)requestData.get(3));
			paramTypes.add(0);
			params.add((String)requestData.get(4));
			paramTypes.add(0);
			params.add((String)requestData.get(5));
			paramTypes.add(0);
			params.add((String)requestData.get(6));
			paramTypes.add(0);
			params.add((String)requestData.get(7));
			paramTypes.add(0);

			try 
			{
				insertResult = repository.executeQuery(insQry, params, paramTypes,(String)requestData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in insertCallbackRequest()", "RGUser.java", "RGUser", t, Logger.CRITICAL);
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertCallbackRequest()", "RGUser.java", "RGUser", t, Logger.CRITICAL);
			insertResult = -1;
		}
		finally
		{
			params     = null;
			paramTypes = null;
			insQry     = null;
		}
		return insertResult;
	}
	
	public ArrayList getPageFlowData(String sessionId, String isSecure, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		

		query.append(" SELECT						");
		query.append("		previousPgUrl,			");
		query.append("		CONVERT(DATETIME2(0),createdDate),	");
		query.append("		currentPgUrl			");
		query.append(" FROM							");

		if(isSecure.equals("true"))
			query.append("		pageFlowTrackerSecure	");
		else
			query.append("		pageFlowTracker			");

		query.append(" WHERE						");
		query.append("		CONVERT(VARCHAR(10),createdDate,121) = CONVERT(VARCHAR(10), GETDATE(),121)	");
		query.append(" AND sessionId = ?			");
		query.append(" ORDER BY createdDate DESC	");

		params.add(sessionId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query,params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getPageFlowData", "RGUser.java", "RGUser", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public int unlockAccount(ArrayList userInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		String userIdDB 				= "" ;
		ArrayList result 				= new ArrayList();
		int updateResult 				= -1;
		boolean isUserLocked			= false;
		ArrayList userInfoCanUnLock		= new ArrayList();
		ArrayList canLockList			= new ArrayList();
		
		try
		{
			try
			{
				isUserLocked = isUserLocked((String)userInfo.get(3) , (String)userInfo.get(0)) ;
			}
			catch(Throwable t)
			{
				Logger.log("error in isUserLocked", "RGUser.java", "RGUser", t, Logger.CRITICAL);
			}
			
			if(isUserLocked)
			{
				try
				{
					result = matchEmailAndDob((String)userInfo.get(0), (String)userInfo.get(1),(String)userInfo.get(3));
				}
				catch(Throwable t)
				{
					Logger.log("error in matchEmailAndDob", "RGUser.java", "RGUser", t, Logger.CRITICAL);
				}
				
				if(result != null && result.size() > 0)
				{			
					userInfoCanUnLock	= new ArrayList();
					userInfoCanUnLock.add((String)userInfo.get(0));
					userInfoCanUnLock.add((String)userInfo.get(3));
					userInfoCanUnLock.add((String)userInfo.get(4));
					
					try
					{
						canLockList = canUnlock(userInfoCanUnLock);
					}
					catch(Throwable t)
					{
						Logger.log("error in canLockList", "RGUser.java", "RGUser", t, Logger.CRITICAL);
					}
					finally
					{
						userInfoCanUnLock = null;
					}


					if( canLockList != null && canLockList.size() > 0)
					{
						updateResult = -7 ;  //account was unlocked in last 24hrs
					}
					else
					{			
						updQry = new StringBuffer();

						updQry.append(" UPDATE	UserMaster  SET					");
						updQry.append("		isLocked		= 'N'	,			");
						updQry.append("		updatedDate		= GETDATE(),		");
						updQry.append("		updatedBy		= ? ,				");
						updQry.append("		eventType 		= ?					");
						updQry.append(" WHERE							");
						updQry.append(" 	groupId	= ?					");
						updQry.append(" AND	loginId	= ?					");						
				
						params.add((String)userInfo.get(0)); //updatedBy
						paramTypes.add(0);
						params.add((String)userInfo.get(4)); //eventType
						paramTypes.add(0);
						params.add((String)userInfo.get(3)); //groupId
						paramTypes.add(0);
						params.add((String)userInfo.get(0)); //loginId
						paramTypes.add(0);
						
						try
						{
							updateResult = repository.executeQuery(updQry, params, paramTypes,(String)userInfo.get(3));	
							
							if(updateResult >= 0)
							{
								//Send Unlock Account Mail to User
								EventHandler eh = new EventHandler();
								eh.setGroupId((String)userInfo.get(3));
								eh.setLoginId((String)userInfo.get(0));
								eh.setEventName("UNLOCK_USER_ACCOUNT_USER_MAIL");
								eh.raiseEvent();
								
								//Send Unlock Account Mail to Admin/CS
								eh = new EventHandler();
								eh.setGroupId((String)userInfo.get(3));
								eh.setLoginId((String)userInfo.get(0));
								eh.setEventName("UNLOCK_USER_ACCOUNT_ADMIN_MAIL");
								eh.raiseEvent();
							}
						}
						catch(Throwable t)
						{
							Logger.log("error unlockAccount", "RGUser.java", "RGUser", t, Logger.CRITICAL);
							updateResult = -1; // 
						}
					}					
				}			
				else
				{
					updateResult = - 9; // details not matched	
				}
			}
			else
			{
				updateResult = -8;  // user not locked
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in unlockAccount result.size()   ", "RGUser.java", "RGUser", t, Logger.CRITICAL);
			updateResult = -1;
		}
		finally
		{
			result 		= null;
			updQry 		= null;
			params 		= null;
			paramTypes 	= null;
		}

		return updateResult;
	}
	
	private ArrayList canUnlock(ArrayList userInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData 			= new ArrayList();
		ArrayList result 				= new ArrayList();

		StringBuffer selectRecordQry = new StringBuffer("");  

		selectRecordQry.append(" SELECT														"); 
		selectRecordQry.append("		groupId,											"); 
		selectRecordQry.append("		loginId,											"); 
		selectRecordQry.append("		eventType											"); 
		selectRecordQry.append(" FROM														"); 
		selectRecordQry.append("	UserMasterHistory										"); 
		selectRecordQry.append(" WHERE														"); 
		selectRecordQry.append("	 loginId = ?											"); 
		selectRecordQry.append(" AND groupId = ?											"); 
		selectRecordQry.append(" AND eventType = ?											"); 
		selectRecordQry.append(" AND updatedBy = ?											"); 
		selectRecordQry.append(" AND DATEDIFF(HOUR, triggerDate, GETDATE()) <= 24			"); 
		
		params.add((String)userInfo.get(0));
		paramTypes.add(0);
		params.add((String)userInfo.get(1));
		paramTypes.add(0);
		params.add((String)userInfo.get(2));
		paramTypes.add(0);
		params.add((String)userInfo.get(0));
		paramTypes.add(0);

		try
		{
			//Logger.log("isUserLocked : "+selectRecordQry.toString(), "RGUser.java", "User", null, Logger.INFO);
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes,(String)userInfo.get(1));	
		}
		catch(Throwable t)
		{
			Logger.log("Error in canUnlock", "RGUser.java", "RGUser", t, Logger.CRITICAL);
			recordData = null;
		}
		finally
		{
			params          = null;
			paramTypes      = null;
			selectRecordQry = null;
		}
		
		return recordData;
	}
	
	public int insertFriendForwardDetails(ArrayList referralInfo)
	{
		StringBuffer insQry								= new StringBuffer();
		ArrayList<Object> params						= new ArrayList<Object>();
		ArrayList<Integer> paramTypes					= new ArrayList<Integer>();
		int insertResult = -1;

		insQry.append(" INSERT INTO ForwardFriendDetails (		");
		insQry.append("		groupId,							");
		insQry.append("		sendName,							");
		insQry.append("		sendEmail,							");
		insQry.append("		recvName,							");
		insQry.append("		recvEmail,							");
		insQry.append("		personalMsg,						");
		insQry.append("		createdBy,							");
		insQry.append("		createdDate,						");
		insQry.append("		marketingRef)						");
		insQry.append("		VALUES (?,?,?,?,?,?,?,GETDATE(),?)	");

		params.add((String)referralInfo.get(0));
		paramTypes.add(0);
		params.add((String)referralInfo.get(1));
		paramTypes.add(0);
		params.add((String)referralInfo.get(2));
		paramTypes.add(0);
		params.add((String)referralInfo.get(3));
		paramTypes.add(0);
		params.add((String)referralInfo.get(4));
		paramTypes.add(0);
		params.add((String)referralInfo.get(5));
		paramTypes.add(0);
		params.add((String)referralInfo.get(6));
		paramTypes.add(0);
		params.add((String)referralInfo.get(7));
		paramTypes.add(0);

		try
		{
			insertResult = repository.retrieveIdentity(insQry, params, paramTypes,(String)referralInfo.get(0));
		}
		catch (Throwable t)
		{
			Logger.log("Error in insertFriendForwardDetails", "RGUser.java", "RGUser", t, Logger.CRITICAL);
			insertResult = -1;
		}
		finally
		{
			params     = null;
			paramTypes = null;
			insQry     = null;
		}

		return insertResult;
	}
	
	public int updatePersonalDetails(ArrayList personalDetails)
	{    
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String otherDtl = (String)personalDetails.get(12);
		
		try
		{
			updQry.append(" UPDATE Sender	SET		");
			updQry.append("		telNo	= ?, 		");
			updQry.append("		address1 = ?,		");
			updQry.append("		address2 = ?, 		");
			updQry.append("		address3 = ?, 		");
			updQry.append("		address4 = ?, 		");
			updQry.append("		street = ?, 		");
			updQry.append("		city = ?, 			");
			updQry.append("		state = ?, 			");
			updQry.append("		zip = ?, 			");
			updQry.append("		regRecordStatus = ?,");
			updQry.append("		periodicUpdatesFlag=?");

			params.add((String)personalDetails.get(11));//telNo
			paramTypes.add(0);
			params.add((String)personalDetails.get(3));//address1
			paramTypes.add(0);
			params.add((String)personalDetails.get(4));//houseName
			paramTypes.add(0);
			params.add((String)personalDetails.get(5));//flatNumber
			paramTypes.add(0);
			params.add((String)personalDetails.get(6));//address4
			paramTypes.add(0);
			params.add((String)personalDetails.get(7));//street								            
			paramTypes.add(0);
			params.add((String)personalDetails.get(8));//city
			paramTypes.add(0);
			params.add((String)personalDetails.get(9));//state											
			paramTypes.add(0);	
			params.add((String)personalDetails.get(10));//zip
			paramTypes.add(0);
			params.add((String)personalDetails.get(26));//regRecordStatus
			paramTypes.add(0);
			params.add((String)personalDetails.get(25));//periodicUpdatesFlag
			paramTypes.add(0);

			if(!otherDtl.equals(""))
			{
				if(otherDtl.equalsIgnoreCase("P"))
				{
					updQry.append("		,passportNo	= ?, 			");   
					updQry.append("		passportIssuePlace = ?, 	");   
					updQry.append("		passportExpiryDt = ?, 		");  
					updQry.append("		nationality = ?, 			");  
					updQry.append("		mrzLine2 = ?, 				");  
					updQry.append("		passportPersonalNo = ? 		");  

					params.add((String)personalDetails.get(13));//passportNo
					paramTypes.add(0);
					params.add((String)personalDetails.get(14));//passportIssuePlace
					paramTypes.add(0);
					params.add((String)personalDetails.get(15));//passportExpiryDt
					paramTypes.add(0);
					params.add((String)personalDetails.get(16));//nationality
					paramTypes.add(0);
					params.add((String)personalDetails.get(17));//mrzNo
					paramTypes.add(0);
					params.add((String)personalDetails.get(18));//passportPersonalNo
					paramTypes.add(0);
				}
				else if(otherDtl.equalsIgnoreCase("D"))
				{
					updQry.append("		,drivingLicenseNo	= ? 	");   

					params.add((String)personalDetails.get(19));//drivingLicenseNo
					paramTypes.add(0);
				}
				else if(otherDtl.equalsIgnoreCase("I"))
				{
					updQry.append("		,nin	= ? 				");   

					params.add((String)personalDetails.get(20));//nin
					paramTypes.add(0);
				}
				else if(otherDtl.equalsIgnoreCase("S"))
				{
					updQry.append("		,sin	= ? 				");   

					params.add((String)personalDetails.get(21));//sin
					paramTypes.add(0);
				}
				else if(otherDtl.equalsIgnoreCase("SSN")) 
				{
					updQry.append("		,ssn	= ? 				");   

					params.add((String)personalDetails.get(24));//sin
					paramTypes.add(0);
				}
				else if(otherDtl.equalsIgnoreCase("NRIC") || otherDtl.equalsIgnoreCase("TXNNO")) 
				{
					updQry.append("		,uniqueIdentifierType	= ?,");   
					updQry.append("		uniqueIdentifierValue	= ?	");   

					params.add((String)personalDetails.get(22));//uniqueIdentifierType
					paramTypes.add(0);
					params.add((String)personalDetails.get(23));//uniqueIdentifierValue
					paramTypes.add(0);
				}
			}

			updQry.append("	WHERE					");
			updQry.append("		groupId		= ?		");
			updQry.append("	AND	userId		= ?		");
			updQry.append("	AND	loginId		= ?		");

			params.add((String)personalDetails.get(0));//groupId
			paramTypes.add(0);
			params.add((String)personalDetails.get(1));//userId
			paramTypes.add(0);
			params.add((String)personalDetails.get(2));//loginId
			paramTypes.add(0);

			if(otherDtl.equalsIgnoreCase("P"))
			{
				updQry.append(" AND	(passportNo IS NULL OR passportNo = '')	");
			}
			else if(otherDtl.equalsIgnoreCase("D"))
			{
				updQry.append(" AND	(drivingLicenseNo IS NULL OR drivingLicenseNo = '')	");
			}
			else if(otherDtl.equalsIgnoreCase("I"))
			{
				updQry.append(" AND	(nin IS NULL OR nin = '')	");
			}
			else if(otherDtl.equalsIgnoreCase("S"))
			{
				updQry.append(" AND	(sin IS NULL OR sin = '')	");
			}
			else if(otherDtl.equalsIgnoreCase("SSN"))
			{
				updQry.append(" AND	(ssn IS NULL OR ssn = '')	");
			}

			try
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)personalDetails.get(0));
			}
			catch(Throwable t)
			{
				Logger.log("Error in updatePersonalDetails", "RGUser.java", "RGUser", t, Logger.CRITICAL);
				updateResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in updatePersonalDetails", "RGUser.java", "RGUser", t, Logger.CRITICAL);
			updateResult = -1;
		}
		finally
		{
			updQry 		= null;
			params 		= null;
			paramTypes 	= null;
		}

		return updateResult;
	}
	
	public String getTodaysDate(String groupId)
	{
		ArrayList result 				= new ArrayList();		
		StringBuffer query 				= new StringBuffer();
		String date 					= "";
		
		query.append(" SELECT GETDATE() ");

		try
		{			
			result = repository.getRepositoryItems(query, groupId); 
			if(result != null && result.size()>0)
			{
				date = ((String[]) result.get(0))[0];
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTodaysDate", "RGUser.java", "RGUser", t, Logger.CRITICAL);
		}
		finally
		{
			 query         = null;
		}
		
		return date;
	}
	
	public ArrayList getHolidays(String countryCode, String groupId)
	{
		ArrayList result   = new ArrayList();
		StringBuffer query = new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT									");
		query.append("		CONVERT(VARCHAR, holidayDate, 126),	");
		query.append("		countryCode,						");
		query.append("		occasion,							");
		query.append("		holidayDay							");
		query.append(" FROM										");
		query.append("		Holiday								");
		query.append(" WHERE									");
		query.append("		countryCode = ?						");

		params.add(countryCode);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getHolidays", "RGUser.java", "RGUser", t, Logger.CRITICAL);
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;
		}
		return result;
	}
	
	public String getEncryptedPassword(String password, String keyString) 
	{
		String encryptedpass = null;
		keyString =  generateKey(keyString);

		try {
			SecretKeySpec key = new SecretKeySpec((keyString).getBytes("UTF-8"), "HmacSHA512");
			Mac mac = Mac.getInstance("HmacSHA512");
			mac.init(key);

			byte[] bytes = mac.doFinal(password.getBytes("ASCII"));

			StringBuffer hash = new StringBuffer();
			for (int i = 0; i < bytes.length; i++) {
				String hex = Integer.toHexString(0xFF & bytes[i]);
				if (hex.length() == 1) {
					hash.append('0');
				}
				hash.append(hex);
			}
			encryptedpass = hash.toString();
		} catch (UnsupportedEncodingException e) {
		} catch (InvalidKeyException e) {
		} catch (NoSuchAlgorithmException e) {
		}

		return encryptedpass;
	}

	public String generateKey(String usrId)
	{
		/* TODO: fix this stuff \u002a\u002f\u0053\u0074\u0072\u0069\u006e\u0067\u0020\u006b\u0065\u0079\u0020\u003d\u0020\u006e\u0075\u006c\u006c\u003b\u000a\u0009\u0009\u0053\u0074\u0072\u0069\u006e\u0067\u0020\u0061\u006c\u0070\u0068\u0061\u0062\u0065\u0074\u0020\u003d\u0020\u0022\u0046\u006b\u006a\u0063\u0076\u006b\u0046\u0044\u004f\u0064\u0022\u003b\u000a\u0009\u0020\u0020\u000a\u0009\u0009\u0066\u006f\u0072\u0028\u0069\u006e\u0074\u0020\u0069\u003d\u0030\u003b\u0020\u0069\u003c\u0075\u0073\u0072\u0049\u0064\u002e\u006c\u0065\u006e\u0067\u0074\u0068\u0028\u0029\u003b\u0069\u002b\u002b\u0029\u000a\u0009\u0009\u007b\u000a\u0009\u0009\u0009\u0069\u0066\u0028\u0069\u003d\u003d\u0031\u0020\u007c\u007c\u0020\u0069\u0020\u003d\u003d\u0020\u0033\u0020\u007c\u007c\u0020\u0069\u003d\u003d\u0035\u0020\u007c\u007c\u0020\u0069\u0020\u003d\u003d\u0020\u0037\u0020\u007c\u007c\u0020\u0069\u003d\u003d\u0039\u0029\u000a\u0009\u0009\u0009\u007b\u000a\u0009\u0009\u0009\u0009\u0063\u0068\u0061\u0072\u0020\u0063\u0020\u003d\u0020\u0061\u006c\u0070\u0068\u0061\u0062\u0065\u0074\u002e\u0063\u0068\u0061\u0072\u0041\u0074\u0028\u0069\u0029\u003b\u000a\u0009\u0009\u0009\u0009\u006b\u0065\u0079\u0020\u003d\u0020\u0072\u0065\u0070\u006c\u0061\u0063\u0065\u0043\u0068\u0061\u0072\u0041\u0074\u0028\u0075\u0073\u0072\u0049\u0064\u002c\u0020\u0069\u002c\u0020\u0063\u0029\u003b\u000a\u0009\u0009\u0009\u0009\u0075\u0073\u0072\u0049\u0064\u0020\u003d\u0020\u006b\u0065\u0079\u003b\u000a\u0009\u0009\u0009\u007d\u000a\u0009\u0009\u007d\u000a\u0009\u0009\u0072\u0065\u0074\u0075\u0072\u006e\u0020\u0075\u0073\u0072\u0049\u0064\u003b\u002f\u002a */
	}
	
	public String replaceCharAt(String s, int pos, char c) 
	{
		    return s.substring(0, pos) + c + s.substring(pos + 1);
	}
  
	public int updatePassword(String password, String userId, String groupId, String loginId)
	{
		ArrayList<Object> params					= new ArrayList<Object>();
		ArrayList<Integer> paramTypes				= new ArrayList<Integer>();
		StringBuffer updQry		                    = new StringBuffer();	
		int updateResult 							= -1;
	
		try
		{		
			updQry.append(" UPDATE UserMaster SET			");
			updQry.append("		password	= ?,			");
			updQry.append("		version 	= 1,			");
			updQry.append("		eventType 	= 'Pass Update'	");
			updQry.append("	WHERE 							");
			updQry.append("		userId	     = ?			");	
			updQry.append("	AND	groupId	     = ?			");	
			updQry.append("	AND	loginId	     = ?			");	
		
		
			params.add(getEncryptedPassword(password, userId));
			paramTypes.add(0);
			params.add(userId);
			paramTypes.add(0);
			params.add(groupId);
			paramTypes.add(0);
			params.add(loginId);
			paramTypes.add(0);			
		
			Logger.log("updatePassword update query "+updQry+" params "+params, "RGUser.java", "User", null, Logger.INFO);
			updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in updatePassword update", "RGUser.java", "User", t, Logger.CRITICAL);
			updateResult = -1;
		}
		finally
		{
			updQry	   = null;
			params     = null;
			paramTypes = null;
		}		
		return updateResult;
	}


	public UserInfo doLogin(String strUser, UserInfo userObj)
	{	
		doLogout(userObj);
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result				= new ArrayList();
		StringBuffer selQuery 			=  new StringBuffer();
		StringBuffer insQry 			= new StringBuffer();
		boolean loginResult				= false;
		
		try 
		{
			selQuery =  new StringBuffer();
			
			selQuery.append(" SELECT								");
			selQuery.append(" 	a.groupId,							");//0 	
			selQuery.append(" 	a.userId,							"); 
			selQuery.append(" 	a.roleId,							"); 
			selQuery.append(" 	b.roleName,							"); 
			selQuery.append(" 	b.roleType,							"); 
			selQuery.append(" 	a.loginId,							");	//5
			selQuery.append(" 	a.password,							"); 
			selQuery.append(" 	a.emailId,							"); 
			selQuery.append(" 	a.registrationDate,					"); 
			selQuery.append(" 	a.firstName,						"); 
			selQuery.append(" 	a.middleName,						"); //10
			selQuery.append(" 	a.lastName,							");	
			selQuery.append(" 	a.gender,           				"); 
			selQuery.append(" 	CONVERT(VARCHAR(10),a.dob,120),		"); 
			selQuery.append(" 	a.mobile,							"); 
			selQuery.append(" 	a.forceChangePassword,				"); //15
			selQuery.append(" 	a.isActive,							"); 
			selQuery.append(" 	a.isLocked,                			"); 
			selQuery.append(" 	c.groupName,                		"); //18
			selQuery.append(" 	a.version,                			"); //19
			selQuery.append(" 	a.BranchCode                		"); //20
			selQuery.append(" FROM									");
			selQuery.append(" 	UserMaster a,						");
			selQuery.append(" 	role_mst b,							");
			selQuery.append(" 	GroupMaster c						");
			selQuery.append(" WHERE									");
			selQuery.append("		a.roleId		= b.roleId		");
			selQuery.append(" AND	a.groupId		= c.groupId		");
			selQuery.append(" AND	a.groupId		= ?				");							
			selQuery.append(" AND	a.loginId		= ?				");
			//selQuery.append(" AND	a.password		= ?				");
			selQuery.append(" AND	a.isActive		= 'Y'			");
			selQuery.append(" AND	b.isActive		= 'Y'			");
			selQuery.append(" AND	c.isActive		= 'Y'			");
			
			params.add(userObj.getGroupId());
			paramTypes.add(0);
			params.add(strUser.toUpperCase());
			paramTypes.add(0);
			//params.add(encryptPassword(strPassword));
			//paramTypes.add(0);			
			
			//Logger.log("doLogin "+selQuery, "RGUser.java", "User", null, Logger.INFO);

			result = repository.getRepositoryItems(selQuery, params, paramTypes,userObj.getGroupId());

			if(result != null &&  result.size() > 0)
			{
				String [] data = (String[]) result.get(0);
				
				if(true) //checkUserPassword(strPassword, data[6], data[1], data[19]))
				{				
					loginResult	= true;
					//Logger.log("data "+data.toString(), "RGUser.java", "User", null, Logger.INFO);
	
					userObj.setGroupId(data[0]);
					userObj.setGroupName(data[18]);
					userObj.setUserId(data[1]);			
					userObj.setRoleId(data[2]);
	
					userObj.setRoleName(data[3]);
					userObj.setRoleType(data[4]);
	
					userObj.setLoginId(data[5]);
					
					userObj.setEmailId(data[7]);			
					userObj.setRegistrationDate(data[8]);
					userObj.setFirstName(data[9]);		
					userObj.setMiddleName(data[10]);		
					userObj.setLastName(data[11]);		
					userObj.setGender(data[12]);           	
					userObj.setDob(data[13]);  
					
					userObj.setMobile(data[14]);
	
					if(data[15].equals("Y"))
					{
						userObj.setForceChangePassword(true);	
					}
					else
					{
						userObj.setForceChangePassword(false);
					}
	
					userObj.setIsActive(data[16]);		
					userObj.setIsLocked(data[17]);                
					
					userObj.setIsLoggedIn(true);
					userObj.setIsRegistered(true);				
					userObj.setIsVerified(true);
					userObj.setBranchCode(data[20]);
	
					//add login time in login detail table
					int insertResult	= -1;
					insQry 				= new StringBuffer();
					params				= new ArrayList<Object>();
					paramTypes			= new ArrayList<Integer>();
					
					insQry.append(" INSERT INTO UserLoginDetails (		");
					insQry.append("		groupId,						");
					insQry.append("		userId,							");
					insQry.append("		loginId,						");
					//insQry.append("		password,						");
					insQry.append("		hostAddress,					");
					insQry.append("		loginTime,       				");
					insQry.append("		ulStatus,						");
					insQry.append("		webName,						");
					insQry.append("		userAgent,						");
					insQry.append("		accept,							");
					insQry.append("		acceptLanguage,  				");
					insQry.append("		acceptCharSet,   				");
					insQry.append("		acceptEncoding,  				");
					insQry.append("		connection,						");
					insQry.append("		host,							");
					insQry.append("		referer,						");
					insQry.append("		sessionId) VALUES (				");
					insQry.append(" ? ,			");
					insQry.append(" ? ,			");
					insQry.append(" ? ,			");
					//insQry.append(" ? ,			");
					insQry.append(" ? ,			");
					insQry.append(" GETDATE(),	");
					insQry.append(" 'A',		");	
					insQry.append(" ? ,			");
					insQry.append(" ? ,			");
					insQry.append(" ? ,			");
					insQry.append(" ? ,			");
					insQry.append(" ? ,			");
					insQry.append(" ? ,			");
					insQry.append(" ? ,			");
					insQry.append(" ? ,			");
					insQry.append(" ? ,			");
					insQry.append(" ? )			");	
					
					params.add(userObj.getGroupId());
					paramTypes.add(0);
					params.add(data[1]);
					paramTypes.add(0);
					params.add(data[5]);
					paramTypes.add(0);
					//params.add(data[6]);
					//paramTypes.add(0);
					params.add(userObj.getHostAddress());
					paramTypes.add(0);
					params.add(userObj.getWebName());
					paramTypes.add(0);
					params.add(userObj.getUserAgent());
					paramTypes.add(0);
					params.add(userObj.getAccept());
					paramTypes.add(0);
					params.add(userObj.getAcceptLanguage());
					paramTypes.add(0);
					params.add(userObj.getAcceptCharSet());
					paramTypes.add(0);
					params.add(userObj.getAcceptEncoding());
					paramTypes.add(0);
					params.add(userObj.getConnection());
					paramTypes.add(0);
					params.add(userObj.getHost());
					paramTypes.add(0);
					params.add(userObj.getReferer());
					paramTypes.add(0);
					params.add(userObj.getSessionId());
					paramTypes.add(0);
	
					try 
					{
						//Logger.log("UserLoginDetails : "+insQry.toString(), "RGUser.java", "User", null, Logger.INFO);
						insertResult = repository.retrieveIdentity(insQry, params, paramTypes,userObj.getGroupId());
	
						userObj.setLoginulId("" + insertResult);
					}
					catch (Throwable t) 
					{
						Logger.log("Error in doLogin for ading login dtl : ", "RGUser.java", "User", t, Logger.CRITICAL);
						insertResult = -1;
						userObj.setLoginulId("" + insertResult);
					}
					
					data = null;
					//end add of login detail table
				}
				else
				{
					loginResult	= false;					
				}
				
			} // end main if
			else
			{
				loginResult	= false;
			}
			
			if(!loginResult)
			{
				userObj.setIsLoggedIn(false);
				userObj.setIsRegistered(false);
				userObj.setIsVerified(false);
				userObj.setUserId(null);
				
				//add login time in login detail table
				int insertResult	= -1;
				insQry 				= new StringBuffer();
				params				= new ArrayList<Object>();
				paramTypes			= new ArrayList<Integer>();
				
				insQry.append(" INSERT INTO UserFailLoginAttempts (	");
				insQry.append("		groupId,						");
				insQry.append("		loginId,						");
				//insQry.append("		password,						");
				insQry.append("		hostAddress,					");
				insQry.append("		loginFailTime,     				");
				insQry.append("		webName,						");
				insQry.append("		userAgent,						");
				insQry.append("		accept,							");
				insQry.append("		acceptLanguage,  				");
				insQry.append("		acceptCharSet,   				");
				insQry.append("		acceptEncoding,  				");
				insQry.append("		connection,						");
				insQry.append("		host,							");
				insQry.append("		referer,						");
				insQry.append("		sessionId) VALUES (				");
				insQry.append(" ?,		");
				insQry.append(" ?,		");
				//insQry.append(" ?,		");
				insQry.append(" ?,		");
				insQry.append(" GETDATE(),							");
				insQry.append(" ?,		");
				insQry.append(" ?,		");
				insQry.append(" ?,		");
				insQry.append(" ?,		");
				insQry.append(" ?,		");
				insQry.append(" ?,		");
				insQry.append(" ?,		");
				insQry.append(" ?,		");
				insQry.append(" ?,		");
				insQry.append(" ?)		");
					
				params.add(userObj.getGroupId());
				paramTypes.add(0);
				params.add(strUser.toUpperCase());
				paramTypes.add(0);
				//params.add(encryptDBPassword(strPassword));
				//paramTypes.add(0);
				params.add(userObj.getHostAddress());
				paramTypes.add(0);
				params.add(userObj.getWebName());
				paramTypes.add(0);
				params.add(userObj.getUserAgent());
				paramTypes.add(0);
				params.add(userObj.getAccept());
				paramTypes.add(0);
				params.add(userObj.getAcceptLanguage());
				paramTypes.add(0);
				params.add(userObj.getAcceptCharSet());
				paramTypes.add(0);
				params.add(userObj.getAcceptEncoding());
				paramTypes.add(0);
				params.add(userObj.getConnection());
				paramTypes.add(0);
				params.add(userObj.getHost());
				paramTypes.add(0);
				params.add(userObj.getReferer());
				paramTypes.add(0);
				params.add(userObj.getSessionId());
				paramTypes.add(0);
				
				try 
				{
					Logger.log("UserFailLoginAttempts : params : "+params, "RGUser.java", "User", null, Logger.INFO);
					insertResult = repository.executeQuery(insQry, params, paramTypes,userObj.getGroupId());
				}
				catch (Throwable t) 
				{
					insertResult = -1;
					Logger.log("Error in doLogin for adding Login Fail Detail params : "+params, "RGUser.java", "User", t, Logger.CRITICAL);					
				}
				//end add of login Fail detail table
			}
		} // end try
		catch(Throwable t) {
			Logger.log("Exception  in Login ", "RGUser.java", "User", t, Logger.CRITICAL);
		}
		finally
		{
			params      = null;
			paramTypes  = null;
			result      = null;
			selQuery    = null;
			insQry      = null;
		}

		return userObj;
	} // end method
}