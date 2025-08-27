/*
 * @(#)GroupCustomerRiskLimit.java	24-April-2012
 *
 * Copyright 2012 Avenues. All Rights Reserved.
 * 
 * This software is the proprietary information of Avenues.
 * Use is subject to license terms.
 * 
 */
package com.api.remitGuru.component.domain;

import java.io.ByteArrayInputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import com.api.remitGuru.component.util.VerificationDataObj;
import com.api.remitGuru.component.environment.Constants;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.EventHandler;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGSequence;
import com.api.remitGuru.component.util.dao.SQLRepository;

/**
*  Class Name:			GroupCustomerRiskLimit

*  Class Description:	This class use to manage GroupCustomerRiskLimit details.

*  Methods List:         
  
    public int addGroupCustomerRiskLimitRules(ArrayList groupcontactInfo);
	
	public ArrayList getCheckerGroupCustRiskLimitRules(String groupId, String origCountry, String origCurrency, String sendMode,String programCode);
	
	public int modifyGroupCustChecker(ArrayList grpCtryCurrencyInfo);
	
	public ArrayList getGroupCustomerRiskLimitRules(ArrayList CustRiskData);

	public int modifyGroupCustomerRiskLimitRules(ArrayList grpCtryCurrencyInfo);
	
	public ArrayList tempCustomerVerificationData(String loginId,String userId,String groupId);
	
	public int deleteTempCustomerVerificationData(String loginId,String userId,String groupId);
	
	public int addCustomerVerificationData(VerificationDataObj verificationDataObj);
	
	public ArrayList getVerificationSenderDetails(String senderGroupId,String senderUserId,String senderLoginId);
	
	public ArrayList getKycDetails(String groupId,String loginId);
	
	public ArrayList getGroupCustomerRiskLimitRulesDetails(String strGroupId, String strloginId);
	
	public int groupCustomerRiskLimitRules(ArrayList grpCtryCurrencyInfo);
	
	public ArrayList getDataForRiskScore(String rgtn);
	
	public Map getRiskScoreDetails(String rgtn,String groupId);
	
	public ArrayList getLendProtectComments(String rgtn,String groupId);
	
	public int addLendProtectComments(ArrayList commentsData);
	
	public int addUploadDocumentData(ArrayList addData);
	
	public ArrayList getUploadDocumentData(String groupId,String userId,String loginId);
	
	public ArrayList alertLinkData(String strUserId,String strLoginId,String strGroupId);
	
	public int updateUploadDocumentData(ArrayList addData);
	
	public int addUserverificationRequest(ArrayList data);
	
	public int deleteTxnRiskScoreDetails(String rgtn);
	
	public ArrayList getTxnRiskScoreDetails(ArrayList riskScoreData);
	
	public ArrayList getNewReceiverCount(String rgtnList, String groupId);
	
	public ArrayList getNewTxnCount(String rgtnList, String groupId);

	public int logUploadDocumentData(ArrayList addData);
	
	public ArrayList getKYCCallData(String rgtn, String groupId);
	
	public int addUpdateKYCCallData(ArrayList kycCallData);
	
	public int insertUploadDocumentData(ArrayList uploadData);
	
	public ArrayList getKycDocDetails(ArrayList data);
	
	public int deleteRiskDocUploadReq(ArrayList DocUploadData);
	
	public int addBlackListedDetails(ArrayList blackListedData);
	
	public int checkBlackListedDetailsExists(ArrayList blackListedData);
	
	public ArrayList getBlackListData(ArrayList blackListedData);
	
	public int updateBlackListMaster(ArrayList blackListedData);
	
	public HashMap getRiskScoreValues(String rgtnList, String groupId);
	
	public HashMap getRiskScoreValuesLendProtect(String userIdList, String groupId);
	
	public HashMap getKYCDocUploadStatus(String userIdList, String groupId);
	
	public ArrayList getTransactionRiskLimits(ArrayList kycData);
	
	public ArrayList getTxnSenderReceiverDtls(ArrayList blacklistedData)

	public ArrayList getBlackListMatchDtls(ArrayList blacklistedData)
	
	public int addBlackListMatch(ArrayList blacklistedData)
	
	public boolean checkWithBlackListData(String strGroupId, String strRgtn)

	public ArrayList getBlackListDtls(ArrayList blacklistedData)
	
*  Method Description:	

*  List of JSPs associated with this class:	 secure/admin/addGroupCustomerRiskLimitAction.jsp

*  Version:				1.00, 24-April-2012

*  Author:				Shankar
*/

public class GroupCustomerRiskLimit implements Serializable{
	
	/**
	 * This represents a referance of DataAccessLayer class.
	 */

	SQLRepository repository;
	
	/**
	 *	Default no parameter constructor
	 */

	public GroupCustomerRiskLimit(){

		repository = new SQLRepository();
	}
	
	public int addGroupCustomerRiskLimitRules(ArrayList groupcontactInfo)
	{  
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;
		
		try
		{
			RGUser usr = new RGUser();
			String userId = usr.getUserId((String)groupcontactInfo.get(1), (String)groupcontactInfo.get(3));
			usr = null;
			
			RGSequence rgSeq = new RGSequence();
			String groupCustRiskLimitId = rgSeq.getNextGroupCustomerRiskLimit((String)groupcontactInfo.get(1));
			rgSeq = null;

			insQry.append("	 INSERT INTO GroupCustomerRiskLimitRules     "); 
			insQry.append("		   (groupCustRiskLimitId				 "); 
			insQry.append("		   ,groupId						         "); 
			insQry.append("		   ,userId						         "); 
			insQry.append("		   ,loginId								 "); 
			insQry.append("		   ,recordStatus						 "); 
			insQry.append("		   ,sendCountryCode					     "); 
			insQry.append("		   ,sendCurrencyCode				     "); 
			insQry.append("		   ,recvCountryCode					     "); 
			insQry.append("		   ,recvCurrencyCode					 "); 
			insQry.append("		   ,sendModeCode					     "); 
			insQry.append("		   ,programCode					         "); 
			insQry.append("		   ,roleId						         "); 
			insQry.append("		   ,minTxnLimit					         "); 
			insQry.append("		   ,maxTxnLimit					         "); 
			insQry.append("		   ,txnAmtDailyLimit					 "); 
			insQry.append("		   ,dailyTxnNoLimit					     "); 
			insQry.append("		   ,txnAmtWeeklyLimit					 "); 
			insQry.append("		   ,weeklyTxnNoLimit					 "); 
			insQry.append("		   ,txnAmtMonthlyLimit				     "); 
			insQry.append("		   ,MonthlyTxnNoLimit					 "); 
			insQry.append("		   ,txnAmtQuarterlyLimit				 "); 
			insQry.append("		   ,QuarterlyTxnNoLimit				     "); 
			insQry.append("		   ,txnAmtHalfyearlyLimit				 "); 
			insQry.append("		   ,halfyearlyTxnNoLimit				 "); 
			insQry.append("		   ,txnAmtAnnualLimit					 "); 
			insQry.append("		   ,annualTxnNoLimit					 "); 
			insQry.append("		   ,isRiskLimitApplicable				 "); 
			insQry.append("		   ,allowResetFlag					     "); 
			insQry.append("		   ,isActive						     "); 
			insQry.append("		   ,updatedBy						     "); 
			insQry.append("		   ,updatedDate					         "); 
			insQry.append("		   ,authorizedBy					     "); 
			insQry.append("		   ,authorizedDate)					     "); 
			insQry.append("	 VALUES								         "); 
			insQry.append("	   (?,							             "); //groupCustRiskLimitId
			insQry.append("	   ?,							             "); // groupid
			insQry.append("	   ?,							             "); // userid
			insQry.append("	   ?,							             "); // loginId
			insQry.append("	   ?,								         "); //4 recordStatus	
			insQry.append("	   ?,							             "); //sendCountryCode
			insQry.append("	   ?,							             "); //sendCurrencyCode
			insQry.append("	   ?,							             "); //recvCountryCode
			insQry.append("	   ?,							             "); //recvCurrencyCode
			insQry.append("	   ?,							             "); //sendModeCode
			insQry.append("	   ?,							             "); //programCode
			insQry.append("	   ?,								         "); //roleId
			insQry.append("	   ?,								         "); //minTxnLimit
			insQry.append("	   ?,									     "); //maxTxnLimit
			insQry.append("	   ?,								         "); //txnAmtDailyLimit
			insQry.append("	   ?,								         "); //dailyTxnNoLimit
			insQry.append("	   ?,							             "); //txnAmtWeeklyLimit
			insQry.append("	   ?,							             "); //weeklyTxnNoLimit
			insQry.append("	   ?,							             "); //txnAmtMonthlyLimit
			insQry.append("	   ?,							             "); //MonthlyTxnNoLimit
			insQry.append("	   ?,							             "); //txnAmtQuarterlyLimit
			insQry.append("	   ?,							             "); //QuarterlyTxnNoLimit
			insQry.append("	   ?,							             "); //txnAmtHalfyearlyLimit
			insQry.append("	   ?,							             "); //halfyearlyTxnNoLimit
			insQry.append("	   ?,						                 "); //txnAmtAnnualLimit
			insQry.append("	   ?,							             "); //annualTxnNoLimit
			insQry.append("	   ?,							             "); //isRiskLimitApplicable
			insQry.append("	   ?,							             "); //allowResetFlag
			insQry.append("	   ?,								         "); //isActive
			insQry.append("	   ?,								         "); //updatedBy
			insQry.append("	   GETDATE(),						         "); //updatedDate
			insQry.append("	   ?,								         "); //authorizedBy
			insQry.append("	   GETDATE()	)					         "); //authorizedDate
			
			
			params.add(groupCustRiskLimitId); //0 groupCustRiskLimitId
			paramTypes.add(0);
			params.add(((String)groupcontactInfo.get(1)).toUpperCase()); //1 groupid
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(2)); //2 userid
			paramTypes.add(0);
			params.add(((String)groupcontactInfo.get(3)).toUpperCase()); //3 loginId
			paramTypes.add(0);
			params.add("U"); //4 recordStatus	
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(4)); //5 sendCountryCode	
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(5)); //6 sendCurrencyCode  
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(8)); // 7 recvCountryCode  
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(9)); //8 recvCurrencyCode   
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(6)); //9 sendModeCode   
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(7)); // 10 programCode   
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(11));// 11 roleId           
			paramTypes.add(1);
			params.add((String)groupcontactInfo.get(12)); //12 minTxnLimit	
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(13));// 13 maxTxnLimit
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(14));  // 14 txnAmtDailyLimit
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(15));//15 dailyTxnNoLimit
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(16));// 16 txnAmtWeeklyLimit
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(17));// 17 weeklyTxnNoLimit
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(18));// 18 txnAmtMonthlyLimit
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(19)); //19 MonthlyTxnNoLimit
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(20)); //20 txnAmtQuarterlyLimit
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(21)); //21 QuarterlyTxnNoLimit
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(22));// 22 txnAmtHalfyearlyLimit
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(23));//23 halfyearlyTxnNoLimit
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(24));//24 txnAmtAnnualLimit
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(25));// 25 annualTxnNoLimit
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(26));//26 isRiskLimitApplicable  
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(27));//27 allowResetFlag   
			paramTypes.add(0);
			params.add("Y");//28 isActive
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(0));//29 updatedBy   
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(0));//30 authorizedBy   
			paramTypes.add(0);	

           // Logger.log("insQry " + insQry, "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", null, Logger.INFO);

			try 
			{				
				 insertResult = repository.executeQuery(insQry,params,paramTypes, (String)groupcontactInfo.get(1));	
			}
			catch (Throwable t) 
			{
				Logger.log("Error in addGroupCustomerRiskLimitRules()", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
				insertResult = -1;
			}		
		}
		catch(Throwable t)
		{
			Logger.log("Error in addGroupCustomerRiskLimitRules()", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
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

	public ArrayList getCheckerGroupCustRiskLimitRules(String groupId, String origCountry, String origCurrency, String sendMode, String programCode,String loginId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		

		query.append(" SELECT									");
		query.append(" 		 a.groupCustRiskLimitId,			");
		query.append("       a.groupId,							");
		query.append("       a.userId,							");
		query.append("       a.loginId,							");
		query.append("       a.recordStatus,					");
		query.append("       a.sendCountryCode,					");
		query.append("       a.sendCurrencyCode,				");
		query.append("       a.recvCountryCode,					");
		query.append("       a.recvCurrencyCode,				");
		query.append("       a.sendModeCode,					");
		query.append("       a.programCode,					    ");
		query.append("       a.roleId,							");
		query.append("       a.minTxnLimit,						");
		query.append("       a.maxTxnLimit,						");
		query.append("       a.txnAmtDailyLimit,				");
		query.append("       a.dailyTxnNoLimit,			        ");
		query.append("       a.txnAmtWeeklyLimit,				");
		query.append("       a.weeklyTxnNoLimit,				");
		query.append("       a.txnAmtMonthlyLimit,				");
		query.append("       a.MonthlyTxnNoLimit,				");
		query.append("       a.txnAmtQuarterlyLimit,			");
		query.append("       a.QuarterlyTxnNoLimit,				");
		query.append("       a.txnAmtHalfyearlyLimit,			");
		query.append("       a.halfyearlyTxnNoLimit,			");
		query.append("       a.txnAmtAnnualLimit,				");
		query.append("       a.annualTxnNoLimit,				");
		query.append("       a.isRiskLimitApplicable,			");
		query.append("       a.allowResetFlag,			        ");
		query.append("       a.isActive,			            ");
		query.append("       a.updatedBy,						");
		query.append("       a.updatedDate,						");
		query.append("       a.authorizedBy,					");
		query.append("       a.authorizedDate,					");
		query.append("       b.roleName,						");
		query.append("       b.roleType 						");
		query.append(" FROM 									");
		query.append(" 		GroupCustomerRiskLimitRules a,		");
		query.append(" 		role_mst b							");
		query.append(" WHERE 									");
		query.append(" 		a.roleId = b.roleId 				");
		query.append(" AND	a.groupId			= ?				");
		query.append(" AND	a.sendCountryCode	= ?				");
		query.append(" AND	a.sendCurrencyCode	= ?				");
		query.append(" AND	a.sendModeCode		= ?				");
		query.append(" AND	a.programCode		= ?				");
		query.append(" AND	a.loginId			= ?			    ");
		query.append(" ORDER BY a.groupCustRiskLimitId, a.recordStatus  ");

		params.add(groupId);
		paramTypes.add(0);
		params.add(origCountry);
		paramTypes.add(0);
		params.add(origCurrency);
		paramTypes.add(0);
		params.add(sendMode);
		paramTypes.add(0);
		params.add(programCode);
		paramTypes.add(0);
		params.add(loginId);
		paramTypes.add(0);

		try
		{
			//Logger.log("getGroupDetails"+query + " \n params : " +params , "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupCountryCurrencyList", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public int modifyGroupCustChecker(ArrayList grpCtryCurrencyInfo)
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer updQry		                     = new StringBuffer();
		StringBuffer delQry		                     = new StringBuffer();
		int insertResult		                     = -1;		

		try
		{
			for(int x=1; x < grpCtryCurrencyInfo.size(); x = x+3)
			{
				Logger.log("X : "+ x + " -     " + (String)grpCtryCurrencyInfo.get(x+1), "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", null, Logger.INFO);

				if(((String)grpCtryCurrencyInfo.get(x+2)).equals("N"))
				{
					delQry		= new StringBuffer();

					delQry.append(" DELETE FROM  GroupCustomerRiskLimitRules 	");
					delQry.append("	WHERE 								        ");
					delQry.append("		groupCustRiskLimitId  = ?               ");

					quries.add(delQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
			
					params.add((String)grpCtryCurrencyInfo.get(x+1));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					//Logger.log("Delete : "+ delQry.toString() +  "  \n  params : "  + params , "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", null, Logger.INFO);
				}
				else
				{
					delQry		= new StringBuffer();

					delQry.append(" DELETE FROM  GroupCustomerRiskLimitRules ");
					delQry.append("	WHERE 								     ");
					delQry.append("		groupCustRiskLimitId  = (SELECT groupCustRiskLimitId FROM GroupCustomerRiskLimitRules WHERE groupCustRiskLimitId  =  ?  AND recordStatus  = 'U' ) 		     ");
					delQry.append("	AND	recordStatus		= 'A'		     ");

					quries.add(delQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
			
					params.add((String)grpCtryCurrencyInfo.get(x+1));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					//Logger.log("Delete Unauthorised : "+ delQry.toString() +  "  \n  params : "  + params , "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", null, Logger.INFO);

					updQry		= new StringBuffer();

					updQry.append(" UPDATE  GroupCustomerRiskLimitRules SET	  ");
					updQry.append("		recordStatus		= 'A',		      ");
					updQry.append("		updatedBy			= ? ,		      ");
					updQry.append("		updatedDate			= GETDATE(),      ");
					updQry.append("		authorizedBy		= ? ,		      ");
					updQry.append("		authorizedDate		= GETDATE()       ");
					updQry.append("	WHERE 								      ");
					updQry.append("		groupCustRiskLimitId	= ?			  ");
					updQry.append("	AND	recordStatus		= 'U'		      ");

					quries.add(updQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
			
					params.add((String)grpCtryCurrencyInfo.get(0));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(0));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+1));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					//Logger.log("update to A : "+ updQry.toString() +  "  \n  params : "  + params , "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", null, Logger.INFO);
				}				
			}	

			try 
			{
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)grpCtryCurrencyInfo.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in modifyGroupCust", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyGroupCust", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
			insertResult = -1;
		}
		finally
		{
			delQry          = null;
			updQry          = null;
			quries	        = null;
			params          = null;
			paramTypes      = null;
			paramsList      = null;
			paramTypesList  = null;
		}

		return insertResult;
	}
	
	public ArrayList getGroupCustomerRiskLimitRules(ArrayList CustRiskData)
	{	
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();		

		query.append(" SELECT									    ");
		query.append(" 		 a.groupCustRiskLimitId,				");
		query.append("       a.groupId,							    ");
		query.append("       a.userId,							    ");
		query.append("       a.loginId,							    ");
		query.append("       a.recordStatus,					    ");
		query.append("       a.sendCountryCode,					    ");
		query.append("       a.sendCurrencyCode,				    ");
		query.append("       a.recvCountryCode,					    ");
		query.append("       a.recvCurrencyCode,				    ");
		query.append("       a.sendModeCode,					    ");
		query.append("       a.programCode,					        ");
		query.append("       a.roleId,							    ");
		query.append("       a.minTxnLimit,						    ");
		query.append("       a.maxTxnLimit,						    ");
		query.append("       a.txnAmtDailyLimit,				    ");
		query.append("       a.dailyTxnNoLimit,			            ");
		query.append("       a.txnAmtWeeklyLimit,				    ");
		query.append("       a.weeklyTxnNoLimit,				    ");
		query.append("       a.txnAmtMonthlyLimit,				    ");
		query.append("       a.MonthlyTxnNoLimit,				    ");
		query.append("       a.txnAmtQuarterlyLimit,			    ");
		query.append("       a.QuarterlyTxnNoLimit,				    ");
		query.append("       a.txnAmtHalfyearlyLimit,			    ");
		query.append("       a.halfyearlyTxnNoLimit,			    ");
		query.append("       a.txnAmtAnnualLimit,				    ");
		query.append("       a.annualTxnNoLimit,				    ");
		query.append("       a.isRiskLimitApplicable,			    ");
		query.append("       a.allowResetFlag,			            ");
		query.append("       a.updatedBy,						    ");
		query.append("       a.updatedDate,						    ");
		query.append("       a.authorizedBy,					    ");
		query.append("       a.authorizedDate,					    ");
		query.append("       a.isActive,					        ");
		query.append("       b.roleName,						    ");
		query.append("       b.roleType 						    ");
		query.append(" FROM 									    ");
		query.append(" 		GroupCustomerRiskLimitRules a,		    ");
		query.append(" 		role_mst b							    ");
		query.append(" WHERE 									    ");
		query.append(" 		a.roleId = b.roleId 				    ");
	    query.append(" AND	a.isActive			= 'Y'			    ");
		query.append(" AND	a.groupId			= ?				    ");
		query.append(" AND	a.sendCountryCode	= ?				    ");
		query.append(" AND	a.sendCurrencyCode	= ?				    ");
		query.append(" AND	a.sendModeCode		= ?				    ");
		query.append(" AND	a.programCode		= ?				    ");
		query.append(" AND	a.loginId			= ?				    ");
		query.append(" AND	a.recvCountryCode	= ?					");
		query.append(" AND	a.recvCurrencyCode	= ?					");
		query.append(" ORDER BY a.groupCustRiskLimitId, a.recordStatus  ");

		params.add(CustRiskData.get(0));
		paramTypes.add(0);
		params.add(CustRiskData.get(1));
		paramTypes.add(0);
		params.add(CustRiskData.get(2));
		paramTypes.add(0);
		params.add(CustRiskData.get(3));
		paramTypes.add(0);
		params.add(CustRiskData.get(4));
		paramTypes.add(0);
		params.add(CustRiskData.get(5));
		paramTypes.add(0);
		params.add(CustRiskData.get(6));
		paramTypes.add(0);
		params.add(CustRiskData.get(7));
		paramTypes.add(0);

		try
		{
			Logger.log("getGroupDetails"+query + " \n params : " +params , "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)CustRiskData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupCountryCurrencyList", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public int modifyGroupCustomerRiskLimitRules(ArrayList grpCtryCurrencyInfo)
	{    
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		StringBuffer updQry							 = new StringBuffer();
		StringBuffer insQry							 = new StringBuffer();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		int insertResult							 = -1;		

		try
		{
			for(int x=1; x < grpCtryCurrencyInfo.size(); x = x+22)
			{
				if(((String)grpCtryCurrencyInfo.get(x+4)).equals("A"))
				{
					insQry		= new StringBuffer();

					insQry.append(" INSERT INTO  GroupCustomerRiskLimitRules 	 ");
					insQry.append("			  (groupCustRiskLimitId, 	         ");
					insQry.append("		      groupId,					         ");
					insQry.append("		      userId,					         ");
					insQry.append("		      loginId,					         ");
					insQry.append("		      recordStatus,						 ");
					insQry.append("		      sendCountryCode,			         ");
					insQry.append("		      sendCurrencyCode,			         ");
					insQry.append("		      recvCountryCode,			         ");
					insQry.append("		      recvCurrencyCode,			         ");
					insQry.append("		      sendModeCode,				         ");
					insQry.append("		      programCode,						 ");
					insQry.append("		      roleId,					         ");
					insQry.append("		      minTxnLimit,						 ");
					insQry.append("		      maxTxnLimit,						 ");
					insQry.append("		      txnAmtDailyLimit,					 ");
					insQry.append("		      dailyTxnNoLimit,					 ");
					insQry.append("		      txnAmtWeeklyLimit,				 ");
					insQry.append("		      weeklyTxnNoLimit,					 ");
					insQry.append("		      txnAmtMonthlyLimit,				 ");
					insQry.append("		      monthlyTxnNoLimit,				 ");
					insQry.append("		      txnAmtQuarterlyLimit,				 ");
					insQry.append("		      quarterlyTxnNoLimit,				 ");
					insQry.append("		      txnAmtHalfyearlyLimit,			 ");
					insQry.append("		      halfyearlyTxnNoLimit,				 ");
					insQry.append("		      txnAmtAnnualLimit,				 ");
					insQry.append("		      annualTxnNoLimit,					 ");
					insQry.append("		      isRiskLimitApplicable,			 ");
					insQry.append("		      allowResetFlag,					 ");
					insQry.append("		      isActive,			                 ");
					insQry.append("		      updatedBy,						 ");
					insQry.append("		      updatedDate,				         ");
					insQry.append("		      authorizedBy,				         ");
					insQry.append("		      authorizedDate)			         ");
					insQry.append("		     (									 ");
					insQry.append("		SELECT 									 ");
					insQry.append("			  groupCustRiskLimitId, 	         ");
					insQry.append("		      groupId,					         ");
					insQry.append("		      userId,					         ");
					insQry.append("		      loginId,					         ");
					insQry.append("		      'U',								 ");
					insQry.append("		      sendCountryCode,			         ");
					insQry.append("		      sendCurrencyCode,			         ");
					insQry.append("		      recvCountryCode,			         ");
					insQry.append("		      recvCurrencyCode,			         ");
					insQry.append("		      sendModeCode,				         ");
					insQry.append("		      programCode,						 ");
					insQry.append("		      roleId,					         ");
					insQry.append("		      ?,								 ");
					insQry.append("		      ?,								 ");
					insQry.append("		      ?,								 ");
					insQry.append("		      ?,								 ");
					insQry.append("		      ?,								 ");
					insQry.append("		      ?,					             ");
					insQry.append("		      ?,								 ");
					insQry.append("		      ?,								 ");
					insQry.append("		      ?,								 ");
					insQry.append("		      ?,								 ");
					insQry.append("		      ?,								 ");
					insQry.append("		      ?,								 ");
					insQry.append("		      ?,								 ");
					insQry.append("		      ?,								 ");
					insQry.append("		      ?,								 ");
					insQry.append("		      ?,								 ");
					insQry.append("		      ?,			                     ");
					insQry.append("		      ?,						         ");
					insQry.append("		      GETDATE(),				         ");
					insQry.append("		      authorizedBy,				         ");
					insQry.append("		      authorizedDate			         ");
					insQry.append("		FROM							         ");
					insQry.append("			  GroupCustomerRiskLimitRules        ");
					insQry.append("		WHERE							         ");
			        insQry.append("		groupCustRiskLimitId	= ?	)	         ");

					quries.add(insQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					
					
					params.add((String)grpCtryCurrencyInfo.get(x+5));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+6));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+7));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+8));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+9));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+10));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+11));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+12));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+13));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+14));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+15));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+16));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+17));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+18));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+19));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+20));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+21));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(0));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+1));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					//Logger.log("CustomerRiskLimitRules : "+ insQry.toString() +  "  \n  params : "  + params , "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", null, Logger.INFO);
				}
				else
				{
					updQry		= new StringBuffer();

					updQry.append(" UPDATE  GroupCustomerRiskLimitRules SET	");
					updQry.append("		minTxnLimit			     = ? ,	    ");
					updQry.append("		maxTxnLimit				 = ? ,		");
					updQry.append("		txnAmtDailyLimit		 = ? ,		");
					updQry.append("		dailyTxnNoLimit          = ? ,		");
					updQry.append("		txnAmtWeeklyLimit		 = ? ,		");
					updQry.append("		weeklyTxnNoLimit	     = ? ,		");
					updQry.append("		txnAmtMonthlyLimit		 = ? ,		");
					updQry.append("		MonthlyTxnNoLimit		 = ? ,		");
					updQry.append("		txnAmtQuarterlyLimit	 = ? ,		");
					updQry.append("		QuarterlyTxnNoLimit		 = ? ,		");
					updQry.append("		txnAmtHalfyearlyLimit	 = ? ,		");
					updQry.append("		halfyearlyTxnNoLimit	 = ? ,		");
					updQry.append("		txnAmtAnnualLimit		 = ? ,		");
					updQry.append("		annualTxnNoLimit		 = ? ,		");
					updQry.append("		isRiskLimitApplicable	 = ? ,		");
					updQry.append("		allowResetFlag	         = ? ,		");
					updQry.append("		isActive			     = ?,       ");
					updQry.append("		updatedBy			     = ? ,		");
					updQry.append("		updatedDate			     = GETDATE() ");
					updQry.append("	  WHERE 								 ");
					updQry.append("		groupCustRiskLimitId	   = ?	     ");
					updQry.append("	AND	recordStatus		     = 'U'		 ");

					quries.add(updQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					
					params.add((String)grpCtryCurrencyInfo.get(x+5));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+6));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+7));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+8));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+9));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+10));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+11));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+12));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+13));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+14));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+15));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+16));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+17));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+18));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+19));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+20));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+21));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(0));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+1));
					paramTypes.add(0);

					paramsList.add(params);
					paramTypesList.add(paramTypes);

					//Logger.log("modifyGroupCustomerRiskLimitRules : "+ updQry.toString() +  "  \n  params : "  + params , "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", null, Logger.INFO);
				}
			}	

			try 
			{
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)grpCtryCurrencyInfo.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in modifyGroupCustomerRiskLimitRules", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyGroupCustomerRiskLimitRules", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
			insertResult = -1;
		}
		finally
		{
			insQry         = null;
			updQry         = null;
			quries	       = null;
			params         = null;
			paramTypes     = null;
			paramsList     = null;
			paramTypesList = null;
		}

		return insertResult;
	}

	// Search Sender table for Customer Details 
	public ArrayList getVerificationSenderDetails(String senderGroupId,String senderUserId,String senderLoginId)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		
		try
		{	
			selectQry.append("	SELECT									"); 
			selectQry.append("		 a.firstName ,						"); //0
			selectQry.append("		 a.middleName ,						"); //1
			selectQry.append("		 a.lastName ,						"); //2
			selectQry.append("		 a.emailId ,						"); //3  
			selectQry.append("		 a.telNo ,							"); //4  
			selectQry.append("		 a.mobile,							"); //5  
			selectQry.append("		 a.address1 ,						"); //6  
			selectQry.append("		 a.city ,							"); //7  
			selectQry.append("		 a.state ,							"); //8   
			selectQry.append("		 a.zip,								"); //9 
			
			selectQry.append("		 a.address2,						"); //10 
			selectQry.append("		 a.address3,						"); //11 
			selectQry.append("		 a.address4,						"); // 
			selectQry.append("		 a.address5,						"); // 
			selectQry.append("		 a.street,							"); // 
			selectQry.append("		 a.education,						"); //15 
			selectQry.append("		 a.industry,						"); // 
			selectQry.append("		 a.income,							"); // 
			
			selectQry.append("		 a.ssn,								"); // 18
			selectQry.append("		 a.nin,								"); // 19
			
			selectQry.append("		 a.passportNo,						"); //20 	
			selectQry.append("		 a.passportIssuePlace,				"); // 	
			selectQry.append("		 CONVERT(VARCHAR(10),a.passportExpiryDt,120),	"); // 	
			selectQry.append("		 a.nationality,						"); // 	23	
			selectQry.append("		 a.mrzLine2,						"); // 		
			selectQry.append("		 a.passportPersonalNo,				"); //25 	
			selectQry.append("		 a.drivingLicenseNo,				"); //26
			
			selectQry.append("		 a.sin,								"); //27
			selectQry.append("		 CONVERT(VARCHAR, b.dob, 106),		"); //28
			selectQry.append("		 a.uniqueIdentifierType,			"); //29
			selectQry.append("		 a.uniqueIdentifierValue			"); //30			
			selectQry.append(" FROM SENDER a,							");
			selectQry.append(" 		UserMaster b						");
			selectQry.append(" WHERE									");	
			selectQry.append(" a.groupId = b.groupId					");	
			selectQry.append(" AND a.userId = b.userId					");	
			selectQry.append(" AND a.loginId = b.loginId				");	
			selectQry.append(" AND		a.groupId = ?					");
			selectQry.append(" AND	    a.userId  = ?					");
			selectQry.append(" AND		a.loginId = ?					");

			params.add(senderGroupId);
			paramTypes.add(0);
			params.add(senderUserId);
			paramTypes.add(0);
			params.add(senderLoginId);
			paramTypes.add(0);
			
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,senderGroupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getSendereDetails() ", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);				
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in getSendereDetails() ", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
			
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}
		return result;
	}

	public ArrayList tempCustomerVerificationData(String loginId,String userId,String groupId)
	{
		StringBuffer insQry = new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList   tempData=new ArrayList ();
		try
		{
			insQry = new StringBuffer();
			insQry.append("	SELECT * FROM TEMP_UserVerificationDetails   ");
			insQry.append("   WHERE userId=? and loginId=? and groupId=? ");
			params.add(userId);
			paramTypes.add(0);
			params.add(loginId);
			paramTypes.add(0);
			params.add(groupId);
			paramTypes.add(0);
			
			try
			{
				tempData = repository.getRepositoryItems(insQry, params, paramTypes,groupId);
			}
			catch(Throwable t)
			{
				Logger.log("Error in tempCustomerVerificationData() in inner catch ", "GroupCustomerRiskLimit", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
			}
		}	
		catch(Throwable  t)
		{
			Logger.log("Error in tempCustomerVerificationData() in inner catch ", "GroupCustomerRiskLimit", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
		}
		finally
		{
			params         = null;
			paramTypes     = null;
			insQry         = null;
		}
		return tempData;
	}
	//if data is present in temp then only the below function will execute
	public int deleteTempCustomerVerificationData(String loginId,String userId,String groupId)
	{
		StringBuffer insQry = new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		int previousResult				= -1;
		try
		{
			insQry = new StringBuffer();
			insQry.append("	DELETE FROM TEMP_UserVerificationDetails     ");
			insQry.append("   WHERE userId=? and loginId=? and groupId=? ");
			
			params.add(userId);
			paramTypes.add(0);
			params.add(loginId);
			paramTypes.add(0);
			params.add(groupId);
			paramTypes.add(0);
			
			try
			{
				previousResult = repository.executeQuery(insQry, params, paramTypes,groupId);
			}
			catch(Throwable t)
			{
				Logger.log("Error in deleteTempCustomerVerificationData() in inner catch ", "GroupCustomerRiskLimit", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
			}
		}	
		catch(Throwable  t)
		{
			Logger.log("Error in deleteTempCustomerVerificationData() in inner catch ", "GroupCustomerRiskLimit", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
		}
		finally
		{
			params         = null;
			paramTypes     = null;
			insQry         = null;
		}
		return previousResult;
	}

	public int addCustomerVerificationData(VerificationDataObj verificationDataObj)
	{
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		StringBuffer insQry 						 = new StringBuffer();
		ArrayList quries							 = new ArrayList();
		ArrayList<Object> params				     = null;
		ArrayList<Integer> paramTypes			     = null;
		int insertResult							 = -1;

		try
		{
			insQry = new StringBuffer();
			insQry.append(" INSERT INTO UserVerificationDetails ");
			insQry.append("      (groupId,					   	");//0
			insQry.append("       userId,					   	");//1
			insQry.append("       loginId,					   	");//2
			insQry.append("       firstName,					");//3
			insQry.append("       lastName,					   	");//4
			insQry.append("       dob,							");//5
			insQry.append("       subPremise,				   	");//6
			insQry.append("       premise,					   	");//7
			insQry.append("       subStreet,				   	");//8
			insQry.append("       street,					   	");//9
			insQry.append("       subLocality,				   	");//10
			insQry.append("       locality,					   	");//11
			insQry.append("       postTown,					   	");//12
			insQry.append("       region,					   	");//13
			insQry.append("       pinCode,					   	");//14
			insQry.append("       state,					   	");//15
			insQry.append("       emailId,					   	");//16
			insQry.append("       passportNo,				   	");//17
			insQry.append("       passportIssuePlace,			");//18
			insQry.append("       passportExpiryDt,				");//19
			insQry.append("       nationality,				   	");//20
			insQry.append("       mrzLine2,					   	");//21
			insQry.append("       PassportPersonalNo,			");//22
			insQry.append("       drivingLicenseNo,				");//23
			insQry.append("       income,					   	");//24
			insQry.append("       martialStatus,				");//25
			insQry.append("       ssn,					        ");//26
			insQry.append("       dayTimePhone,				    ");//27
			insQry.append("       workTimePhone,				");//28
			insQry.append("       mobile,					    ");//29
			insQry.append("       profession,				    ");//30
			insQry.append("       nameOfOrganisation,			");//31
			insQry.append("       designation,				    ");//32
			insQry.append("       otherSourceOfIncome,			");//33
			insQry.append("       yearsInCurrentProfession,		");//34
			insQry.append("       houseHoldIncome,				");//35
			insQry.append("       amountOfOtherIncome,			");//36
			insQry.append("       receiver,					    ");//37
			insQry.append("       relationWithReceiver,			");//38
			insQry.append("       amountToSend,				    ");//39
			insQry.append("       purposeOfSending,				");//40
			insQry.append("       sendModeCode,				    ");//41
			insQry.append("       officeAddress1,				");//42
			insQry.append("       officeAddress2,				");//43
			insQry.append("       officeAddress3,				");//44
			insQry.append("       officeAddress4,				");//45
			insQry.append("       officeAddress5,				");//46
			insQry.append("       otherDetailsType,				");//47
			insQry.append("       otherDetailsValue,			");//48
			insQry.append("       countryCode,				    ");//49
			insQry.append("       uniqueIdentifierType,			");//50
			insQry.append("       uniqueIdentifierValue,		");//51
			insQry.append("       callingdate,					");//52
			insQry.append("       callingTime,				    ");//53
			insQry.append("       callingTime1,				    ");//54

			insQry.append("       senderCallingDate,			");//55
			insQry.append("       senderTimeFrom,				");//56
			insQry.append("       senderTimeFrom1,				");//57
			insQry.append("       senderTimeZone,				");//58

			insQry.append("       createdBy,				    ");//59
			insQry.append("       createdDate,				    ");//60
			insQry.append("       updatedBy,				    ");//61
			insQry.append("       updatedDate,					");//62
			insQry.append("       nin,							");//63
			insQry.append("       sin,							");//64
			insQry.append("       middleName) values(			");//64
			insQry.append("  ?,?,?,?,?,?,?,?,?,?,				");//ten ? per line
			insQry.append("  ?,?,?,?,?,?,?,?,?,?,				");
			insQry.append("  ?,?,?,?,?,?,?,?,?,?,				");
			insQry.append("  ?,?,?,?,?,?,?,?,?,?,				");
			insQry.append("  ?,?,?,?,?,?,?,?,?,?,				");
			insQry.append("  ?,?,?,?,?,?,?,?,?,?,GETDATE(),?,GETDATE(),?,?,?)	");


			quries.add(insQry.toString());

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add(verificationDataObj.getGroupId());//groupId
			paramTypes.add(0);
			params.add(verificationDataObj.getUserId());//userId
			paramTypes.add(0);
			params.add(verificationDataObj.getLoginId());//loginId
			paramTypes.add(0);
			params.add(verificationDataObj.getFirstName());//firstName
			paramTypes.add(0);
			params.add(verificationDataObj.getLastName());//lastName
			paramTypes.add(0);
			params.add(verificationDataObj.getDob());//dob
			paramTypes.add(0);
			params.add(verificationDataObj.getSubpremise());//subPremise
			paramTypes.add(0);
			params.add(verificationDataObj.getPremise());//premise
			paramTypes.add(0);
			params.add(verificationDataObj.getSubstreet());//subStreet
			paramTypes.add(0);
			params.add(verificationDataObj.getStreet());//street
			paramTypes.add(0);
			params.add(verificationDataObj.getSublocality());//subLocality
			paramTypes.add(0);
			params.add(verificationDataObj.getLocality());//locality
			paramTypes.add(0);
			params.add(verificationDataObj.getPostTown());//postTowm
			paramTypes.add(0);
			params.add(verificationDataObj.getRegion());//region
			paramTypes.add(0);
			params.add(verificationDataObj.getPincode());//pincode
			paramTypes.add(0);
			params.add(verificationDataObj.getState());//state
			paramTypes.add(0);
			params.add(verificationDataObj.getEmailId());//emailId
			paramTypes.add(0);
			params.add(verificationDataObj.getPassportNo());//passportNo
			paramTypes.add(0);
			params.add(verificationDataObj.getPassportIssuePlace());//passportIssuePlace
			paramTypes.add(0);
			params.add(verificationDataObj.getPassportExpiryDt());//passportExpiryDt
			paramTypes.add(0);
			params.add(verificationDataObj.getNationality());//nationality
			paramTypes.add(0);
			params.add(verificationDataObj.getMrzLine2());//mrzLine2
			paramTypes.add(0);
			params.add(verificationDataObj.getPassportPersonalNo());//PassportPersonalNo
			paramTypes.add(0);
			params.add(verificationDataObj.getDrivingLicenseNo());//drivingLicenseNo
			paramTypes.add(0);
			params.add(verificationDataObj.getIncome());//income
			paramTypes.add(0);
			params.add(verificationDataObj.getMaritalStatus());//maritalStatus
			paramTypes.add(0);
			params.add(verificationDataObj.getSsn());//ssn
			paramTypes.add(0);
			params.add(verificationDataObj.getDaytimePhone());//dayTimePhone
			paramTypes.add(0);
			params.add(verificationDataObj.getWorkTimePhone());//workTimePhone
			paramTypes.add(0);
			params.add(verificationDataObj.getMobile());//mobile
			paramTypes.add(0);
			params.add(verificationDataObj.getProfession());//profession
			paramTypes.add(0);
			params.add(verificationDataObj.getNameOfOrganisation());//nameOfOrganisation
			paramTypes.add(0);
			params.add(verificationDataObj.getDesignation());//designation
			paramTypes.add(0);
			params.add(verificationDataObj.getOtherSourceOfIncome());//otherSourceOfIncome
			paramTypes.add(0);
			params.add(verificationDataObj.getYearsInCurrentProfession());//yearsInCurrentProfession
			paramTypes.add(0);
			params.add(verificationDataObj.getHouseHoldIncome());//houseHoldIncome
			paramTypes.add(0);
			params.add(verificationDataObj.getAmountOfIncome());//amountOfOtherIncome
			paramTypes.add(0);
			params.add(verificationDataObj.getReciever());//receiver
			paramTypes.add(0);
			params.add(verificationDataObj.getRealtionWithReceiver());//relationWithReciver
			paramTypes.add(0);
			params.add(verificationDataObj.getAmountToSend());//amountToSend
			paramTypes.add(0);
			params.add(verificationDataObj.getPurposeOfSending());//purposeOfSending
			paramTypes.add(0);
			params.add(verificationDataObj.getSendModeCode());//sendModeCode
			paramTypes.add(0);
			params.add(verificationDataObj.getOfficeAddress1());//officeAddress1
			paramTypes.add(0);
			params.add(verificationDataObj.getOfficeAddress2());//officeAddress2
			paramTypes.add(0);
			params.add(verificationDataObj.getOfficeAddress3());//officeAddress3
			paramTypes.add(0);
			params.add(verificationDataObj.getOfficeAddress4());//officeAddress4
			paramTypes.add(0);
			params.add(verificationDataObj.getOfficeAddress5());//officeAddress5
			paramTypes.add(0);
			params.add(verificationDataObj.getOtherDetailsType());//otherDetailsType
			paramTypes.add(0);
			params.add(verificationDataObj.getOtherDetailsValue());//otherDetailsValue
			paramTypes.add(0);
			params.add(verificationDataObj.getCountryCode());//country
			paramTypes.add(0);
			params.add(verificationDataObj.getUniqueIdentifierType());//uniqueIdentifierType
			paramTypes.add(0);
			params.add(verificationDataObj.getUniqueIdentifierValue());//uniqueIdentifierValue
			paramTypes.add(0);
			params.add(verificationDataObj.getCallingdate());//callingDate
			paramTypes.add(0);
			params.add(verificationDataObj.getCallingTime());//callingTime
			paramTypes.add(0);
			params.add(verificationDataObj.getCallingTime1());//callingTime1
			paramTypes.add(0);

			params.add(verificationDataObj.getSenderCallingDate());//senderCallingDate
			paramTypes.add(0);
			params.add(verificationDataObj.getSenderTimeFrom());//senderTimeFrom
			paramTypes.add(0);
			params.add(verificationDataObj.getSenderTimeFrom1());//senderTimeFrom1
			paramTypes.add(0);
			params.add(verificationDataObj.getSenderTimeZone());//senderTimeZone
			paramTypes.add(0);

			params.add(verificationDataObj.getCreatedBy());//createdBy
			paramTypes.add(0);
			params.add(verificationDataObj.getUpdatedBy());//updatedBy
			paramTypes.add(0);
			params.add(verificationDataObj.getNin());//nin
			paramTypes.add(0);
			params.add(verificationDataObj.getSin());//sin
			paramTypes.add(0);
			params.add(verificationDataObj.getMiddleName());//middleName
			paramTypes.add(0);

			paramsList.add(params);
			paramTypesList.add(paramTypes);

			String otherDtl = verificationDataObj.getOtherDetails();

			if(!otherDtl.equals(""))
			{
				insQry = new StringBuffer();
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				insQry.append(" UPDATE Sender	SET		");

				if(otherDtl.equalsIgnoreCase("P"))
				{
					insQry.append("		passportNo	= ?, 			");
					insQry.append("		passportIssuePlace = ?, 	");
					insQry.append("		passportExpiryDt = ?, 		");
					insQry.append("		nationality = ?, 		");
					insQry.append("		mrzLine2 = ?, 		");
					insQry.append("		passportPersonalNo = ? 		");

					params.add(verificationDataObj.getPassportNo());//passportNo
					paramTypes.add(0);
					params.add(verificationDataObj.getPassportIssuePlace());//passportIssuePlace
					paramTypes.add(0);
					params.add(verificationDataObj.getPassportExpiryDt());//passportExpiryDt
					paramTypes.add(0);
					params.add(verificationDataObj.getNationality());//nationality
					paramTypes.add(0);
					params.add(verificationDataObj.getMrzLine2());//mrzLine2
					paramTypes.add(0);
					params.add(verificationDataObj.getPassportPersonalNo());//passportPersonalNo
					paramTypes.add(0);
				}
				else if(otherDtl.equalsIgnoreCase("D"))
				{
					insQry.append("		drivingLicenseNo	= ? 			");

					params.add(verificationDataObj.getDrivingLicenseNo());//drivingLicenseNo
					paramTypes.add(0);
				}
				else if(otherDtl.equalsIgnoreCase("I"))
				{
					insQry.append("		nin	= ? 			");

					params.add(verificationDataObj.getNin());//nin
					paramTypes.add(0);
				}
				else if(otherDtl.equalsIgnoreCase("S"))
				{
					insQry.append("		sin	= ? 			");

					params.add(verificationDataObj.getSin());//sin
					paramTypes.add(0);
				}
				else if(otherDtl.equalsIgnoreCase("SSN"))
				{
					insQry.append("		ssn	= ? 			");

					params.add(verificationDataObj.getSsn());//ssn
					paramTypes.add(0);
				}
				else if(otherDtl.equalsIgnoreCase("NRIC") || otherDtl.equalsIgnoreCase("TXNNO"))
				{
					insQry.append("		uniqueIdentifierType	= ?, 			");
					insQry.append("		uniqueIdentifierValue	= ? 			");

					params.add(verificationDataObj.getUniqueIdentifierType());//uniqueIdentifierType
					paramTypes.add(0);
					params.add(verificationDataObj.getUniqueIdentifierValue());//uniqueIdentifierValue
					paramTypes.add(0);
				}

				insQry.append("	WHERE					");
				insQry.append("		groupId		= ?		");
				insQry.append("	AND	userId		= ?		");
				insQry.append("	AND	loginId		= ?		");

				params.add(verificationDataObj.getGroupId());//groupId
				paramTypes.add(0);
				params.add(verificationDataObj.getUserId());//userId
				paramTypes.add(0);
				params.add(verificationDataObj.getLoginId());//loginId
				paramTypes.add(0);

				if(otherDtl.equalsIgnoreCase("P"))
				{
					insQry.append(" AND	(passportNo IS NULL OR passportNo = '')	");
				}
				else if(otherDtl.equalsIgnoreCase("D"))
				{
					insQry.append(" AND	(drivingLicenseNo IS NULL OR drivingLicenseNo = '')	");
				}
				else if(otherDtl.equalsIgnoreCase("I"))
				{
					insQry.append(" AND	(nin IS NULL OR nin = '')	");
				}
				else if(otherDtl.equalsIgnoreCase("S"))
				{
					insQry.append(" AND	(sin IS NULL OR sin = '')	");
				}
				else if(otherDtl.equalsIgnoreCase("SSN"))
				{
					insQry.append(" AND	(ssn IS NULL OR ssn = '')	");
				}
				/*else if(otherDtl.equalsIgnoreCase("NRIC") || otherDtl.equalsIgnoreCase("TXNNO"))
				{
					insQry.append(" AND	(uniqueIdentifierValue IS NULL OR uniqueIdentifierValue = '')	");
				}*/

				if(otherDtl.equals("P") || otherDtl.equals("D")  || otherDtl.equals("I")  || otherDtl.equals("S")  || otherDtl.equals("SSN") || otherDtl.equalsIgnoreCase("NRIC") || otherDtl.equalsIgnoreCase("TXNNO"))
				{
					quries.add(insQry.toString());

					paramsList.add(params);
					paramTypesList.add(paramTypes);
				}
			}

			if(!(verificationDataObj.getIsQuickReg()).equals(""))//isQuickReg
			{
				insQry = new StringBuffer();
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				insQry.append(" UPDATE Sender	SET		");
				insQry.append("		telNo	= ?, 		");
				insQry.append("		address1 = ?,		");
				insQry.append("		address2 = ?, 		");
				insQry.append("		address3 = ?, 		");
				insQry.append("		address4 = ?, 		");
				insQry.append("		address5 = ?, 		");
				insQry.append("		street = ?, 		");
				insQry.append("		city = ?, 			");
				insQry.append("		state = ?, 			");
				insQry.append("		zip = ?, 			");
				insQry.append("		regRecordStatus = ? 		");
				insQry.append("	WHERE					");
				insQry.append("		groupId		= ?		");
				insQry.append("	AND	userId		= ?		");
				insQry.append("	AND	loginId		= ?		");

				params.add(verificationDataObj.getDaytimePhone());//dayTimePhone
				paramTypes.add(0);
				params.add(verificationDataObj.getSubpremise());//subPremise
				paramTypes.add(0);
				params.add(verificationDataObj.getPremise());//premise
				paramTypes.add(0);
				params.add(verificationDataObj.getSubstreet());//subStreet
				paramTypes.add(0);
				params.add(verificationDataObj.getSublocality());//subLocality
				paramTypes.add(0);
				params.add(verificationDataObj.getLocality());//locality
				paramTypes.add(0);
				params.add(verificationDataObj.getStreet());//street
				paramTypes.add(0);
				params.add(verificationDataObj.getPostTown());//postTowm
				paramTypes.add(0);
				params.add(verificationDataObj.getState());//state
				paramTypes.add(0);
				params.add(verificationDataObj.getPincode());//pincode
				paramTypes.add(0);
				params.add(verificationDataObj.getRegRecordStatus());//regRecordStatus
				paramTypes.add(0);
				params.add(verificationDataObj.getGroupId());//groupId
				paramTypes.add(0);
				params.add(verificationDataObj.getUserId());//userId
				paramTypes.add(0);
				params.add(verificationDataObj.getLoginId());//loginId
				paramTypes.add(0);

				quries.add(insQry.toString());

				paramsList.add(params);
				paramTypesList.add(paramTypes);
			}

			if(!(verificationDataObj.getVerificationFormFlag()).equals("true"))
			{
				insQry = new StringBuffer();
				insQry.append(" UPDATE GroupCustomerRiskLimitRules	");
				insQry.append("	SET isActive = 'N'					");
				insQry.append(" WHERE							");
				insQry.append("		groupId				= ?		");
				insQry.append(" AND	loginId				= ?		");
				insQry.append(" AND	sendCountryCode		= ?		");
				insQry.append(" AND	sendCurrencyCode	= ?		");
				insQry.append(" AND	recvCountryCode		= ?		");
				insQry.append(" AND	recvCurrencyCode	= ?		");
				insQry.append(" AND	sendModeCode		= ?		");
				insQry.append(" AND	programCode			= ?		");
				insQry.append(" AND	roleId				= ?		");
				insQry.append(" AND	isActive			= 'Y'	");

				quries.add(insQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add(verificationDataObj.getGroupId());//groupId
				paramTypes.add(0);
				params.add(verificationDataObj.getLoginId());//loginId
				paramTypes.add(0);
				params.add(verificationDataObj.getSendCountryCode());//sendCountryCode
				paramTypes.add(0);
				params.add(verificationDataObj.getSendCurrencyCode());//sendCurrencyCode
				paramTypes.add(0);
				params.add(verificationDataObj.getRecvCountryCode());//recvCountryCode
				paramTypes.add(0);
				params.add(verificationDataObj.getRecvCurrencyCode());//recvCurrencyCode
				paramTypes.add(0);
				params.add(verificationDataObj.getSendModeCode());//sendModeCode
				paramTypes.add(0);
				params.add(verificationDataObj.getProgramCode());//programCode
				paramTypes.add(0);
				params.add(verificationDataObj.getRoleId());//roleId
				paramTypes.add(0);

				paramsList.add(params);
				paramTypesList.add(paramTypes);


				insQry = new StringBuffer();
				insQry.append(" INSERT INTO GroupCustomerRiskLimitRules (	");
				insQry.append(" 	groupCustRiskLimitId,		");
				insQry.append(" 	groupId,					");
				insQry.append(" 	userId,						");
				insQry.append(" 	loginId,					");
				insQry.append(" 	recordStatus,				");
				insQry.append(" 	sendCountryCode,			");
				insQry.append(" 	sendCurrencyCode,			");
				insQry.append(" 	recvCountryCode,			");
				insQry.append(" 	recvCurrencyCode,			");
				insQry.append(" 	sendModeCode,				");
				insQry.append(" 	programCode,				");
				insQry.append(" 	roleId,						");
				insQry.append(" 	minTxnLimit,				");
				insQry.append(" 	maxTxnLimit,				");
				insQry.append(" 	txnAmtDailyLimit,			");
				insQry.append(" 	dailyTxnNoLimit,			");
				insQry.append(" 	txnAmtWeeklyLimit,			");
				insQry.append(" 	weeklyTxnNoLimit,			");
				insQry.append(" 	txnAmtMonthlyLimit,			");
				insQry.append(" 	monthlyTxnNoLimit,			");
				insQry.append(" 	txnAmtQuarterlyLimit,		");
				insQry.append(" 	quarterlyTxnNoLimit,		");
				insQry.append(" 	txnAmtHalfyearlyLimit,		");
				insQry.append(" 	halfyearlyTxnNoLimit,		");
				insQry.append(" 	txnAmtAnnualLimit,			");
				insQry.append(" 	annualTxnNoLimit,			");
				insQry.append(" 	isRiskLimitApplicable,		");
				insQry.append(" 	allowResetFlag,				");
				insQry.append(" 	isActive,					");
				insQry.append(" 	updatedBy,					");
				insQry.append(" 	updatedDate					");
				insQry.append(" )								");
				insQry.append(" 	SELECT TOP 1 				");
				insQry.append(" 		groupCustRiskLimitId,	");
				insQry.append(" 		groupId,				");
				insQry.append(" 		userId,					");
				insQry.append(" 		loginId,				");
				insQry.append(" 		recordStatus,			");
				insQry.append(" 		sendCountryCode,		");
				insQry.append(" 		sendCurrencyCode,		");
				insQry.append(" 		recvCountryCode,		");
				insQry.append(" 		recvCurrencyCode,		");
				insQry.append(" 		sendModeCode,			");
				insQry.append(" 		programCode,			");
				insQry.append(" 		roleId,					");
				insQry.append(" 		minTxnLimit,			");
				insQry.append(" 		maxTxnLimit,			");
				insQry.append(" 		txnAmtDailyLimit,		");
				insQry.append(" 		dailyTxnNoLimit,		");
				insQry.append(" 		txnAmtWeeklyLimit,		");
				insQry.append(" 		weeklyTxnNoLimit,		");
				insQry.append(" 		txnAmtMonthlyLimit,		");
				insQry.append(" 		monthlyTxnNoLimit,		");
				insQry.append(" 		txnAmtQuarterlyLimit,	");
				insQry.append(" 		quarterlyTxnNoLimit,	");
				insQry.append(" 		txnAmtHalfyearlyLimit,	");
				insQry.append(" 		halfyearlyTxnNoLimit,	");
				insQry.append(" 		txnAmtAnnualLimit,		");
				insQry.append(" 		annualTxnNoLimit,		");
				insQry.append(" 		isRiskLimitApplicable,	");
				insQry.append(" 		allowResetFlag,			");
				insQry.append(" 		isActive,				");
				insQry.append(" 		updatedBy,				");
				insQry.append(" 		updatedDate FROM (		");
				insQry.append(" 			SELECT (SELECT ISNULL(MAX(groupCustRiskLimitId),0) +1 from  GroupCustomerRiskLimitRules) groupCustRiskLimitId, ");
				insQry.append(" 				groupId,				");
				insQry.append(" 				userId,					");
				insQry.append(" 				loginId,				");
				insQry.append(" 				'A' recordStatus,      	");
				insQry.append(" 				sendCountryCode,		");
				insQry.append(" 				sendCurrencyCode,		");
				insQry.append(" 				recvCountryCode,		");
				insQry.append(" 				recvCurrencyCode,		");
				insQry.append(" 				? sendModeCode,			");
				insQry.append(" 				? programCode,			");
				insQry.append(" 				roleId,					");
				insQry.append(" 				'1' minTxnLimit,		");
				insQry.append(" 				? maxTxnLimit,			");
				insQry.append(" 				txnAmtDailyLimit + pendingAmt + ? txnAmtDailyLimit,			");
				insQry.append(" 				dailyTxnNoLimit + pendingTxns + 1 dailyTxnNoLimit,			");
				insQry.append(" 				txnAmtWeeklyLimit + pendingAmt + ? txnAmtWeeklyLimit,		");
				insQry.append(" 				weeklyTxnNoLimit+ pendingTxns + 1 weeklyTxnNoLimit,			");
				insQry.append(" 				txnAmtMonthlyLimit+ pendingAmt + ? txnAmtMonthlyLimit,		");
				insQry.append(" 				monthlyTxnNoLimit+ pendingTxns + 1 monthlyTxnNoLimit,		");
				insQry.append(" 				txnAmtQuarterlyLimit+ pendingAmt + ? txnAmtQuarterlyLimit,	");
				insQry.append(" 				quarterlyTxnNoLimit+ pendingTxns + 1 quarterlyTxnNoLimit,	");
				insQry.append(" 				txnAmtHalfyearlyLimit+ pendingAmt + ? txnAmtHalfyearlyLimit,");
				insQry.append(" 				halfyearlyTxnNoLimit+ pendingTxns + 1 halfyearlyTxnNoLimit,	");
				insQry.append(" 				txnAmtAnnualLimit+ pendingAmt + ? txnAmtAnnualLimit,		");
				insQry.append(" 				annualTxnNoLimit+ pendingTxns + 1 annualTxnNoLimit,			");
				insQry.append(" 				'Y' isRiskLimitApplicable,	");
				insQry.append(" 				'Y' allowResetFlag,			");
				insQry.append(" 				'Y' isActive,				");
				insQry.append(" 				? updatedBy,				");
				insQry.append(" 				GETDATE() updatedDate,		");
				insQry.append(" 				loginId ordLoginId			");
				insQry.append(" 			FROM SenderTransactionDetails	");
				insQry.append(" 			WHERE							");
				insQry.append(" 				groupId = ?					");
				insQry.append(" 			AND	loginId = ?					");
				insQry.append(" 			AND	userId	= ?					");
				insQry.append(" 			AND	roleId	= ?					");
				insQry.append(" 			AND	sendCountryCode	 = ?		");
				insQry.append(" 			AND	sendCurrencyCode = ?		");
				insQry.append(" 			AND	recvCountryCode	 = ?		");
				insQry.append(" 			AND	recvCurrencyCode = ?		");
				insQry.append("												");
				insQry.append(" 			UNION							");
				insQry.append("												");
				insQry.append(" 			SELECT (SELECT ISNULL(MAX(groupCustRiskLimitId),0) +1 from  GroupCustomerRiskLimitRules) groupCustRiskLimitId,	");
				insQry.append(" 				? groupId,					");
				insQry.append(" 				? userId,					");
				insQry.append(" 				? loginId,					");
				insQry.append(" 				'A' recordStatus,			");
				insQry.append(" 				? sendCountryCode,			");
				insQry.append(" 				? sendCurrencyCode,			");
				insQry.append(" 				? recvCountryCode,			");
				insQry.append(" 				? recvCurrencyCode,			");
				insQry.append(" 				? sendModeCode,				");
				insQry.append(" 				? programCode,				");
				insQry.append(" 				? roleId,					");
				insQry.append(" 				'1' minTxnLimit,			");
				insQry.append(" 				? maxTxnLimit,				");
				insQry.append(" 				? txnAmtDailyLimit,			");
				insQry.append(" 				'1' dailyTxnNoLimit,		");
				insQry.append(" 				? txnAmtWeeklyLimit,		");
				insQry.append(" 				'1' weeklyTxnNoLimit,		");
				insQry.append(" 				? txnAmtMonthlyLimit,		");
				insQry.append(" 				'1' monthlyTxnNoLimit,		");
				insQry.append(" 				? txnAmtQuarterlyLimit,		");
				insQry.append(" 				'1' quarterlyTxnNoLimit,	");
				insQry.append(" 				? txnAmtHalfyearlyLimit,	");
				insQry.append(" 				'1' halfyearlyTxnNoLimit,	");
				insQry.append(" 				? txnAmtAnnualLimit,		");
				insQry.append(" 				'1' annualTxnNoLimit,		");
				insQry.append(" 				'Y' isRiskLimitApplicable,	");
				insQry.append(" 				'Y' allowResetFlag,			");
				insQry.append(" 				'Y' isActive,				");
				insQry.append(" 				? updatedBy,				");
				insQry.append(" 				GETDATE() updatedDate,		");
				insQry.append(" 				'XXXXXXXX' ordLoginId		");
				insQry.append(" 				) NewRecord 				");
				insQry.append(" 			ORDER BY ordLoginId				");

				quries.add(insQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add(verificationDataObj.getSendModeCode());//sendModeCode
				paramTypes.add(0);
				params.add(verificationDataObj.getProgramCode());//programCode
				paramTypes.add(0);
				params.add(verificationDataObj.getAmountToSend());//amountToSend
				paramTypes.add(0);
				params.add(verificationDataObj.getAmountToSend());//amountToSend
				paramTypes.add(0);
				params.add(verificationDataObj.getAmountToSend());//amountToSend
				paramTypes.add(0);
				params.add(verificationDataObj.getAmountToSend());//amountToSend
				paramTypes.add(0);
				params.add(verificationDataObj.getAmountToSend());//amountToSend
				paramTypes.add(0);
				params.add(verificationDataObj.getAmountToSend());//amountToSend
				paramTypes.add(0);
				params.add(verificationDataObj.getAmountToSend());//amountToSend
				paramTypes.add(0);
				params.add(verificationDataObj.getLoginId());//loginId
				paramTypes.add(0);
				params.add(verificationDataObj.getGroupId());//groupId
				paramTypes.add(0);
				params.add(verificationDataObj.getLoginId());//loginId
				paramTypes.add(0);
				params.add(verificationDataObj.getUserId());//userId
				paramTypes.add(0);
				params.add(verificationDataObj.getRoleId());//roleId
				paramTypes.add(0);
				params.add(verificationDataObj.getSendCountryCode());//sendCountryCode
				paramTypes.add(0);
				params.add(verificationDataObj.getSendCurrencyCode());//sendCurrencyCode
				paramTypes.add(0);
				params.add(verificationDataObj.getRecvCountryCode());//recvCountryCode
				paramTypes.add(0);
				params.add(verificationDataObj.getRecvCurrencyCode());//recvCurrencyCode
				paramTypes.add(0);

				params.add(verificationDataObj.getGroupId());//groupId
				paramTypes.add(0);
				params.add(verificationDataObj.getUserId());//userId
				paramTypes.add(0);
				params.add(verificationDataObj.getLoginId());//loginId
				paramTypes.add(0);
				params.add(verificationDataObj.getSendCountryCode());//sendCountryCode
				paramTypes.add(0);
				params.add(verificationDataObj.getSendCurrencyCode());//sendCurrencyCode
				paramTypes.add(0);
				params.add(verificationDataObj.getRecvCountryCode());//recvCountryCode
				paramTypes.add(0);
				params.add(verificationDataObj.getRecvCurrencyCode());//recvCurrencyCode
				paramTypes.add(0);
				params.add(verificationDataObj.getSendModeCode());//sendModeCode
				paramTypes.add(0);
				params.add(verificationDataObj.getProgramCode());//programCode
				paramTypes.add(0);
				params.add(verificationDataObj.getRoleId());//roleId
				paramTypes.add(0);
				params.add(verificationDataObj.getAmountToSend());//amountToSend
				paramTypes.add(0);
				params.add(verificationDataObj.getAmountToSend());//amountToSend
				paramTypes.add(0);
				params.add(verificationDataObj.getAmountToSend());//amountToSend
				paramTypes.add(0);
				params.add(verificationDataObj.getAmountToSend());//amountToSend
				paramTypes.add(0);
				params.add(verificationDataObj.getAmountToSend());//amountToSend
				paramTypes.add(0);
				params.add(verificationDataObj.getAmountToSend());//amountToSend
				paramTypes.add(0);
				params.add(verificationDataObj.getAmountToSend());//amountToSend
				paramTypes.add(0);
				params.add(verificationDataObj.getLoginId());//loginId
				paramTypes.add(0);

				paramsList.add(params);
				paramTypesList.add(paramTypes);
			}

			try
			{
				Logger.log(" addCustomerVerificationData :quries : "+quries + " params : " + paramsList, "GroupCustomerRiskLimit", "GroupCustomerRiskLimit", null, Logger.INFO);
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList,verificationDataObj.getGroupId());
			}
			catch (Throwable t)
			{
				Logger.log("Error in addCustomerVerificationData query outer try"+t, "GroupCustomerRiskLimit", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
				insertResult = -1;
			}
			finally
			{
				params         = null;
				paramTypes     = null;
				insQry         = null;
				quries         = null;
				paramsList     = null;
				paramTypesList = null;
			}
		}
		catch(Exception e)
		{
			insertResult = -1;
			Logger.log("Exception in  addCustomerVerificationData " + e, "GroupCustomerRiskLimit","GroupCustomerRiskLimit", e, Logger.CRITICAL);
		}
		finally
		{
			params         = null;
			paramTypes     = null;
			insQry         = null;
			quries         = null;
			paramsList     = null;
			paramTypesList = null;
		}

		return insertResult;
	}
	
	public ArrayList getKycDetails(String groupId,String loginId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	
		
		query.append(" SELECT									    ");
		query.append(" 		CONVERT(VARCHAR(19), callingDate, 120) callingDate,						    ");
		query.append(" 		callingTime,						    ");
		query.append(" 		callingTime1,						    ");
		query.append(" 		senderTimeZone,						    ");
		query.append(" 		CONVERT(VARCHAR(19), senderCallingDate, 120) senderCallingDate,				");
		query.append(" 		senderTimeFrom,						    ");
		query.append(" 		senderTimeFrom1,						");
		query.append(" 		createdDate								");
		query.append(" FROM 									    ");
		query.append(" 		UserVerificationDetails					");
		query.append(" WHERE 									    ");
		query.append(" 		groupId		=	?			 		    ");
		query.append(" AND	loginId		=	?						");
		//query.append(" AND	DATEDIFF(DAY,createdDate,GETDATE()) <= ?");
		query.append(" ORDER BY										");
		query.append("		createdDate DESC						");		
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(loginId);
		paramTypes.add(0);
		//params.add(Integer.parseInt(EnvProperties.getValue("CUSTOMER_RISK_LIMIT_VALID_DAYS")) * 2);
		//paramTypes.add(1);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getKycDetails", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public ArrayList getGroupCustomerRiskLimitRulesDetails(String strGroupId, String strloginId)
	{
		ArrayList<Object> params			= new ArrayList<Object>();
		ArrayList<Integer> paramTypes		= new ArrayList<Integer>();
		StringBuffer query					= new StringBuffer();
		ArrayList result					= new ArrayList();	
		
		query.append(" SELECT								");
		query.append("		groupCustRiskLimitId,			");//0
		query.append("		groupId,						");//1
		query.append("		userId,							");//2
		query.append("		loginId,						");//3
		query.append("		recordStatus,					");//4
		query.append("		sendCountryCode,				");//5
		query.append("		sendCurrencyCode,				");//6
		query.append("		recvCountryCode,				");//7
		query.append("		recvCurrencyCode,				");//8
		query.append("		sendModeCode,					");//9
		query.append("		programCode,					");//10
		query.append("		roleId,							");//11
		query.append("		minTxnLimit,					");//12
		query.append("		maxTxnLimit,					");//13
		query.append("		txnAmtDailyLimit,				");//14
		query.append("		dailyTxnNoLimit,				");//15
		query.append("		txnAmtWeeklyLimit,				");//16
		query.append("		weeklyTxnNoLimit,				");//17
		query.append("		txnAmtMonthlyLimit,				");//18
		query.append("		monthlyTxnNoLimit,				");//19
		query.append("		txnAmtQuarterlyLimit,			");//20
		query.append("		quarterlyTxnNoLimit,			");//21
		query.append("		txnAmtHalfyearlyLimit,			");//22
		query.append("		halfyearlyTxnNoLimit,			");//23
		query.append("		txnAmtAnnualLimit,				");//24
		query.append("		annualTxnNoLimit,				");//25
		query.append("		isRiskLimitApplicable,			");//26
		query.append("		allowResetFlag,					");//27
		query.append("		isActive,						");//28
		query.append("		updatedBy,						");//29
		query.append("		updatedDate,					");//30
		query.append("		authorizedBy,					");//31
		query.append("		authorizedDate					");//32
		query.append("	FROM								");
		query.append("		GroupCustomerRiskLimitRules		");
		query.append("	WHERE								");
		query.append("		 isActive		= 'Y'			");
		query.append("	AND	 recordStatus   = 'A'			");
		query.append("	AND  groupId = ?					");
		query.append("	AND  loginId = ?					");

		params.add(strGroupId);
		paramTypes.add(0);
		params.add(strloginId);
		paramTypes.add(0);
		

		try
		{
			//Logger.log("getGroupDetails"+query + " \n params : " +params , "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,strGroupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupCustomerRiskLimitRulesDetails", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public int groupCustomerRiskLimitRules(ArrayList grpCtryCurrencyInfo)
	{    
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		StringBuffer updQry							 = new StringBuffer();
		StringBuffer insQry							 = new StringBuffer();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		int insertResult							 = -1;		

		try
		{
			for(int x=2; x < grpCtryCurrencyInfo.size(); x = x+29)
			{
				if(((String)grpCtryCurrencyInfo.get(1)).equals("I"))
				{
					insQry		= new StringBuffer();

					insQry.append(" INSERT INTO  GroupCustomerRiskLimitRules ");
					insQry.append("     (groupCustRiskLimitId,             	");
					insQry.append("  	groupId,                          	");
					insQry.append("  	userId,                           	");
					insQry.append("  	loginId,                          	");
					insQry.append("  	recordStatus,                     	");
					insQry.append("  	roleId,                           	");
					insQry.append("  	sendCountryCode,                  	");
					insQry.append("  	sendCurrencyCode,                 	");
					insQry.append("  	recvCountryCode,                  	");
					insQry.append("  	recvCurrencyCode,                 	");
					insQry.append("  	sendModeCode,                     	");
					insQry.append("  	programCode,                      	");
					insQry.append("  	minTxnLimit,                      	");
					insQry.append("  	maxTxnLimit,                      	");
					insQry.append("  	txnAmtDailyLimit,                 	");
					insQry.append("  	dailyTxnNoLimit,                  	");
					insQry.append("  	txnAmtWeeklyLimit,                	");
					insQry.append("  	weeklyTxnNoLimit,                 	");
					insQry.append("  	txnAmtMonthlyLimit,               	");
					insQry.append("  	monthlyTxnNoLimit,                	");
					insQry.append("  	txnAmtQuarterlyLimit,             	");
					insQry.append("  	quarterlyTxnNoLimit,              	");
					insQry.append("  	txnAmtHalfyearlyLimit,            	");
					insQry.append("  	halfyearlyTxnNoLimit,             	");
					insQry.append("  	txnAmtAnnualLimit,                	");
					insQry.append("  	annualTxnNoLimit,                 	");
					insQry.append("  	isRiskLimitApplicable,            	");
					insQry.append("  	allowResetFlag,                   	");
					insQry.append("  	isActive,                         	");
					insQry.append("  	updatedBy,                        	");
					insQry.append("  	updatedDate,                      	");
					insQry.append("  	authorizedBy,                     	");
					insQry.append("  	authorizedDate)                   	");
					insQry.append("		VALUES 								");
					insQry.append("		( 									");
					insQry.append("		(SELECT ISNULL(MAX(groupCustRiskLimitId),0) +1 from  GroupCustomerRiskLimitRules), ");//groupCustRiskLimitId
					insQry.append("		      ?,							"); //groupId
					insQry.append("		      ?,							");//userId
					insQry.append("		      ?,							");//loginId
					insQry.append("		      'A',						    ");//recordStatus
					insQry.append("		      ?,						    ");//roleId
					insQry.append("		      ?,						    ");//sendCountryCode
					insQry.append("		      ?,							");//sendCurrencyCode
					insQry.append("		      ?,							");//recvCountryCode
					insQry.append("		      ?,							");//recvCurrencyCode
					insQry.append("		      ?,							");//sendModeCode
					insQry.append("		      ?,					        ");//programCode
					insQry.append("		      ?,						    ");//minTxnLimit
					insQry.append("		      ?,						    ");//maxTxnLimit
					insQry.append("		      ?,						    ");//txnAmtDailyLimit    
					insQry.append("		      ?,						    ");//dailyTxnNoLimit     
					insQry.append("		      ?,						    ");//txnAmtWeeklyLimit   
					insQry.append("		      ?,						    ");//weeklyTxnNoLimit    
					insQry.append("		      ?,						    ");//txnAmtMonthlyLimit   
					insQry.append("		      ?,						    ");//monthlyTxnNoLimit    
					insQry.append("		      ?,						    ");//txnAmtQuarterlyLimit 
					insQry.append("		      ?,						    ");//quarterlyTxnNoLimit  
					insQry.append("		      ?,						    ");//txnAmtHalfyearlyLimit
					insQry.append("		      ?,						    ");//halfyearlyTxnNoLimit 
					insQry.append("		      ?,						    ");//txnAmtAnnualLimit    
					insQry.append("		      ?,						    ");//annualTxnNoLimit     
					insQry.append("		      ?,						    ");//isRiskLimitApplicable
					insQry.append("		      ?,						    ");//allowResetFlag       
					insQry.append("		      ?,			                ");//isActive             
					insQry.append("		      ?,						    ");//updatedBy            
					insQry.append("		      GETDATE(),				    ");//updatedDate        
					insQry.append("		      ?,						    ");//authorizedBy         
					insQry.append("		      GETDATE()		)			    ");	//authorizedDate       
					

					quries.add(insQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					
					
					params.add((String)grpCtryCurrencyInfo.get(x));//groupId
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+2));//userId
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+3));//loginId
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+5));//roleId
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+6));//sendCountryCode
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+7));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+8));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+9));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+10));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+11));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+12));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+13));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+14));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+15));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+16));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+17));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+18));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+19));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+20));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+21));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+22));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+23));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+24));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+25));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+26));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+27));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+28));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+1));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(0));//authorizedBy
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					//Logger.log("groupCustomerRiskLimitRules : "+ insQry.toString() +  "  \n  params : "  + params , "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", null, Logger.INFO);
				}
				else
				{
					updQry		= new StringBuffer();

					updQry.append(" UPDATE  GroupCustomerRiskLimitRules SET	");
					updQry.append("		sendCountryCode			 = ? ,	    ");
					updQry.append("		sendCurrencyCode		 = ? ,	    ");
					updQry.append("		recvCountryCode			 = ? ,	    ");
					updQry.append("		recvCurrencyCode		 = ? ,	    ");
					updQry.append("		sendModeCode			 = ? ,	    ");
					updQry.append("		programCode			     = ? ,	    ");
					updQry.append("		roleId					 = ? ,		");
					updQry.append("		minTxnLimit			     = ? ,	    ");
					updQry.append("		maxTxnLimit				 = ? ,		");
					updQry.append("		txnAmtDailyLimit		 = ? ,		");
					updQry.append("		dailyTxnNoLimit          = ? ,		");
					updQry.append("		txnAmtWeeklyLimit		 = ? ,		");
					updQry.append("		weeklyTxnNoLimit	     = ? ,		");
					updQry.append("		txnAmtMonthlyLimit		 = ? ,		");
					updQry.append("		MonthlyTxnNoLimit		 = ? ,		");
					updQry.append("		txnAmtQuarterlyLimit	 = ? ,		");
					updQry.append("		QuarterlyTxnNoLimit		 = ? ,		");
					updQry.append("		txnAmtHalfyearlyLimit	 = ? ,		");
					updQry.append("		halfyearlyTxnNoLimit	 = ? ,		");
					updQry.append("		txnAmtAnnualLimit		 = ? ,		");
					updQry.append("		annualTxnNoLimit		 = ? ,		");
					updQry.append("		isRiskLimitApplicable	 = ? ,		");
					updQry.append("		allowResetFlag	         = ? ,		");
					updQry.append("		isActive			     = ?,       ");
					updQry.append("		updatedBy			     = ? ,		");
					updQry.append("		updatedDate			     = GETDATE() ");
					updQry.append("	  WHERE 								 ");
					updQry.append("		groupCustRiskLimitId	 = ?	     ");

					quries.add(updQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					
					
					params.add((String)grpCtryCurrencyInfo.get(x+6));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+7));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+8));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+9));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+10));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+11));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+5));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+12));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+13));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+14));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+15));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+16));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+17));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+18));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+19));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+20));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+21));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+22));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+23));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+24));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+25));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+26));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+27));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+28));//isActive
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(0));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+1));
					paramTypes.add(0);

					paramsList.add(params);
					paramTypesList.add(paramTypes);

					//Logger.log("update : "+ updQry.toString() +  "  \n  params : "  + params , "GroupCustomerRiskLimit.java", "GroupRisk", null, Logger.INFO);
				}
			}	

			try 
			{
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)grpCtryCurrencyInfo.get(2));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in groupCustomerRiskLimitRules", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in groupCustomerRiskLimitRules", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
			insertResult = -1;
		}
		finally
		{
			insQry         = null;
			updQry         = null;
			quries	       = null;
			params         = null;
			paramTypes     = null;
			paramsList     = null;
			paramTypesList = null;
		}

		return insertResult;
	}
	
	public ArrayList getDataForRiskScore(String rgtn, String groupId)
	{

		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();
				
		query.append(" SELECT																");
		query.append(" 		c.countryCode reg_country,										");//0
		query.append(" 		c.city reg_city,												");//1
		query.append(" 		c.state reg_state,												");//2
		query.append(" 		c.zip reg_zip,													");//3
		query.append(" 		a.rgtn, 														");//4
		query.append(" 		a.sendCountryCode txn_country,									");//5
		query.append(" 		a.bookingDate,													");//6
		query.append(" 		b.country_code txn_ip_country,									");//7
		query.append(" 		b.region txn_ip_state,											");//8
		query.append("		b.city txn_ip_city,												");//9
		query.append("		b.ipAddress txn_ip_address,										");//10
		query.append("		b.zipcode txn_ip_zip,											");//11
		query.append("		ba.isNegativeCountry txn_ip_negativeCountry,					");//12
		query.append("		c.firstName,													");//13
		query.append("		c.middleName,													");//14
		query.append("		c.lastName,														");//15
		query.append("		a.recvFirstName,												");//16
		query.append("		a.recvMiddleName,												");//17
		query.append("		a.recvLastName,													");//18
		query.append("		a.recvState,													");//19
		query.append("		a.recvBankName,													");//20
		query.append("		aa.bankId,														");//21
		query.append("		c.income,														");//22
		query.append("		a.sendAmount,													");//23
		query.append("		c.txnBounced,													");//24
		query.append("		c.txnBouncedCharges,											");//25
		query.append("		CONVERT(VARCHAR, d.dob, 105),								     ");//26
		query.append("		DATEDIFF(YEAR,d.dob,GETDATE()) Age,								");//27
		query.append("		c.passportNo,													");//28
		query.append("		c.ssn,															");//29
		query.append("		c.sin,															");//30
		query.append("		c.nin,															");//31
		query.append("		c.drivingLicenseNo,												");//32
		query.append("		c.groupId,														");//33
		query.append("		a.recvAccNumber,												");//34
		query.append("		d.gender,														");//35
		query.append("		c.mrzLine2,														");//36
		query.append("		CONVERT(VARCHAR, c.passportExpiryDt, 105),						");//37
		query.append("		c.userId,														");//38
		query.append("		c.loginId,														");//39
		query.append("		c.uniqueIdentifierType,											");//40
		query.append("		c.uniqueIdentifierValue,										");//41
		query.append("		a.txnRefNo,														");//42
		query.append("		c.mobile,														");//43
		query.append("		c.emailId														");//44
		query.append("   FROM																");
		query.append(" 		Transactions a													");
		query.append(" 		LEFT JOIN														");
		query.append(" 		(SELECT b.groupId , a.bankId , a.bankName   from bank a, GroupBanks b where a.bankId = b.bankId ) aa														");
		query.append(" 		ON aa.bankName = a.recvBankName and aa.groupId = a.sendGroupId, ");
		query.append(" 		TransactionTechnicalDetails  b									");
		query.append(" 		LEFT JOIN														");
		query.append(" 			(SELECT countryCode, isNegativeCountry  FROM country) ba	");
		query.append(" 				ON ba.countryCode = (CASE WHEN b.country_code = 'UK' THEN 'GB' ELSE b.country_code END) ,		");		
		query.append(" 		Sender c,														");
		query.append(" 		UserMaster d													");
		query.append(" WHERE																");
		query.append("		a.rgtn = b.rgtn													");
		query.append("		AND a.sendGroupId  = c.groupId									");
		query.append("		AND a.sendLoginId = c.loginId									");
		query.append("		AND a.sendUserId = c.userId										");
		query.append("		AND c.groupId   = d.groupId										");
		query.append("		AND c.loginId  = d.loginId										");
		query.append("		AND c.userId  = d.userId										");
		query.append(" 		AND a. rgtn		=	?											");
				
		params.add(rgtn);
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRiskScoreDetails 1", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public ArrayList senderAccCheck(String rgtn,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();
		
		query.append(" SELECT	c.accountNo													");     		
		query.append(" FROM	Transactions a ,TransactionStatusDetails b, TxnAchDtls c		");     
		query.append(" WHERE	c.accountNo IN (											");     
		query.append(" SELECT	e.accountNo  FROM Transactions d, TxnAchDtls e				");     
		query.append(" WHERE	d.rgtn = e.rgtn AND d.rgtn  =  ?   GROUP BY e.accountNo  )	");     
		query.append(" AND		a.rgtn=b.rgtn    AND	a.rgtn = c.rgtn						");     
		query.append(" AND		b.statusCode  IN (152,122,201,202,203,403)					");     
		query.append(" AND		b.recordStatus = 'A'										");     
		query.append(" AND		a.sendGroupId= ?											");     
		query.append(" AND 	a.sendUserId = ( SELECT sendUserId								");     
		query.append(" FROM Transactions													");		
		query.append(" WHERE	rgtn  =  ?		 )											");     

		params.add(rgtn);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);
		params.add(rgtn);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in recieverNickNameCheck", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
		}
		
		return result;
	}

	public ArrayList recieverNickNameCheck(String rgtn,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();
		
		query.append(" SELECT	a.recvNickName + '~' + a.receiveModeCode + '~' + a.recvAccNumber+ '~' +a.recvMicr					");     		
		query.append(" FROM	Transactions a ,TransactionStatusDetails b																");     
		query.append(" WHERE	recvNickName + '~' + receiveModeCode + '~' + recvAccNumber+ '~' +recvMicr IN (						");     
		query.append(" SELECT	 recvNickName + '~' + receiveModeCode + '~' + recvAccNumber+ '~' +recvMicr  FROM Transactions		");     
		query.append(" WHERE	rgtn  =  ?   GROUP BY recvNickName , receiveModeCode, recvAccNumber , recvMicr   )					");     
		query.append(" AND		a.rgtn=b.rgtn    and																				");     
		query.append("		b.statusCode  IN (152,122,201,202,203,403)																	");     
		query.append(" AND		b.recordStatus = 'A'																				");     
		query.append(" AND		a.sendGroupId= ?																					");     
		query.append(" AND 	a.sendUserId = ( SELECT sendUserId																		");     
		query.append(" FROM Transactions																							");		
		query.append(" WHERE	rgtn  =  ?		 )																					");     

		params.add(rgtn);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);
		params.add(rgtn);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in recieverNickNameCheck", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
		}
		
		return result;
	}
	
	public ArrayList newCorridorCheck(String rgtn, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();
		
		query.append(" SELECT a.sendCountryCode from transactions a where a.sendCountryCode NOT IN (SELECT sendCountryCode FROM Transactions g ,TransactionStatusDetails h WHERE");
		query.append(" a.sendUserId = g.sendUserId AND a.sendGroupId = g.sendGroupId AND g.rgtn = h.rgtn AND h.statusCode IN "); 
		query.append(" (152,122,201,202,203,403) AND h.recordStatus = 'A' GROUP BY sendCountryCode)");		
		query.append(" and a.rgtn = ? ");

		params.add(rgtn);
		paramTypes.add(0);		

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in newCorridorCheck", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
		}
		
		return result;
	}

	public Map getRiskScoreDetails(String rgtn, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	
		ArrayList result11              = new ArrayList();
		ArrayList result12				= new ArrayList();
		ArrayList newCorridor			= new ArrayList();
				
		Map<String,String> treeMap = new TreeMap<String,String>();
		//String nonp2p = ",LTD,SOL,COMP,LIMIT,TRUST,PVT,INDIA,INTERNATIONAL,INC,SYTHETICS,GRAPHIC,SOCIETY,FOUNDATION,INVESTMENT,HOSPITAL,CREATOR,";
		String nonp2p = EnvProperties.getValue("NONINDIVIDUAL_ENTITIES")!=null ? EnvProperties.getValue("NONINDIVIDUAL_ENTITIES") : "";

		try
		{
			result = getDataForRiskScore(rgtn,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getDataForRiskScore", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
		}				
		
		if(result!=null && result.size() > 0)
		{
			String [] columnValues	= (String [])result.get(0);
			//if IPADDRESSCOUNTRYCODE in negative country list then 1 else 0
			if(columnValues[12]!=null && columnValues[12].equals("N"))
				treeMap.put("IPHIGHRISK", "0");
			else
				treeMap.put("IPHIGHRISK", "1");

			//if IPADDRESSCOUNTRYCODE <> ORIGCOUNTRY then 1 else 0
			if(columnValues[7]!=null && columnValues[7].equalsIgnoreCase("UK"))
				columnValues[7] = "GB";
			
			if(columnValues[5]!=null && columnValues[5].equalsIgnoreCase(columnValues[7]))
				treeMap.put("IPMISMATCH", "0");
			else
				treeMap.put("IPMISMATCH", "1");

			//if ORIGCOUNTRY <> COUNTRY (while REG) then 1 else 0
			if(columnValues[0].equalsIgnoreCase(columnValues[5]))
				treeMap.put("COUNTRY", "0");
			else
				treeMap.put("COUNTRY", "1");
			

			//if FIRSTNAME=RECVFIRSTNAME & LASTNAME=RECVLASTNAME (SELF) then 0 else 1
			if(((columnValues[13].equalsIgnoreCase(columnValues[16])) && (columnValues[15].equalsIgnoreCase(columnValues[18]))) || ((columnValues[13].equalsIgnoreCase(columnValues[18])) && (columnValues[15].equalsIgnoreCase(columnValues[16]))))
				treeMap.put("RELATIONSHIP", "0");
			else
				treeMap.put("RELATIONSHIP", "1");
		
			//if AGE < 18 or AGE > 58 then 1 else 0
			if((Integer.parseInt(columnValues[27]) < 18 ) || (Integer.parseInt(columnValues[27]) > 58) )
				treeMap.put("AGELIMIT", "1");
			else
				treeMap.put("AGELIMIT", "0");

			//if RECVSTATE in (High Risk States) then 1 else 0
			//if(columnValues[19].equalsIgnoreCase("BIHAR")) // modify this later
			//	treeMap.put("RECVSTATE", "1");
			//else
				treeMap.put("RECVSTATE", "0");

			//if RECVBANK not in (Same Bank) then 1 else 0
			//modify this later	INDUSIND BANK LTD~Feb-15  //  Feb-15~KOTAK MAHINDRA BANK //  Oct-16~AXIS BANK
			//if(columnValues[20].equalsIgnoreCase("KOTAK MAHINDRA BANK") || columnValues[20].equalsIgnoreCase("ING VYSYA BANK LTD"))
			if((columnValues[33].equals("RG") && columnValues[20].equalsIgnoreCase("AXIS BANK")) || (columnValues[33].equals("YR") && columnValues[20].equalsIgnoreCase("YES BANK LTD"))  || (columnValues[33].equals("RXM") && columnValues[20].equalsIgnoreCase("AXIS BANK")))
				treeMap.put("RECVBANK", "0");
			else
				treeMap.put("RECVBANK", "1");

			//if SENDORGAMOUNT > 0.3 * ANNUALINCOME then 1 else 0
			/*if(columnValues[22]!= null && (!columnValues[22].equals("")))
			{
				if((Double.parseDouble(columnValues[23])) > (0.3 * (Double.parseDouble(columnValues[22]))))
					treeMap.put("INCOME", "1");
				else
					treeMap.put("INCOME", "0");
			}
			else
			{*/
				treeMap.put("INCOME", "0");
			//}

			//if receiver a NON P2P then 1 else 0
				//RECVFIRSTNAME or RECVLASTNAME contains (LTD, SOL, COMP, LIMIT, TRUST, PVT, INDIA, INTERNATIONAL, INC, SYTHETICS, GRAPHIC, SOCIETY, FOUNDATION, INVESTMENT, HOSPITAL, CREATOR)	 	 	 
			boolean flag = false; 
			try
			{				
				String receiverData = ((columnValues[16]+" "+columnValues[18]).toUpperCase()).replaceAll("\\s+", " ");
				String[] nonp2pStr2 = nonp2p.split(",");
				String [] reciverStr3 = receiverData.split(" ");
				
				for(int i=0;i<nonp2pStr2.length;i++)
				{
					for(int j=0;j<reciverStr3.length;j++)
					{
						if(!flag)
						{
							if((reciverStr3[j].indexOf(nonp2pStr2[i]) != -1)) 
							{
								treeMap.put("NONINDIVIDUAL", "1");
								flag = true;
								break;
							}
						}
					}
				}
				if(!flag)
				{
					treeMap.put("NONINDIVIDUAL", "0");
				}
			}
			catch(Exception t)
			{
				Logger.log("Error in NONINDIVIDUAL", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
				treeMap.put("NONINDIVIDUAL", "0");
			}
			
			flag = false; 
			try
			{
				String senderData = ((columnValues[13]+" "+(columnValues[14]==null?"":columnValues[14])+" "+columnValues[15]).toUpperCase()).replaceAll("\\s+", " ");
				String[] nonp2pStr3 = nonp2p.split(",");
				String [] senderStr3 = senderData.split(" ");
				for(int i=0;i<nonp2pStr3.length;i++)
				{
					for(int j=0;j<senderStr3.length;j++)
					{
						if(!flag)
						{
							if((senderStr3[j].indexOf(nonp2pStr3[i]) != -1)) 
							{
								treeMap.put("REMITNONINDIVIDUAL", "1");
								flag = true;
								break;
							}
						}
					}
				}
				if(!flag)
				{
					treeMap.put("REMITNONINDIVIDUAL", "0");
				}
			}
			catch(Exception t)
			{
				Logger.log("Error in REMITNONINDIVIDUAL", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
				treeMap.put("REMITNONINDIVIDUAL", "0");
			}

			//if 0001 TXN then 1 else 0
			if(columnValues[4].substring(columnValues[4].length()-4,columnValues[4].length()).equals("0001"))
				treeMap.put("NEWTXN", "1");
			else
				treeMap.put("NEWTXN", "0");

			//if any Previous Txn is Bounced then 1 else 0
			if(columnValues[24].equals("0"))
				treeMap.put("BOUNCE", "0");
			else
				treeMap.put("BOUNCE", "1");

			//POBOX		if SENDER address contains PO BOX then 1 else 0	

			//if IPZIPCODE <> Reg ZIPCODE then 1 else 0
			if(columnValues[3]!=null && columnValues[3].equalsIgnoreCase(columnValues[11]))
				treeMap.put("ZIPCODE", "0");
			else
				treeMap.put("ZIPCODE", "1");
			
			// NEXT QUERY

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			query       = new StringBuffer();

			query.append(" SELECT DISTINCT	TOP 1																		");
			query.append("	(SELECT COUNT(userId) FROM Sender WHERE passportNo = ? AND  groupId = ?) as passportNo,		");		
			query.append("	(SELECT COUNT(userId) FROM Sender WHERE ssn = ? AND  groupId = ?) as ssn,					");		
			query.append("	(SELECT COUNT(userId) FROM Sender WHERE sin = ? AND  groupId = ?) as sin,					");		
			query.append("	(SELECT COUNT(userId) FROM Sender WHERE nin = ? AND  groupId = ?) as nin,					");		
			query.append("	(SELECT COUNT(userId) FROM Sender WHERE drivingLicenseNo = ? AND  groupId = ?) as drivingLicenseNo,	");	
			query.append("	(SELECT COUNT(userId) FROM Sender WHERE mrzLine2 = ? AND  groupId = ?) as mrzLine2,	");		
			query.append("	(SELECT COUNT(userId) FROM Sender WHERE uniqueIdentifierValue = ? AND  groupId = ?) as uniqueIdentifierValue,	");		
			query.append("	(SELECT COUNT(userId) FROM UserMaster WHERE ((((firstName = ? AND lastName = ?) OR (firstName = ? AND lastName = ?)) AND CONVERT(VARCHAR(10), dob, 105) = ?) OR mobile = ? OR emailId = ?) AND  groupId = ?) as udMatch,	");
			query.append("	? as passportValueNo,		");//
			query.append("	? as ssnValueNo,			");
			query.append("	? as sinValueNo,			");
			query.append("	? as ninValueNo,			");
			query.append("	? as drivingLicenseNoValueNo,	");
			query.append("	? as mrzLine2ValueNo,		");
			query.append("	? as uniqueIdentifierValue,	");
			query.append("	? as udMatchValue			");
			query.append(" FROM Sender				");
			query.append(" WHERE groupId = ?		");

			params.add((columnValues[28] == null || columnValues[28].equals("") || columnValues[28].equals("UPLOAD")) ? "NA" : columnValues[28] );//passportNo
			paramTypes.add(0);
			params.add(columnValues[33]);//group id
			paramTypes.add(0);
			params.add((columnValues[29] == null || columnValues[29].equals("")) ? "NA" : columnValues[29] );//ssn
			paramTypes.add(0);
			params.add(columnValues[33]);//group id
			paramTypes.add(0);
			params.add((columnValues[30] == null || columnValues[30].equals("")) ? "NA" : columnValues[30] );//sin
			paramTypes.add(0);
			params.add(columnValues[33]);//group id
			paramTypes.add(0);
			params.add((columnValues[31] == null || columnValues[31].equals("")) ? "NA" : columnValues[31] );//nin
			paramTypes.add(0);
			params.add(columnValues[33]);//group id
			paramTypes.add(0);
			params.add((columnValues[32] == null || columnValues[32].equals("")) ? "NA" : columnValues[32] );//drivingLicenseNo
			paramTypes.add(0);
			params.add(columnValues[33]);//group id
			paramTypes.add(0);
			params.add((columnValues[36] == null || columnValues[36].equals("")) ? "NA" : columnValues[36] );//mrzLine2
			paramTypes.add(0);
			params.add(columnValues[33]);//group id
			paramTypes.add(0);
			params.add((columnValues[41] == null || columnValues[41].equals("")) ? "NA" : columnValues[41] );//uniqueIdentifierValue
			paramTypes.add(0);
			params.add(columnValues[33]);//group id
			paramTypes.add(0);
			
			params.add((columnValues[13] == null || columnValues[13].equals("")) ? "NA" : columnValues[13] );//firstName
			paramTypes.add(0);
			params.add((columnValues[15] == null || columnValues[15].equals("")) ? "NA" : columnValues[15] );//lastName
			paramTypes.add(0);
			params.add((columnValues[15] == null || columnValues[15].equals("")) ? "NA" : columnValues[15] );//lastName
			paramTypes.add(0);
			params.add((columnValues[13] == null || columnValues[13].equals("")) ? "NA" : columnValues[13] );//firstName
			paramTypes.add(0);
			params.add(columnValues[26]);//dob
			paramTypes.add(0);
			params.add(columnValues[43]);//mobile
			paramTypes.add(0);
			params.add(columnValues[44]);//emailId
			paramTypes.add(0);
			params.add(columnValues[33]);//group id
			paramTypes.add(0);
			
			params.add(columnValues[28]);//passportNo
			paramTypes.add(0);
			params.add(columnValues[29]);//ssn
			paramTypes.add(0);
			params.add(columnValues[30]);//sin
			paramTypes.add(0);
			params.add(columnValues[31]);//nin
			paramTypes.add(0);
			params.add(columnValues[32]);//drivingLicenseNo
			paramTypes.add(0);
			params.add(columnValues[36]);//mrzLine2
			paramTypes.add(0);
			params.add(columnValues[41]);//uniqueIdentifierValue
			paramTypes.add(0);
			
			params.add(columnValues[13] + "~" + columnValues[15] + "~" + columnValues[26]);//udMatchValue fname~lname~dob
			paramTypes.add(0);

			params.add(columnValues[33]);//group id
			paramTypes.add(0);
		
			try
			{
				result11 = repository.getRepositoryItems(query, params, paramTypes,columnValues[33]);
			}
			catch(Throwable t)
			{
				Logger.log("Error in getRiskScoreDetails 2", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
			}
			finally
			{
				params     = null;
				paramTypes = null;
				query      = null;
			}

		
			if(result11 != null && result11.size() > 0)
			{
				String [] temp	= (String [])result11.get(0);
				//if PASSPORT No already exists then 1 else 0
				if(Integer.parseInt(temp[0]) > 1)
					treeMap.put("PASSPORT", "1");
				else
					treeMap.put("PASSPORT", "0");
			
				//if DRIVINGLICENCE already exists then 1 else 0
				if(Integer.parseInt(temp[4]) > 1)
					treeMap.put("DRIVINGLICENCE", "1");
				else
					treeMap.put("DRIVINGLICENCE", "0");
			
				//if NIN already exists then 1 else 0
				if(Integer.parseInt(temp[3]) > 1)
					treeMap.put("NIN", "1");
				else
					treeMap.put("NIN", "0");
			
				//if SIN already exists then 1 else 0
				if(Integer.parseInt(temp[2]) > 1)
					treeMap.put("SIN", "1");
				else
					treeMap.put("SIN", "0");
			
				//if SSN already exists then 1 else 0
				if(Integer.parseInt(temp[1]) > 1)
					treeMap.put("SSN", "1");
				else
					treeMap.put("SSN", "0");

				//if uniqueIdentifierValue already exists then 1 else 0
				if(Integer.parseInt(temp[6]) > 1)
					treeMap.put("UniqueIdentifier", "1");
				else
					treeMap.put("UniqueIdentifier", "0");

				//if userDetails already exists then 1 else 0
				if(Integer.parseInt(temp[7]) > 1)
					treeMap.put("UdMatch", "1");
				else
					treeMap.put("UdMatch", "0");

				treeMap.put("PASSPORTVALUENO", temp[8]);
				treeMap.put("DRIVINGLICENCEVALUENO", temp[12]);
				treeMap.put("NINVALUENO", temp[11]);
				treeMap.put("SINVALUENO", temp[10]);
				treeMap.put("SSNVALUENO", temp[9]);
				treeMap.put("mrzLine2ValueNo", temp[13]);
				treeMap.put("uniqueIdentifierValueNo", temp[14]);
				treeMap.put("udMatchValue", temp[15]);

				//Logger.log(treeMap.get("PASSPORTVALUENO")+"" , "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", null, Logger.INFO);

			}
		
			// NEXT QUERY

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			query       = new StringBuffer();

			query.append(" SELECT 						");
			query.append("	 COUNT(userid)				");
			query.append(" FROM Receiver				");
			query.append(" WHERE groupId	= ?			");
			query.append(" AND bankName		= ?			");
			query.append(" AND accNumber	= ?			");
			query.append(" AND userId		<> ?		");

			params.add(columnValues[33]);//group id
			paramTypes.add(0);
			params.add(columnValues[20]);//bank name
			paramTypes.add(0);
			params.add(columnValues[34]);//acc number
			paramTypes.add(0);		
			params.add(columnValues[38]);//sender userId
			paramTypes.add(0);
		
			try
			{
				result11 = repository.getRepositoryItems(query, params, paramTypes,columnValues[33]);
			}
			catch(Throwable t)
			{
				Logger.log("Error in getRiskScoreDetails 3", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
			}
			finally
			{
				params     = null;
				paramTypes = null;
				query      = null;
			}

			if(result11 != null && result11.size() > 0)
			{
				String [] temp	= (String [])result11.get(0);
				//if RECVBANKNAME_ACCNO No already exists then 1 else 0
				if(Integer.parseInt(temp[0]) > 0)
					treeMap.put("RECVBANKNAME_ACCNO", "1");
				else
					treeMap.put("RECVBANKNAME_ACCNO", "0");
			}

			result12 = recieverNickNameCheck(rgtn,columnValues[33]);

			if(result12 !=null && result12.size() > 0)
			{
				treeMap.put("NEWRECEIVER", "0");					
			}
			else
			{				
				treeMap.put("NEWRECEIVER", "1");
			}
			
			newCorridor = newCorridorCheck(rgtn,columnValues[33]);

			if(newCorridor !=null && newCorridor.size() > 0)
			{
				treeMap.put("NEWCORRIDOR", "1");					
			}
			else
			{				
				treeMap.put("NEWCORRIDOR", "0");
			}			
			
			// NEXT QUERY

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			query       = new StringBuffer();

			query.append(" SELECT														");
			query.append("		sendLoginId Login_Id,									");
			query.append("		MAX(a.bookingDate) Last_Txn_Date,						");
			query.append("		COUNT(a.rgtn) + 1 No_Of_Txn,							");
			query.append("		DATEDIFF(MONTH, MAX(a.bookingDate), GETDATE()) + 1 Month_Diff ");
			query.append(" FROM															");
			query.append("		Transactions a, TransactionStatusDetails b				");
			query.append(" WHERE														");
			query.append("		a.rgtn = b.rgtn											");
			query.append(" AND	b.recordStatus = 'A'									");
			query.append(" AND	b.statusCode IN (152,122,201,202,203,403)				");
			query.append(" AND  a.sendGroupId = ?										");
			query.append(" AND	a.sendCountryCode = (SELECT sendCountryCode FROM Transactions WHERE rgtn = ?)");
			query.append(" AND  a.sendloginid = (SELECT sendLoginId FROM Transactions WHERE rgtn = ?)");
			query.append(" AND  a.rgtn <> ?												");
			query.append(" GROUP BY a.sendLoginId										");

			params.add(columnValues[33]);//group id
			paramTypes.add(0);
			params.add(columnValues[4]);//rgtn
			paramTypes.add(0);
			params.add(columnValues[4]);//rgtn
			paramTypes.add(0);		
			params.add(columnValues[4]);//rgtn
			paramTypes.add(0);

			try
			{
				result12 = repository.getRepositoryItems(query, params, paramTypes,columnValues[33]);
			}
			catch(Throwable t)
			{
				Logger.log("Error in getRiskScoreDetails reVerification", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
			}
			finally
			{
				params     = null;
				paramTypes = null;
				query      = null;
			}

			if(result12 != null && result12.size() > 0)
			{
				String [] temp = (String []) result12.get(0);

				int veriCount = EnvProperties.getPropertyValue("ReVerification_Count") == null ? 0 : Integer.parseInt(EnvProperties.getPropertyValue("ReVerification_Count"));
				int mnthCount = EnvProperties.getPropertyValue("ReVerification_Months") == null ? 0 : Integer.parseInt(EnvProperties.getPropertyValue("ReVerification_Months"));

				if((Integer.parseInt(temp[2]) % veriCount == 0) || (Integer.parseInt(temp[3]) % mnthCount == 0))
				{
					treeMap.put("REVERIFICATION", "1");
				}
				else
				{
					treeMap.put("REVERIFICATION", "0");
				}
			}
			else
			{
				treeMap.put("REVERIFICATION", "0");
			}

			//Sender Account Dtls Check for US
			if(columnValues[5].equals("US"))
			{
				result12 = new ArrayList();
				result12 = senderAccCheck(rgtn,columnValues[33]);

				if(result12 !=null && result12.size() > 0)
				{
					treeMap.put("NEWSENDACC", "0");					
				}
				else
				{				
					treeMap.put("NEWSENDACC", "1");
				}
			}
			//Sender Account Dtls Check for US
			
			// IP Match
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			query       = new StringBuffer();
			result11	= new ArrayList();
			
			query.append(" SELECT 									");		
			query.append("		COUNT(ipaddress)					");
			query.append(" FROM  Transactions a, TransactionTechnicalDetails b		");			
			query.append(" WHERE									");		
			query.append("		a.rgtn = b.rgtn						");
			query.append(" AND a.sendGroupId	= ?		");								
			query.append(" AND b.ipaddress		= ?		");
			query.append(" AND a.sendUserId		<> ?	");

			params.add(columnValues[33]);//group id
			paramTypes.add(0);
			params.add(columnValues[10]);//ip address
			paramTypes.add(0);
			params.add(columnValues[38]);//sender userId
			paramTypes.add(0);

			try
			{
				result11 = repository.getRepositoryItems(query, params, paramTypes,columnValues[33]);
			}
			catch(Throwable t)
			{
				Logger.log("Error in getRiskScoreDetails 3", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
			}
			finally
			{
				params     = null;
				paramTypes = null;
				query      = null;
			}

			if(result11 != null && result11.size() > 0)
			{
				String [] temp	= (String [])result11.get(0);
				//if IP already exists then 1 else 0
				if(Integer.parseInt(temp[0]) > 0)
					treeMap.put("IP_MATCH", "1");
				else
					treeMap.put("IP_MATCH", "0");
			}
			//IP Match
		}

		return treeMap;
	}
	
	public ArrayList getLendProtectComments(String rgtn, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	
		
		query.append(" SELECT									");
		query.append(" 		groupId,      					    ");
		query.append(" 		userId,       					    ");
		query.append(" 		loginId,      					    ");
		query.append(" 		rgtn,         					    ");
		query.append(" 		recordStatus, 					    ");
		query.append(" 		statusCode,   					    ");
		query.append(" 		comments,     					    ");
		query.append(" 		updatedBy,    					    ");
		query.append(" 		updatedDate  					    ");
		query.append(" FROM 									    ");
		query.append(" 		LendProtectResponse						");
		query.append(" WHERE 									    ");
		query.append(" 		rgtn		=	?			 		    ");
		query.append(" ORDER BY										");
		query.append("		updatedDate	DESC						");
		
		params.add(rgtn);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getLendProtectComments", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}

	public int addLendProtectComments(ArrayList commentsData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		int result = -1;	
		
		query.append("	INSERT INTO LendProtectResponse	"); 
		query.append("		   (groupId,					"); 
		query.append("		   userId,					"); 
		query.append("		   loginId,					"); 
		query.append("		   rgtn,					"); 
		query.append("		   recordStatus,			"); 
		query.append("		   statusCode,				"); 
		query.append("		   comments,				"); 
		query.append("		   updatedBy,				"); 
		query.append("		   updatedDate)				"); 
		query.append("	     VALUES						"); 
		query.append("		  (?,?,?,?,?,?,?,?,GETDATE())  		"); 
		
		params.add((String)commentsData.get(0));//groupId
		paramTypes.add(0);
		params.add((String)commentsData.get(1));//userId
		paramTypes.add(0);
		params.add((String)commentsData.get(2));//loginId
		paramTypes.add(0);
		params.add((String)commentsData.get(3));//rgtn
		paramTypes.add(0);
		params.add((String)commentsData.get(4));//recordStatus
		paramTypes.add(0);
		params.add((String)commentsData.get(5));//statusCode
		paramTypes.add(0);
		params.add((String)commentsData.get(6));//comments
		paramTypes.add(0);
		params.add((String)commentsData.get(7));//updatedBy
		paramTypes.add(0);

		try
		{
			result = repository.executeQuery(query, params, paramTypes,(String)commentsData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getLendProtectComments", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
			result = -1;
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public int addUploadDocumentData(ArrayList addData)
	{
		ArrayList quries	                         = new ArrayList();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		StringBuffer query		                     = new StringBuffer();
		int result									 = -1;

		String[] docTypes = ((String)addData.get(3)).split("-");
		
		try
		{
			for(int t = 0; t < docTypes.length; t++)
			{
				query		= new StringBuffer();

				query.append("	INSERT INTO SenderRiskDocUploadDetails	");
				query.append("		   (groupId,						");
				query.append("		   userId,							");
				query.append("		   loginId,							");
				query.append("		   docType,							");
				query.append("		   recordStatus,					");
				query.append("		   createdBy,						");
				query.append("		   createdDate)						");
				query.append("	VALUES									");
				query.append("		  (?,?,?,?,?,?,GETDATE())  			");

				quries.add(query.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)addData.get(0));//groupId
				paramTypes.add(0);
				params.add((String)addData.get(1));//userId
				paramTypes.add(0);
				params.add((String)addData.get(2));//loginId
				paramTypes.add(0);
				params.add(docTypes[t]);//docType
				paramTypes.add(0);
				params.add((String)addData.get(4));//recordStatus
				paramTypes.add(0);
				params.add((String)addData.get(5));//createdBy
				paramTypes.add(0);

				paramsList.add(params);
				paramTypesList.add(paramTypes);
			}
			try
			{
				result = repository.executeBatch(quries, paramsList, paramTypesList,(String)addData.get(0));

				if(result >= 0)
				{
					EventHandler eh = new EventHandler();
					eh.setGroupId((String)addData.get(0));
					eh.setUserId((String)addData.get(1));
					eh.setLoginId((String)addData.get(2));
					eh.setMailBody((String)addData.get(6));

					eh.setEventName(Constants.UPLOAD_DOCUMENT_MAIL);					
					eh.raiseEvent();		

					eh.setEventName(Constants.UPLOAD_DOCUMENT_SMS);
					eh.raiseEvent();
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in addUploadDocumentData inner", "addUploadDocumentData.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
				result = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in addUploadDocumentData", "addUploadDocumentData.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
			result = -1;
		}
		finally
		{
			query         = null;
			quries	       = null;
			params         = null;
			paramTypes     = null;
			paramsList     = null;
			paramTypesList = null;
		}

		return result;
	}

	public ArrayList getUploadDocumentData(String groupId,String userId,String loginId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	
		
		query.append("   SELECT				"); 
		query.append("  	groupId,      		"); //0 
		query.append("  	userId,       		"); //1
		query.append("  	loginId,      		"); //2
		query.append("  	docType,      		"); //3
		query.append("  	recordStatus,       "); //4
		query.append("  	createdBy,    		"); //5
		query.append("  	createdDate,  		"); //6
		query.append("  	fileName, 			"); //7
		query.append("  	uploadDate,			"); //8
		query.append("  	uploadedBy			"); //9
		query.append("   FROM					"); 
		query.append("  	SenderRiskDocUploadDetails	"); 
		query.append("   WHERE				"); 
		query.append("       	groupId = ?		"); 
		query.append("   AND	userId	= ?		"); 
		query.append("   AND	loginId = ?		"); 
		query.append("   ORDER BY uploadDate DESC		"); 
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);
		params.add(loginId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getUploadDocumentData", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public ArrayList alertLinkData(String strUserId,String strLoginId,String strGroupId)
	{
		StringBuffer selectQry = new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList   tempData=new ArrayList ();
		try
		{
			selectQry = new StringBuffer();
			selectQry.append("	SELECT DISTINCT docType FROM SenderRiskDocUploadDetails ");
			selectQry.append("  WHERE userId  = ?				");
			selectQry.append("  AND   loginId = ?				");
			selectQry.append("  AND   groupId = ?				");
			selectQry.append("  AND   recordStatus =  'P' 		");

			params.add(strUserId);
			paramTypes.add(0);
			params.add(strLoginId);
			paramTypes.add(0);
			params.add(strGroupId);
			paramTypes.add(0);
			
			try
			{
				tempData = repository.getRepositoryItems(selectQry, params, paramTypes,strGroupId);
			}
			catch(Throwable t)
			{
				Logger.log("Error in getRegistrationValues() in inner catch ", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
			}
		}	
		catch(Throwable  t)
		{
			Logger.log("Error in getRegistrationValues() in inner catch ", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
		}
		finally
		{
			params         = null;
			paramTypes     = null;
			selectQry      = null;
		}
		return tempData;
	}
	
	public int updateUploadDocumentData(ArrayList addData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry             = new StringBuffer();
		int result 						= -1;	
		
		updQry.append("	UPDATE SenderRiskDocUploadDetails SET		"); 
		updQry.append("			recordStatus = 'U',		"); 
		updQry.append("			fileName     = ?,		"); 
		updQry.append("			uploadDate   = GETDATE()	"); 
		updQry.append("	WHERE 						"); 
		updQry.append("			groupId = ?			"); 
		updQry.append("	AND		userId  = ?			"); 
		updQry.append("	AND		loginId = ?			"); 
		updQry.append("	AND		docType = ?			"); 
		updQry.append("	AND		recordStatus = 'P'		"); 
		
		params.add((String)addData.get(0));//fileName
		paramTypes.add(0);
		params.add((String)addData.get(1));//groupId
		paramTypes.add(0);
		params.add((String)addData.get(2));//userId
		paramTypes.add(0);
		params.add((String)addData.get(3));//loginId
		paramTypes.add(0);
		params.add((String)addData.get(4));//docType
		paramTypes.add(0);


		try
		{
			result = repository.executeQuery(updQry, params, paramTypes,(String)addData.get(1));
		}
		catch(Throwable t)
		{
			Logger.log("Error in addUploadDocumentData", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
			result = -1;
		}
		finally
		{
			params     = null;
			paramTypes = null;
			updQry      = null;
		}

		return result;
	}
	
	public int addTxnRiskScoreDetails(ArrayList regData)
	{
		StringBuffer insQry				= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		int insertResult		= -1;

		try
		{
			insQry.append("			INSERT INTO TxnRiskScoreDetails (    	"); 
			insQry.append("					 rgtn,                      	"); 
			insQry.append("			         RiskScoreDtls,             	"); 
			insQry.append("			         RiskScore)                 	"); 
			insQry.append("			     VALUES                          	");
			insQry.append("			           ( ?,                        	"); //1
			insQry.append("						 ?,                        	");	//2
			insQry.append("			             ?)                      	");	//3
			
			params.add((String)regData.get(0));
			paramTypes.add(0);
			params.add((String)regData.get(1));
			paramTypes.add(0);
			params.add((String)regData.get(2));
			paramTypes.add(0);
			
			try 
			{
				
				insertResult = repository.executeQuery(insQry, params, paramTypes, (String)regData.get(3));
				//Logger.log(" riskScore :insQry : "+insQry + " params : " + params, "GroupCustomerRiskLimit.jsp", "GroupCustomerRiskLimit", null, Logger.INFO);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in riskScore query outer try"+t, "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
				insertResult = -1;
			}
		}
		catch(Exception e)
		{
			insertResult = -1;
			Logger.log("Exception in  riskScore " + e, "GroupCustomerRiskLimit.java","GroupCustomerRiskLimit", null, Logger.INFO);
		}
		finally
		{
			params         = null;
			paramTypes     = null;
			insQry         = null;
		}
		return insertResult;
	}
	
	public int deleteTxnRiskScoreDetails(String rgtn,String groupId)
	{
		StringBuffer delQry				= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		int delResult		= -1;

		delQry.append("			DELETE FROM TxnRiskScoreDetails     	"); 
		delQry.append("					WHERE rgtn = ?                 	"); 
			
		params.add(rgtn);
		paramTypes.add(0);
			
		try 
		{
			delResult = repository.executeQuery(delQry, params, paramTypes, groupId);
			//Logger.log(" riskScore :delQry : "+delQry + " params : " + params, "GroupCustomerRiskLimit", "GroupCustomerRiskLimit.java", null, Logger.INFO);
		}
		catch (Throwable t) 
		{
			Logger.log("Error in deleteTxnRiskScoreDetails", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
			delResult = -1;
		}		
		finally
		{
			params         = null;
			paramTypes     = null;
			delQry         = null;
		}
			
		return delResult;
	}

	public ArrayList getTxnRiskScore(String rgtn,String groupId)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{	
			selectQry.append("	SELECT                          	"); 
			selectQry.append("	      RiskScoreDtls ,           	"); //0
			selectQry.append("	      RiskScore		               	"); //1
			selectQry.append("	FROM  TxnRiskScoreDetails	    	"); 
			selectQry.append("	WHERE                         		"); 
			selectQry.append("		rgtn= ?                       	"); 
		
			params.add(rgtn);
			paramTypes.add(0);
		
		
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in riskScore() ", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);				
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in riskScore() ", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
		
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}
	
		return result;
	}
	
	/*refer method getLendProtectRGTN*/
	public ArrayList getUserVerificationRequest(String country, String postFlag, String rgtn,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();
		
		query.append(" SELECT					");
		query.append(" 		requestId,			");//0
		query.append(" 		groupId,			");
		query.append(" 		userId,				");
		query.append(" 		loginId,			");
		query.append(" 		rgtn,				");
		query.append(" 		mobileNumber,		");
		query.append(" 		gender,				");//6
		query.append(" 		forename,			");
		query.append(" 		middlename,			");
		query.append(" 		surname,			");
		query.append(" 		emailAddress,		");
		query.append(" 		ipAddress,			");//11
		query.append(" 		dlNumber,			");
		query.append(" 		dlMailSort,			");
		query.append(" 		CONVERT(VARCHAR,dateOfBirth,103),		");
		query.append(" 		buildingName,		");
		query.append(" 		buildingNumber,		");//16
		query.append(" 		flatNumber,			");
		query.append(" 		street,				");
		query.append(" 		city,				");
		query.append(" 		county,				");
		query.append(" 		postCode,			");//21
		query.append(" 		country,			");
		query.append(" 		homePhone,			");
		query.append(" 		nin,				");
		query.append(" 		mrzLine2,			");//passportMRZ
		query.append(" 		accNumber,			");
		query.append(" 		accType,			");
		query.append(" 		sortCode,			");
		query.append(" 		bankName,			");
		query.append(" 		postedFlag,			");//30
		query.append(" 		createdDate,		");
		query.append(" 		postedDate,			");
		query.append(" 		responseDate,		");//33
		query.append(" 		sin,					");//34
		query.append(" 		uniqueIdentifierType,	");//35
		query.append(" 		uniqueIdentifierValue	");//36
		query.append(" FROM						");
		query.append(" 		UserVerificationRequest	");
		query.append(" WHERE					");
		query.append("		country    = ?		");
		query.append(" AND	postedFlag = ?		");

		if(!rgtn.equals(""))
			query.append(" AND	rgtn    = ?		");

		params.add(country);
		paramTypes.add(0);
		params.add(postFlag);
		paramTypes.add(0);

		if(!rgtn.equals(""))
		{
			params.add(rgtn);
			paramTypes.add(0);
		}
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getUserVerificationRequest", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
		}
		finally
		{
			query 		= null;
			params 		= null;
			paramTypes 	= null;
		}

		return result;
	}
	
	/*refer method getUserVerificationRequest*/
	public ArrayList getLendProtectRGTN(String countryCode, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();		

		query.append(" SELECT																				");
		query.append("		a.requestId,																	");//0
		query.append("		a.groupId,																		");
		query.append("		a.userId,																		");
		query.append("		a.loginId,																		");
		query.append("		a.rgtn as newRGTN,																");
		query.append("		a.mobileNumber,																	");//5
		query.append("		a.gender,																		");
		query.append("		a.forename,																		");
		query.append("		a.middlename,																	");
		query.append("		a.surname,																		");
		query.append("		a.emailAddress,																	");//10
		query.append("		a.ipAddress,																	");
		query.append("		a.dlNumber,																		");
		query.append("		a.dlMailSort,																	");
		query.append("		CONVERT(VARCHAR,a.dateOfBirth,103),												");
		query.append("		a.buildingName,																	");//15
		query.append("		a.buildingNumber,																");
		query.append("		a.flatNumber,																	");
		query.append("		a.street,																		");
		query.append("		a.city,																			");
		query.append("		a.county,																		");//20
		query.append("		a.postCode,																		");
		query.append("		a.country,																		");
		query.append("		a.homePhone,																	");
		query.append("		a.nin,																			");
		query.append("		a.mrzLine2,																		");//25
		query.append("		a.accNumber,																	");
		query.append("		a.accType,																		");
		query.append("		a.sortCode,																		");
		query.append("		a.bankName,																		");
		query.append("		a.postedFlag,																	");//30
		query.append("		a.createdDate,																	");
		query.append("		a.postedDate,																	");
		query.append("		a.responseDate,																	");
		query.append("		a.sin,																			");
		query.append("		a.uniqueIdentifierType,															");//35
		query.append("		a.uniqueIdentifierValue,														");//36
		query.append("		c.txnRefNo																		");
		query.append(" FROM																					");
		query.append("		UserVerificationRequest a,														");
		query.append("		TxnAmtCollectionStatusDetails b,												");
		query.append("		(SELECT rgtn,txnRefNo															");
		query.append("		FROM																			");
		query.append("			(SELECT a.rgtn,	a.txnRefNo,													");
		query.append("				CASE WHEN e.riskScoreDtls IS NOT NULL THEN								");
		query.append("					(CASE																");
		query.append("						WHEN e.riskScoreDtls LIKE '%\"NEWCORRIDOR\":\"1\"%' THEN '1'	");
		query.append("						WHEN e.riskScoreDtls LIKE '%\"NEWCORRIDOR\":\"0\"%' THEN '0'	");
		query.append("					ELSE 'NA' END)														");
		query.append("				ELSE 'NA' END NewCorridorTxn											");
		query.append("			FROM Transactions a LEFT JOIN TxnRiskScoreDetails e							");
		query.append("			on a.rgtn = e.rgtn) newTxn													");
		query.append("		WHERE NewCorridorTxn = '1') c													");
		query.append(" WHERE																				");
		query.append("		a.rgtn = b.rgtn																	");
		query.append("		AND a.rgtn = c.rgtn																");
		query.append("		AND postedFlag = 'P'															");
		query.append("		AND country = ?																	");
		query.append("		AND b.status ='A'																");
		query.append("		AND a.ipAddress NOT IN ('175.100.145.74','27.106.72.217','45.117.221.162','183.87.208.154','175.100.145.89')	");
		query.append("		AND UPPER(a.loginId) NOT LIKE 'rg^_%' ESCAPE '^'								");
		query.append("		AND UPPER(a.loginId) NOT LIKE '%@remit.in'										");
		query.append("		AND UPPER(loginId) NOT LIKE '%@remitguru.com'									");

		params.add(countryCode);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getLendProtectRGTN", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}

	public int updateUserVerificationRequestFlag(String requestIds, String country, String postFlag, String toPostFlag, String xmlRequest, String groupId)
	{
		StringBuffer query 				= new StringBuffer();
		int updateResult		        = -1;	
		
		query.append(" UPDATE  userVerificationRequest SET				");
		query.append("		postedFlag		= '" + toPostFlag + "',		");
		
		if(!xmlRequest.equals(""))
			query.append("		request		= '" + xmlRequest + "',		");
		
		if(toPostFlag.equals("W"))
			query.append("		updatedDate		= GETDATE()				");
		else if(toPostFlag.equals("C") || toPostFlag.equals("F"))
			query.append("		responseDate	= GETDATE()				");
		else
			query.append("		postedDate		= GETDATE()				");

		query.append("	WHERE 											");
		query.append("		country			= '" + country + "' 		");
		query.append(" AND	postedFlag		= '" + postFlag + "'		");
		query.append(" AND	requestId	IN (" + requestIds + ")	");
		
		try
		{
			updateResult = repository.executeQuery(query, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateUserVerificationRequestFlag", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
		}
		finally
		{
			query 		= null;
		}
		
		return updateResult;
	}

	public ArrayList getServiceProviderDetails(String country, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();

		query.append(" SELECT							");
		query.append(" 		providerName,					");
		query.append(" 		userName,					");
		query.append(" 		password,					");
		query.append(" 		merchantIdentifier,			");
		query.append(" 		storeIdentifier,			");
		query.append(" 		clientTransactionId,		");
		query.append(" 		postURL					");
		query.append(" FROM								");
		query.append(" 		UserVerificationServiceProviderDetails	");
		query.append(" WHERE 							");
		query.append("		country    = ?				");
		query.append(" AND  isActive   = 'Y'			");
		
		params.add(country);
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getServiceProviderDetails", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
		}
		finally
		{
			query 		= null;
			params 		= null;
			paramTypes 	= null;
		}

		return result;
	}
	
	public String generateXMLRequest(String[] spDetails, String[] uvDetails)
	{
		String reqXML = "";

		if(spDetails != null && spDetails.length > 0 && uvDetails != null && uvDetails.length > 0)
		{
			reqXML = "<?xml version=\"1.0\" encoding=\"utf-8\" ?><Application><LoginInfo><Username>"+ (spDetails[1] ==null ? "" : spDetails[1]) +
			"</Username><Password>"																	+ (spDetails[2] ==null ? "" : spDetails[2]) +
			"</Password><ChannelIdentifier></ChannelIdentifier><MerchantIdentifier>"				+ (spDetails[3] ==null ? "" : spDetails[3]) +
			"</MerchantIdentifier><StoreIdentifier>"												+ (spDetails[4] ==null ? "" : spDetails[4]) +
			"</StoreIdentifier></LoginInfo><ApplicationInfo>"+
			"<ClientTransactionID></ClientTransactionID><ApplicationID>"							+ (uvDetails[0] ==null ? "" : uvDetails[0]) +
			"</ApplicationID><MobileNumber>"														+ (uvDetails[5] ==null ? "" : uvDetails[5]) +
			"</MobileNumber><Gender>"																+ (uvDetails[6] ==null ? "" : uvDetails[6]) +
			"</Gender><Forename>"																	+ (uvDetails[7] ==null ? "" : uvDetails[7]) +
			"</Forename><MiddleName>"																+ (uvDetails[8] ==null ? "" : uvDetails[8]) +
			"</MiddleName><Surname>"																+ (uvDetails[9] ==null ? "" : uvDetails[9]) +
			"</Surname><EmailAddress>"																+ (uvDetails[10] ==null ? "" : uvDetails[10]) +
			"</EmailAddress><IPAddress>"															+ (uvDetails[11] ==null ? "" : uvDetails[11]) +
			"</IPAddress><DLNumber>"																+ ((uvDetails[12] !=null && !uvDetails[12].equals("") && uvDetails[12].length()>10) ? (uvDetails[12].substring(0,5)+" "+uvDetails[12].substring(5,11) +" "+uvDetails[12].substring(11)):(uvDetails[12] ==null ? "" : uvDetails[12])) +
			"</DLNumber><DLMailSort>"																+"False"+
			"</DLMailSort><DateOfBirth>"															+ (uvDetails[14] ==null ? "" : uvDetails[14]) +
			"</DateOfBirth><POBox></POBox><BuildingName>"											+ (uvDetails[15] ==null ? "" : uvDetails[15]) +
			"</BuildingName><BuildingNumber>"														+ (uvDetails[16] ==null ? "" : uvDetails[16]) +
			"</BuildingNumber><FlatNumber>"															+ (uvDetails[17] ==null ? "" : uvDetails[17]) +
			"</FlatNumber><Street>"																	+ (uvDetails[18] ==null ? "" : uvDetails[18]) +
			"</Street><City>"																		+ (uvDetails[19] ==null ? "" : uvDetails[19]) +
			"</City><County>"																		+ (uvDetails[20] ==null ? "" : uvDetails[20]) +
			"</County><PostCode>"																	+ (uvDetails[21] ==null ? "" : uvDetails[21]) +
			"</PostCode><Country>"																	+ (uvDetails[22] ==null ? "" : (uvDetails[22].equals("GB")?"UK":uvDetails[22]) ) +
			"</Country><WorkPostCode></WorkPostCode><HomePhone>"									+ (uvDetails[23] ==null ? "" : uvDetails[23]) +
			"</HomePhone><NIN>"																		+ (uvDetails[24] ==null ? "" : uvDetails[24]) + "</NIN><MonthsAtAddress></MonthsAtAddress><SortCode>"									+ (uvDetails[28] ==null ? "" : uvDetails[28]) +
			"</SortCode><BankAccount>"																+ (uvDetails[26] ==null ? "" : uvDetails[26]) +
			"</BankAccount><AccountType>"															+ (uvDetails[27] ==null ? "" : uvDetails[27]) +
			"</AccountType><EmployerName></EmployerName><MonthlyIncome></MonthlyIncome><PayrollType></PayrollType><PayrollFrequency></PayrollFrequency><RequestedLoanAmount></RequestedLoanAmount><RequestedEffectiveDate></RequestedEffectiveDate><RequestedDueDate></RequestedDueDate><WorkPhone></WorkPhone>"+
			"<PassportMRZ>"																			+ ((uvDetails[25] !=null && !uvDetails[25].equals("") && uvDetails[25].length()>43) ? (uvDetails[25].substring(0,9)+" "+uvDetails[25].substring(9,10) +" "+uvDetails[25].substring(10,13)+" "+uvDetails[25].substring(13,20)+" "+uvDetails[25].substring(20,21)+" "+uvDetails[25].substring(21,28)+" "+uvDetails[25].substring(42,44).replace("<", "0")):(uvDetails[25] ==null ? "" : uvDetails[25])).replace("<", "") +
			"</PassportMRZ><NHSNumber></NHSNumber><MPAN></MPAN><CCName></CCName><CCNumber></CCNumber><CCValidFrom></CCValidFrom><CCExpiration></CCExpiration><CCPOBox></CCPOBox><CCFlatNumber></CCFlatNumber><CCBuildingName></CCBuildingName><CCBuildingNumber></CCBuildingNumber><CCStreet></CCStreet><CCCity></CCCity><CCCounty></CCCounty><CCPostCode></CCPostCode><CCType></CCType><CCIssueNumber></CCIssueNumber><CCCV2></CCCV2><LeadType></LeadType><LeadSource></LeadSource><BlackBox></BlackBox></ApplicationInfo></Application>";
		}

		return reqXML;
	}
	
	public String generateXMLRequestCA(String[] spDetails, String[] uvDetails)
	{
		String reqXML = "";

		if(spDetails != null && spDetails.length > 0 && uvDetails != null && uvDetails.length > 0)
		{
			SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
			SimpleDateFormat df = new SimpleDateFormat("MM/dd/yyyy");
			String date="";
			String monthlyIncome = "2000";
			String requestedLoanAmount = "10000";
			String stateCode = "";
			String isoCountryCode = "";
			
			try 
			{
				date = df.format(sdf.parse(uvDetails[14]));
			}
			catch (ParseException e) 
			{
				Logger.log("Error in generateXMLRequestCA for parsing DOB:"+(uvDetails[14] ==null ? "" : uvDetails[14]) + " for login Id:"+(uvDetails[10] ==null ? "" : uvDetails[10]), "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", e, Logger.CRITICAL);
			}
			
			String BuildingName 	= uvDetails[15] == null ? "" : uvDetails[15];
			String BuildingNumber 	= uvDetails[16] == null ? "" : uvDetails[16];
			String FlatNumber 		= uvDetails[17] == null ? "" : uvDetails[17];
			String Street 			= uvDetails[18] == null ? "" : uvDetails[18];
			String sortCode		= uvDetails[28] == null ? "" : uvDetails[28];
			String bankCode = "", bankTransit = "";
			
			if(!sortCode.equals("") && sortCode.length()>7)
			{
				bankCode = sortCode.substring(0,3);
				bankTransit = sortCode.substring(3,8);
			}
			
			Calendar c = Calendar.getInstance();
			c.setTime(new Date()); // Current Date.
			c.add(Calendar.DATE, 14); // Adding 14 days
			String requestedDueDate  = df.format(c.getTime());
			
			Country cntry = new Country();
			ArrayList cntryDtls = new ArrayList();
			try
			{
				cntryDtls = cntry.getCountryDetails(uvDetails[22], uvDetails[20]);
			}
			catch(Exception e)
			{
				Logger.log("Exception in calling getCountryDetails " + e, "GroupCustomerRiskLimit","GroupCustomerRiskLimit", e, Logger.CRITICAL);
			}
			
			if(cntryDtls != null && cntryDtls.size() >0 )
			{
				String[] countryDetails = (String[])cntryDtls.get(0);
				isoCountryCode = countryDetails[2];
			}
			
			ArrayList stateDtls = new ArrayList();
			try
			{
				stateDtls = cntry.getStateDetails(uvDetails[22],uvDetails[20]);
			}
			catch(Exception e)
			{
				Logger.log("Exception in calling getActiveStateDetails " + e, "GroupCustomerRiskLimit","GroupCustomerRiskLimit", e, Logger.CRITICAL);
			}
			
			if(stateDtls != null && stateDtls.size() >0 )
			{
				String[] stateDetails = (String[])stateDtls.get(0);
				stateCode = stateDetails[2];
			}
			
			if(BuildingNumber.length() > 60)
			{
				BuildingNumber = BuildingNumber.substring(0,60);
			}

			if(BuildingName.length() > 30)
			{
				BuildingName = BuildingName.substring(0,30);
			}
			
			reqXML = "<?xml version=\"1.0\" encoding=\"utf-8\" ?><Application><LoginInfo><Username>"+ (spDetails[1] ==null ? "" : spDetails[1]) +
			"</Username><Password>"																	+ (spDetails[2] ==null ? "" : spDetails[2]) +
			"</Password><ChannelIdentifier></ChannelIdentifier><MerchantIdentifier>"				+ (spDetails[3] ==null ? "" : spDetails[3]) +
			"</MerchantIdentifier><StoreIdentifier>"												+ (spDetails[4] ==null ? "" : spDetails[4]) +
			"</StoreIdentifier></LoginInfo><ApplicationInfo>"										+
			"<ApplicationID>"																		+ (uvDetails[0] ==null ? "" : uvDetails[0]) +
			"</ApplicationID><MobileNumber>"														+ (uvDetails[5] ==null ? "" : uvDetails[5].split("-")[1]) +
			"</MobileNumber><FirstName>"															+ (uvDetails[7] ==null ? "" : uvDetails[7]) +
			"</FirstName><LastName>"																+ (uvDetails[9] ==null ? "" : uvDetails[9]) +
			"</LastName><EmailAddress>"																+ (uvDetails[10] ==null ? "" : uvDetails[10]) +
			"</EmailAddress><IPAddress>"															+ (uvDetails[11] ==null ? "" : uvDetails[11]) +
			"</IPAddress><DLNumber>"																+ (uvDetails[12] ==null ? "" : uvDetails[12]) +
			"</DLNumber><DLNumberIssueProvince></DLNumberIssueProvince><DateOfBirth>"				+ date +
			"</DateOfBirth><Address1>"																+ BuildingNumber.replace(","," ").replaceAll("\\s+"," ") +
			"</Address1><Address2>"																	+ BuildingName.replace(","," ").replaceAll("\\s+"," ") +
			"</Address2><City>"																		+ (uvDetails[19] ==null ? "" : uvDetails[19]) +
			"</City><Province>"																		+ stateCode +
			"</Province><PostCode>"																	+ (uvDetails[21] ==null ? "" : uvDetails[21]) +
			"</PostCode><Country>"																	+ isoCountryCode +
			"</Country><MonthsAtAddress></MonthsAtAddress><AlternatePostCode></AlternatePostCode><HomePhone>"	+ (uvDetails[23] ==null ? "" : uvDetails[23].split("-")[1]+uvDetails[23].split("-")[2]) +
			"</HomePhone><BestReachPhone></BestReachPhone><SIN>"									+ (uvDetails[34] ==null ? "" : uvDetails[34]) + 
			"</SIN><BankCode>"																		+ bankCode +
			"</BankCode><BankTransit>" 																+ bankTransit + 
			"</BankTransit><BankAccount>"															+ (uvDetails[26] ==null ? "" : uvDetails[26]) +
			"</BankAccount><AccountType></AccountType><EmployerName></EmployerName><MonthlyIncome>"	+ monthlyIncome +
			"</MonthlyIncome><PayrollType></PayrollType><PayrollFrequency></PayrollFrequency><RequestedLoanAmount>"	+ requestedLoanAmount +
			"</RequestedLoanAmount><RequestedEffectiveDate></RequestedEffectiveDate><RequestedDueDate>"	+ requestedDueDate +
			"</RequestedDueDate><LeadType></LeadType><LeadSource></LeadSource><BlackBox></BlackBox></ApplicationInfo></Application>";
		}		
		return reqXML;
	}
	
	public int storeResponse(String [] uvDetails, String xmlResponse)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry 	= new StringBuffer();
		int insertResult	= -1;	
		
		insQry.append(" INSERT INTO  userVerificationResponse (	");
		insQry.append("		requestId,							");
		insQry.append("		groupId,							");	
		insQry.append("		userId,								");
		insQry.append("		loginId,							");	
		insQry.append("		responseType,						");
		insQry.append("		response,							");
		insQry.append("		createdDate)						");
		insQry.append(" VALUES (?, ?, ?, ?, ?,?, GETDATE())		");

		params.add(uvDetails[0]);
		paramTypes.add(0);
		params.add(uvDetails[1]);
		paramTypes.add(0);
		params.add(uvDetails[2]);
		paramTypes.add(0);
		params.add(uvDetails[3]);
		paramTypes.add(0);
		params.add("XML");
		paramTypes.add(0);
		params.add(xmlResponse);
		paramTypes.add(0);
		
		try
		{
			insertResult = repository.retrieveIdentity(insQry, params, paramTypes,uvDetails[1]);
		}
		catch(Throwable t)
		{
			Logger.log("Error in storeResponse", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
			insertResult	= -1;	
		}
		finally
		{
			insQry 		= null;
			params		= null;
			paramTypes	= null;
		}
		
		return insertResult;
	}

	public int readResponse(String [] uvDetails, String xmlResponse, String storeResult)
	{
		//Read XML and insert the data in userVerificationResult table
		//need to clean variables
		int insertResult	= -1;
		HashMap hmResponse = new HashMap();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry 	= new StringBuffer();
		try
		{
			DocumentBuilderFactory f = DocumentBuilderFactory.newInstance();
			DocumentBuilder b = f.newDocumentBuilder();
			Document doc = b.parse(new ByteArrayInputStream(xmlResponse.getBytes("UTF-8")));
			Node node;
			NodeList children;
			NodeList list			= null;
			String str 				= ""; 
			
			try {
				list = doc.getElementsByTagName("MerchantIdentifier");
				node = list.item(0);
				children = node.getChildNodes();
				node = children.item(0);
				str = (node.getNodeValue()) == null ? "" : (node.getNodeValue()).trim();
			} catch (Exception e) {
				str = "";	
				Logger.log("Error in readResponse MerchantIdentifier", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", e, Logger.CRITICAL);
			}
			hmResponse.put("MerchantIdentifier",str);
			
			try {
				list = doc.getElementsByTagName("StoreIdentifier");
				node=list.item(0);
				children = node.getChildNodes();
				node = children.item(0);
				str = (node.getNodeValue()) == null ? "" : (node.getNodeValue()).trim();
			} catch (Exception e) {
				str = "";	
				Logger.log("Error in readResponse StoreIdentifier", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", e, Logger.CRITICAL);
			}
			hmResponse.put("StoreIdentifier",str);


			try {
				list = doc.getElementsByTagName("ClientTransactionID");
				node=list.item(0);
				children = node.getChildNodes();
				node = children.item(0);
				str = (node.getNodeValue()) == null ? "" : (node.getNodeValue()).trim();
			} catch (Exception e) {
				str = "";	
				Logger.log("Error in readResponse ClientTransactionID", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", e, Logger.CRITICAL);
			}
			hmResponse.put("ClientTransactionID",str);

			try {
				list = doc.getElementsByTagName("TransactionDate");
				node=list.item(0);
				children = node.getChildNodes();
				node = children.item(0);
				str = (node.getNodeValue()) == null ? "" : (node.getNodeValue()).trim();
			} catch (Exception e) {
				str = "";	
				Logger.log("Error in readResponse TransactionDate", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", e, Logger.CRITICAL);
			}
			hmResponse.put("TransactionDate",str);

			try {
				list = doc.getElementsByTagName("ApplicationID");
				node=list.item(0);
				children = node.getChildNodes();
				node = children.item(0);
				str = (node.getNodeValue()) == null ? "" : (node.getNodeValue()).trim();
			} catch (Exception e) {
				str = "";	
				Logger.log("Error in readResponse ApplicationID", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", e, Logger.CRITICAL);
			}
			hmResponse.put("ApplicationID",str);


			try {
				list = doc.getElementsByTagName("TransactionStatus");
				node=list.item(0);
				children = node.getChildNodes();
				node = children.item(0);
				str = (node.getNodeValue()) == null ? "" : (node.getNodeValue()).trim();
			} catch (Exception e) {
				str = "";	
				Logger.log("Error in readResponse TransactionStatus", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", e, Logger.CRITICAL);
			}
			hmResponse.put("TransactionStatus",str);

			try
			{
				list = doc.getElementsByTagName("ApprovedAmount");
				if (list != null )
				{
					node = list.item(0);
					
					if(node.hasChildNodes())
					{
						children = node.getChildNodes();
						node = children.item(0);
					}
					
					str = (node.getNodeValue()) == null ? "" : (node.getNodeValue()).trim();
				}
				else
				{
					str = "";
				}
			} catch (Exception e) {
				str = "";	
				Logger.log("Error in readResponse ApprovedAmount", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", e, Logger.CRITICAL);
			}
			hmResponse.put("ApprovedAmount",str);

			try {
				list = doc.getElementsByTagName("TransactionScore");
				node=list.item(0);
				children = node.getChildNodes();
				node = children.item(0);
				str = (node.getNodeValue()) == null ? "" : (node.getNodeValue()).trim();
			} catch (Exception e) {
				str = "";	
				Logger.log("Error in readResponse TransactionScore", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", e, Logger.CRITICAL);
			}
			hmResponse.put("TransactionScore",str);
			
		    if(uvDetails[22].equalsIgnoreCase("CA"))
		    {
		    	try {
					list = doc.getElementsByTagName("LendProtectScore");
					node=list.item(0);
					children = node.getChildNodes();
					node = children.item(0);
					str = (node.getNodeValue()) == null ? "" : (node.getNodeValue()).trim();
				} catch (Exception e) {
					str = "";	
					Logger.log("Error in readResponse LendProtectScore", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", e, Logger.CRITICAL);
				}
		      
		    }
		    else
		    {
				try {
					list = doc.getElementsByTagName("Scores");
					
					str = "";
						
						if (list != null && list.getLength()>0)
						{
							for (int i = 0; i < list.getLength(); i++)
							{
						      Element section = (Element) list.item(i); 
		
						      Node title = section.getFirstChild();
						      while (title != null && title.getNodeType() != Node.ELEMENT_NODE)
							        title = title.getNextSibling();

						    	  if (title != null && title.getNodeName().equalsIgnoreCase("RiskScore"))
						    		  str = title.getFirstChild().getNodeValue() == null ? "" : title.getFirstChild().getNodeValue().trim();
							}
						}
					} catch (Exception e) {
						str = "";	
						Logger.log("Error in readResponse RiskScore", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", e, Logger.CRITICAL);
				}
		    }
			hmResponse.put("RiskScore",str);
			

			try {
				list = doc.getElementsByTagName("ProcessedServicesStatus");
				node=list.item(0);
				children = node.getChildNodes();
				node = children.item(0);
				str = (node.getNodeValue()) == null ? "" : (node.getNodeValue()).trim();
			} catch (Exception e) {
				str = "";	
				Logger.log("Error in readResponse ProcessedServicesStatus", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", e, Logger.CRITICAL);
			}
			hmResponse.put("ProcessedServicesStatus",str);

			try {
				list = doc.getElementsByTagName("ReportLink");
				node=list.item(0);
				children = node.getChildNodes();
				node = children.item(0);
				str = (node.getNodeValue()) == null ? "" : (node.getNodeValue()).trim();
			} catch (Exception e) {
				str = "";	
				Logger.log("Error in readResponse ReportLink", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", e, Logger.CRITICAL);
			}
			hmResponse.put("ReportLink",str);		
			
			if(uvDetails[22].equalsIgnoreCase("GB"))
		    {
				try 
				{
					str = "";
					list = doc.getElementsByTagName("ResponseCodes");

					if(list != null && list.getLength()>0)
					{
						list = doc.getElementsByTagName("Response");
						if(list != null && list.getLength()>0)
						{
							for(int j = 0; j < list.getLength(); j++)
							{
								Element section = (Element) list.item(j); 
								Node title = section.getFirstChild();
								
								while(title != null)
								{
										str += title.getTextContent() == null ? "" : title.getTextContent().trim();
										title = title.getNextSibling();
										if(title != null)
											str += "~";
								}
								str += (j!=(list.getLength() - 1)) ? "\n" : "";
							}
						}
					}
				}
				catch(Exception e)
				{
					str = "";	
					Logger.log("Error in readResponse ResponseCodes for GB", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", e, Logger.CRITICAL);
				}
				hmResponse.put("ResponseCodes",str);
		    }
			//deintializing varibles
			 f = null; b = null; doc = null; node = null; children = null; list = null; str = null;
			

			//Logger.log("hmResponse " + hmResponse, "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", null, Logger.INFO);

			insQry.append(" INSERT INTO  userVerificationResult (	");
			insQry.append("		responseId,							");			
			insQry.append("		requestId,							");			
			insQry.append("		applicationId,						");			
			insQry.append("		groupId,							");				
			insQry.append("		userId,								");				
			insQry.append("		loginId,							");				
			insQry.append("		rgtn,								");				
			insQry.append("		storeIdentifier,					");			
			insQry.append("		merchantIdentifier,					");		
			insQry.append("		clientTransactionId,				");		
			insQry.append("		transactionStatus,					");		
			insQry.append("		approvedAmount,						");			
			insQry.append("		transactionScore,					");		
			insQry.append("		riskScore,							");			
			insQry.append("		processedServicesStatus,			");		
			insQry.append("		reportLink,							");			
			insQry.append("		responseCodes,						");			
			insQry.append("		addressPart,						");			
			insQry.append("		deathscreenResult,					");		
			insQry.append("		telephonePart,						");			
			insQry.append("		drivingLicencePart,					");		
			insQry.append("		nHSPart,							");				
			insQry.append("		nIPart,								");				
			insQry.append("		sanctionPart,						");			
			insQry.append("		passportPart,						");			
			insQry.append("		birthPart,							");			
			insQry.append("		bankAccountPart,					");			
			insQry.append("		bankAccountVerify,					");		
			insQry.append("		insolvencyResult,					");		
			insQry.append("		iPGEO,								");				
			insQry.append("		other,								");				
			insQry.append("		createdDate)						");			
			insQry.append(" VALUES (? , ? , ? , ? , ? , ? , ? ,		");
			insQry.append(" ? , ? , ? , ? , ? , ? , ? , ? , ? ,		");
			insQry.append(" ? , ? , ? , ? , ? , ? , ? , ? , ? ,		");
			insQry.append(" ? , ? , ? , ? , ? , ? , GETDATE())		");

			params.add(storeResult);	//responseId
			paramTypes.add(0);
			
			params.add(uvDetails[0]);	//requestId
			paramTypes.add(0);
			params.add(hmResponse.get("ApplicationID"));	//applicationId
			paramTypes.add(0);
			params.add(uvDetails[1]);	//groupId
			paramTypes.add(0);
			params.add(uvDetails[2]);	//userId
			paramTypes.add(0);
			params.add(uvDetails[3]);	//loginId
			paramTypes.add(0);
			params.add(uvDetails[4]);	//rgtn
			paramTypes.add(0);

			params.add(hmResponse.get("StoreIdentifier"));	//storeIdentifier
			paramTypes.add(0);
			params.add(hmResponse.get("MerchantIdentifier"));	//merchantIdentifier
			paramTypes.add(0);
			params.add(hmResponse.get("ClientTransactionID"));	//clientTransactionId
			paramTypes.add(0);
			params.add(hmResponse.get("TransactionStatus"));	//transactionStatus
			paramTypes.add(0);
			params.add(hmResponse.get("ApprovedAmount"));	//approvedAmount
			paramTypes.add(0);
			params.add(hmResponse.get("TransactionScore"));	//transactionScore
			paramTypes.add(0);
			params.add(hmResponse.get("RiskScore"));	//riskScore
			paramTypes.add(0);
			params.add(hmResponse.get("ProcessedServicesStatus"));	//processedServicesStatus
			paramTypes.add(0);
			params.add(hmResponse.get("ReportLink"));	//reportLink
			paramTypes.add(0);

			params.add(uvDetails[22].equalsIgnoreCase("GB") ? hmResponse.get("ResponseCodes") : "");	//responseCodes
			paramTypes.add(0);
			params.add("");	//addressPart
			paramTypes.add(0);
			params.add("");	//deathscreenResult
			paramTypes.add(0);
			params.add("");	//telephonePart
			paramTypes.add(0);
			params.add("");	//drivingLicencePart
			paramTypes.add(0);
			params.add("");	//nHSPart
			paramTypes.add(0);
			params.add("");	//nIPart
			paramTypes.add(0);
			params.add("");	//sanctionPart
			paramTypes.add(0);
			params.add("");	//passportPart
			paramTypes.add(0);
			params.add("");	//birthPart
			paramTypes.add(0);
			params.add("");	//bankAccountPart
			paramTypes.add(0);
			params.add("");	//bankAccountVerify
			paramTypes.add(0);
			params.add("");	//insolvencyResult
			paramTypes.add(0);
			params.add("");	//iPGEO
			paramTypes.add(0);
			params.add("");	//other
			paramTypes.add(0);
			
			try
			{
				insertResult = repository.executeQuery(insQry, params, paramTypes,uvDetails[1]);
			}
			catch(Throwable t)
			{
				Logger.log("Error in storeResponse", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
				insertResult	= -1;	
			}
			finally
			{
				insQry 		= null;
				params		= null;
				paramTypes	= null;
				hmResponse  = null;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in readResponse", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
		}
		
		return insertResult;
	}
	
	public ArrayList getUserVerificationResult(String groupId,String userId, String loginId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();	

		query.append(" SELECT								");
		query.append("		resultId,						");//0
		query.append("		responseId,						");
		query.append("		requestId,						");
		query.append("		applicationID,					");	
		query.append("		groupId,						");	
		query.append("		userId,							");//5	
		query.append("		loginId,						");	
		query.append("		rgtn,							");
		query.append("		storeIdentifier,				");		
		query.append("		merchantIdentifier,				");	
		query.append("		clientTransactionID,			");//10	
		query.append("		transactionStatus,				");
		query.append("		approvedAmount,					");	 
		query.append("		transactionScore,				");	
		query.append("		riskScore,						");
		query.append("		processedServicesStatus,		");//15 
		query.append("		reportLink,						");		
		query.append("		responseCodes,					");
		query.append("		addressPart,					");		
		query.append("		deathscreenResult,				");	
		query.append("		telephonePart,					");//20	
		query.append("		drivingLicencePart,				");	
		query.append("		nHSPart,						");		
		query.append("		nIPart,							");	
		query.append("		sanctionPart,					");		
		query.append("		passportPart,					");//25	
		query.append("		birthPart,						");		
		query.append("		bankAccountPart,				");	
		query.append("		bankAccountVerify,				");	
		query.append("		insolvencyResult,				");	
		query.append("		iPGEO,							");//30			
		query.append("		other,							");		
		query.append("		createdDate						");//32						
		query.append(" FROM 								"); 
		query.append("		userVerificationResult 			"); 
		query.append(" WHERE 								"); 
		query.append("		groupId		= ?					"); 
		query.append("	AND	loginId		= ?					"); 
		query.append("	AND	userId		= ?					"); 

		params.add(groupId);
		paramTypes.add(0);
		params.add(loginId);
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);

		try
		{
			//Logger.log("getUserVerificationResult"+query + " \n  params : " + params, "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getUserVerificationResult", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public int addUserverificationRequest(ArrayList data)
	{

		ArrayList<Object> params 		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes 	= new ArrayList<Integer>();
		StringBuffer insQry 			= new StringBuffer();
		int insertResult 				= -1;

		try
		{
			insQry.append("	INSERT INTO UserVerificationRequest			"); 
			insQry.append("		   (groupId,							"); 
			insQry.append("		   userId,							    "); 
			insQry.append("		   loginId,							    "); 
			insQry.append("		   rgtn,							    "); 
			insQry.append("		   mobileNumber,						"); 
			insQry.append("		   gender,							   	"); 
			insQry.append("		   forename,							"); 
			insQry.append("		   middlename,							"); 
			insQry.append("		   surname,							    "); 
			insQry.append("		   emailAddress,						"); 
			insQry.append("		   ipAddress,							"); 
			insQry.append("		   dlNumber,							"); 
			insQry.append("		   dlMailSort,							"); 
			insQry.append("		   dateOfBirth,							"); 
			insQry.append("		   buildingName,						"); 
			insQry.append("		   buildingNumber,						"); 
			insQry.append("		   flatNumber,							"); 
			insQry.append("		   street,							   	"); 
			insQry.append("		   city,							   	"); 
			insQry.append("		   county,							   	"); 
			insQry.append("		   postCode,						    "); 
			insQry.append("		   country,							    "); 
			insQry.append("		   homePhone,							"); 
			insQry.append("		   nin,								    "); 
			insQry.append("		   mrzLine2,							"); //passportMRZ
			insQry.append("		   accNumber,							"); 
			insQry.append("		   accType,							   	"); 
			insQry.append("		   sortCode,							"); 
			insQry.append("		   bankName,							"); 	
			insQry.append("		   postedFlag,							"); 
			insQry.append("		   createdDate,							");
			insQry.append("		   sin,									"); 
			insQry.append("		   uniqueIdentifierType,				"); 
			insQry.append("		   uniqueIdentifierValue)				"); 
			insQry.append("		 (SELECT							   	"); 
			insQry.append("			a.groupId,						   	"); 
			insQry.append("			a.userId,						   	"); 
			insQry.append("			a.loginId,						   	"); 
			insQry.append("			d.rgtn,							   	"); 
			insQry.append("			a.mobile,						   	"); 
			insQry.append("			b.gender,						   	"); 
			insQry.append("			a.firstName forename,				"); 
			insQry.append("			a.middlename,						"); 
			insQry.append("			a.lastName surname,					"); 
			insQry.append("			a.emailId emailAddress,				"); 
			insQry.append("			h.ipAddress,						");  
			insQry.append("			a.drivingLicenseNo dlNumber,		"); 
			insQry.append("			'false' dlMailSort,					"); 
			insQry.append("			b.dob dateOfBirth,					"); 
			insQry.append("			a.address2 buildingName,			"); 
			insQry.append("			a.address1 buildingNumber,			"); 
			insQry.append("			a.address3 flatNumber,				"); 
			insQry.append("			a.street street,					"); 
			insQry.append("			a.city,							    "); 
			insQry.append("			a.state county,						"); 
			insQry.append("			a.zip postCode,						"); 
			insQry.append("			d.sendCountryCode ,					");  
			insQry.append("			a.telno homePhone,					"); 
			insQry.append("			a.nin,							    "); 
			insQry.append("			a.mrzLine2 mrzLine2,					   			"); 
			insQry.append("			CASE WHEN d.sendModeCode='CIP'				   		"); 
			insQry.append("			THEN e.accountNo WHEN d.sendModeCode='IBTR'		   	"); 
			insQry.append("			THEN f.accountNo WHEN d.sendModeCode='WIRE'		   	");
			insQry.append("			THEN i.accountNo WHEN d.sendModeCode='ACH' OR d.sendModeCode='PAD'"); 
			insQry.append("			THEN '' END 'Account No',				  		 	"); 	
			insQry.append("			'' 'accType',						   				"); 
			insQry.append("			CASE WHEN d.sendModeCode='ACH' OR d.sendModeCode='PAD' "); 
			insQry.append("			THEN i.routingNumber 							   	"); 
			insQry.append("			ELSE '' END 'sortCode',						"); 
			insQry.append("			CASE WHEN d.sendModeCode='CIP'				   		"); 
			insQry.append("			THEN e.bankName WHEN d.sendModeCode='IBTR'		    "); 
			insQry.append("			THEN f.bankName WHEN d.sendModeCode='WIRE'		    "); 
			insQry.append("			THEN i.bankName WHEN d.sendModeCode='ACH' OR d.sendModeCode='PAD'"); 
			insQry.append("			THEN g.bankName END 'bankName',				   	    "); 
			insQry.append("			'P' postedFlag,						   				"); 
			insQry.append("			GETDATE(),						   					"); 
			insQry.append("			a.sin,							   					");
			insQry.append("			a.uniqueIdentifierType,			   					"); 
			insQry.append("			a.uniqueIdentifierValue		   						"); 
			insQry.append("	   FROM									   					"); 
			insQry.append("			SENDER a, UserMaster b, 			   				"); 		
			insQry.append("			 Transactions d						   				"); 
			insQry.append("					LEFT JOIN TxnCipDtls e ON d.rgtn = e.rgtn   "); 
			insQry.append("					LEFT JOIN TxnIbtrDtls f ON d.rgtn = f.rgtn  "); 
			insQry.append("					LEFT JOIN TxnWireDtls g ON d.rgtn = g.rgtn  "); 
			insQry.append("					LEFT JOIN TxnAchDtls i ON d.rgtn = i.rgtn,  "); 
			insQry.append("			TransactionTechnicalDetails h				   		"); 			
			insQry.append("		WHERE								   					"); 
			insQry.append("			a.groupId = b.groupId					   			"); 
			insQry.append("		AND a.loginId = b.loginId					   			"); 
			insQry.append("		AND a.userId  = b.userId					   			"); 
			insQry.append("		AND d.rgtn	  = h.rgtn					   				"); 
			insQry.append("		AND a.groupId = ?						   				"); 
			insQry.append("		AND a.loginId = ?						   				"); 
			insQry.append("		AND a.userId  = ? 						   				"); 
			insQry.append("		AND d.rgtn	  = ? )						   				");
					
			params.add((String) data.get(0));// groupId
			paramTypes.add(0);
			params.add((String) data.get(1));// loginId
			paramTypes.add(0);
			params.add((String) data.get(2));// userId
			paramTypes.add(0);
			params.add((String) data.get(3));// rgtn
			paramTypes.add(0);

			try {
				
				insertResult = repository.executeQuery(insQry, params,paramTypes,(String) data.get(0));
				//Logger.log("addUserverificationRequest : " + insertResult,"GroupCustomerRiskLimit.java","GroupCustomerRiskLimit", null, Logger.INFO);
			}

			catch (Throwable t) 
			{
				
				Logger.log("Error in query outer try" + t,"GroupCustomerRiskLimit.java","GroupCustomerRiskLimit", null, Logger.INFO);
				
			}
		} 
		catch (Throwable t)
		{
			
			Logger.log("addUserverificationRequest outer catch : "+ insertResult + " " + t, "GroupCustomerRiskLimit.java","GroupCustomerRiskLimit", null, Logger.INFO);
		}
		finally
		{
			insQry 		= null;
			params 		= null;
			paramTypes 	= null;
		}

		return insertResult;
	}
	
	public ArrayList getSenderTxnLimitData(ArrayList userLimitData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	

		query.append(" SELECT							");  
		query.append("		groupId,					");
		query.append("		userId,						");
		query.append("		loginId,					");
		query.append("		roleId,						");
		query.append("		sendCountryCode,			");
		query.append("		sendCurrencyCode,			");
		query.append("		recvCountryCode,			");
		query.append("		recvCurrencyCode,			");
		query.append("		txnAmtDailyLimit,			");
		query.append("		dailyTxnNoLimit,			");
		query.append("		txnAmtWeeklyLimit,			");
		query.append("		weeklyTxnNoLimit,			");
		query.append("		txnAmtMonthlyLimit,			");
		query.append("		monthlyTxnNoLimit,			");
		query.append("		txnAmtQuarterlyLimit,		");
		query.append("		quarterlyTxnNoLimit,		");
		query.append("		txnAmtHalfyearlyLimit,		");
		query.append("		halfyearlyTxnNoLimit,		");
		query.append("		txnAmtAnnualLimit,			");
		query.append("		annualTxnNoLimit,			");
		query.append("		pendingAmt,					");
		query.append("		pendingTxns					");
		query.append(" FROM 							"); 
		query.append(" 		SenderTransactionDetails	"); 
		query.append(" WHERE 							"); 
		query.append("		groupId				= ?		"); 
		query.append(" AND	loginId				= ?		");
		query.append(" AND	sendCountryCode		= ?		");
		query.append(" AND	sendCurrencyCode	= ?		");
		query.append(" AND	recvCountryCode		= ?		");
		query.append(" AND	recvCurrencyCode	= ?		");

		params		= new ArrayList<Object>();
		paramTypes	= new ArrayList<Integer>();
		
		params.add((String)userLimitData.get(0));
		paramTypes.add(0);
		params.add((String)userLimitData.get(1));
		paramTypes.add(0);
		params.add((String)userLimitData.get(2));
		paramTypes.add(0);
		params.add((String)userLimitData.get(3));
		paramTypes.add(0);
		params.add((String)userLimitData.get(4));
		paramTypes.add(0);
		params.add((String)userLimitData.get(5)); 
		paramTypes.add(0);
		
		try
		{			
			result = repository.getRepositoryItems(query, params, paramTypes,(String)userLimitData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getSenderTxnLimitData ", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}

		return result;
	}
	
	public int updateSenderTxnLimitData(ArrayList recordList)
	{
		ArrayList queries							 = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params					 = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer updQry							 = new StringBuffer();
		int updateResult							 = -1;	
		
		try
		{
			for(int x=0; x<recordList.size()-4; x=x+18)
			{
				updQry		= new StringBuffer();
			
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				updQry.append(" UPDATE SenderTransactionDetails SET		");
				updQry.append(" 	txnAmtDailyLimit	= ?,			");
				updQry.append(" 	dailyTxnNoLimit		= ?,			");
				updQry.append(" 	txnAmtWeeklyLimit 	= ?,			");
				updQry.append(" 	weeklyTxnNoLimit 	= ?,			");
				updQry.append(" 	txnAmtMonthlyLimit 	= ?,			");
				updQry.append(" 	monthlyTxnNoLimit 	= ?,			");
				updQry.append(" 	txnAmtQuarterlyLimit = ?,			");
				updQry.append(" 	quarterlyTxnNoLimit = ?,			");
				updQry.append(" 	txnAmtHalfyearlyLimit = ?,			");
				updQry.append(" 	halfyearlyTxnNoLimit = ?,			");
				updQry.append(" 	txnAmtAnnualLimit = ?,				");
				updQry.append(" 	annualTxnNoLimit = ?,				");
				updQry.append(" 	pendingAmt		= ?,				");
				updQry.append(" 	pendingTxns		= ?					"); 	
				updQry.append(" WHERE						");
				updQry.append("		groupId			= ?		"); 
				updQry.append(" AND	userId			= ?		"); 
				updQry.append(" AND	loginId			= ?		"); 
				updQry.append(" AND	roleId			= ?		");
				updQry.append(" AND	sendCountryCode		= ?		");
				updQry.append(" AND	sendCurrencyCode	= ?		");
				updQry.append(" AND	recvCountryCode		= ?		");
				updQry.append(" AND	recvCurrencyCode	= ?		");

				queries.add(updQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)recordList.get(x+8));
				paramTypes.add(0);
				params.add((String)recordList.get(x+9));
				paramTypes.add(0);
				params.add((String)recordList.get(x+10));
				paramTypes.add(0);
				params.add((String)recordList.get(x+11));
				paramTypes.add(0);
				params.add((String)recordList.get(x+12));
				paramTypes.add(0);
				params.add((String)recordList.get(x+13));
				paramTypes.add(0);
				params.add((String)recordList.get(x+14));
				paramTypes.add(0);
				params.add((String)recordList.get(x+15));
				paramTypes.add(0);
				params.add((String)recordList.get(x+16));
				paramTypes.add(0);
				params.add((String)recordList.get(x+17));
				paramTypes.add(0);
				params.add((String)recordList.get(x+18));
				paramTypes.add(0);
				params.add((String)recordList.get(x+19));
				paramTypes.add(0);
				params.add((String)recordList.get(x+20));
				paramTypes.add(0);
				params.add((String)recordList.get(x+21));
				paramTypes.add(0);
				params.add((String)recordList.get(x+4));
				paramTypes.add(0);
				params.add((String)recordList.get(x+5));
				paramTypes.add(0);
				params.add((String)recordList.get(x+6));
				paramTypes.add(0);
				params.add((String)recordList.get(x+7));
				paramTypes.add(0);
				params.add((String)recordList.get(0));
				paramTypes.add(0);
				params.add((String)recordList.get(1));
				paramTypes.add(0);
				params.add((String)recordList.get(2));
				paramTypes.add(0);
				params.add((String)recordList.get(3));
				paramTypes.add(0);
				
				paramsList.add(params);
				paramTypesList.add(paramTypes);
			}
			try 
			{
				updateResult = repository.executeBatch(queries, paramsList, paramTypesList,(String)recordList.get(4));
			}
			catch (Throwable t) 
			{
				updateResult = -1;
				Logger.log("Error in updateSenderTxnLimitData inner catch", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
			}
		}
		catch(Throwable t)
		{
			updateResult = -1;
			Logger.log("Error in updateSenderTxnLimitData outer catch", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
		}
		finally
		{
			updQry         = null;
			queries	       = null;
			params         = null;
			paramTypes     = null;
			paramsList     = null;
			paramTypesList = null;
		}

		return updateResult;
	}
	
	public ArrayList getTxnRiskScoreDetails(ArrayList riskScoreData)	
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		query.append("	SELECT						");                    
		query.append("		a.rgtn,					");//0                  
		query.append("		a.RiskScoreDtls,		");//1                  
		query.append("		a.RiskScore,			");//2                  
		query.append("		a.riskResult,			");//3                  
		query.append("		a.createdDate,			");//4
		query.append("		a.updatedDate,			");//5
		query.append("		b.txnRefNo				");//6
		query.append("	FROM						");
		query.append("		TxnRiskScoreDetails	a,	");
		query.append("		Transactions b			");
		query.append("	WHERE						");
		query.append("	a.createdDate BETWEEN CONVERT(datetime, ? + ' 00:00',104) and CONVERT(datetime, ? + ' 23:59',104) ");
		query.append("	AND b.sendGroupId = ?		");
		query.append("	AND a.rgtn = b.rgtn			");
		query.append("	AND b.sendCountryCode = ?			");
				
		params.add((String)riskScoreData.get(0)); //dateFrom 
		paramTypes.add(0);	
		params.add((String)riskScoreData.get(1)); //dateTo
		paramTypes.add(0);
		params.add((String)riskScoreData.get(2)); //groupId
		paramTypes.add(0);
		params.add((String)riskScoreData.get(8)); //countryCode
		paramTypes.add(0);

		if(!((String)riskScoreData.get(3)).equals("")) //rgtn
		{
			query.append(" AND		a.rgtn = ?		");
			params.add(((String)riskScoreData.get(3)).trim());
			paramTypes.add(0);
		}

		if(!((String)riskScoreData.get(4)).equals("") && !((String)riskScoreData.get(5)).equals("")) //min & max
		{
			query.append(" AND	a.RiskScore between ? and ?	");
			params.add(((String)riskScoreData.get(4)).trim());
			paramTypes.add(1);
			params.add(((String)riskScoreData.get(5)).trim());
			paramTypes.add(1);
		}

		if(!((String)riskScoreData.get(6)).equals("") && !((String)riskScoreData.get(7)).equals("")) //criteria1 & criteria2
		{
			query.append(" AND	a.riskScoreDtls like ?		");
			params.add("%\""+(String)riskScoreData.get(6)+"\":\""+(String)riskScoreData.get(7)+"\"%");
			paramTypes.add(0);
		}

		query.append(" ORDER BY a.createdDate DESC			");

		try
		{
			result = repository.getRepositoryItems(query,params,paramTypes,(String)riskScoreData.get(2));
		}

		catch(Throwable t)
		{
			Logger.log("Error in getTxnRiskScoreDetails", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
		}

		finally
		{
			query 		= null;
			params 		= null;
			paramTypes  = null;
		}
		return result;
	}
	
	public ArrayList getNewReceiverCount(String rgtnList, String groupId)
	{
		StringBuffer query 				= new StringBuffer();
		ArrayList<Object> params					 = new ArrayList();
		ArrayList<Integer> paramTypes	             = new ArrayList();
		ArrayList result 				= new ArrayList();
		String[] rgtn = rgtnList.split(",");

		if(rgtnList!=null && !rgtnList.equals("") && rgtn.length > 0)
		{ 
			query.append("		SELECT COUNT(rgtn), sendCountryCode		");
			query.append("		FROM						");
			query.append("		(SELECT a.rgtn,				");
			query.append("			CASE WHEN e.riskScoreDtls IS NOT NULL THEN	");
			query.append("					(CASE						");
			query.append("						WHEN e.riskScoreDtls LIKE '%\"NEWRECEIVER\":\"1\"%' THEN '1'			");
			query.append("						WHEN e.riskScoreDtls LIKE '%\"NEWRECEIVER\":\"0\"%' THEN '0'			");
			query.append("					ELSE 'NA' END)	");
			query.append("			ELSE 'NA' END NewReceiver,	");
			query.append("			a.sendCountryCode	");
			query.append("		FROM Transactions a LEFT JOIN TxnRiskScoreDetails e			");
			query.append("		on a.rgtn = e.rgtn			");
			

			if(rgtn.length > 0)
			{
				query.append(" AND (a.rgtn IN	( ");
				
				for(int count = 0 ; count < rgtn.length ; count++)
				{
					if(count == (rgtn.length-1))	
						query.append("? )	");
					else if((count+1) % 999 == 0)
						query.append("? ) OR	a.rgtn	IN ( ");
					else
						query.append("?, ");
					
					params.add(rgtn[count]);
					paramTypes.add(0);
				}
	
				query.append("	) 	");
			}			
			
			query.append("		 ) newRecv					");
			query.append("		WHERE NewReceiver = '1'		");
			query.append("		GROUP BY sendCountryCode		");

			try
			{			
				result = repository.getRepositoryItems(query,params,paramTypes, groupId);
			}
			catch(Throwable t)
			{
				Logger.log("Error in getNewReceiverCount ", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
			}
			finally
			{
				query 		= null;
				params         = null;
				paramTypes     = null;
			}

		}
		else
		{
			Logger.log("Error in getNewReceiverCount ", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", null, Logger.WARNING);
		}
		return result;
	}
	
	public ArrayList getNewTxnCount(String rgtnList, String groupId)
	{
		StringBuffer query 				= new StringBuffer();
		ArrayList<Object> params					 = new ArrayList();
		ArrayList<Integer> paramTypes	             = new ArrayList();
		ArrayList result 				= new ArrayList();
		String[] rgtn = rgtnList.split(",");

		if(rgtnList!=null && !rgtnList.equals("") && rgtn.length > 0)
		{ 
			query.append("		SELECT COUNT(rgtn),sendCountryCode			");
			query.append("		FROM						");
			query.append("		(SELECT a.rgtn,				");
			query.append("			CASE WHEN e.riskScoreDtls IS NOT NULL THEN	");
			query.append("					(CASE						");
			query.append("						WHEN e.riskScoreDtls LIKE '%\"NEWCORRIDOR\":\"1\"%' THEN '1'			");
			query.append("						WHEN e.riskScoreDtls LIKE '%\"NEWCORRIDOR\":\"0\"%' THEN '0'			");
			query.append("					ELSE 'NA' END)	");
			query.append("			ELSE 'NA' END NewCorridorTxn,	");
			query.append("			a.sendCountryCode				");
			query.append("		FROM Transactions a LEFT JOIN TxnRiskScoreDetails e			");
			query.append("		on a.rgtn = e.rgtn			");
			

			if(rgtn.length > 0)
			{
				query.append(" AND (a.rgtn IN	( ");
				
				for(int count = 0 ; count < rgtn.length ; count++)
				{
					if(count == (rgtn.length-1))	
						query.append("? )	");
					else if((count+1) % 999 == 0)
						query.append("? ) OR	a.rgtn	IN ( ");
					else
						query.append("?, ");
					
					params.add(rgtn[count]);
					paramTypes.add(0);
				}
	
				query.append("	) 	");
			}			
			
			query.append("		 ) newTxn					");
			query.append("		WHERE NewCorridorTxn = '1'		");
			query.append("		GROUP BY sendCountryCode		");
			
			try
			{			
				result = repository.getRepositoryItems(query,params,paramTypes, groupId);
			}
			catch(Throwable t)
			{
				Logger.log("Error in getNewTxnCount ", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
			}
			finally
			{
				query 		= null;
				params         = null;
				paramTypes     = null;
			}

		}
		else
		{
			Logger.log("Error in getNewTxnCount ", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", null, Logger.WARNING);
		}
		return result;
	}
	
	public int logUploadDocumentData(ArrayList addData)
	{
			ArrayList<Object> params		= new ArrayList<Object>();
			ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
			StringBuffer query              = new StringBuffer();
			int result 						= -1;	
			
			query.append("	INSERT INTO SenderRiskDocUploadDetails	"); 
			query.append("		   (groupId,						"); 
			query.append("		   userId,							"); 
			query.append("		   loginId,							"); 
			query.append("		   docType,							"); 
			query.append("		   recordStatus,					"); 
			query.append("		   createdBy,						"); 
			query.append("		   createdDate,						"); 
			query.append("		   fileName,						"); 
			query.append("		   uploadDate)						"); 
			query.append("	       VALUES								"); 
			query.append("		  (?,?,?,?,?,?,GETDATE(),?,GETDATE())  	"); 
			

			params.add((String)addData.get(0));//groupId
			paramTypes.add(0);
			params.add((String)addData.get(1));//userId
			paramTypes.add(0);
			params.add((String)addData.get(2));//loginId
			paramTypes.add(0);
			params.add((String)addData.get(3));//docType
			paramTypes.add(0);
			params.add((String)addData.get(4));//recordStatus
			paramTypes.add(0);
			params.add((String)addData.get(5));//createdBy
			paramTypes.add(0);
			params.add((String)addData.get(6));//fileName
			paramTypes.add(0);

		try
		{
			result = repository.executeQuery(query,params,paramTypes,(String)addData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in logUploadDocumentData", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
		}
		finally
		{
			query = null;
			params         = null;
			paramTypes     = null;
		}
		return result;
	}
	
	public ArrayList getKYCCallData(String rgtn, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();
				
		query.append(" SELECT								");
		query.append("		c.groupId,						");//0
		query.append("		c.firstName,					");
		query.append("		c.middleName,					");
		query.append("		c.lastName,						");
		query.append("		c.loginId,						");
		query.append("		b.bookingDate,					");//5
		query.append("		b.sendAmount,					");
		query.append("		b.fircPurpose,					");
		query.append("		CONVERT(varchar, d.dob, 120),	");
		query.append("		c.zip,							");
		query.append("		a.rgtn,							");//10
		query.append("		c.groupId,						");
		query.append("		c.userId,						");
		query.append("		b.sendCountryCode,				");
		query.append("		b.sendCurrencyCode,				");
		query.append("		c.passportNo,					");//15
		query.append("		c.ssn,							");
		query.append("		c.sin,							");
		query.append("		c.nin,							");
		query.append("		c.drivingLicenseNo,				");
		query.append("		a.isNameVerified,				");//20
		query.append("		a.isBeneNameVerified,			");
		query.append("		a.isRelnVerified,				");
		query.append("		a.isTxnReqVerified,				");
		query.append("		a.isAppTxnTimeVerified,			");
		query.append("		a.isTxnAmtVerified,				");//25
		query.append("		a.isNostroDone,					");
		query.append("		a.isTxnPurVerified,				");
		query.append("		a.isCustDobVerified,			");
		query.append("		a.isCustAddVerified,			");
		query.append("		a.isDLPPNIN,					");//30
		query.append("		a.sendRelation,					");
		query.append("		a.remarks,						");
		query.append("		a.isAddLPMatch,					");
		query.append("		a.isIPAddLPMatch,				");
		query.append("		a.isDLPPNINLPMatch,				");//35
		query.append("		a.isIPRGMatch,					");
		query.append("		a.isSDNOFACMatch,				");
		query.append("		c.address1,						");
		query.append("		c.address2,						");
		query.append("		c.city,							");//40
		query.append("		c.state,						");
		query.append("		a.organization,					");
		query.append("		a.yrsInProfession,				");
		query.append("		a.yearlyIncome,					");
		query.append("		a.designation,					");//45
		query.append("		a.maritalStatus,				");
		query.append("		a.updatedDate,					");
		query.append("		b.recvFirstName,				");
		query.append("		b.recvLastName,					");//49
		query.append("		c.telNo,						");//50
		query.append("		c.mobile,						");//51
		query.append("		c.address3,						");//52
		query.append("		c.street,						");//53
		query.append("		c.uniqueIdentifierType,  		");//54
		query.append("		c.uniqueIdentifierValue,		");//55
		query.append("		b.txnRefNo,						");//56
		query.append("		c.address5						");//57
		query.append(" FROM									");
		query.append(" 		Transactions b 					");
		query.append(" LEFT JOIN UserVerificationCallDetails a ");
		query.append(" ON 	a.userId = b.sendUserId 		");
		query.append(" AND  a.rgtn = b.rgtn,				");
		query.append("		Sender c,						");
		query.append("		UserMaster d					");
		query.append(" WHERE								");
		query.append("		b.sendGroupId = c.groupId		");
		query.append(" AND  b.sendUserId = c.userId			");
		query.append(" AND  c.groupId = d.groupId			");
		query.append(" AND  c.userId = d.userId				");
		query.append(" AND  b.rgtn = ?						");
				
		params.add(rgtn);
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getKYCCallData", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public int addUpdateKYCCallData(ArrayList kycCallData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insUpdQry		        = new StringBuffer();
		int insUpdRes		            = -1;

		try
		{
			if(((String)kycCallData.get(28)).equals("N"))
			{
				insUpdQry		= new StringBuffer();

				insUpdQry.append(" INSERT INTO UserVerificationCallDetails    (	 ");
				insUpdQry.append("		rgtn,					 ");
				insUpdQry.append("		groupId,				 ");
				insUpdQry.append("		userId,					 ");
				insUpdQry.append("		loginId,				 ");
				insUpdQry.append("		countryCode,			 ");
				insUpdQry.append("		isNameVerified,			 ");
				insUpdQry.append("		isBeneNameVerified,		 ");
				insUpdQry.append("		isRelnVerified,			 ");
				insUpdQry.append("		isTxnReqVerified,		 ");
				insUpdQry.append("		isAppTxnTimeVerified,	 ");
				insUpdQry.append("		isTxnAmtVerified,		 ");
				insUpdQry.append("		isNostroDone,			 ");
				insUpdQry.append("		isTxnPurVerified,		 ");
				insUpdQry.append("		isCustDobVerified,		 ");
				insUpdQry.append("		isCustAddVerified,		 ");
				insUpdQry.append("		isDLPPNIN,				 ");
				insUpdQry.append("		sendRelation,			 ");
				insUpdQry.append("		remarks,				 ");
				insUpdQry.append("		isAddLPMatch,			 ");
				insUpdQry.append("		isIPAddLPMatch,			 ");
				insUpdQry.append("		isDLPPNINLPMatch,		 ");
				insUpdQry.append("		isIPRGMatch,			 ");
				insUpdQry.append("		isSDNOFACMatch,			 ");
				insUpdQry.append("		organization,			 ");
				insUpdQry.append("		yrsInProfession,		 ");
				insUpdQry.append("		yearlyIncome,			 ");
				insUpdQry.append("		designation,			 ");
				insUpdQry.append("		maritalStatus,			 ");
				insUpdQry.append("		createdBy,				 ");
				insUpdQry.append("		createdDate,			 ");
				insUpdQry.append("		updatedBy,				 ");
				insUpdQry.append("		updatedDate		)		 ");
				insUpdQry.append(" VALUES (					 ");
				insUpdQry.append("		?,					 ");
				insUpdQry.append("		?,					 ");
				insUpdQry.append("		?,					 ");
				insUpdQry.append("		?,					 ");
				insUpdQry.append("		?,					 ");
				insUpdQry.append("		?,					 ");
				insUpdQry.append("		?,					 ");
				insUpdQry.append("		' ',				 ");
				insUpdQry.append("		?,					 ");
				insUpdQry.append("		?,					 ");
				insUpdQry.append("		?,					 ");
				insUpdQry.append("		?,					 ");
				insUpdQry.append("		?,					 ");
				insUpdQry.append("		?,					 ");
				insUpdQry.append("		?,					 ");
				insUpdQry.append("		?,					 ");
				insUpdQry.append("		?,					 ");
				insUpdQry.append("		?,					 ");
				insUpdQry.append("		?,					 ");
				insUpdQry.append("		?,					 ");
				insUpdQry.append("		?,					 ");
				insUpdQry.append("		?,					 ");
				insUpdQry.append("		?,					 ");
				insUpdQry.append("		?,					 ");
				insUpdQry.append("		?,					 ");
				insUpdQry.append("		?,					 ");
				insUpdQry.append("		?,					 ");
				insUpdQry.append("		?,					 ");
				insUpdQry.append("  	?,				 	 ");
				insUpdQry.append("		GETDATE(),			 ");
				insUpdQry.append("		?,					 ");
				insUpdQry.append("		GETDATE()     )		 ");

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)kycCallData.get(0));
				paramTypes.add(0);
				params.add((String)kycCallData.get(1));
				paramTypes.add(0);
				params.add((String)kycCallData.get(2));
				paramTypes.add(0);
				params.add((String)kycCallData.get(3));
				paramTypes.add(0);
				params.add((String)kycCallData.get(4));
				paramTypes.add(0);
				params.add((String)kycCallData.get(5));
				paramTypes.add(0);
				params.add((String)kycCallData.get(6));
				paramTypes.add(0);
				params.add((String)kycCallData.get(7));
				paramTypes.add(0);
				params.add((String)kycCallData.get(8));
				paramTypes.add(0);
				params.add((String)kycCallData.get(9));
				paramTypes.add(0);
				params.add((String)kycCallData.get(10));
				paramTypes.add(0);
				params.add((String)kycCallData.get(11));
				paramTypes.add(0);
				params.add((String)kycCallData.get(12));
				paramTypes.add(0);
				params.add((String)kycCallData.get(13));
				paramTypes.add(0);
				params.add((String)kycCallData.get(14));
				paramTypes.add(0);
				params.add((String)kycCallData.get(15));
				paramTypes.add(0);
				params.add((String)kycCallData.get(16));
				paramTypes.add(0);
				params.add((String)kycCallData.get(17));
				paramTypes.add(0);
				params.add((String)kycCallData.get(18));
				paramTypes.add(0);
				params.add((String)kycCallData.get(19));
				paramTypes.add(0);
				params.add((String)kycCallData.get(20));
				paramTypes.add(0);
				params.add((String)kycCallData.get(21));
				paramTypes.add(0);
				params.add((String)kycCallData.get(22));
				paramTypes.add(0);
				params.add((String)kycCallData.get(23));
				paramTypes.add(0);
				params.add((String)kycCallData.get(24));
				paramTypes.add(0);
				params.add((String)kycCallData.get(25));
				paramTypes.add(0);
				params.add((String)kycCallData.get(26));
				paramTypes.add(0);
				params.add((String)kycCallData.get(27));
				paramTypes.add(0);
				params.add((String)kycCallData.get(27));
				paramTypes.add(0);
			}
			else
			{
				insUpdQry		= new StringBuffer();

				insUpdQry.append(" UPDATE UserVerificationCallDetails	");
				insUpdQry.append(" SET									");
				insUpdQry.append("		isNameVerified = ?,				");
				insUpdQry.append("		isBeneNameVerified = ?,			");
				insUpdQry.append("		isTxnReqVerified = ?,			");
				insUpdQry.append("		isAppTxnTimeVerified = ?,		");
				insUpdQry.append("		isTxnAmtVerified = ?,			");
				insUpdQry.append("		isNostroDone = ?,				");
				insUpdQry.append("		isTxnPurVerified = ?,			"); 
				insUpdQry.append("		isCustDobVerified = ?,			");
				insUpdQry.append("		isCustAddVerified = ?,			");
				insUpdQry.append("		isDLPPNIN = ?,					");
				insUpdQry.append("		sendRelation = ?,				");
				insUpdQry.append("		remarks = ?,					"); 
				insUpdQry.append("		isAddLPMatch = ?,				");
				insUpdQry.append("		isIPAddLPMatch = ?,				");
				insUpdQry.append("		isDLPPNINLPMatch = ?,			");
				insUpdQry.append("		isIPRGMatch = ?,				");
				insUpdQry.append("		isSDNOFACMatch = ?,				");

				insUpdQry.append("		organization = ?,				");
				insUpdQry.append("		yrsInProfession = ?,			");
				insUpdQry.append("		yearlyIncome = ?,				");
				insUpdQry.append("		designation = ?,				");
				insUpdQry.append("		maritalStatus = ?,				");

		//		insUpdQry.append("		createdBy = ?,					");
		//		insUpdQry.append("		createdDate = GETDATE(),		");
				insUpdQry.append("		updatedBy = ?,					");
				insUpdQry.append("		updatedDate = GETDATE()			");
				insUpdQry.append(" WHERE								");
				insUpdQry.append("		rgtn = ?						");
				insUpdQry.append("	AND									");
				insUpdQry.append("		groupId = ?						");
				insUpdQry.append("	AND									");
				insUpdQry.append("		userId = ?						");
				insUpdQry.append("	AND									");
				insUpdQry.append("		loginId = ?						");

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)kycCallData.get(5));
				paramTypes.add(0);
				params.add((String)kycCallData.get(6));
				paramTypes.add(0);
				params.add((String)kycCallData.get(7));
				paramTypes.add(0);
				params.add((String)kycCallData.get(8));
				paramTypes.add(0);
				params.add((String)kycCallData.get(9));
				paramTypes.add(0);
				params.add((String)kycCallData.get(10));
				paramTypes.add(0);
				params.add((String)kycCallData.get(11));
				paramTypes.add(0);
				params.add((String)kycCallData.get(12));
				paramTypes.add(0);
				params.add((String)kycCallData.get(13));
				paramTypes.add(0);
				params.add((String)kycCallData.get(14));
				paramTypes.add(0);
				params.add((String)kycCallData.get(15));
				paramTypes.add(0);
				params.add((String)kycCallData.get(16));
				paramTypes.add(0);
				params.add((String)kycCallData.get(17));
				paramTypes.add(0);
				params.add((String)kycCallData.get(18));
				paramTypes.add(0);
				params.add((String)kycCallData.get(19));
				paramTypes.add(0);
				params.add((String)kycCallData.get(20));
				paramTypes.add(0);
				params.add((String)kycCallData.get(21));
				paramTypes.add(0);
				params.add((String)kycCallData.get(22));
				paramTypes.add(0);
				params.add((String)kycCallData.get(23));
				paramTypes.add(0);
				params.add((String)kycCallData.get(24));
				paramTypes.add(0);
				params.add((String)kycCallData.get(25));
				paramTypes.add(0);
				params.add((String)kycCallData.get(26));
				paramTypes.add(0);
//				params.add((String)kycCallData.get(27));
//				paramTypes.add(0);
				params.add((String)kycCallData.get(27));
				paramTypes.add(0);

				params.add((String)kycCallData.get(0));
				paramTypes.add(0);
				params.add((String)kycCallData.get(1));
				paramTypes.add(0);
				params.add((String)kycCallData.get(2));
				paramTypes.add(0);
				params.add((String)kycCallData.get(3));
				paramTypes.add(0);
			}

			try 
			{
				insUpdRes = repository.executeQuery(insUpdQry, params, paramTypes,(String)kycCallData.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in addUpdateKYCCallData", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
				insUpdRes = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in addUpdateKYCCallData", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
			insUpdRes = -1;
		}
		finally
		{
			params     = null;
			paramTypes = null;
			insUpdQry  = null;
		}

		return insUpdRes;
	}
	
	public boolean isCustNewTxn(String groupId, String loginId, String countryCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();
		
		query.append(" SELECT sendCountryCode 							");
		query.append(" FROM Transactions g ,TransactionStatusDetails h 	"); 
		query.append(" WHERE g.rgtn = h.rgtn							");		
		query.append(" 		AND h.statusCode IN  (152,122,201,202,203,403) 	");
		query.append(" 		AND h.recordStatus = 'A' 					");
		query.append(" 		AND g.sendGroupId = ? 						");
		query.append(" 		AND g.sendLoginId = ? 						");
		query.append(" 		AND g.sendCountryCode = ?					");
		query.append(" GROUP BY sendCountryCode 						");

		params.add(groupId);
		paramTypes.add(0);
		params.add(loginId);
		paramTypes.add(0);	
		params.add(countryCode);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in newCorridorCheck", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
		}
		
		if(result != null && result.size() > 0)
			return false;
		else
			return true;
	}
	
	public int insertUploadDocumentData(ArrayList uploadData)
	{
		ArrayList result							= new ArrayList();
		ArrayList queries							= new ArrayList();
		ArrayList<ArrayList<Object>> paramsList 	= new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params	  = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer selQry			  = new StringBuffer();
		StringBuffer insQry			  = new StringBuffer();
		StringBuffer delQry			  = new StringBuffer();
		int insResult				  = -1;
		String details				  = "";

		selQry		= new StringBuffer();

		selQry.append(" SELECT							");
		selQry.append("		 srduId,					");//0
		selQry.append("		 createdBy,					");
		selQry.append("		 createdDate				");
		selQry.append(" FROM							");
		selQry.append(" 	 SenderRiskDocUploadDetails	");
		selQry.append(" WHERE							");
		selQry.append("		 groupId  = ?				");
		selQry.append(" AND  userId = ?					");
		selQry.append(" AND  loginId = ?				");
		selQry.append(" AND  docType = ?				");
		selQry.append(" AND  recordStatus =  'P'		");

		params.add((String)uploadData.get(0));//groupId
		paramTypes.add(0);
		params.add((String)uploadData.get(1));//userId
		paramTypes.add(0);
		params.add((String)uploadData.get(2));//loginId
		paramTypes.add(0);
		params.add((String)uploadData.get(3));//docType
		paramTypes.add(0);

		try
		{
			try
			{
				result = repository.getRepositoryItems(selQry, params, paramTypes,(String)uploadData.get(0));
			}
			catch(Throwable t)
			{
				Logger.log("Error in insertUploadDocumentData select query", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
				insResult = -1;
			}

			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
			String todayDate = sdf.format(new Date());
			
			if(result != null && result.size() > 0)
			{
				String[] tempArr = (String[]) result.get(0);
				details = tempArr[1]+"~"+tempArr[2];
			}
			else
				details = (String)uploadData.get(2)+"~"+todayDate;

			delQry		= new StringBuffer();

			delQry.append(" DELETE FROM SenderRiskDocUploadDetails ");
			delQry.append("	WHERE 						");
			delQry.append("		groupId	= ?				");
			delQry.append("	AND	userId	= ?				");
			delQry.append("	AND	loginId	= ?				");
			delQry.append("	AND	docType = ?				"); 
			delQry.append("	AND	recordStatus = 'P'		");

			queries.add(delQry.toString());

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)uploadData.get(0));//groupId
			paramTypes.add(0);
			params.add((String)uploadData.get(1));//userId
			paramTypes.add(0);
			params.add((String)uploadData.get(2));//loginId
			paramTypes.add(0);
			params.add((String)uploadData.get(3));//docType
			paramTypes.add(0);

			paramsList.add(params);
			paramTypesList.add(paramTypes);

			for(int i=0; i<uploadData.size()-9; i=i+1)
			{
				insQry		= new StringBuffer();

				insQry.append("	INSERT INTO SenderRiskDocUploadDetails	");
				insQry.append("		( groupId,							");
				insQry.append("		  userId,							");
				insQry.append("		  loginId,							");
				insQry.append("		  docType,							");
				insQry.append("		  recordStatus,						");
				insQry.append("		  createdBy,						");
				insQry.append("		  createdDate,						");
				insQry.append("		  fileName,							");
				insQry.append("		  uploadedBy,						");
				insQry.append("		  uploadDate )						");
				insQry.append("	VALUES									");
				insQry.append("		( ?,								");
				insQry.append("		  ?,							");
				insQry.append("		  ?,							");
				insQry.append("		  ?,							");
				insQry.append("		  ?,							");
				insQry.append("		  ?,							");
				insQry.append("		  ?,							");
				insQry.append("		  ?,							");
				insQry.append("		  ?,							");
				insQry.append("		  GETDATE() )					");
		
				queries.add(insQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)uploadData.get(0));//groupId
				paramTypes.add(0);
				params.add((String)uploadData.get(1));//userId
				paramTypes.add(0);
				params.add((String)uploadData.get(2));//loginId
				paramTypes.add(0);
				params.add((String)uploadData.get(3));//docType
				paramTypes.add(0);
				params.add((String)uploadData.get(4));//recordStatus
				paramTypes.add(0);
				params.add(details.split("~")[0]);//createdBy
				paramTypes.add(0);
				params.add(details.split("~")[1]);//createdDate
				paramTypes.add(0);
				params.add((String)uploadData.get(i+9));//fileName
				paramTypes.add(0);
				params.add((String)uploadData.get(8));//uploadedBy
				paramTypes.add(0);

				paramsList.add(params);
				paramTypesList.add(paramTypes);
			}

			try
			{
				insResult = repository.executeBatch(queries, paramsList, paramTypesList,(String)uploadData.get(0));

				if(insResult >= 0)
				{
					EventHandler eh = new EventHandler();
					eh.setGroupId((String)uploadData.get(0));
					eh.setUserId((String)uploadData.get(1));
					eh.setLoginId((String)uploadData.get(2));
					eh.setMailBody((String)uploadData.get(7));

					if(((String)uploadData.get(5)).equals("Y"))
					{
						eh.setEventName(Constants.SENDER_KYCDOC_UPLOAD_MAIL);
						eh.raiseEvent();
					}
					
					if(((String)uploadData.get(6)).equals("Y"))
					{
						eh.setSubject("KYC Document - " + ((String)uploadData.get(2)).toUpperCase());
						eh.setEventName(Constants.ADMIN_KYCDOC_UPLOAD_MAIL);
						eh.raiseEvent();
					}
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in insertUploadDocumentData inner catch", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
				insResult = -1;
			}
		}
		catch(Throwable t)
		{
			insResult = -1;
			Logger.log("Error in insertUploadDocumentData outer catch", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
		}
		finally
		{
			selQry		   = null;
			delQry		   = null;
			insQry         = null;
			result		   = null;
			queries	       = null;
			params         = null;
			paramTypes     = null;
			paramsList     = null;
			paramTypesList = null;
		}

		return insResult;
	}
	
	public ArrayList getKycDocDetails(ArrayList data)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();
		try
		{
			query.append("   SELECT DISTINCT																	");           
			query.append("			a.loginId,																	"); //0           
			query.append(" 			a.userId,																	");           
			query.append("			a.docType,																	");           
			query.append(" 			a.createdDate,																"); 
			query.append(" 			a.recordStatus,																"); 
			query.append(" 			a.fileName,																	"); //5
			query.append(" 			a.uploadDate,																"); 
			query.append(" 			a.createdBy,																"); 
			query.append(" 			a.uploadedBy																"); //8
			query.append("   FROM	SenderRiskDocUploadDetails a,												");           
			query.append("			Sender b,																	");           
			query.append("			Transactions c ,															");           
			query.append(" 			transactiontechnicaldetails d												");           
			query.append("   WHERE		a.groupId= ?															");           
			
			if((((String)data.get(6)).equals("")))
			{
				query.append("		AND 	a.createdDate BETWEEN CONVERT(datetime, ? + ' 00:00',104)			");   
				query.append(" 	AND		CONVERT(datetime, ? + ' 23:59',104) 									"); 
			}
					  
					  
			query.append("  AND		 a.userId = b.userId														");           
			query.append("  AND		a.groupId = b.groupId														");           
			query.append("  AND		a.groupId = c.sendGroupId													");           
			query.append("  AND		a.userId = c.sendUserId														");           
			query.append("  AND		c.sendCountryCode= ?														");
			
			if(!(((String)data.get(5)).equals("")))
			{
				 query.append("   AND	  a.recordstatus	= ?													");  
			}

			if(!(((String)data.get(4)).equals("")))
			{
				 query.append("   	  AND a.userId	= ?															"); 
			}

			if(!(((String)data.get(6)).equals("")))
			{
				 query.append("   	  AND a.loginId	= ?															"); 
			}


			query.append("  AND		a.LoginId NOT LIKE 'rg^_%' ESCAPE '^'										");           
			query.append("  AND		a.LoginId NOT LIKE '%@remit.in'												");           
			query.append("  AND		a.LoginId NOT LIKE '%@remitguru.com'										");           
			query.append("  AND		d.ipAddress NOT IN ('175.100.145.74',										");           
			query.append(" 				  '27.106.72.217',														");
			query.append(" 				  '45.117.221.162',														");
			query.append(" 				  '183.87.208.154',														");           
			query.append(" 				  '175.100.145.89')														");           
			query.append("   ORDER BY a.createdDate desc														");           
																																	  
			
			params.add(((String)data.get(1)));//groupId
			paramTypes.add(0);
			if((((String)data.get(6)).equals("")))
			{
				params.add((String)data.get(2));//from date
				paramTypes.add(0);
				params.add((String)data.get(3));//To date
			paramTypes.add(0);	
			}
			
			params.add(((String)data.get(0)));//country
			paramTypes.add(0);			
			if(!(((String)data.get(5)).equals("")))
			{
				params.add((String)data.get(5));//status
				paramTypes.add(0);
			}
			if(!(((String)data.get(4)).equals("")))
			{
				params.add((String)data.get(4));//userId
				paramTypes.add(0);
			}	
			if(!(((String)data.get(6)).equals("")))
			{
				params.add((String)data.get(6));//login
				paramTypes.add(0);
			}	
			
			try
			{				
				result = repository.getRepositoryItems(query, params, paramTypes,((String)data.get(1)));
			}
			catch(Throwable t)
			{
				Logger.log("Error in getKycDocDetails in inner catch ", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
			}
		}	
		catch(Throwable  t)
		{
			Logger.log("Error in getKycDocDetails in outer catch ", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
		}
		finally
		{
			params         = null;
			paramTypes     = null;
			query         = null;
		}
		return result;
	}	
	
	public int deleteRiskDocUploadReq(ArrayList DocUploadData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer delQry				= new StringBuffer();
		int deleteResult				= -1;

		try
		{
			delQry.append(" DELETE FROM SenderRiskDocUploadDetails  ");
			delQry.append(" WHERE									");
			delQry.append("		groupId = ?							");
			delQry.append("	AND userId = ?							");
			delQry.append(" AND loginId = ?							");
			delQry.append(" AND docType = ?							");
			delQry.append(" AND recordStatus = ?			        ");
			
			params.add((String)DocUploadData.get(0));
			paramTypes.add(0);
			params.add((String)DocUploadData.get(1));
			paramTypes.add(0);
			params.add((String)DocUploadData.get(2));
			paramTypes.add(0);
			params.add((String)DocUploadData.get(3));
			paramTypes.add(0);
			params.add((String)DocUploadData.get(4));
			paramTypes.add(0);

			try 
			{
				deleteResult = repository.executeQuery(delQry, params, paramTypes,(String)DocUploadData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in deleteRiskDocUploadReq", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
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
			Logger.log("Error in deleteRiskDocUploadReq outer", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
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
	
	public int addBlackListedDetails(ArrayList blackListedData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList isExistBlackListedData		= new ArrayList();
		StringBuffer insQry		        = new StringBuffer();
	   int insertResult		            = -1;

		try
		{
			isExistBlackListedData.add(blackListedData.get(0));
			isExistBlackListedData.add(blackListedData.get(1));
			isExistBlackListedData.add(blackListedData.get(2));
			isExistBlackListedData.add(blackListedData.get(3));
			isExistBlackListedData.add(blackListedData.get(4));
			isExistBlackListedData.add(blackListedData.get(5));
			isExistBlackListedData.add(blackListedData.get(6));
			isExistBlackListedData.add(blackListedData.get(7));
			isExistBlackListedData.add((String)blackListedData.get(13));
			
			
			int result = checkBlackListedDetailsExists(isExistBlackListedData);

			if (result != -9)
			{
				insQry.append(" INSERT INTO BlackListMaster (			");
				insQry.append("		firstName,							");
				insQry.append("		lastName,							");
				insQry.append("		emailId,							");
				insQry.append("		dob,								");
				insQry.append("		ipAddress,							");
				insQry.append("		accountNo,							");
				insQry.append("		uniqueIdentifierType,				");
				insQry.append("		uniqueIdentifierValue,				");
				insQry.append("		remark,								");
				insQry.append("		isActive,							");
				insQry.append("		createdBy,							");
				insQry.append("		createdDate,						");
				insQry.append("		updatedBy,							");
				insQry.append("		upDatedDate,						");
				insQry.append("		blType,								");
				insQry.append("		groupId,							");
				insQry.append("		contactNumber) VALUES (				");
				insQry.append("		? , 								");
				insQry.append("		? , 								");
				insQry.append("		? , 								");
				insQry.append("		CONVERT(datetime, ? + ' 00:00',104),");
				insQry.append("		? , 								");
				insQry.append("		? , 								");
				insQry.append("		? , 								");
				insQry.append("		? , 								");
				insQry.append("		? , 								");
				insQry.append("		? , 								");
				insQry.append("		? , 								");
				insQry.append("		GETDATE(), 							");
				insQry.append("		? , 								");
				insQry.append("		GETDATE() , 						");
				insQry.append("		? , 								");
				insQry.append("		? , 								");
				insQry.append("		? ) 								");

				params.add((String)blackListedData.get(0));
				paramTypes.add(0);
				params.add((String)blackListedData.get(1));
				paramTypes.add(0);
				params.add((String)blackListedData.get(2));
				paramTypes.add(0);
				params.add((String)blackListedData.get(3));
				paramTypes.add(0);
				params.add((String)blackListedData.get(4));
				paramTypes.add(0);
				params.add((String)blackListedData.get(5));
				paramTypes.add(0);
				params.add((String)blackListedData.get(6));
				paramTypes.add(0);
				params.add((String)blackListedData.get(7));
				paramTypes.add(0);
				params.add((String)blackListedData.get(8));
				paramTypes.add(0);
				params.add((String)blackListedData.get(9));
				paramTypes.add(0);
				params.add((String)blackListedData.get(10));
				paramTypes.add(0);
				params.add((String)blackListedData.get(11));
				paramTypes.add(0);
				params.add((String)blackListedData.get(12));
				paramTypes.add(0);
				params.add((String)blackListedData.get(13));
				paramTypes.add(0);
				params.add((String)blackListedData.get(14));
				paramTypes.add(0);

				try 
				{
					insertResult = repository.executeQuery(insQry, params, paramTypes, (String)blackListedData.get(13));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in addBlackListedDetails", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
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
			Logger.log("Error in addBlackListedDetails", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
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
	
	public int checkBlackListedDetailsExists(ArrayList blackListedData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		int result                      = 1;

		StringBuffer selectRecordQry = new StringBuffer("");

		selectRecordQry.append(" SELECT								");
		selectRecordQry.append("		firstName ,					");
		selectRecordQry.append("		lastName ,					");
		selectRecordQry.append("		emailId ,					");
		selectRecordQry.append("		dob ,						");
		selectRecordQry.append("		ipAddress ,					");
		selectRecordQry.append("		accountNo ,					");
		selectRecordQry.append("		uniqueIdentifierType ,		");
		selectRecordQry.append("		uniqueIdentifierValue 		");
		selectRecordQry.append(" FROM	BlackListMaster 			");
		selectRecordQry.append(" WHERE		 						");
		selectRecordQry.append("		firstName = ?		 		");
		selectRecordQry.append(" AND	lastName = ?		 		");
		selectRecordQry.append(" AND	emailId = ?		 			");
		selectRecordQry.append(" AND	dob = CONVERT(datetime, ? + ' 00:00',104) ");
		selectRecordQry.append(" AND	ipAddress = ?		 		");
		selectRecordQry.append(" AND	accountNo = ?		 		");
		selectRecordQry.append(" AND	uniqueIdentifierType = ?	");
		selectRecordQry.append(" AND	uniqueIdentifierValue = ?	");
		selectRecordQry.append(" AND	groupId = ?					");

		params.add((String)blackListedData.get(0));
		paramTypes.add(0);
		params.add((String)blackListedData.get(1));
		paramTypes.add(0);
		params.add((String)blackListedData.get(2));
		paramTypes.add(0);
		params.add((String)blackListedData.get(3));
		paramTypes.add(0);
		params.add((String)blackListedData.get(4));
		paramTypes.add(0);
		params.add((String)blackListedData.get(5));
		paramTypes.add(0);
		params.add((String)blackListedData.get(6));
		paramTypes.add(0);
		params.add((String)blackListedData.get(7));
		paramTypes.add(0);
		params.add((String)blackListedData.get(8));
		paramTypes.add(0);

		ArrayList recordData  = new ArrayList();
		try
		{
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, (String)blackListedData.get(8));	
			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkBlackListedDetailsExists", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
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
	
	public ArrayList getBlackListData(ArrayList blackListedData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		
			
		query.append(" SELECT							");
		query.append("		blId,						");//0
		query.append("		firstName,					");
		query.append("		lastName,					");
		query.append("		emailId,					");
		query.append("		CONVERT(VARCHAR, dob, 105),	"); //4
		query.append("		ipAddress,					");
		query.append("		accountNo,					");//5
		query.append("		uniqueIdentifierType,		");
		query.append("		uniqueIdentifierValue,		");//7
		query.append("		remark,						");
		query.append("		isActive,					");//9
		query.append("		createdBy,					");//10
		query.append("		createdDate,				");
		query.append("		updatedBy,					");
		query.append("		updatedDate,				");//13
		query.append("		blType,						");//14
		query.append("		contactNumber				");//15
		query.append(" FROM								");
		query.append("		BlackListMaster 			");
		query.append(" WHERE							");
		query.append("		groupId	= ?					");
		
		params.add((String)blackListedData.get(8));
		paramTypes.add(0);

		if(!((String)blackListedData.get(0)).equals("") && !((String)blackListedData.get(1)).equals("") && !((String)blackListedData.get(2)).equals("") && !((String)blackListedData.get(3)).equals(""))
		{
			if(((String)blackListedData.get(4)).equalsIgnoreCase("exact"))
			{
				query.append(" AND	uniqueIdentifierType	= ?	");
				query.append(" AND	uniqueIdentifierValue	= ?	");
				params.add((String)blackListedData.get(0));
				paramTypes.add(0);
				params.add((String)blackListedData.get(1));
				paramTypes.add(0);
			}
			else // like
			{
				query.append(" AND	uniqueIdentifierType	like  '%" +  (String)blackListedData.get(0) + "%'");
				query.append(" AND	uniqueIdentifierValue	like  '%" +  (String)blackListedData.get(1) + "%'");
			}

			if(((String)blackListedData.get(5)).equalsIgnoreCase("exact"))
			{
				query.append(" AND "+((String)blackListedData.get(2))+" = ?	");
				params.add((String)blackListedData.get(3));
				paramTypes.add(0);
			}
			else // like
			{
				query.append(" AND "+((String)blackListedData.get(2))+" like '%"+(String)blackListedData.get(3) + "%'");
			}
			//query.append(" AND    a.sms_to like  '"+mobileCountryCode+"-%'");  
		}
		else if(!((String)blackListedData.get(0)).equals("") && !((String)blackListedData.get(1)).equals(""))
		{
			if(((String)blackListedData.get(4)).equalsIgnoreCase("exact"))
			{
				query.append(" AND	uniqueIdentifierType	= ?	");
				query.append(" AND	uniqueIdentifierValue	= ?	");

				params.add((String)blackListedData.get(0));
				paramTypes.add(0);
				params.add((String)blackListedData.get(1));
				paramTypes.add(0);
			}
			else // like
			{
				query.append(" AND	uniqueIdentifierType	like  '%" +  (String)blackListedData.get(0) + "%'");
				query.append(" AND	uniqueIdentifierValue	like  '%" +  (String)blackListedData.get(1) + "%'");
			}

		}
		else if(!((String)blackListedData.get(2)).equals("") && !((String)blackListedData.get(3)).equals(""))
		{
			if(((String)blackListedData.get(5)).equalsIgnoreCase("exact"))
			{
				query.append(" AND " +((String)blackListedData.get(2))+" = ?					");	
				params.add((String)blackListedData.get(3));
				paramTypes.add(0);
			}
			else//like
			{
				query.append(" AND " +((String)blackListedData.get(2))+" like '%"+(String)blackListedData.get(3) + "%'");
			}
		}
		
		if((!((String)blackListedData.get(6)).equals(""))&&(!((String)blackListedData.get(7)).equals("")))
		{	
			if(!((String)blackListedData.get(0)).equals("") && !((String)blackListedData.get(1)).equals("") || !((String)blackListedData.get(2)).equals("") && !((String)blackListedData.get(3)).equals(""))
			{
				query.append("AND updatedDate BETWEEN CONVERT(datetime, ? + ' 00:00',104) AND CONVERT(datetime,? + '  23:59',104)" );
			}
			else
			{
				query.append("AND updatedDate BETWEEN CONVERT(datetime, ? + ' 00:00',104) AND CONVERT(datetime,? + '  23:59',104)" );
			}
			
			params.add((String)blackListedData.get(6));
			paramTypes.add(0);
			params.add((String)blackListedData.get(7));
			paramTypes.add(0);
		}

		try
		{
			//Logger.log("getBlackListData "+query + " \n  params : " + params, "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, (String)blackListedData.get(8));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getBlackListData", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public int updateBlackListMaster(ArrayList blackListedData)
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer updQry		                     = new StringBuffer();
		int dataArrayStart							 = 0;
		int insertResult		                     = -1;		

		try
		{
			for(int x=dataArrayStart; x < blackListedData.size(); x = x+16)
			{
				updQry		= new StringBuffer();

				updQry.append(" UPDATE  BlackListMaster SET			");
				updQry.append("		firstName			= ? ,		");//0
				updQry.append("		lastName			= ? ,		");
				updQry.append("		emailId				= ? ,		");
				updQry.append("		dob					= CONVERT(datetime, ? + ' 00:00',104) ,		");
				updQry.append("		ipAddress			= ?	,		");	//4 // CONVERT(datetime, ? + ' 00:00',104)
				updQry.append("		accountNo			= ?	,		");	
				updQry.append("		uniqueIdentifierType = ?	,	");	
				updQry.append("		uniqueIdentifierValue = ?	,	");	
				updQry.append("		remark = ?	,					");	
				updQry.append("		isActive = ?	,				");	//9
				updQry.append("		createdBy = ?	,				");	
				updQry.append("		createdDate = GETDATE()	,		");	
				updQry.append("		updatedBy =  ?	,				");	//11
				updQry.append("		updatedDate =  GETDATE(),		");	
				updQry.append("		blType	= ?,					");	
				updQry.append("		contactNumber	= ?				");	
				updQry.append("	WHERE 								");
				updQry.append("		blId = ?						");//12
				updQry.append("	AND	groupId = ?						");//13

				quries.add(updQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)blackListedData.get(x));
				paramTypes.add(0);			
				params.add((String)blackListedData.get(x+1));
				paramTypes.add(0);
				params.add((String)blackListedData.get(x+2));
				paramTypes.add(0);
				params.add((String)blackListedData.get(x+3));
				paramTypes.add(0);
				params.add((String)blackListedData.get(x+4));
				paramTypes.add(0);
				params.add((String)blackListedData.get(x+5));
				paramTypes.add(0);
				params.add((String)blackListedData.get(x+6));
				paramTypes.add(0);		
				params.add((String)blackListedData.get(x+7));
				paramTypes.add(0);			
				params.add((String)blackListedData.get(x+8));
				paramTypes.add(0);
				params.add((String)blackListedData.get(x+9));
				paramTypes.add(0);
				params.add((String)blackListedData.get(x+10));
				paramTypes.add(0);
				params.add((String)blackListedData.get(x+11));
				paramTypes.add(0);
				params.add((String)blackListedData.get(x+13));
				paramTypes.add(0);
				params.add((String)blackListedData.get(x+15));
				paramTypes.add(0);
				params.add((String)blackListedData.get(x+12));
				paramTypes.add(0);
				params.add((String)blackListedData.get(x+14));
				paramTypes.add(0);
				
				paramsList.add(params);
				paramTypesList.add(paramTypes);

				//Logger.log("updateBlackListMaster : "+ updQry.toString() +  "  \n  params : "  + params , "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", null, Logger.INFO);
			}	

			try 
			{
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)blackListedData.get(14));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateBlackListMaster", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateBlackListMaster", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
			insertResult = -1;
		}
		finally
		{
			updQry         = null;
			quries	       = null;
			params         = null;
			paramTypes     = null;
			paramsList     = null;
			paramTypesList = null;
		}

		return insertResult;
	}
	
	public HashMap getRiskScoreValues(String rgtnList, String groupId)
	{
		
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();
		HashMap riskScoreMap					= new HashMap();
		String prevRgtn					= "";
		
		if(rgtnList!=null && !rgtnList.equals(""))
		{
			String [] rgtnListArr = rgtnList.split(",");

			query.append(" SELECT									");
			query.append("		rgtn,								");//0
			query.append("		riskscore,							");//1
			query.append("		RiskScoreDtls,						");
			query.append("		CASE WHEN RiskScoreDtls LIKE '%\"IPHIGHRISK\":\"1\"%' THEN 1 ELSE 0 END IPHighRisk,		");
			query.append("		CASE WHEN RiskScoreDtls LIKE '%\"IPMISMATCH\":\"1\"%' THEN 1 ELSE 0 END IPMismatch,		");
			query.append("		CASE WHEN RiskScoreDtls LIKE '%\"COUNTRY\":\"1\"%' THEN 1 ELSE 0 END IPCountry,		");//5
			query.append("		CASE WHEN RiskScoreDtls LIKE '%\"PASSPORT\":\"1\"%' THEN 1 ELSE 0 END Passport,		");
			query.append("		CASE WHEN RiskScoreDtls LIKE '%\"SIN\":\"1\"%' THEN 1 ELSE 0 END SIN,		");
			query.append("		CASE WHEN RiskScoreDtls LIKE '%\"NIN\":\"1\"%' THEN 1 ELSE 0 END NIN,		");
			query.append("		CASE WHEN RiskScoreDtls LIKE '%\"SSN\":\"1\"%' THEN 1 ELSE 0 END SSN,		");
			query.append("		CASE WHEN RiskScoreDtls LIKE '%\"RECVBANKNAME_ACCNO\":\"1\"%' THEN 1 ELSE 0 END RecvBankNameAccNo,		");//10
			query.append("		CASE WHEN RiskScoreDtls LIKE '%\"UniqueIdentifier\":\"1\"%' THEN 1 ELSE 0 END UniqueIdentifier,		");
			query.append("		CASE WHEN RiskScoreDtls LIKE '%\"DRIVINGLICENCE\":\"1\"%' THEN 1 ELSE 0 END DrivingLicense,		");
			query.append("		CASE WHEN RiskScoreDtls LIKE '%\"UdMatch\":\"1\"%' THEN 1 ELSE 0 END UdMatch,		");
			query.append("		CASE WHEN RiskScoreDtls LIKE '%\"RELATIONSHIP\":\"1\"%' THEN 1 ELSE 0 END Relationship,		");
			query.append("		CASE WHEN RiskScoreDtls LIKE '%\"AGELIMIT\":\"1\"%' THEN 1 ELSE 0 END AgeLimit,		");//15
			query.append("		CASE WHEN RiskScoreDtls LIKE '%\"INCOME\":\"1\"%' THEN 1 ELSE 0 END Income,		");
			query.append("		CASE WHEN RiskScoreDtls LIKE '%\"NEWTXN\":\"1\"%' THEN 1 ELSE 0 END NewTxn,		");
			query.append("		CASE WHEN RiskScoreDtls LIKE '%\"BOUNCE\":\"1\"%' THEN 1 ELSE 0 END Bounce,		");
			query.append("		CASE WHEN RiskScoreDtls LIKE '%\"REMITNONINDIVIDUAL\":\"1\"%' THEN 1 ELSE 0 END RemitNonIndividual,		");
			query.append("		CASE WHEN RiskScoreDtls LIKE '%\"ZIPCODE\":\"1\"%' THEN 1 ELSE 0 END ZipCode,		");//20
			query.append("		CASE WHEN RiskScoreDtls LIKE '%\"RECVSTATE\":\"1\"%' THEN 1 ELSE 0 END RecvState,		");
			query.append("		CASE WHEN RiskScoreDtls LIKE '%\"NONINDIVIDUAL\":\"1\"%' THEN 1 ELSE 0 END NonIndividual,		");
			query.append("		CASE WHEN RiskScoreDtls LIKE '%\"RECVBANK\":\"1\"%' THEN 1 ELSE 0 END RecvBank,		");
			query.append("		CASE WHEN RiskScoreDtls LIKE '%\"NEWRECEIVER\":\"1\"%' THEN 1 ELSE 0 END NewReceiver,		");
			query.append("		CASE WHEN RiskScoreDtls LIKE '%\"NEWCORRIDOR\":\"1\"%' THEN 1 ELSE 0 END NewCorridor,		");//25
			query.append("		CASE WHEN RiskScoreDtls LIKE '%\"REVERIFICATION\":\"1\"%' THEN 1 ELSE 0 END ReVerification	");
			query.append(" FROM										");
			query.append("		TxnRiskScoreDetails					");
			query.append(" WHERE									");		

			if(rgtnListArr.length > 0)
			{
				query.append("rgtn IN	( ");

				for(int count = 0 ; count < rgtnListArr.length ; count++)
				{
					if(count == (rgtnListArr.length-1))	
						query.append("? )	");
					else if((count+1) % 999 == 0)
						query.append("? ) OR	rgtn	IN ( ");
					else
						query.append("?, ");
			
					params.add(rgtnListArr[count]);
					paramTypes.add(0);
				}
			}
			try
			{
				Logger.log("getRiskScoreValues"+query, "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", null, Logger.INFO);
				result = repository.getRepositoryItems(query,params, paramTypes, groupId);
				
				ArrayList riskScoreList = new ArrayList();

				if(result != null && result.size() > 0)
				{
					for(int x=0; x < result.size(); x++)
					{	
						String [] temp	= (String [])result.get(x);
						Logger.log("getRiskScoreValues temp : " + temp[0] + " - " + temp[2], "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", null, Logger.INFO);
						
						if(!prevRgtn.equals(temp[0]))
						{
							if(!prevRgtn.equals(""))
							{
								riskScoreMap.put(prevRgtn,riskScoreList);
								riskScoreList = new ArrayList();										
								Logger.log("riskScoreMap inside : " +riskScoreMap, "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", null, Logger.INFO);
							}

							prevRgtn = temp[0];
							riskScoreList.add(temp);
						}
						else
						{
							riskScoreList.add(temp);
						}
					}
					
					riskScoreMap.put(prevRgtn,riskScoreList);

					Logger.log("riskScoreMap : " +riskScoreMap, "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", null, Logger.INFO);
					
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in getRiskScoreValues", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
			}
			finally
			{
				params     = null;
				paramTypes = null;
				query = null;
			}

		}
		return riskScoreMap;
	}

	public HashMap getRiskScoreValuesLendProtect(String userIdList, String groupId)
	{
		
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();
		HashMap riskScoreMapLP			= new HashMap();
		String prevUserId					= "";
		
		if(userIdList!=null && !userIdList.equals(""))
		{
			String [] userIdListArr = userIdList.split(",");

			query.append(" SELECT									");
			query.append("		loginId,							");//0
			query.append("		transactionStatus,					");//1
			query.append("		riskScore,							");//2
			query.append("		processedServicesStatus,			");//3
			query.append("		userId								");//4
			query.append(" FROM										");
			query.append("		UserVerificationResult				");
			query.append(" WHERE									");
			

			if(userIdListArr.length > 0)
			{
				query.append("userid IN	( ");

				for(int count = 0 ; count < userIdListArr.length ; count++)
				{
					if(count == (userIdListArr.length-1))	
						query.append("? )	");
					else if((count+1) % 999 == 0)
						query.append("? ) OR	userid	IN ( ");
					else
						query.append("?, ");
				
					params.add(userIdListArr[count]);
					paramTypes.add(0);
				}
			}

			query.append("		order by userId ,createdDate  				");

			try
			{
				Logger.log("getRiskScoreValuesLendProtect"+query, "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", null, Logger.INFO);
				result = repository.getRepositoryItems(query,params, paramTypes, groupId);
				
				ArrayList riskScoreListLP = new ArrayList();

				if(result != null && result.size() > 0)
				{
					for(int x=0; x < result.size(); x++)
					{	
						String [] temp	= (String [])result.get(x);
						Logger.log("getRiskScoreValuesLendProtect temp : " + temp[0] + " - " + temp[2], "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", null, Logger.INFO);
						
						if(!prevUserId.equals(temp[4]))
						{
							if(!prevUserId.equals(""))
							{
								riskScoreMapLP.put(prevUserId,riskScoreListLP);
								riskScoreListLP = new ArrayList();										
								Logger.log("riskScoreMapLP inside : " +riskScoreMapLP, "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", null, Logger.INFO);
							}

							prevUserId = temp[4];
							riskScoreListLP.add(temp);
						}
						else
						{
							riskScoreListLP.add(temp);
						}
					}
					
					riskScoreMapLP.put(prevUserId,riskScoreListLP);

					Logger.log("riskScoreMapLP : " +riskScoreMapLP, "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", null, Logger.INFO);
					
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in getRiskScoreValuesLendProtect", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
			}
			finally
			{
				params     = null;
				paramTypes = null;
				query = null;
			}
		}
		return riskScoreMapLP;
	}
	
	public HashMap getKYCDocUploadStatus(String userIdList, String groupId)
	{
		ArrayList<Object> params	= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 		= new ArrayList();
		StringBuffer query 		= new StringBuffer();
		HashMap docUploadMapKYC		= new HashMap();
		String prevUserId		= "";
		
		if(userIdList!=null && !userIdList.equals(""))
		{
			String [] userIdListArr = userIdList.split(",");

			query.append(" SELECT							");
			query.append("		loginId,					");//0
			query.append("		recordStatus,				");//1
			query.append("		userId						");//2
			query.append(" FROM								");
			query.append("		SenderRiskDocUploadDetails	");
			query.append(" WHERE							");
			

			if(userIdListArr.length > 0)
			{
				query.append("userid IN	( ");

				for(int count = 0 ; count < userIdListArr.length ; count++)
				{
					if(count == (userIdListArr.length-1))	
						query.append("? )	");
					else if((count+1) % 999 == 0)
						query.append("? ) OR	userid	IN ( ");
					else
						query.append("?, ");
				
					params.add(userIdListArr[count]);
					paramTypes.add(0);
				}
			}

			query.append("		group by loginId, userId, recordStatus		");
			query.append("		order by loginId asc, recordStatus desc		");

			try
			{
				result = repository.getRepositoryItems(query,params, paramTypes, groupId);
				
				ArrayList docUploadListKYC = new ArrayList();

				if(result != null && result.size() > 0)
				{
					for(int x=0; x < result.size(); x++)
					{	
						String [] temp	= (String [])result.get(x);
						
						if(!prevUserId.equals(temp[2]))
						{
							if(!prevUserId.equals(""))
							{
								docUploadMapKYC.put(prevUserId,docUploadListKYC);
								docUploadListKYC = new ArrayList();										
							}

							prevUserId = temp[2];
							docUploadListKYC.add(temp);
						}
						else
						{
							docUploadListKYC.add(temp);
						}
					}
					
					docUploadMapKYC.put(prevUserId,docUploadListKYC);
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in getKYCDocUploadStatus", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
			}
			finally
			{
				params     = null;
				paramTypes = null;
				query = null;
			}
		}
		return docUploadMapKYC;
	}
	
	public ArrayList getTransactionRiskLimits(ArrayList kycData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		query.append(" SELECT								");
		query.append("		min(minTxnLimit),				");//0
		query.append("		max(maxTxnLimit)				");//1
		query.append(" FROM									");
		query.append("		GroupRiskLimitRules				");
		query.append(" WHERE								");
		query.append("	    groupId = ?						");
		query.append("  AND  recordStatus = 'A'				");
		query.append("  AND  sendCountryCode = ?			");
		query.append("  AND  sendCurrencyCode = ?			");
		query.append("  AND  recvCountryCode = ?			");
		query.append("  AND  recvCurrencyCode = ?			");
		query.append("  AND  sendModeCode = ?				");
		query.append("  AND  programCode = ?				");
		query.append("  AND  roleId = ?						");
		query.append("  AND  isRiskLimitApplicable = 'Y'	");
		query.append(" GROUP BY								");
		query.append("		maxTxnLimit, minTxnLimit		");

		params.add((String)kycData.get(0));
		paramTypes.add(0);
		params.add((String)kycData.get(1));
		paramTypes.add(0);
		params.add((String)kycData.get(2));
		paramTypes.add(0);
		params.add((String)kycData.get(3));
		paramTypes.add(0);
		params.add((String)kycData.get(4));
		paramTypes.add(0);
		params.add((String)kycData.get(5));
		paramTypes.add(0);
		params.add((String)kycData.get(6));
		paramTypes.add(0);
		params.add((String)kycData.get(7));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query,params,paramTypes,(String)kycData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionRiskLimits", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
		}
		finally
		{
			query 		= null;
			params 		= null;
			paramTypes  = null;
		}
		return result;
	}
	
	public ArrayList getTxnSenderReceiverDtls(ArrayList blacklistedData) // Make it private after testing
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		

		query.append(" SELECT											");
		query.append("		a.groupId,									");//0
		query.append("		a.userId,									");
		query.append("		a.loginId,									");
		query.append("		c.rgtn,										");
		query.append("		c.recvnickname,								");
		query.append("		a.firstName,								");//5
		query.append("		a.lastName,									");
		query.append("		a.emailId,									");
		query.append("		CONVERT(VARCHAR(19),b.dob,120)	,			");
		query.append("		b.ipAddress,								");	
		query.append("		a.uniqueIdentifierType,						");//10
		query.append("		a.uniqueIdentifierValue ,					");
		query.append("		CASE											");//12
		query.append("			WHEN c.sendModeCode='CIP' THEN j.accountNo	");
		query.append("			WHEN c.sendModeCode='IBTR' THEN k.accountNo	");
		query.append("			WHEN c.sendModeCode='WIRE' THEN null		");
		query.append("			WHEN c.sendModeCode='ACH' THEN m.accountNo	");
		query.append("		END 'Account Number',							");
		query.append("		c.recvfirstname ,							");
		query.append("		c.recvlastname ,							");
		query.append("		c.recvemailid ,								");
		query.append("		CONVERT(VARCHAR(19),c.recvDob,120) ,		");
		query.append("		d.ipAddress ,								");
		query.append("		c.recvAccNumber,							");
		query.append("		c.recvAccHolderName,						");
		query.append("		a.mobile,									");//20
		query.append("		c.recvMobileNo,								");//21
		query.append("		a.nin,										");//22
		query.append("		a.sin,										");
		query.append("		a.ssn,										");
		query.append("		a.passportNo,								");
		query.append("		a.drivingLicenseNo,							");
		query.append("		e.uniqueIdentifierType,						");//27
		query.append("		e.uniqueIdentifierValue						");//28
		query.append(" FROM												");
		query.append(" 		Sender a ,                                	");
		query.append(" 		UserMaster b ,                            	");
		query.append(" 		Transactions c                            	");
		query.append(" 		LEFT JOIN TxnCipDtls j ON c.rgtn = j.rgtn	");
		query.append(" 		LEFT JOIN TxnIbtrDtls k ON c.rgtn = k.rgtn	");
		query.append(" 		LEFT JOIN TxnWireDtls l ON c.rgtn = l.rgtn	");
		query.append(" 		LEFT JOIN TxnAchDtls m ON c.rgtn = m.rgtn, 	");
		query.append(" 		TransactionTechnicalDetails d,				");
		query.append(" 		Receiver e									");
		query.append(" WHERE 											");
		query.append(" 		a.groupId = b.groupId						");
		query.append(" AND	a.userId = b.userId							");
		query.append(" AND	a.loginId = b.loginId						");
		query.append(" AND	a.groupId = c.sendGroupId					");
		query.append(" AND	a.userId = c.sendUserId						");
		query.append(" AND	a.loginId = c.sendLoginId					");

		query.append(" AND	c.recvGroupId = e.groupId					");
		query.append(" AND	c.recvUserId = e.userId						");
		query.append(" AND	c.recvLoginId = e.loginId					");
		query.append(" AND	c.recvRoleId = e.roleId						");
		query.append(" AND	c.recvNickName = e.nickName					");

		query.append(" AND	c.rgtn = d.rgtn								");
		query.append(" AND	c.rgtn = ?									");
		query.append(" AND	c.sendGroupId = ?							");

		params.add((String)blacklistedData.get(0));
		paramTypes.add(0);
		params.add((String)blacklistedData.get(1));
		paramTypes.add(0);

		try
		{
			//Logger.log("getTxnSenderReceiverDtls"+query + " \n params : " +params , "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)blacklistedData.get(1));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTxnSenderReceiverDtls", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public ArrayList getBlackListMatchDtls(ArrayList blacklistedData) // Make it private after testing
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();
		
		ArrayList blacklistedDataID	= new ArrayList();		
		blacklistedDataID = (ArrayList)blacklistedData.get(9);  // ID data Sender - Receiver

		query.append("	SELECT											");
		query.append("			blId,									");//0
		query.append("			Match,									");
		query.append("			MatchParam,								");
		query.append("			remark									");
		query.append("	FROM   (										");
		query.append("	SELECT 											");
		query.append("			CASE WHEN (UPPER(firstName) = UPPER(?) AND firstName <> '') OR (UPPER(lastname) = UPPER(?) AND lastname <> '')	Then CAST('FN~'  + firstname as VARCHAR(200)) Else '' END FN, ");
		query.append("			CASE WHEN (UPPER(firstName) = UPPER(?) AND firstName <> '') OR (UPPER(lastname) = UPPER(?) AND lastname <> '') Then CAST('LN~' + lastname as VARCHAR(200)) Else '' END LN, ");
		query.append("			CASE WHEN LOWER(emailid) = LOWER(?) And emailid  <> '' Then CAST('LI~' + emailid  as VARCHAR(200)) Else '' END LI, ");
		query.append("			CASE WHEN LOWER(emailid) = LOWER(?) And emailid  <> '' Then CAST('EI~' + emailid   as VARCHAR(200)) Else '' END EI, ");
		query.append("			CASE WHEN CONVERT(VARCHAR(19),dob,120) = CONVERT(VARCHAR(19),?,120) And dob  <> '' Then CAST('DOB~' + CONVERT(VARCHAR(19),dob,120)  as VARCHAR(200)) Else '' END DOB, ");
		query.append("			CASE WHEN ipAddress = ?  And ipAddress  <> '' Then CAST('IP~' + ipAddress  as VARCHAR(200)) Else '' END IP, ");	
		query.append("			CASE WHEN accountNo = ?  And accountNo  <> '' Then CAST('AN~' + accountNo as VARCHAR(200)) Else '' END AN, ");

		String dynamicClause = "";
		for( int i =0 ; i < blacklistedDataID.size(); i++)
		{
			String paramVal = (String)blacklistedDataID.get(i);
			paramVal = paramVal.split("~")[0];
			String paramVal1 = paramVal+"~";
			
			query.append("		CASE WHEN (uniqueIdentifierType = ? AND uniqueIdentifierValue =? AND uniqueIdentifierValue <> '') Then CAST('"+paramVal1+"' + uniqueIdentifierType +'=' + uniqueIdentifierValue as VARCHAR(200)) Else '' END "+paramVal+", ");
			
			dynamicClause = (dynamicClause.equals("") ? "" : dynamicClause+",")+paramVal;	
		}
		query.append("			CASE WHEN contactNumber like ? And contactNumber  <> '' Then CAST('PN~' + contactNumber  as VARCHAR(200)) Else '' END PN, ");
		query.append("			blId, ");
		query.append("			remark ");
		query.append("	FROM												");
		query.append("			BlackListMaster a 							");
		query.append("	WHERE												");
		query.append("			(UPPER(firstName) = UPPER(?) OR UPPER(lastname) = UPPER(?)	");
		query.append("	OR		UPPER(firstName) = UPPER(?) OR UPPER(lastname) = UPPER(?)	");
		query.append("	OR		LOWER(emailid) = LOWER(?) 									");
		query.append("	OR		LOWER(emailid) = LOWER(?)									");
		query.append("	OR		CONVERT(VARCHAR(19),dob,120) = CONVERT(VARCHAR(19),?,120)	");
		query.append("	OR		ipAddress = ?												");
		query.append("	OR		accountNo = ?												");
		
		for( int i =0 ; i < blacklistedDataID.size(); i++)
		{
			query.append("	OR		(uniqueIdentifierType = ? AND uniqueIdentifierValue =?)		");
		}
		
		query.append("	OR		UPPER(firstName + ' ' + lastname) = UPPER('Account Holder')	");
		query.append("	OR		UPPER(lastname + ' ' + firstName) = UPPER('Account Holder') ");
		query.append("	OR		contactNumber like ?)		 									");
		query.append("	AND		isActive='Y'  AND groupId = ?								");
		query.append("			) a										");
		query.append(" UNPIVOT											");
		query.append(" 			(                                 		");
		query.append(" 				Match                           	");
		query.append(" 				FOR [MatchParam] IN (FN ,LN, EI, LI, DOB, IP, AN,	");
	
		if(!dynamicClause.equals(""))
		{
			query.append(dynamicClause+",");
		}
		
		query.append(" 				 PN)	");
		query.append(" 			)   upvt			");
		query.append(" WHERE 						");
		query.append("       Match <> '' 			");
		query.append(" GROUP By 					");
		query.append(" 			blId, 				");
		query.append(" 			Match,				");
		query.append("			MatchParam,			");
		query.append("			remark				");
		query.append(" ORDER By 					");
		query.append("		Match					");

		params.add((String)blacklistedData.get(0)); //firstname
		paramTypes.add(0);
		params.add((String)blacklistedData.get(0)); //firstname
		paramTypes.add(0);
		params.add((String)blacklistedData.get(1)); //lastName
		paramTypes.add(0);
		params.add((String)blacklistedData.get(1)); //lastName
		paramTypes.add(0);
		params.add((String)blacklistedData.get(3)); // email
		paramTypes.add(0);
		params.add((String)blacklistedData.get(4));// loginid
		paramTypes.add(0);
		params.add((String)blacklistedData.get(2)); //dob
		paramTypes.add(0);
		params.add((String)blacklistedData.get(5)); //ipAddress
		paramTypes.add(0);
		params.add((String)blacklistedData.get(6)); //accNo
		paramTypes.add(0);
		for( int i =0 ; i < blacklistedDataID.size(); i++)
		{
			params.add(blacklistedDataID.get(i).toString().split("~")[0]); //
			paramTypes.add(0);
			params.add(blacklistedDataID.get(i).toString().split("~")[1]); //
			paramTypes.add(0);
		}
		
		String contactNumber = (String)blacklistedData.get(8);

		if(contactNumber.indexOf("-") > -1)
			params.add("%" + ((String)blacklistedData.get(8)).split("-")[1]); //contactNumber
		else
			params.add((String)blacklistedData.get(8)); //contactNumber
		
		paramTypes.add(0);


		params.add((String)blacklistedData.get(0)); //firstname
		paramTypes.add(0);
		params.add((String)blacklistedData.get(0)); //firstname
		paramTypes.add(0);
		params.add((String)blacklistedData.get(1)); //lastName
		paramTypes.add(0);
		params.add((String)blacklistedData.get(1)); //lastName
		paramTypes.add(0);
		params.add((String)blacklistedData.get(3)); // email
		paramTypes.add(0);
		params.add((String)blacklistedData.get(4));// loginid
		paramTypes.add(0);
		params.add((String)blacklistedData.get(2)); // dob
		paramTypes.add(0);
		params.add((String)blacklistedData.get(5)); //ipAddress
		paramTypes.add(0);
		params.add((String)blacklistedData.get(6)); //accNo
		paramTypes.add(0);
		
		for( int i =0 ; i < blacklistedDataID.size(); i++)
		{
			params.add(blacklistedDataID.get(i).toString().split("~")[0]); //
			paramTypes.add(0);
			params.add(blacklistedDataID.get(i).toString().split("~")[1]); //
			paramTypes.add(0);
		}

		if(contactNumber.indexOf("-") > -1)
			params.add("%" + ((String)blacklistedData.get(8)).split("-")[1]); //contactNumber
		else
			params.add((String)blacklistedData.get(8)); //contactNumber
		
		paramTypes.add(0);
 		params.add((String)blacklistedData.get(7)); //GroupId
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String)blacklistedData.get(7));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getBlackListMatchDtls", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public int addBlackListMatch(ArrayList blacklistedData)  // Make it private after testing
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer insQry		                     = new StringBuffer();
		int dataArrayStart							 = 0;
		int insertResult		                     = -1;		

		try
		{
			for(int x=dataArrayStart; x < blacklistedData.size(); x = x+13)
			{
				insQry		= new StringBuffer();

				insQry.append(" INSERT INTO  BlackListMatch		");
				insQry.append("		(							");
				insQry.append("			groupId,				");
				insQry.append("			userId,					");
				insQry.append("			loginId,				");
				insQry.append("			rgtn,					");
				insQry.append("			nickname,				");	
				insQry.append("			matchedParams, 			");
				insQry.append("			matchedParamIds,		");
				insQry.append("			matchedParamDetails,	");
				insQry.append("			dataType,				");
				insQry.append("			remark,					");
				insQry.append("			status,					");
				insQry.append("			authStatus,				");
				insQry.append("			createdDate,			");
				insQry.append("			updatedBy,				");
				insQry.append("			updatedDate				");
				insQry.append("		)							");
				insQry.append("		values						");
				insQry.append("		(							");
				insQry.append("			?,						");
				insQry.append("			?,						");
				insQry.append("			?,						");
				insQry.append("			?,						");
				insQry.append("			?,						");
				insQry.append("			?,						");
				insQry.append("			?,						");
				insQry.append("			?,						");
				insQry.append("			?,						");
				insQry.append("			?,						");
				insQry.append("			?,						");
				insQry.append("			?,						");
				insQry.append("			GETDATE(),				");
				insQry.append("			?,						");
				insQry.append("			GETDATE()				");
				insQry.append("		)							");

				quries.add(insQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)blacklistedData.get(x));
				paramTypes.add(0);
				params.add((String)blacklistedData.get(x+1));
				paramTypes.add(0);
				params.add((String)blacklistedData.get(x+2));
				paramTypes.add(0);
				params.add((String)blacklistedData.get(x+3));
				paramTypes.add(0);
				params.add((String)blacklistedData.get(x+4));
				paramTypes.add(0);
				params.add((String)blacklistedData.get(x+5));
				paramTypes.add(0);
				params.add((String)blacklistedData.get(x+6));
				paramTypes.add(0);
				params.add((String)blacklistedData.get(x+7));
				paramTypes.add(0);
				params.add((String)blacklistedData.get(x+8));
				paramTypes.add(0);
				params.add((String)blacklistedData.get(x+9));
				paramTypes.add(0);
				params.add((String)blacklistedData.get(x+10));
				paramTypes.add(0);
				params.add((String)blacklistedData.get(x+11));
				paramTypes.add(0);
				params.add((String)blacklistedData.get(x+12));
				paramTypes.add(0);
				
				paramsList.add(params);
				paramTypesList.add(paramTypes);

				//Logger.log("addBlackListMatch : "+ insQry.toString() +  "  \n  params : "  + params , "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", null, Logger.INFO);
			}	

			try 
			{
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)blacklistedData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in addBlackListMatch", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in addBlackListMatch", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
			insertResult = -1;
		}
		finally
		{
			insQry         = null;
			quries	       = null;
			params         = null;
			paramTypes     = null;
			paramsList     = null;
			paramTypesList = null;
		}

		return insertResult;
	}
	
	public boolean checkWithBlackListData(String strGroupId, String strRgtn, String loginId)
	{
		boolean isValid = false ; 

		String firstName = "" , lastName = "" , dob = "" ,sendGrpId = "" , sendUserId = "" , sendLoginId = "" ,rgtn = "" , recvNickName = "" , sendEmail = "" ,sendIpAdd = "" ,sendAccNo = "" , uniqueIdentifierType = "" , uniqueIdentifierValue = "" , contactNo = "", nin = "", sin = "", ssn = "", passportNo = "", drivingLicenseNo = "", recvAccno =  "";

		int insertResult = -1;

		ArrayList blacklistedData = new ArrayList();
		ArrayList blacklistedID = new ArrayList();
		ArrayList blacklistedInfo = new ArrayList();
		ArrayList senderData = new ArrayList();

		if(!strRgtn.equals(""))
		{
			senderData.add(strRgtn);
			senderData.add(strGroupId);
		
			try
			{
				senderData = getTxnSenderReceiverDtls(senderData);
			}
			catch(Throwable t)
			{
				Logger.log("Error in getTxnSenderReceiverDtls", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
			}

			if(senderData !=null && senderData.size() > 0)
			{
				// sender firstName , lastName ,dob
				firstName = ((String [])senderData.get(0))[5];
				lastName = ((String [])senderData.get(0))[6];
				dob = ((String [])senderData.get(0))[8];
				// sender firstName , lastName ,dob

				sendGrpId = ((String [])senderData.get(0))[0];
				sendUserId = ((String [])senderData.get(0))[1];
				sendLoginId = ((String [])senderData.get(0))[2];
				rgtn = ((String [])senderData.get(0))[3];
				sendEmail = ((String [])senderData.get(0))[7];
				sendIpAdd = ((String [])senderData.get(0))[9];
				sendAccNo = ((String [])senderData.get(0))[12];
				uniqueIdentifierType = (((String [])senderData.get(0))[10]) == null ? "" : ((String [])senderData.get(0))[10];
				uniqueIdentifierValue = (((String [])senderData.get(0))[11]) == null ? "" : ((String [])senderData.get(0))[11];
				
				contactNo = ((String [])senderData.get(0))[20]; //contactNo

				nin = (((String [])senderData.get(0))[22]) == null ? "" : ((String [])senderData.get(0))[22]; //nin
				sin = (((String [])senderData.get(0))[23]) == null ? "" : ((String [])senderData.get(0))[23]; //sin
				ssn = (((String [])senderData.get(0))[24]) == null ? "" : ((String [])senderData.get(0))[24]; //ssn
				passportNo = (((String [])senderData.get(0))[25]) == null ? "" : ((String [])senderData.get(0))[25]; //passportNo
				drivingLicenseNo = (((String [])senderData.get(0))[26]) == null ? "" : ((String [])senderData.get(0))[26]; //drivingLicenseNo

				recvNickName = ((String [])senderData.get(0))[4];
			}

			blacklistedData.add(firstName);//0
			blacklistedData.add(lastName);//1
			blacklistedData.add(dob);//2
			blacklistedData.add(sendLoginId);//3
			blacklistedData.add(sendEmail);//4
			blacklistedData.add(sendIpAdd);//5
			blacklistedData.add(sendAccNo);//6
			blacklistedData.add(strGroupId);//7
			blacklistedData.add(contactNo);//8			
					
				if(!uniqueIdentifierType.equals("") && !uniqueIdentifierValue.equals(""))
					blacklistedID.add(uniqueIdentifierType + "~" + uniqueIdentifierValue);
				if(!nin.equals(""))
					blacklistedID.add("NIN~" + nin);//0
				if(!sin.equals(""))
					blacklistedID.add("SIN~" + sin);//1
				if(!ssn.equals(""))
					blacklistedID.add("SSN~" + ssn);//2
				if(!passportNo.equals(""))
					blacklistedID.add("PP~" + passportNo);//3
				if(!drivingLicenseNo.equals(""))
					blacklistedID.add("DL~" + drivingLicenseNo);//4					

			Logger.log("uniqueIdentifierType " + uniqueIdentifierType + " uniqueIdentifierValue " + uniqueIdentifierValue+" nin : "+nin+" sin : "+sin+" ssn : "+ssn+" passportNo : "+passportNo+" drivingLicenseNo : "+drivingLicenseNo , "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", null, Logger.INFO);
			blacklistedData.add(blacklistedID); //9

			try
			{
				blacklistedData = getBlackListMatchDtls(blacklistedData);
			}
			catch(Throwable t)
			{
				Logger.log("Error in getBlackListMatchDtls For Sender", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
			}

			//Sender Black Listed Data
			Map sendBlLiDtHm = new HashMap();
			Map sendReamark = new HashMap();

			if(blacklistedData !=null && blacklistedData.size() > 0)
			{
				for(int i=0; i < blacklistedData.size(); i++)
				{
					String temp [] = (String []) blacklistedData.get(i);
					
					String blid = (String) sendBlLiDtHm.get(temp[1]);

					if(blid != null && !blid.equals(""))
					{
						sendBlLiDtHm.put(temp[1], blid + "," + temp[0]);
					}
					else
						sendBlLiDtHm.put(temp[1] , temp[0]);

					String remarkBL	= (String)sendReamark.get(temp[1]);
					
					if(remarkBL != null && !remarkBL.equals(""))
					{
						sendReamark.put(temp[1], remarkBL + "," + temp[3]);
					}
					else
						sendReamark.put(temp[1] , temp[3]);
				}
			}
			//Sender Black Listed Data

			//Receiver Black Listed Data
			if(senderData !=null && senderData.size() > 0)
			{
				// receiver firstName , lastName ,dob
				firstName = ((String [])senderData.get(0))[13];
				lastName = ((String [])senderData.get(0))[14];
				dob = ((String [])senderData.get(0))[16];
				sendLoginId = ((String [])senderData.get(0))[2];
				sendEmail = ((String [])senderData.get(0))[15];
				sendIpAdd = ((String [])senderData.get(0))[17];
				contactNo = ((String [])senderData.get(0))[21];
				recvAccno = ((String [])senderData.get(0))[18];
				// receiver firstName , lastName ,dob

				uniqueIdentifierType = (((String [])senderData.get(0))[27]) == null ? "" : ((String [])senderData.get(0))[27];//uniqueIdentifierType
				uniqueIdentifierValue = (((String [])senderData.get(0))[28]) == null ? "" : ((String [])senderData.get(0))[28]; //uniqueIdentifierValue
			}

			blacklistedData = new ArrayList();
			blacklistedID = new ArrayList();
			
			blacklistedData.add(firstName);//0
			blacklistedData.add(lastName);//1
			blacklistedData.add(dob);//2
			blacklistedData.add("");//3 sendLoginId
			blacklistedData.add(sendEmail);//4
			blacklistedData.add(sendIpAdd);//5
			blacklistedData.add(recvAccno); // 6	recvAccno	
			blacklistedData.add(strGroupId);//7
			blacklistedData.add(contactNo);//8
			
				if(!uniqueIdentifierType.equals("") && !uniqueIdentifierValue.equals(""))
					blacklistedID.add(uniqueIdentifierType + "~" + uniqueIdentifierValue);

			blacklistedData.add(blacklistedID); //9


			try
			{
				blacklistedData = getBlackListMatchDtls(blacklistedData);
			}
			catch(Throwable t)
			{
				Logger.log("Error in getTxnSenderReceiverDtls For Receiver", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
			}

			Map recvBlLiDtHm = new HashMap();
			Map recvRemark = new HashMap();

			if(blacklistedData !=null && blacklistedData.size() > 0)
			{
				for(int i=0; i < blacklistedData.size(); i++)
				{
					String temp [] = (String []) blacklistedData.get(i);
					
					String blid = (String) recvBlLiDtHm.get(temp[1]);

					if(blid != null && !blid.equals(""))
					{
						recvBlLiDtHm.put(temp[1], blid + "," + temp[0]);
					}
					else
						recvBlLiDtHm.put(temp[1] , temp[0]);

					String remarkBL	= (String)recvRemark.get(temp[1]);
					
					if(remarkBL != null && !remarkBL.equals(""))
					{
						recvRemark.put(temp[1], remarkBL + "," + temp[3]);
					}
					else
						recvRemark.put(temp[1] , temp[3]);
				}

			}
			//Receiver Black Listed Data

			//Sender matched params
			if(sendBlLiDtHm != null  && sendBlLiDtHm.size() > 0)
			{
				Set<String> set = sendBlLiDtHm.keySet();

				String matchedParamsSend="",matchedParamIdsSend="",matchedParamDetailsSend="",remarkSend="";
				
				int iSend=0;
				
				for(String key : set)
				{
				
					if(iSend!=0)
					{
						matchedParamsSend=matchedParamsSend+" | "+key.split("~")[0];
						matchedParamIdsSend=matchedParamIdsSend+" | "+(key.split("~")[0] + "~" + sendBlLiDtHm.get(key));
						matchedParamDetailsSend=matchedParamDetailsSend+" | "+key;
						remarkSend=remarkSend+" | "+(String)sendReamark.get(key);
					}
					else
					{
						matchedParamsSend=key.split("~")[0];
						matchedParamIdsSend=(key.split("~")[0] + "~" + sendBlLiDtHm.get(key));
						matchedParamDetailsSend=key;
						remarkSend=(String)sendReamark.get(key);
					}
					iSend++;
				}				

				blacklistedInfo.add(sendGrpId);
				blacklistedInfo.add(sendUserId);
				blacklistedInfo.add(sendLoginId);
				blacklistedInfo.add(rgtn);
				blacklistedInfo.add(recvNickName);

				blacklistedInfo.add(matchedParamsSend);		//matchedParams
				blacklistedInfo.add(matchedParamIdsSend);	//matchedParamIds
				blacklistedInfo.add(matchedParamDetailsSend);	//matchedParamDetails

				blacklistedInfo.add("S");

				if(remarkSend.length() > 5000)
				{
					Logger.log("blacklistedInfo add remark : " + remarkSend + "\n sendLoginId : " + sendLoginId + "\n rgtn : " + rgtn , "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", null, Logger.INFO);
					remarkSend=remarkSend.substring(0, 4900);
					blacklistedInfo.add(remarkSend);//remark
				}
				else
				{
					blacklistedInfo.add(remarkSend);//remark
				}
				
				blacklistedInfo.add("P");//status
				blacklistedInfo.add("U");//authStatus
				blacklistedInfo.add("SYSTEM");//updatedBy
				
			}
			// Sender matched params

			// Receiver matched params
			if(recvBlLiDtHm != null  && recvBlLiDtHm.size() > 0)
			{
				Set<String> set = recvBlLiDtHm.keySet();

				String matchedParamsRecv="",matchedParamIdsRecv="",matchedParamDetailsRecv="",remarkRecv="";
				
				int iRecv=0;
				
				for(String key : set)
				{
				
					if(iRecv!=0)
					{
						matchedParamsRecv=matchedParamsRecv+" | "+key.split("~")[0];
						matchedParamIdsRecv=matchedParamIdsRecv+" | "+(key.split("~")[0] + "~" + recvBlLiDtHm.get(key));
						matchedParamDetailsRecv=matchedParamDetailsRecv+" | "+key;
						remarkRecv=remarkRecv+" | "+(String)recvRemark.get(key);
					}
					else
					{
						matchedParamsRecv=key.split("~")[0];
						matchedParamIdsRecv=(key.split("~")[0] + "~" + recvBlLiDtHm.get(key));
						matchedParamDetailsRecv=key;
						remarkRecv=(String)recvRemark.get(key);
					}
					iRecv++;
				}

				blacklistedInfo.add(sendGrpId);
				blacklistedInfo.add(sendUserId);
				blacklistedInfo.add(sendLoginId);
				blacklistedInfo.add(rgtn);
				blacklistedInfo.add(recvNickName);

				blacklistedInfo.add(matchedParamsRecv);		//matchedParams
				blacklistedInfo.add(matchedParamIdsRecv);	//matchedParamIds
				blacklistedInfo.add(matchedParamDetailsRecv);	//matchedParamDetails

				blacklistedInfo.add("R");
				
				if(remarkRecv.length() > 5000)
				{
					Logger.log("blacklistedInfo add remarkRecv : " + remarkRecv + "\n sendLoginId : " + sendLoginId + "\n rgtn : " + rgtn ,"GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", null, Logger.INFO);
					remarkRecv=remarkRecv.substring(0, 4900);
					blacklistedInfo.add(remarkRecv);//remark
				}
				else
				{
					blacklistedInfo.add(remarkRecv);//remark
				}
				
				blacklistedInfo.add("P");//status
				blacklistedInfo.add("U");//authStatus
				blacklistedInfo.add("SYSTEM");//updatedBy

			}
			// Receiver matched params
		}
		else if(!loginId.equals(""))
		{

			ArrayList userDt = new ArrayList();

			RGUser user = new RGUser();

			try
			{
				userDt = user.getUserDetails(strGroupId,loginId);
			}
			catch(Throwable t)
			{
				Logger.log("Error in getSenderDetails", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
			}

			if(userDt != null &&  userDt.size() > 0)
			{
				firstName = ((String [])userDt.get(0))[8];//firstName
				lastName = ((String [])userDt.get(0))[10];//lastName
				dob = ((String [])userDt.get(0))[12];//dob
				
				sendGrpId = ((String [])userDt.get(0))[0]; // groupId
				sendUserId = ((String [])userDt.get(0))[1];//userId
				sendLoginId = ((String [])userDt.get(0))[3];//loginId
				rgtn = "";//rgtn
				sendEmail = ((String [])userDt.get(0))[5];//Email
				sendIpAdd = ((String [])userDt.get(0))[19];//IpAdd
				sendAccNo = "";//AccNo
				contactNo = ((String [])userDt.get(0))[15];
			}

			userDt = new ArrayList();
			
			try
			{
				userDt = user.selectUserDataSender(strGroupId,loginId);
			}
			catch(Throwable t)
			{
				Logger.log("Error in getSenderDetails", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
			}

			if(userDt != null &&  userDt.size() > 0)
			{
				uniqueIdentifierType = (((String [])userDt.get(0))[19]) == null ? "" : ((String [])userDt.get(0))[19]; //19
				uniqueIdentifierValue = (((String [])userDt.get(0))[20]) == null ? "" : ((String [])userDt.get(0))[20];//20
				nin = (((String [])userDt.get(0))[16]) == null ? "" : ((String [])userDt.get(0))[16]; //16 nin
				sin = (((String [])userDt.get(0))[17]) == null ? "" : ((String [])userDt.get(0))[17]; //17 sin
				ssn = (((String [])userDt.get(0))[15]) == null ? "" : ((String [])userDt.get(0))[15]; //15 ssn
				passportNo = (((String [])userDt.get(0))[0])== null ? "" : ((String [])userDt.get(0))[0]; // 0 passportNo
				drivingLicenseNo = (((String [])userDt.get(0))[18]) == null ? "" : ((String [])userDt.get(0))[18]; //drivingLicenseNo
			}

			blacklistedData = new ArrayList();
			blacklistedID = new ArrayList();

			blacklistedData.add(firstName);//0
			blacklistedData.add(lastName);//1
			blacklistedData.add(dob);//2
			blacklistedData.add(sendLoginId);//3 sendLoginId
			blacklistedData.add(sendEmail);//4
			blacklistedData.add(sendIpAdd);//5
			blacklistedData.add(sendAccNo); // 6	sendAccNo	
			blacklistedData.add(strGroupId);//7
			blacklistedData.add(contactNo);//8
			
				if(!uniqueIdentifierType.equals("") && !uniqueIdentifierValue.equals(""))
						blacklistedID.add(uniqueIdentifierType + "~" + uniqueIdentifierValue);
				if(!nin.equals(""))
					blacklistedID.add("NIN~" + nin);//0
				if(!sin.equals(""))
					blacklistedID.add("SIN~" + sin);//1
				if(!ssn.equals(""))
					blacklistedID.add("SSN~" + ssn);//2
				if(!passportNo.equals(""))
					blacklistedID.add("PP~" + passportNo);//3
				if(!drivingLicenseNo.equals(""))
					blacklistedID.add("DL~" + drivingLicenseNo);//4	

			blacklistedData.add(blacklistedID);//11
			
			try
			{
				blacklistedData = getBlackListMatchDtls(blacklistedData);
			}
			catch(Throwable t)
			{
				Logger.log("Error in getBlackListMatchDtls For loginId:"+sendLoginId, "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
			}

			Map blLiDtHm = new HashMap();

			if(blacklistedData !=null && blacklistedData.size() > 0)
			{
				for(int i=0; i < blacklistedData.size(); i++)
				{
					String temp [] = (String []) blacklistedData.get(i);
					
					String blid = (String) blLiDtHm.get(temp[1]);

					if(blid != null && !blid.equals(""))
					{
						blLiDtHm.put(temp[1], blid + "," + temp[0]);
					}
					else
						blLiDtHm.put(temp[1] , temp[0]);
				}
			}

			if(blLiDtHm != null  && blLiDtHm.size() > 0)
			{
				Set<String> set = blLiDtHm.keySet();

				for(String key : set)
				{
					blacklistedInfo.add(sendGrpId);
					blacklistedInfo.add(sendUserId);
					blacklistedInfo.add(sendLoginId);
					blacklistedInfo.add(rgtn);
					blacklistedInfo.add(recvNickName);

					blacklistedInfo.add(key.split("~")[0]);		//matchedParams
					blacklistedInfo.add(key.split("~")[0] + "~" + blLiDtHm.get(key));	//matchedParamIds
					blacklistedInfo.add(key);	//matchedParamDetails

					blacklistedInfo.add("S");//dataType=Sender

					blacklistedInfo.add("");//remark
					blacklistedInfo.add("P");//status
					blacklistedInfo.add("U");//authStatus
					blacklistedInfo.add("SYSTEM");//updatedBy
				}
			}
		}
		
		//Inserting into BlackListMatch
		if(blacklistedInfo != null && blacklistedInfo.size() > 0)
		{
			try
			{
				insertResult = addBlackListMatch(blacklistedInfo);
			}
			catch(Throwable t)
			{
				Logger.log("Error in addBlackListMatch", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
			}

			if(insertResult == 1)
				isValid = true;

			Logger.log("insertResult:"+insertResult, "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", null, Logger.INFO);
		}
		//Inserting into BlackListMatch

		return isValid;
	}
	
	public ArrayList getBlackListDtls(ArrayList blacklistedData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		

		query.append(" SELECT						");
		query.append("		blmId,					");//0
		query.append("		groupId,				");
		query.append("		userId,					");
		query.append("		loginId,				");
		query.append("		rgtn,					");
		query.append("		nickname,				");//5
		query.append("		matchedParams,			");
		query.append("		matchedParamIds,		");
		query.append("		matchedParamDetails	,	");
		query.append("		dataType	,			");
		query.append("		remark,					");	
		query.append("		status,					");//10
		query.append("		authStatus ,			");
		query.append("		createdDate ,			");
		query.append("		updatedBy ,				");
		query.append("		updatedDate				");
		query.append(" FROM							");
		query.append(" 		BlackListMatch  		");
		query.append(" WHERE						");
		query.append(" 		groupId = ?				");
		query.append(" AND	rgtn = ?				");

		params.add((String)blacklistedData.get(0));
		paramTypes.add(0);
		params.add((String)blacklistedData.get(1));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItemsWithHeader(query, params, paramTypes,(String)blacklistedData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getBlackListDtls", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
}
