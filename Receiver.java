/*
 * @(#)Receiver.java	14-May-2012
 *
 * Copyright 2012 Avenues. All Rights Reserved.
 * 
 * This software is the proprietary information of Avenues.
 * Use is subject to license terms.
 * 
 */
package com.api.remitGuru.component.domain;

import java.io.Serializable;
import java.util.ArrayList;

import com.api.remitGuru.component.environment.Constants;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGSequence;
import com.api.remitGuru.component.util.ReceiverDataObj;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.component.util.EventHandler;
import com.api.remitGuru.component.util.EnvProperties;

/**
*  Class Name:			Receiver

*  Class Description:	This class use to manage Receiver details.

*  Methods List:        
  
    public int addReceiver(ReceiverDataObj receiverDataObj);
	
	public ArrayList getReceiverList(String groupId, String loginId);
	
	public ArrayList getNickNameDetails(String groupId, String userId, String loginId, String enteredNickName);
	
	public ArrayList getReceiverDetails(ArrayList receiverInfo);
	
	public ArrayList getGroupCountryCurrencyReceiveModeList(String groupId, String recvCountryCode);
	
	public int modifyReceiver(ReceiverDataObj receiverDataObj);
	
	public int deleteReceiverData(String groupId, String userId, String loginId, String nickName);

	public ArrayList getMerchantReceiverDetails(ArrayList merchInfo);
	
	public boolean checkSenderReceiverMapping(ArrayList recvInfo);
	
	public int mapSenderReceiver(ArrayList recvInfo);
	
	public ArrayList getReceiverDetailsList(ArrayList receiverInfo);
	
	public int modifyReceiverList(ReceiverDataObj receiverDataObj);
	
	public ArrayList getReceiverInfoChecker(String groupId);
	
	public int updateReceiverData(ArrayList updateReceiver);
	
	public ArrayList getReceiverChangeDetail(String groupId, String rgtn);
	
	public ArrayList getReceiverInfo(String rgtn, String groupId);
	
	public ArrayList newReceiverData(String rgtn,String nickName, String groupId);
	
	public int changeReceiverData(ArrayList changeReceiver);

	public ArrayList getMerchantRevenueReport(ArrayList merchantDtls);
	
	public ArrayList getReceiverList(ArrayList recvData);
	
	public ArrayList getRecvPurpose(ArrayList recvData);
	
	public int addReceiverReqMoney(ReceiverDataObj receiverDataObj , ArrayList list);
						
*  Method Description:	

*  List of JSPs associated with this class:	 transfer/secure/addressBook.jsp, checkNickName.jsp, getBankCityDetails, 

*  Version:				1.00, 14-May-2012

*  Author:				Divesh
*/

public class Receiver implements Serializable {
	
	/**
	 * This represents a referance of DataAccessLayer class.
	 */

	SQLRepository repository;
	
	/**
	 *	Default no parameter constructor
	 */

	public Receiver(){

		repository = new SQLRepository();
	}
	
	
	public ArrayList getReceiverList(String groupId, String loginId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		
		

		query.append("	SELECT											");  
		query.append("		a.groupId,									"); //0  
		query.append("		a.userId,									"); //1  
		query.append("		a.loginId,									"); //2  
		query.append("		a.nickName,									"); //3  
		query.append("		a.accHolderName,							"); //4  
		query.append("		a.firstName,								"); //5  
		query.append("		a.lastName,									");  //6 
		query.append("		a.receiveModeCode,							");//7  
		query.append("		a.state,									"); //8  
		query.append("		a.city,										"); //9  
		query.append("		a.countryCode,								"); //10  
		query.append("		a.emailId,									"); //11
		query.append("		a.nearestLogisticCity,						");//12  
		query.append("		b.receiveModeDesc,							");//13  
		query.append("		a.bankName,									");//14  
		query.append("		a.bankBranch,								");//15 
		query.append("		a.roleId,									");//16  
		query.append("		c.roleType,									");//17  
		query.append("		d.currencyCode,								");//18  
		query.append("		a.accNumber									");//19 
		query.append("	FROM	Receiver a,								");  
		query.append("			ReceiveMode b,							");  
		query.append("			role_mst c,								");
		query.append("			GroupRecvCountryCurrency d				");
		query.append("	WHERE											");  
		query.append("			a.receiveModeCode = b.receivemodeCode	");  
		query.append("	AND		a.roleId = c.roleId						");
		query.append("	AND		a.countryCode = d.countryCode			");
		query.append("	AND		a.groupId = d.groupId					");
		query.append("	AND		d.isActive = 'Y'						");
		query.append("	AND		a.groupId=?								");  
		query.append("	AND		a.loginId=?								");  
		query.append("	ORDER BY a.registrationDate DESC				");  

		params.add(groupId);
		paramTypes.add(0);
		params.add(loginId);
		paramTypes.add(0);

		try
		{
			//Logger.log("getReceiverList"+query + " \n  params : " + params, "Receiver.java", "Receiver", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getReceiverList", "Receiver.java", "Receiver", t, Logger.CRITICAL);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	

	/**
	 * This method provides functionality to get bankName city from bank branch table
	 * 
	 */
	public ArrayList getNickNameDetails(String groupId, String userId, String loginId, String enteredNickName)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{
			
			selectQry.append(" SELECT				"); 
			selectQry.append("  	nickName	    "); // 0 
			selectQry.append(" FROM					");
			selectQry.append("  	Receiver	    ");
			selectQry.append(" WHERE				");
			selectQry.append("  	groupId = ?		");
			selectQry.append(" AND 	userId = ?		");
			selectQry.append(" AND 	loginId = ?		");
			selectQry.append(" AND 	nickName = ?    ");
			
			params.add(groupId);
			paramTypes.add(0);
			params.add(userId); 
			paramTypes.add(0);
			params.add(loginId); 
			paramTypes.add(0);
			params.add(enteredNickName); 
			paramTypes.add(0);
						
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
				//result = repository.getRepositoryItems(selectQry);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in checkNickName", "Receiver.java", "Receiver", t, Logger.CRITICAL);
				
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in checkNickName", "Receiver.java", "Receiver", t, Logger.CRITICAL);
			
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}
		
		return result;
	}
	
	
	public ArrayList getReceiverDetails(ArrayList receiverInfo)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{			
			selectQry.append(" SELECT									"); 
			selectQry.append("  	groupId,							"); // 0 
			selectQry.append("  	userId,								");	// 1 
			selectQry.append("  	loginId,							");	// 2 
			selectQry.append("  	nickName,							");	// 3 
			selectQry.append("  	roleId,								");	// 4 
			selectQry.append("  	registrationDate,					"); // 5 
			selectQry.append("  	firstName,							");	// 6 
			selectQry.append("  	middleName,							");	// 7 
			selectQry.append("  	lastName,							");	// 8 
			selectQry.append("  	gender,								");	// 9 
			selectQry.append("  	CONVERT(VARCHAR(10),dob,120) dob,	");	// 10
			selectQry.append("  	address1,							");	// 11
			selectQry.append("  	countryCode,						");	// 12
			selectQry.append("  	state,								");	// 13
			selectQry.append("  	city,								");	// 14
			selectQry.append("  	pinCode,							");	// 15
			selectQry.append("  	emailId,							");	// 16
			selectQry.append("  	resPhone,							");	// 17
			selectQry.append("  	offPhone,							");	// 18
			selectQry.append("  	mobile,								");	// 19
			selectQry.append("  	fax,								");	// 20
			selectQry.append("  	receiveModeCode,					");	// 21
			selectQry.append("  	accHolderName,						");	// 22
			selectQry.append("  	accNumber,							");	// 23
			selectQry.append("  	accType,							");	// 24
			selectQry.append("  	micr,								");	// 25
			selectQry.append("  	bankName,							");	// 26
			selectQry.append("  	bankBranch,							");	// 27
			selectQry.append("  	bankCity,							");	// 28
			selectQry.append("  	bankState,							");	// 29
			selectQry.append("  	isSameBank,							");	// 30
			selectQry.append("  	nearestLogisticCity,				");	// 31
			selectQry.append("  	uniqueIdentifierType,				");	// 32
			selectQry.append("  	uniqueIdentifierValue,				");	// 33
			selectQry.append("  	relationship,						");	// 34
			selectQry.append("  	field1,								");	// 35
			selectQry.append("  	field2,								");	// 36
			selectQry.append("  	purpose,							");	// 37
			selectQry.append("  	subPurpose,							");	// 38
			selectQry.append("  	currencyCode,						");	// 39
			selectQry.append("  	bankDetails,						");	// 40
			selectQry.append("  	recvType,							");	// 41
			selectQry.append("  	branchCode,							");	// 42
			selectQry.append("  	tellerLoginId,						");	// 43
			selectQry.append("  	channel								");	// 44
			selectQry.append(" FROM										");
			selectQry.append("  	Receiver							");
			selectQry.append(" WHERE									");
			selectQry.append("  	groupId = ?							");
			selectQry.append("  AND	userId 	= ?							");
			selectQry.append("  AND	loginId = ?							");

			params.add((String)receiverInfo.get(0)); // 0  groupId
			paramTypes.add(0);
			params.add((String)receiverInfo.get(1)); // 1  ,userId
			paramTypes.add(0);														
			params.add((String)receiverInfo.get(2)); // 2  ,loginId					
			paramTypes.add(0);	
			
			if (!((String)receiverInfo.get(3)).equals(""))
			{
				selectQry.append("  AND	nickName = ?		");	
				
				params.add((String)receiverInfo.get(3));// 3  ,nickName		
				paramTypes.add(0);
			}

			selectQry.append("ORDER BY registrationDate desc");
			
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,(String)receiverInfo.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getReceiverDetails" + selectQry + "  params : " + params, "Receiver.java", "Receiver", t, Logger.CRITICAL);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getReceiverDetails", "Receiver.java", "Receiver", t, Logger.CRITICAL);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		
		return result;
	}
	
	/**
	 * This method provides functionality to get Receive Mode Code DropDown data 
	 * 
	 */
	public ArrayList getGroupCountryCurrencyReceiveModeList(String groupId, String recvCountryCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		

		query.append(" SELECT										");
		query.append(" 		a.groupId,								");
		query.append(" 		b.groupName,							");
		query.append(" 		a.countryCode,							");
		query.append(" 		c.country, 								");
		query.append(" 		a.currencyCode, 						");
		query.append(" 		d.currency, 							");
		query.append(" 		e.receiveModeCode, 						");
		query.append(" 		e.receiveModeDesc, 						");
		query.append("		a.isActive								");
		query.append(" FROM 										");
		query.append(" 		GroupCountryCurrencyReceiveMode a, 		");
		query.append(" 		GroupMaster b, 							");
		query.append(" 		Country c,								");
		query.append(" 		Currency d,								");
		query.append(" 		ReceiveMode e							");
		query.append(" WHERE 										");
		query.append(" 		a.groupId = b.groupId 					");
		query.append(" AND	a.countryCode = c.countryCode			");
		query.append(" AND	a.currencyCode = d.currencyCode			");
		query.append(" AND	a.receiveModeCode  = e.receiveModeCode	");
		query.append(" AND	a.isActive	= 'Y'						");
		query.append(" AND	a.groupId	= ?							");
		query.append(" AND	c.countryCode	= ?						");	

		params.add(groupId);
		paramTypes.add(0);
		params.add(recvCountryCode);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupCountryCurrencyReceiveModeList", "Receiver.java", "Receiver", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	/**
	 * This method provides functionality to add receiver in Receiver Table
	 * 
	 */
	public int addReceiver(ReceiverDataObj receiverDataObj)
	{ 
		ArrayList quries								= new ArrayList();
		ArrayList<ArrayList<Object>> paramsList 		= new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList 	= new ArrayList<ArrayList<Integer>>();		
		StringBuffer insQry								= new StringBuffer();
		ArrayList<Object> params						= null;
		ArrayList<Integer> paramTypes					= null;
		int insertResult								= -1;	
		String userId 									= "";

		try
		{
			if(!(receiverDataObj.getRoleIdRecv()).equals("3") )  // 4 roleIdRecv NOT equals 3 RECV
			{
				/**	Added for UserMaster */
				
				RGSequence rgSeq = new RGSequence();
				RGUser rgUser    = new RGUser();
				userId           = rgSeq.getNextUserId(receiverDataObj.getGroupIdRecv());	
				insQry           = new StringBuffer();

				insQry.append(" INSERT INTO UserMaster (						");
				insQry.append("		groupId,									");//0   
				insQry.append("		userId,										");//1   
				insQry.append("		roleId,										");//2    
				insQry.append("		loginId,									");//3  
                insQry.append("		password,									");//4  
				insQry.append("		emailId,									");//5  
				insQry.append("		alternateEmailId,							");//6  
				insQry.append("		registrationDate,							");//7   
				insQry.append("		firstName,									");//8 
				insQry.append("		middleName,									"); //9  
				insQry.append("		lastName,									");//10  
				insQry.append("		gender,										");//11   
				insQry.append("		dob,										");//12  
				insQry.append("		telNo,										"); //13 
				insQry.append("		fax,										");//14  
				insQry.append("		mobile,										");//15  
				insQry.append("		forceChangePassword,						");//16 
				insQry.append("		lastPasswordChangeDate,						");//17  
				insQry.append("		nextPasswordChangeDate,						");//18   
				insQry.append("		isActive,									"); //19 
				insQry.append("		isLocked,									");//20  
				insQry.append("     eventType,									");//21                  
				insQry.append("     ipAddress,									");//22                
				insQry.append("     createdBy,									");//23                
				insQry.append("     createdDate,								");//24   
				insQry.append("     updatedBy,									");//25    
				insQry.append("     updatedDate)   VALUES (                     "); //26 
				insQry.append(" ? ,				");
				insQry.append(" ? ,				");
				insQry.append(" ? ,				");		
				insQry.append(" ? ,				");
				insQry.append(" ? ,				");
				insQry.append(" ? ,				");
				insQry.append(" ? ,				");
				insQry.append(" GETDATE(),		");//registrationDate
				insQry.append(" ? ,				");
				insQry.append(" ? ,				");
				insQry.append(" ? ,				");
				insQry.append(" ? ,				");
				insQry.append(" ? ,				");
				insQry.append(" ? ,				");
				insQry.append(" ? ,				");
				insQry.append(" ? ,				");//mobile
				insQry.append(" 'Y',			");//forceChangePassword				
				insQry.append(" GETDATE(),		");//lastPasswordChangeDate
				insQry.append(" DATEADD(day, " + (EnvProperties.getValue(receiverDataObj.getRoleType() + "_FORCE_PASSWORD_CHANGE_DAYS") == null ? EnvProperties.getValue("_FORCE_PASSWORD_CHANGE_DAYS") : EnvProperties.getValue(receiverDataObj.getRoleType() + "_FORCE_PASSWORD_CHANGE_DAYS")) + ", GETDATE()), ");//nextPasswordChangeDate
				insQry.append(" 'Y',			");//isActive
				insQry.append(" 'N',			");//isLocked
				insQry.append(" 'Registration',	");//eventType
				insQry.append(" ? ,				");//ipAddress
				insQry.append(" ? ,				");
				insQry.append(" GETDATE(),		");
				insQry.append(" ? ,				");
				insQry.append(" GETDATE())		");

				quries.add(insQry.toString());
				
				if(EnvProperties.getValue(receiverDataObj.getRoleType() + "_FORCE_PASSWORD_CHANGE_DAYS") == null)
					Logger.log("In addReceiver(): Value not found in globalremit.xml for " + receiverDataObj.getRoleType() + "_FORCE_PASSWORD_CHANGE_DAYS", "Receiver.java", "MissingKeys", null, Logger.INFO);

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add(receiverDataObj.getGroupIdRecv());//groupIdRecv
				paramTypes.add(0);
				params.add(userId);//userId
				paramTypes.add(0);
				params.add(receiverDataObj.getRoleIdRecv());//roleIdRecv
				paramTypes.add(0);
				params.add((receiverDataObj.getLoginIdRecv()).toUpperCase());//loginIdRecv 
				paramTypes.add(0);
				//params.add(rgUser.getReceiverPassword(receiverDataObj.getNickName())); //Nick Name
				params.add(rgUser.getReceiverPassword("password")); //Nick Name
				paramTypes.add(0);
				params.add(receiverDataObj.getEmailId());//emailId
				paramTypes.add(0);
				params.add(receiverDataObj.getAlternateEmailId() == null ? "" : receiverDataObj.getAlternateEmailId());//alternateEmailId
				paramTypes.add(0);
				params.add(receiverDataObj.getFirstName());//firstName
				paramTypes.add(0);
				params.add(receiverDataObj.getMiddleName());//middleName
				paramTypes.add(0);
				params.add(receiverDataObj.getLastName());//lastName
				paramTypes.add(0);
				params.add(receiverDataObj.getGender());//gender
				paramTypes.add(0);
				params.add(receiverDataObj.getDob());  //DOB
				paramTypes.add(0);
				params.add(receiverDataObj.getResPhone());//telNo   
				paramTypes.add(0);
				params.add(receiverDataObj.getFax());//fax
				paramTypes.add(0);
				params.add(receiverDataObj.getMobile());//mobile
				paramTypes.add(0);
				params.add(receiverDataObj.getIpaddress());//ipAddress
				paramTypes.add(0);
				params.add(receiverDataObj.getLoginId());//createdBy
				paramTypes.add(0);
				params.add(receiverDataObj.getLoginId());//updatedBy
				paramTypes.add(0);
			
				//Logger.log("Error in addReceiver step 2", "Receiver.java", "Receiver", null, Logger.INFO);	

				paramsList.add(params);
				paramTypesList.add(paramTypes);
				/**	Added for UserMaster */	
			}

			insQry = new StringBuffer();
			insQry.append(" INSERT INTO Receiver 		");  	
			insQry.append("	(groupId					");  // 0
			insQry.append("	,userId						");  // 1
			insQry.append("	,loginId					");  // 2
			insQry.append("	,nickName					");  // 3
			insQry.append("	,roleId						");  // 4
			insQry.append("	,registrationDate			");  // 5
			insQry.append("	,firstName					");  // 6
			insQry.append("	,middleName					");  // 7
			insQry.append("	,lastName					");  // 8
			insQry.append("	,gender						");  // 9
			insQry.append("	,dob						");  // 10
			insQry.append("	,address1					");  // 11
			insQry.append("	,countryCode				");  // 12
			insQry.append("	,state						");  // 13
			insQry.append("	,city						");  // 14
			insQry.append("	,pinCode					");  // 15
			insQry.append("	,emailId					");  // 16
			insQry.append("	,resPhone					");  // 17
			insQry.append("	,offPhone					");  // 18
			insQry.append("	,mobile						");  // 19
			insQry.append("	,fax						");  // 20
			insQry.append("	,receiveModeCode			");  // 21
			insQry.append("	,accHolderName				");  // 22
			insQry.append("	,accNumber					");  // 23
			insQry.append("	,accType					");  // 24
			insQry.append("	,micr						");  // 25
			insQry.append("	,bankName					");  // 26
			insQry.append("	,bankBranch					");  // 27
			insQry.append("	,bankCity					");  // 28
			insQry.append("	,bankState					");  // 29
			insQry.append("	,isSameBank					");  // 30
			insQry.append("	,nearestLogisticCity 		"); // 31
			insQry.append("	,uniqueIdentifierType 		"); // 32
			insQry.append("	,uniqueIdentifierValue 		"); // 33
			insQry.append("	,relationship 				"); // 34
			insQry.append("	,field1 					"); // 35
			insQry.append("	,field2						"); // 36
			insQry.append("	,purpose					"); // 37
			insQry.append("	,subPurpose					"); // 38
			insQry.append("	,currencyCode				"); // 39
			insQry.append("	,bankDetails				"); // 40
			insQry.append("	,recvType					"); // 41
			insQry.append("	,branchCode					"); // 42
			insQry.append("	,tellerLoginId				"); // 43
			insQry.append("	,channel	)				"); // 44
			insQry.append("     VALUES	"); 
			insQry.append("    ( ?,?,?,?,?,GETDATE(),?,?,?,?,?,?,?,?,?,?,	");	
			insQry.append("		 ?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,? )	");	

			quries.add(insQry.toString());

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();


			
			if(!(receiverDataObj.getRoleIdRecv()).equals("3") )  // 4 roleIdRecv NOT equals 3 RECV
			{
				params.add(receiverDataObj.getGroupIdRecv()); // 0  groupId
				paramTypes.add(0);
				params.add(userId);						// 1  ,userId
				paramTypes.add(0);
				params.add(receiverDataObj.getLoginIdRecv().toUpperCase()); // 2  ,loginIdRecv	
				paramTypes.add(0);
			}
			else
			{
				params.add(receiverDataObj.getGroupId()); // 0  groupId
				paramTypes.add(0);
				params.add(receiverDataObj.getUserId()); // 1  ,userId
				paramTypes.add(0);
																					//ArrayList receiverInfo Numbering
				params.add(receiverDataObj.getLoginId()); // 2  ,loginId						//0	 groupId		
				paramTypes.add(0);
			}																			//1	 userId  
			
			params.add(receiverDataObj.getNickName());// 3  ,nickName						//2	 loginId              
			paramTypes.add(0);															//3	 nickName             
			params.add(receiverDataObj.getRoleIdRecv()); // 4  ,roleId						//4	 roleIdRecv               
			paramTypes.add(0);																                        
			params.add(receiverDataObj.getFirstName()); // 6  ,firstName					//5	roleType      
			paramTypes.add(0);															//6	 firstName            
			params.add(receiverDataObj.getMiddleName()); // 7  ,middleName					//7	 middleName           
			paramTypes.add(0);															//8	 lastName	      
			params.add(receiverDataObj.getLastName()); // 8  ,lastName					//9	 gender	              
			paramTypes.add(0);															//10 dob	              
			params.add(receiverDataObj.getGender());// 9  ,gender						//11 address1	      
			paramTypes.add(0);															//12 countryCode	      
			params.add(receiverDataObj.getDob());// 10 ,dob	 						//13 state                    
			paramTypes.add(0);															//14  city                    
			params.add(receiverDataObj.getAddress1());  // 11 ,address1					//15 pincode	              
			paramTypes.add(0);															//16 emailId	              
			params.add(receiverDataObj.getCountryCode());// 12 ,countryCode					//17 resPhone	              
			paramTypes.add(0);															//18 offPhone	              
			params.add(receiverDataObj.getState()); // 13 ,state						//19 mobile		      
			paramTypes.add(0);															//20 fax		      
			params.add(receiverDataObj.getCity()); // 14 ,city						//21 receiveModeCode          
			paramTypes.add(0);															//22 accHolderName            
			params.add(receiverDataObj.getPincode()); // 15 ,pinCode					//23 accNumber                
			paramTypes.add(0);															//24 accType                  
			params.add(receiverDataObj.getEmailId()); // 16 ,emailId					//25 micr                     
			paramTypes.add(0);															//26 bankName                 
			params.add(receiverDataObj.getResPhone()); // 17 ,resPhone					//27 bankBranch               
			paramTypes.add(0);															//28 bankCity                 
			params.add(receiverDataObj.getOffPhone());// 18 ,offPhone					//29 bankState                
			paramTypes.add(0);															//30 isSameBank            
			params.add(receiverDataObj.getMobile());// 19 ,mobile						//31 nearestLogisticCity      
			paramTypes.add(0);															                              
			params.add(receiverDataObj.getFax()); // 20 ,fax	
			paramTypes.add(0);
			params.add(receiverDataObj.getReceiveModeCode());// 21 ,receiveModeCode
			paramTypes.add(0);
			params.add(receiverDataObj.getFirstName() + " " + receiverDataObj.getLastName());// 22 ,accHolderName	
			paramTypes.add(0);
			params.add(receiverDataObj.getAccNumber()); // 23 ,accNumber	
			paramTypes.add(0);		
			params.add(receiverDataObj.getAccType());// 24 ,accType	
			paramTypes.add(0);
			params.add(receiverDataObj.getMicr());	// 25 ,micr	
			paramTypes.add(0);
			params.add(receiverDataObj.getBankName());  // 26 ,bankName	
			paramTypes.add(0);
			params.add(receiverDataObj.getBankBranch()); // 27 ,bankBranch	
			paramTypes.add(0);		
			params.add(receiverDataObj.getBankCity());// 28 ,bankCity	
			paramTypes.add(0);
			params.add(receiverDataObj.getBankState());// 29 ,bankState	
			paramTypes.add(0);
			params.add(receiverDataObj.getIsPartnerBank());// 30 ,isSameBank	
			paramTypes.add(0);
			params.add(receiverDataObj.getNearestLogisticCity());// 31  ,nearestLogisticCity	
			paramTypes.add(0);
			params.add(receiverDataObj.getUniqueIdentifierType());// 32  ,uniqueIdentifierType	
			paramTypes.add(0);
			params.add(receiverDataObj.getUniqueIdentifierValue());// 33  ,uniqueIdentifierValue	
			paramTypes.add(0);
			params.add(receiverDataObj.getRelationshipValue());// 34  ,relationship	
			paramTypes.add(0);
			params.add(receiverDataObj.getField1Value());// 35  ,field1	
			paramTypes.add(0);
			params.add(receiverDataObj.getField2Value());// 36  ,field2	
			paramTypes.add(0);
			params.add(receiverDataObj.getPurpose());// 37  ,field2	
			paramTypes.add(0);
			params.add(receiverDataObj.getSubPurpose());// 38  ,field2	
			paramTypes.add(0);
			params.add(receiverDataObj.getCurrencyCode());// 39  ,field2	
			paramTypes.add(0);
			params.add(receiverDataObj.getBankDetails());// 40  ,field2	
			paramTypes.add(0);
			params.add(receiverDataObj.getRecvType());// 41  ,recvType	
			paramTypes.add(0);
			params.add(receiverDataObj.getBranchCode());// 42  ,branchCode	
			paramTypes.add(0);
			params.add(receiverDataObj.getTellerLoginId());// 43  ,tellerLoginId	
			paramTypes.add(0);
			params.add(receiverDataObj.getChannel());// 44  ,channel	
			paramTypes.add(0);
			

			paramsList.add(params);
			paramTypesList.add(paramTypes);
		
			//Logger.log("Error in addReceiver step 1", "Receiver.java", "Receiver", null, Logger.INFO);	

			if((receiverDataObj.getRoleIdRecv()).equals("3") )  // 4 roleIdRecv equals 3 
			{
				insQry = new StringBuffer();
				
				insQry.append("   INSERT INTO SenderReceiver ");       
			  //insQry.append("		(sendRecvMap,");//0    
				insQry.append("		(sendGroupId, ");//1    
				insQry.append("		sendUserId,	 ");//2    
				insQry.append("		sendLoginId, ");//3    
				insQry.append("		sendRoleId,	 ");//4    
				insQry.append("		recvUserId,	 ");//5    
				insQry.append("		recvLoginId, ");//6    
				insQry.append("		recvRoleId,	 ");//7    
				insQry.append("		recvNickName) ");//8  
				
				insQry.append("	VALUES	(	 "); //9   
			  //insQry.append("		?,		 ");//10   
				insQry.append("		?,		 ");//11   
				insQry.append("		?,		 ");//12   
				insQry.append("		?,		 "); //13  
				insQry.append("		?,		 ");//14   
				insQry.append("		?,		 ");//15   
				insQry.append("		?,		 ");//16   
				insQry.append("		?,		 ");//17   
				insQry.append("		?)		 ");//18   

				quries.add(insQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				//params.add("12345"); // 0  sendRecvMap
				//paramTypes.add(0);
				params.add(receiverDataObj.getGroupId()); // 1  ,sendGroupId
				paramTypes.add(0);											
				params.add(receiverDataObj.getUserId()); // 2  ,sendUserId	
				paramTypes.add(0);											
				params.add(receiverDataObj.getLoginId());// 3  ,sendLoginId	
				paramTypes.add(0);											
				params.add(receiverDataObj.getRoleIdSender()); // 4  ,sendRoleId	
				paramTypes.add(0);											
				params.add(receiverDataObj.getUserId()); // 5  ,recvUserId	
				paramTypes.add(0);											
				params.add(receiverDataObj.getLoginId()); // 6  ,recvLoginId	
				paramTypes.add(0);											
				params.add(receiverDataObj.getRoleIdRecv()); // 7  ,recvRoleId	
				paramTypes.add(0);	
				params.add(receiverDataObj.getNickName()); // 8  ,recvNickName
				paramTypes.add(0);
				
				paramsList.add(params);
				paramTypesList.add(paramTypes);
			}

			try 
			{
				//Logger.log("In addReceiver step 2 quries :" + quries + "\n paramsList = " + paramsList, "Receiver.java", "Receiver", null, Logger.INFO);	

				insertResult = repository.executeBatch(quries, paramsList, paramTypesList,receiverDataObj.getGroupIdRecv());
				//insertResult = repository.executeQuery(insQry, params, paramTypes);

				if((receiverDataObj.getRoleIdRecv()).equals("3") )  // 4 roleIdRecv equals 3 
				{
					if(insertResult >= 0)
					{	
						//Send Receiver Addition Mail
						EventHandler eh = new EventHandler();
						eh.setGroupId(receiverDataObj.getGroupId());
						eh.setUserId(receiverDataObj.getUserId());
						eh.setLoginId(receiverDataObj.getLoginId());
						eh.setRecvNickName(receiverDataObj.getNickName());
						eh.setEventName(Constants.RECEIVERADD_MAIL);
						//eh.setSubject("Receiver Added");
						eh.raiseEvent();
						
						//Send Registration SMS
						eh.setEventName(Constants.RECEIVERADD_SMS);
						eh.raiseEvent();
					}	
				}
			}
			catch (Throwable t) 
			{
				Logger.log("Error in addReceiver catch 1", "Receiver.java", "Receiver", t, Logger.CRITICAL);
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in addReceiver", "Receiver.java", "Receiver", t, Logger.CRITICAL);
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
	
	public int modifyReceiver(ReceiverDataObj receiverDataObj)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;	

		try
		{
			
			insQry.append(" UPDATE Receiver SET 		");  	
			insQry.append("	firstName = ?				"); // 6
			insQry.append("	,middleName = ?				"); // 7
			insQry.append("	,lastName = ?				"); // 8
			insQry.append("	,gender = ?	 				"); // 9
			insQry.append("	,dob = ?					"); // 10
			insQry.append("	,address1 = ?				"); // 11
			insQry.append("	,countryCode = ?			"); // 12
			insQry.append("	,state = ?					"); // 13
			insQry.append("	,city = ?					"); // 14
			insQry.append("	,pinCode = ?				"); // 15
			insQry.append("	,emailId = ?				"); // 16
			insQry.append("	,resPhone = ?				"); // 17
			insQry.append("	,offPhone = ?				"); // 18
			insQry.append("	,mobile = ? 				"); // 19
			insQry.append("	,fax = ?					"); // 20
			insQry.append("	,receiveModeCode = ?		"); // 21
			insQry.append("	,accHolderName = ?			"); // 22
			insQry.append("	,accNumber = ?				"); // 23
			insQry.append("	,accType = ?				"); // 24
			insQry.append("	,micr = ?					"); // 25
			insQry.append("	,bankName = ?				"); // 26
			insQry.append("	,bankBranch	= ? 			"); // 27
			insQry.append("	,bankCity = ?				"); // 28
			insQry.append("	,bankState	= ? 			"); // 29
			insQry.append("	,isSameBank = ?				"); // 30
			insQry.append("	,nearestLogisticCity = ? 	"); // 31
			insQry.append("	,uniqueIdentifierType = ? 	"); // 32
			insQry.append("	,uniqueIdentifierValue = ? 	"); // 33
			insQry.append("	,relationship = ? 			"); // 34
			insQry.append("	,field1 = ? 				"); // 35
			insQry.append("	,field2 = ? 				"); // 36
			insQry.append("	,purpose = ? 				"); // 37
			insQry.append("	,subPurpose = ? 			"); // 38
			insQry.append("	,currencyCode = ? 			"); // 39
			insQry.append("	,bankDetails = ? 			"); // 40
			insQry.append("	,recvType = ? 				"); // 41
			insQry.append("	WHERE	groupId		= ?		"); // 37
			insQry.append(" AND		userId = ?			"); // 38
			insQry.append(" AND		loginId = ?			"); // 39
			insQry.append(" AND		nickName = ?		"); // 40
			insQry.append(" AND		roleId = ?			"); // 41
		
																					//ArrayList receiverInfo Numbering
			params.add(receiverDataObj.getFirstName()); // 6  ,firstName					//5	roleType            
			paramTypes.add(0);															//6	 firstName                  
			params.add(receiverDataObj.getMiddleName()); // 7  ,middleName					//7	 middleName                 
			paramTypes.add(0);															//8	 lastName	                
			params.add(receiverDataObj.getLastName()); // 8  ,lastName					//9	 gender	                    
			paramTypes.add(0);															//10 dob	                
			params.add(receiverDataObj.getGender()); // 9  ,gender					//11 address1	            
			paramTypes.add(0);															//12 countryCode	        
			params.add(receiverDataObj.getDob());	// 10 ,dob	 						//13 state                      
			paramTypes.add(0);															//14  city                      
			params.add(receiverDataObj.getAddress1());  // 11 ,address1					//15 pincode	                
			paramTypes.add(0);															//16 emailId	                
			params.add(receiverDataObj.getCountryCode());	// 12 ,countryCode					//17 resPhone	                
			paramTypes.add(0);															//18 offPhone	                
			params.add(receiverDataObj.getState()); // 13 ,state						//19 mobile		                
			paramTypes.add(0);															//20 fax		                
			params.add(receiverDataObj.getCity()); // 14 ,city						//21 receiveModeCode            
			paramTypes.add(0);															//22 accHolderName              
			params.add(receiverDataObj.getPincode()); // 15 ,pinCode					//23 accNumber                  
			paramTypes.add(0);															//24 accType                    
			params.add(receiverDataObj.getEmailId()); // 16 ,emailId					//25 micr                       
			paramTypes.add(0);															//26 bankName                   
			params.add(receiverDataObj.getResPhone()); // 17 ,resPhone					//27 bankBranch                 
			paramTypes.add(0);															//28 bankCity                   
			params.add(receiverDataObj.getOffPhone());	// 18 ,offPhone						//29 bankState                  
			paramTypes.add(0);															//30 isSameBank              
			params.add(receiverDataObj.getMobile());// 19 ,mobile						//31 nearestLogisticCity        
			paramTypes.add(0);		
			params.add(receiverDataObj.getFax());  // 20 ,fax	
			paramTypes.add(0);
			params.add(receiverDataObj.getReceiveModeCode());// 21 ,receiveModeCode
			paramTypes.add(0);
			params.add(receiverDataObj.getFirstName()  + " " + receiverDataObj.getLastName());// 22 ,accHolderName	
			paramTypes.add(0);
			params.add(receiverDataObj.getAccNumber());	// 23 ,accNumber	
			paramTypes.add(0);		
			params.add(receiverDataObj.getAccType());	// 24 ,accType	
			paramTypes.add(0);
			params.add(receiverDataObj.getMicr());	// 25 ,micr	
			paramTypes.add(0);
			params.add(receiverDataObj.getBankName()); // 26 ,bankName	
			paramTypes.add(0);
			params.add(receiverDataObj.getBankBranch()); // 27 ,bankBranch	
			paramTypes.add(0);		
			params.add(receiverDataObj.getBankCity());// 28 ,bankCity	
			paramTypes.add(0);
			params.add(receiverDataObj.getBankState());	// 29 ,bankState	
			paramTypes.add(0);
			params.add(receiverDataObj.getIsPartnerBank());	// 30 ,isSameBank	
			paramTypes.add(0);
			params.add(receiverDataObj.getNearestLogisticCity());	// 31  ,nearestLogisticCity	
			paramTypes.add(0);
			params.add(receiverDataObj.getUniqueIdentifierType());	// 32 ,getUniqueIdentifierType	
			paramTypes.add(0);
			params.add(receiverDataObj.getUniqueIdentifierValue());	// 33 ,getUniqueIdentifierValue	
			paramTypes.add(0);
			params.add(receiverDataObj.getRelationshipValue());	// 34 ,relationship	
			paramTypes.add(0);
			params.add(receiverDataObj.getField1Value());	// 35 ,field1	
			paramTypes.add(0);
			params.add(receiverDataObj.getField2Value());	// 36 ,field2	
			paramTypes.add(0);
			params.add(receiverDataObj.getPurpose());// 37  ,field2	
			paramTypes.add(0);
			params.add(receiverDataObj.getSubPurpose());// 38  ,field2	
			paramTypes.add(0);
			params.add(receiverDataObj.getCurrencyCode());// 39  ,field2	
			paramTypes.add(0);
			params.add(receiverDataObj.getBankDetails());// 40  ,field2	
			paramTypes.add(0);
			params.add(receiverDataObj.getRecvType()); // 41  ,RecvType		
			paramTypes.add(0);	
			params.add(receiverDataObj.getGroupId()); // 37 groupId    
			paramTypes.add(0);                                          
			params.add(receiverDataObj.getUserId()); // 38 ,userId      
			paramTypes.add(0);											
			params.add(receiverDataObj.getLoginId()); // 39  ,loginId		
			paramTypes.add(0);											
			params.add(receiverDataObj.getNickName());// 40  ,nickName		
			paramTypes.add(0);											
			params.add(receiverDataObj.getRoleIdRecv()); // 41  ,roleId		
			paramTypes.add(0);		

			try 
			{
				insertResult = repository.executeQuery(insQry, params, paramTypes,receiverDataObj.getGroupId());
				//insertResult = repository.executeQuery(insQry);
				if(insertResult >= 0)
				{			
					//Send Receiver Modification Mail
					EventHandler eh = new EventHandler();
					eh.setGroupId(receiverDataObj.getGroupId());
					eh.setUserId(receiverDataObj.getUserId());
					eh.setLoginId(receiverDataObj.getLoginId());
					eh.setRecvNickName(receiverDataObj.getNickName());
					eh.setEventName(Constants.RECEIVERMODIFY_MAIL);
					//eh.setSubject("Receiver Data Updated");
					eh.raiseEvent();
					
					//Send Registration SMS
					eh.setEventName(Constants.RECEIVERMODIFY_SMS);
					eh.raiseEvent();
	
				}	
			}
			catch (Throwable t) 
			{
				Logger.log("Error in receiverModifyAction", "Receiver.java", "Receiver", t, Logger.CRITICAL);
				insertResult = -1;
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in receiverModifyAction", "Receiver.java", "Receiver", t, Logger.CRITICAL);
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
	
	/**
	 * This method provides functionality to get bankName city from bank branch table
	 * 
	 */
	public int deleteReceiverData(String groupId, String userId, String loginId, String nickName)
	{    
		ArrayList quries								= new ArrayList();
		ArrayList<ArrayList<Object>> paramsList			= new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList	= new ArrayList<ArrayList<Integer>>();	
		ArrayList<Object> params						= new ArrayList<Object>();
		ArrayList<Integer> paramTypes					= new ArrayList<Integer>();
		StringBuffer selectQry							= new StringBuffer();
		int deleteResult 								= -1;	

		try
		{
			selectQry.append(" DELETE					"); 
			selectQry.append(" FROM						");
			selectQry.append("  	SenderReceiver	    ");
			selectQry.append(" WHERE					");
			selectQry.append("  	sendGroupId 	= ? ");
			selectQry.append(" AND 	sendUserId 		= ? ");
			selectQry.append(" AND 	sendLoginId 	= ? ");
			selectQry.append(" AND 	recvNickName 	= ? ");

			params.add(groupId);
			paramTypes.add(0);
			params.add(userId); 
			paramTypes.add(0);
			params.add(loginId); 
			paramTypes.add(0);
			params.add(nickName); 
			paramTypes.add(0);

			quries.add(selectQry.toString());
			paramsList.add(params);
			paramTypesList.add(paramTypes);

			selectQry   = new StringBuffer();
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			selectQry.append(" DELETE				"); 
			selectQry.append(" FROM					");
			selectQry.append("  	Receiver	    ");
			selectQry.append(" WHERE				");
			selectQry.append("  	groupId 	= ? ");
			selectQry.append(" AND 	userId 		= ? ");
			selectQry.append(" AND 	loginId 	= ? ");
			selectQry.append(" AND 	nickName 	= ? ");
			
			params.add(groupId);
			paramTypes.add(0);
			params.add(userId); 
			paramTypes.add(0);
			params.add(loginId); 
			paramTypes.add(0);
			params.add(nickName); 
			paramTypes.add(0);

			quries.add(selectQry.toString());
			paramsList.add(params);
			paramTypesList.add(paramTypes);
						
			try 
			{
				EventHandler eh = new EventHandler();
				eh.setGroupId(groupId);
				eh.setLoginId(loginId);
				eh.setUserId(userId);
				eh.setRecvNickName(nickName);
				//Send Deletion Mail
				eh.setEventName(Constants.RECEIVERDELETE_MAIL);					
				eh.raiseEvent();		

				//Send Deletion SMS
				eh.setEventName(Constants.RECEIVERDELETE_SMS);
				eh.raiseEvent();
				
				deleteResult = repository.executeBatch(quries, paramsList, paramTypesList,groupId);
				//deleteResult = repository.executeQuery(selectQry, params, paramTypes);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in receiverDelete", "Receiver.java", "Receiver", t, Logger.CRITICAL);
				deleteResult = -1;
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in receiverDelete", "Receiver.java", "Receiver", t, Logger.CRITICAL);
			deleteResult = -1;
		}
		finally
		{
			params         = null;
			paramTypes     = null;
			paramsList     = null;
			paramTypesList = null;
			selectQry      = null;
		}
		
		return deleteResult;
	}
	
	public ArrayList getMerchantReceiverDetails(ArrayList merchInfo)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		//userID and nickname cannot be blank.atleast one field required
		if(((String)merchInfo.get(1) == null || ((String)merchInfo.get(1)).equals(""))	&&	((String)merchInfo.get(3) == null || ((String)merchInfo.get(3)).equals(""))	)
		{
			return result;
		}

		try
		{			
			selectQry.append(" SELECT											"); 
			selectQry.append("		a.groupId,									"); //0  
			selectQry.append("		a.userId,									"); //1  
			selectQry.append("		a.loginId,									"); //2  
			selectQry.append("		a.nickName,									"); //3  
			selectQry.append("		a.accHolderName,							"); //4  
			selectQry.append("		a.firstName,								"); //5  
			selectQry.append("		a.lastName,									");  //6 
			selectQry.append("		a.receiveModeCode,							");//7  
			selectQry.append("		a.state,									"); //8  
			selectQry.append("		a.city,										"); //9  
			selectQry.append("		a.countryCode,								"); //10  
			selectQry.append("		a.emailId,									"); //11
			selectQry.append("		a.nearestLogisticCity,						");//12  
			selectQry.append("		b.receiveModeDesc,							");//13  
			selectQry.append("		a.bankName,									");//14  
			selectQry.append("		a.bankBranch,								");//15 
			selectQry.append("		a.roleId,									");//16  
			selectQry.append("		c.roleType									");//17  
			selectQry.append("	FROM	Receiver a,								");  
			selectQry.append("			ReceiveMode b,							");  
			selectQry.append("			role_mst c								");
			selectQry.append("	WHERE											");  
			selectQry.append("			a.receiveModeCode = b.receivemodeCode	");  
			selectQry.append("	AND		a.roleId = c.roleId						");
			selectQry.append("  AND		a.groupId = ?							");
			selectQry.append("  AND		a.roleId in 							");
			selectQry.append("			(SELECT roleId 							");
			selectQry.append("			FROM role_mst 							");
			selectQry.append("			WHERE roleType = 'MERCH'				");
			selectQry.append("			AND isActive ='Y')						");

			params.add((String)merchInfo.get(0)); // 0  groupId
			paramTypes.add(0);

			if((String)merchInfo.get(1) != null && !((String)merchInfo.get(1)).equals(""))
			{
				selectQry.append("  AND	a.userId = ?			");
				params.add((String)merchInfo.get(1)); // 1  ,userId					
				paramTypes.add(0);	
			}
			
			if((String)merchInfo.get(2) != null && !((String)merchInfo.get(2)).equals(""))
			{
				selectQry.append("  AND	a.loginId = ?			");
				params.add((String)merchInfo.get(2)); // 2  ,loginId					
				paramTypes.add(0);	
			}
			
			if((String)merchInfo.get(3) != null &&  !((String)merchInfo.get(3)).equals(""))
			{
				selectQry.append("  AND	a.nickName = ?			");	
				params.add((String)merchInfo.get(3));// 3  ,nickName		
				paramTypes.add(0);
			}
			
			try 
			{
				//Logger.log("in getMerchantReceiverDetails  selectQry : " + selectQry + " params : " + params + " paramTypes : " + paramTypes, "Receiver.java", "Receiver", null, Logger.INFO);
				result = repository.getRepositoryItems(selectQry, params, paramTypes,(String)merchInfo.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getMerchantReceiverDetails", "Receiver.java", "Receiver", t, Logger.CRITICAL);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getMerchantReceiverDetails", "Receiver.java", "Receiver", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			selectQry  = null;
		}
		
		return result;
	}


	public boolean checkSenderReceiverMapping(ArrayList recvInfo)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	
		boolean  mapped					= false;

		try
		{			
			selectQry.append(" SELECT						"); 
			selectQry.append("		sendRecvMap				"); //0  
			selectQry.append(" FROM							");  
			selectQry.append("		SenderReceiver			");  
			selectQry.append(" WHERE						");  
			selectQry.append("  	sendGroupId		= ?		");
			selectQry.append(" AND	sendUserId		= ?		");
			selectQry.append(" AND	sendLoginId		= ?		");
			selectQry.append(" AND	sendRoleId		= ?		");
			selectQry.append(" AND	recvUserId		= ?		");
			selectQry.append(" AND	recvLoginId		= ?		");
			selectQry.append(" AND	recvRoleId		= ?		");
			selectQry.append(" AND	recvNickName	= ? 	");

			params.add((String)recvInfo.get(0)); 
			paramTypes.add(0);
			params.add((String)recvInfo.get(1)); 
			paramTypes.add(0);	
			params.add((String)recvInfo.get(2)); 
			paramTypes.add(0);	
			params.add((String)recvInfo.get(3)); 
			paramTypes.add(0);	
			params.add((String)recvInfo.get(4)); 
			paramTypes.add(0);	
			params.add((String)recvInfo.get(5)); 
			paramTypes.add(0);	
			params.add((String)recvInfo.get(6)); 
			paramTypes.add(0);	
			params.add((String)recvInfo.get(7)); 
			paramTypes.add(0);	
			
			try 
			{
				//Logger.log("in checkSenderReceiverMapping  selectQry : " + selectQry + " params : " + params + " paramTypes : " + paramTypes, "Receiver.java", "Receiver", null, Logger.INFO);
				result = repository.getRepositoryItems(selectQry, params, paramTypes,(String)recvInfo.get(0));

				if(result != null && result.size() > 0)
				{
					mapped = true;
				}
			}
			catch (Throwable t) 
			{
				Logger.log("Error in checkSenderReceiverMapping", "Receiver.java", "Receiver", t, Logger.CRITICAL);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkSenderReceiverMapping", "Receiver.java", "Receiver", t, Logger.CRITICAL);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
			result 		= null;
		}
		
		return mapped;
	}
	
	public int mapSenderReceiver(ArrayList recvInfo)
	{     
		StringBuffer insQry		        = new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		int insertResult				= -1;

		insQry.append(" INSERT INTO SenderReceiver ( ");
		insQry.append("  	sendGroupId,			 ");
		insQry.append("  	sendUserId,				 ");
		insQry.append("  	sendLoginId,			 ");
		insQry.append("  	sendRoleId,				 ");
		insQry.append("  	recvUserId,				 ");
		insQry.append("  	recvLoginId,			 ");
		insQry.append("  	recvRoleId,				 ");
		insQry.append("  	recvNickName) VALUES (	");
		insQry.append("		? , ? , ? , ? , ? , ? ,	");
		insQry.append("		? , ? )					");

		params.add((String)recvInfo.get(0)); 
		paramTypes.add(0);
		params.add((String)recvInfo.get(1)); 
		paramTypes.add(0);	
		params.add((String)recvInfo.get(2)); 
		paramTypes.add(0);	
		params.add((String)recvInfo.get(3)); 
		paramTypes.add(0);	
		params.add((String)recvInfo.get(4)); 
		paramTypes.add(0);	
		params.add((String)recvInfo.get(5)); 
		paramTypes.add(0);	
		params.add((String)recvInfo.get(6)); 
		paramTypes.add(0);	
		params.add((String)recvInfo.get(7)); 
		paramTypes.add(0);	

		try 
		{
			//Logger.log("mapSenderReceiver : "+insQry.toString(), "Receiver.java", "Receiver", null, Logger.INFO);
			insertResult = repository.executeQuery(insQry, params, paramTypes,(String)recvInfo.get(0));
		}
		catch (Throwable t) 
		{
			Logger.log("Error in mapSenderReceiver", "Receiver.java", "Receiver", t, Logger.CRITICAL);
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
	
	public ArrayList getReceiverDetailsList(ArrayList receiverInfo)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{			
			selectQry.append(" SELECT							"); 
			selectQry.append("  	a.groupId,	   			 	"); // 0 
			selectQry.append("  	a.userId,		    		");	// 1 
			selectQry.append("  	a.loginId,	    			");	// 2 
			selectQry.append("  	a.nickName,	    			");	// 3 
			selectQry.append("  	a.roleId,		   			");	// 4 
			selectQry.append("  	a.registrationDate, 		");// 5 
			selectQry.append("  	a.firstName,	    		");	// 6 
			selectQry.append("  	a.middleName,	    		");	// 7 
			selectQry.append("  	a.lastName,	    			");	// 8 
			selectQry.append("  	a.gender,		    		");	// 9 
			selectQry.append("  	CONVERT(VARCHAR(10),a.dob,120) dob,	");	// 10
			selectQry.append("  	a.address1,	    			");	// 11
			selectQry.append("  	a.countryCode,				");	// 12
			selectQry.append("  	a.state,		    		");	// 13
			selectQry.append("  	a.city,		    			");	// 14
			selectQry.append("  	a.pinCode,	    			");	// 15
			selectQry.append("  	a.emailId,	    			");	// 16
			selectQry.append("  	a.resPhone,	    			");	// 17
			selectQry.append("  	a.offPhone,	    			");	// 18
			selectQry.append("  	a.mobile,		    		");	// 19
			selectQry.append("  	a.fax,		    			");	// 20
			selectQry.append("  	a.receiveModeCode,			");	// 21
			selectQry.append("  	a.accHolderName,			");	// 22
			selectQry.append("  	a.accNumber,	    		");	// 23
			selectQry.append("  	a.accType,	    			");	// 24
			selectQry.append("  	a.micr,		    			");	// 25
			selectQry.append("  	a.bankName,	    			");	// 26
			selectQry.append("  	a.bankBranch,	    		");	// 27
			selectQry.append("  	a.bankCity,	    			");	// 28
			selectQry.append("  	a.bankState,	    		");	// 29
			selectQry.append("  	a.isSameBank,				");	// 30
			selectQry.append("  	a.nearestLogisticCity,	 	");	// 31
			selectQry.append("  	b.isActive, 				");	// 32
			selectQry.append("  	b.alternateEmailId,			");	// 33
			selectQry.append("  	a.uniqueIdentifierType,		");	// 34
			selectQry.append("  	a.uniqueIdentifierValue, 	");	// 35
			selectQry.append("  	a.relationship,			 	");	// 36
			selectQry.append("  	a.field1, 					");	// 37
			selectQry.append("  	a.field2				 	");	// 38
			selectQry.append(" FROM								");
			selectQry.append("  	 Receiver a,	    		");
			selectQry.append("  	 UserMaster b	    		");
			selectQry.append(" WHERE							");
			selectQry.append("  	a.groupId = ?	    		");
			selectQry.append("  AND	a.roleId = ?	    		");

			selectQry.append("  AND	a.groupId = b.groupId	    ");
			selectQry.append("  AND	a.userId = b.userId	    	");
			selectQry.append("  AND	a.roleId = b.roleId	    	");


			params.add((String)receiverInfo.get(0)); // 0  groupId
			paramTypes.add(0);
			params.add((String)receiverInfo.get(1)); // 2  ,roleId
			paramTypes.add(0);

			if (!((String)receiverInfo.get(2)).equals(""))
			{
				selectQry.append("  AND	a.userId = ?	    		");
				params.add((String)receiverInfo.get(2)); // 1  ,userId
				paramTypes.add(0);

			}
			
			if (! ((String)receiverInfo.get(3)).equals(""))
			{
				selectQry.append("  AND	a.loginId = ?	    ");
				
				params.add((String)receiverInfo.get(3)); // 3  ,loginId					
				paramTypes.add(0);

			}

			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,(String)receiverInfo.get(0));
				//result = repository.getRepositoryItems(selectQry);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in receiverAddAction", "receiverAddAction.java", "receiverAddAction", t, Logger.CRITICAL);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in receiverAddAction", "receiverAddAction.java", "receiverAddAction", t, Logger.CRITICAL);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		
		return result;
	}
	
	public int modifyReceiverList(ReceiverDataObj receiverDataObj)
	{ 
		ArrayList quries								= new ArrayList();
		ArrayList<ArrayList<Object>> paramsList 		= new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList 	= new ArrayList<ArrayList<Integer>>();			
		ArrayList<Object> params						= new ArrayList<Object>();
		ArrayList<Integer> paramTypes					= new ArrayList<Integer>();
		StringBuffer updQry								= new StringBuffer();
		int insertResult								= -1;	

		try
		{
			
      		updQry.append(" UPDATE	UserMaster  SET 						");
			updQry.append("		emailId			= ?,						"); //2
			updQry.append("		alternateEmailId= ?,						"); //3
			updQry.append("		firstName		= ?,						"); //4
			updQry.append("		middleName		= ?,						");  //5 
			updQry.append("		lastName		= ?,						");  //6
			updQry.append("		gender			= ?,						");  //7
			updQry.append("		dob				= ?,						");  //8
			updQry.append("		telNo			= ?,						");  //9
			updQry.append("		fax				= ?,						");  //10
			updQry.append("		mobile			= ?,						");  // 11
			updQry.append("		isActive		= ?							");  //12
			updQry.append(" WHERE	groupId		= ?							");  //13
			updQry.append("	AND		userId		= ?							");  //14
			updQry.append("	AND		roleId		= ?							");  //15
			//updQry.append("	AND		loginId		= ?						");  //16
			if (! receiverDataObj.getLoginId().equals(""))
			{
				updQry.append(" AND		loginId = ?							"); // 16
			}
	
			params.add(receiverDataObj.getEmailId());//emailId
			paramTypes.add(0);   
			params.add(receiverDataObj.getAlternateEmailId());//alternateEmailId
			paramTypes.add(0);   
			params.add(receiverDataObj.getFirstName());//firstName
			paramTypes.add(0);  
			params.add(receiverDataObj.getMiddleName());//middleName
			paramTypes.add(0);
			params.add(receiverDataObj.getLastName());//lastName
			paramTypes.add(0);
			params.add(receiverDataObj.getGender());//gender
			paramTypes.add(0);
			params.add(receiverDataObj.getDob());//dob
			paramTypes.add(0);
			params.add(receiverDataObj.getResPhone());//telNo
			paramTypes.add(0);
			params.add(receiverDataObj.getFax());//fax
			paramTypes.add(0);
			params.add(receiverDataObj.getMobile());//mobile
			paramTypes.add(0);	
			params.add(receiverDataObj.getIsActive());//isActive
			paramTypes.add(0);
			params.add(receiverDataObj.getGroupId().toUpperCase());//groupId
			paramTypes.add(0); 
			
			params.add(receiverDataObj.getUserId().toUpperCase());//userId
			paramTypes.add(0); 
			params.add((receiverDataObj.getRoleIdRecv()).toUpperCase());//roleId
			paramTypes.add(0); 
			
			if (! receiverDataObj.getLoginId().equals(""))
			{
				params.add(receiverDataObj.getLoginId().toUpperCase());//loginId
				paramTypes.add(0); 	
			}
			quries.add(updQry.toString());
			paramsList.add(params);
			paramTypesList.add(paramTypes);

/***/

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			updQry      = new StringBuffer();
			
			updQry.append(" UPDATE Receiver SET ");  	
			updQry.append("	firstName = ?		");  // 6
			updQry.append("	,middleName = ?		");  // 7
			updQry.append("	,lastName = ?		");  // 8
			updQry.append("	,gender = ?	 		");  // 9
			updQry.append("	,dob = ?			");  // 10
			updQry.append("	,address1 = ?		");  // 11
			updQry.append("	,countryCode = ?	");  // 12
			updQry.append("	,state = ?			");  // 13
			updQry.append("	,city = ?			");  // 14
			updQry.append("	,pinCode = ?		");  // 15
			updQry.append("	,emailId = ?		");  // 16
			updQry.append("	,resPhone = ?		");  // 17
			updQry.append("	,offPhone = ?		");  // 18
			updQry.append("	,mobile = ? 		");  // 19
			updQry.append("	,fax = ?			");  // 20
			updQry.append("	,receiveModeCode = ? ");  // 21
			updQry.append("	,accHolderName = ?	");  // 22
			updQry.append("	,accNumber = ?		");  // 23
			updQry.append("	,accType = ?		");  // 24
			updQry.append("	,micr = ?			");  // 25
			updQry.append("	,bankName = ?		");  // 26
			updQry.append("	,bankBranch	= ? 	");  // 27
			updQry.append("	,bankCity = ?		");  // 28
			updQry.append("	,bankState	= ? 	");  // 29
			updQry.append("	,isSameBank = ?	    ");  // 30
			updQry.append("	,nearestLogisticCity = ? 	"); // 31
			updQry.append("	,uniqueIdentifierType = ? 	"); // 32
			updQry.append("	,uniqueIdentifierValue = ? 	"); // 33
			updQry.append("	,relationship = ? 			"); // 34
			updQry.append("	,field1 = ? 				"); // 35
			updQry.append("	,field2 = ? 				"); // 36
			updQry.append("	WHERE	groupId	= ?			"); // 37
			updQry.append(" AND		userId = ?	 		"); // 38
			updQry.append(" AND		roleId = ?	 		"); // 39
			
			if (! receiverDataObj.getLoginId().equals(""))
			{
				updQry.append(" AND		loginId = ?	"); // 34
			}
																					//ArrayList receiverInfo Numbering
			params.add(receiverDataObj.getFirstName()); // 6  ,firstName					//5	roleType            
			paramTypes.add(0);															//6	 firstName                  
			params.add(receiverDataObj.getMiddleName()); // 7  ,middleName					//7	 middleName                 
			paramTypes.add(0);															//8	 lastName	                
			params.add(receiverDataObj.getLastName()); // 8  ,lastName					//9	 gender	                    
			paramTypes.add(0);															//10 dob	                
			params.add(receiverDataObj.getGender()); // 9  ,gender					//11 address1	            
			paramTypes.add(0);															//12 countryCode	        
			params.add(receiverDataObj.getDob());	// 10 ,dob	 						//13 state                      
			paramTypes.add(0);															//14  city                      
			params.add(receiverDataObj.getAddress1());  // 11 ,address1					//15 pincode	                
			paramTypes.add(0);															//16 emailId	                
			params.add(receiverDataObj.getCountryCode());	// 12 ,countryCode					//17 resPhone	                
			paramTypes.add(0);															//18 offPhone	                
			params.add(receiverDataObj.getState()); // 13 ,state						//19 mobile		                
			paramTypes.add(0);															//20 fax		                
			params.add(receiverDataObj.getCity()); // 14 ,city						//21 receiveModeCode            
			paramTypes.add(0);															//22 accHolderName              
			params.add(receiverDataObj.getPincode()); // 15 ,pinCode					//23 accNumber                  
			paramTypes.add(0);															//24 accType                    
			params.add(receiverDataObj.getEmailId()); // 16 ,emailId					//25 micr                       
			paramTypes.add(0);															//26 bankName                   
			params.add(receiverDataObj.getResPhone()); // 17 ,resPhone					//27 bankBranch                 
			paramTypes.add(0);															//28 bankCity                   
			params.add(receiverDataObj.getOffPhone());	// 18 ,offPhone						//29 bankState                  
			paramTypes.add(0);															//30 isSameBank              
			params.add(receiverDataObj.getMobile());// 19 ,mobile						//31 nearestLogisticCity        
			paramTypes.add(0);		
			params.add(receiverDataObj.getFax());  // 20 ,fax	
			paramTypes.add(0);
			params.add(receiverDataObj.getReceiveModeCode());// 21 ,receiveModeCode
			paramTypes.add(0);
			params.add(receiverDataObj.getFirstName()  + " " + receiverDataObj.getLastName());// 22 ,accHolderName	
			paramTypes.add(0);
			params.add(receiverDataObj.getAccNumber());	// 23 ,accNumber	
			paramTypes.add(0);		
			params.add(receiverDataObj.getAccType());	// 24 ,accType	
			paramTypes.add(0);
			params.add(receiverDataObj.getMicr());	// 25 ,micr	
			paramTypes.add(0);
			params.add(receiverDataObj.getBankName()); // 26 ,bankName	
			paramTypes.add(0);
			params.add(receiverDataObj.getBankBranch()); // 27 ,bankBranch	
			paramTypes.add(0);		
			params.add(receiverDataObj.getBankCity());// 28 ,bankCity	
			paramTypes.add(0);
			params.add(receiverDataObj.getBankState());	// 29 ,bankState	
			paramTypes.add(0);
			params.add(receiverDataObj.getIsPartnerBank());	// 30 ,isPartnerBank	
			paramTypes.add(0);
			params.add(receiverDataObj.getNearestLogisticCity());	// 31  ,nearestLogisticCity	
			paramTypes.add(0);
			params.add(receiverDataObj.getUniqueIdentifierType());	// 32 ,getUniqueIdentifierType	
			paramTypes.add(0);
			params.add(receiverDataObj.getUniqueIdentifierValue());	// 33 ,getUniqueIdentifierValue	
			paramTypes.add(0);
			params.add(receiverDataObj.getRelationshipValue());	// 34 ,relationship	
			paramTypes.add(0);
			params.add(receiverDataObj.getField1Value());	// 35 ,field1	
			paramTypes.add(0);
			params.add(receiverDataObj.getField2Value());	// 36 ,field2	
			paramTypes.add(0);
			params.add(receiverDataObj.getGroupId()); // 37 groupId    
			paramTypes.add(0);                                          
			params.add(receiverDataObj.getUserId()); // 38 ,userId      
			paramTypes.add(0);											
			params.add(receiverDataObj.getRoleIdRecv()); // 39  ,roleId		
			paramTypes.add(0);		
			if (! receiverDataObj.getLoginId().equals(""))
			{
				params.add(receiverDataObj.getLoginId().toUpperCase()); // 34  ,loginId		
				paramTypes.add(0);											
			}
	
			quries.add(updQry.toString());
			paramsList.add(params);
			paramTypesList.add(paramTypes);

			try 
			{
			
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList,receiverDataObj.getGroupId());
				//insertResult = repository.executeQuery(updQry, params, paramTypes);
				if(insertResult >= 0)
				{				
					//Send Receiver Modification Mail
					EventHandler eh = new EventHandler();
					eh.setGroupId(receiverDataObj.getGroupId());
					eh.setLoginId(receiverDataObj.getLoginId());
					eh.setRecvNickName(receiverDataObj.getNickName());
					
					eh.setEventName(Constants.MERCHANTMODIFY_MAIL);
					eh.raiseEvent();
					
					//Send Registration SMS
					eh.setEventName(Constants.MERCHANTMODIFY_SMS);
					eh.raiseEvent();
				}	
			}
			catch (Throwable t) 
			{
				Logger.log("Error in receiverModifyAction", "receiverModifyAction.java", "receiverModifyAction", t, Logger.CRITICAL);
				insertResult = -1;
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in receiverModifyAction", "receiverModifyAction.java", "receiverModifyAction", t, Logger.CRITICAL);
			insertResult = -1;
		}
		finally
		{
			params     = null;
			paramTypes = null;
			updQry     = null;
		}
		
		return insertResult;
	}
	
	public ArrayList getReceiverInfoChecker(String groupId)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result                = new ArrayList();

		try
		{
			selectQry.append("  SELECT									 "); 
			selectQry.append("			b.prevRecvLoginId,				 ");//0   
			selectQry.append("			b.prevRecvFirstName,			 ");//1   
			selectQry.append("			b.prevRecvLastName,				 ");//2  
			selectQry.append("			b.prevRecvNickName,				 ");//3 
			selectQry.append("			b.prevRecvState,				 ");//4   
			selectQry.append("			b.prevRecvCity,					 ");//5   
			selectQry.append("			b.prevRecvPinCode,				 ");//6   
			selectQry.append("			b.prevRecvEmailId,				 ");//7   
			selectQry.append("			b.prevRecvMobileNo,				 ");//8  
			selectQry.append("			b.prevRecvAccHolderName,		 ");//9   
			selectQry.append("			b.prevRecvAccNumber,			 ");//10  
			selectQry.append("			b.prevRecvAccType,				 ");//11  
			selectQry.append("			b.prevRecvMicr,					 ");//12  
			selectQry.append("			b.prevRecvBankName,				 ");//13  
			selectQry.append("			b.prevRecvBankBranch,			 ");//14  
			selectQry.append("			b.prevRecvBankCity,				 ");//15  
			selectQry.append("			b.prevRecvBankState,			 ");//16  
			selectQry.append("			b.prevRecvIsSameBank,			 ");//17  
			selectQry.append("			b.prevRecvNearestLogisticCity,	 ");//18
			selectQry.append("			b.prevReceiveModeCode,			 ");//19
			selectQry.append("			a.loginId,						 ");//20  
			selectQry.append("			a.nickName,						 ");//21  
			selectQry.append("			a.firstName,					 ");//22  
			selectQry.append("			a.lastName,						 ");//23  
			selectQry.append("			a.countryCode,					 ");//24  
			selectQry.append("			a.state,						 ");//25  
			selectQry.append("			a.city,							 ");//26  
			selectQry.append("			a.pinCode,						 ");//27  
			selectQry.append("			a.emailId,						 ");//28  
			selectQry.append("			a.mobile,						 ");//29  
			selectQry.append("			a.receiveModeCode,				 ");//30  
			selectQry.append("			a.accHolderName,				 ");//31  
			selectQry.append("			a.accNumber,					 ");//32  
			selectQry.append("			a.accType,						 ");//33  
			selectQry.append("			a.micr,							 ");//34  
			selectQry.append("			a.bankName,						 ");//35 
			selectQry.append("			a.bankBranch,					 ");//36  
			selectQry.append("			a.bankCity,						 ");//37  
			selectQry.append("			a.bankState,					 ");//38  
			selectQry.append("			a.isSameBank,					 ");//39  
			selectQry.append("			a.nearestLogisticCity,			 ");//40  
			selectQry.append("			c.statusCode,					 ");//41  
			selectQry.append("			b.rgtn,							 ");//42 
			selectQry.append("			b.recordStatus,					 ");//43
			selectQry.append("			b.prevRecvCountry,				 ");//44
			selectQry.append("			d.country,						 ");//45
			selectQry.append("			b.makerComments,				 ");//46
			selectQry.append("			b.sendGroupId,					 ");//47
			selectQry.append("			b.sendUserId,					 ");//48
			selectQry.append("			b.sendLoginId,					 ");//49
			selectQry.append("			e.firstName,					 ");//50
			selectQry.append("			e.lastName,						 ");//51
			selectQry.append("  		f.txnRefNo,						 ");//52
			selectQry.append("			a.uniqueIdentifierType,			 ");//53 
			selectQry.append("			a.uniqueIdentifierValue,         ");//54 
			selectQry.append("			a.relationship,      		     ");//55
			selectQry.append("			a.field1,        				 ");//56
			selectQry.append("			a.field2      				     ");//57
			selectQry.append(" FROM										 ");
			selectQry.append("			Receiver a,						 "); 
			selectQry.append("			TxnReceiverChangeDetail b,		 ");
			selectQry.append("			TransactionStatusDetails c,		 ");
			selectQry.append("			Country d,						 ");
			selectQry.append("			Sender e,						 ");
			selectQry.append("			Transactions f					 ");
			selectQry.append(" WHERE									 ");   
			selectQry.append("			a.NickName=b.recvNickName		 "); 
			selectQry.append(" AND		a.groupId=b.sendGroupId			 "); 
			selectQry.append(" AND		a.userId=b.sendUserId			 "); 
			selectQry.append(" AND		a.LoginId = b.sendLoginId		 "); 

			selectQry.append(" AND		e.groupId=b.sendGroupId			 "); 
			selectQry.append(" AND		e.userId=b.sendUserId			 "); 
			selectQry.append(" AND		e.loginId = b.sendLoginId		 "); 
			
			selectQry.append(" AND 		f.sendGroupId =  b.sendGroupId	 ");
			selectQry.append(" AND 		f.sendUserId  =  b.sendUserId	 ");
			selectQry.append(" AND		f.sendLoginId =  b.sendLoginId	 ");
			selectQry.append(" AND		f.rgtn	= c.rgtn	 			 ");

			selectQry.append(" AND		b.recordStatus='U'				 "); 
			selectQry.append(" AND		c.recordStatus='A'				 "); 
			selectQry.append(" AND		b.rgtn=c.rgtn					 "); 
			selectQry.append(" AND     b.recvCountryCode = d.countryCode ");	
			selectQry.append(" AND     b.prevRecvCountry = d.countryCode ");	
			selectQry.append(" AND	   b.sendGroupId=?					 "); 
			
			params.add(groupId); 
			paramTypes.add(0);

			try
			{
				Logger.log("getReceiverChangeDetail"+selectQry + " \n  params : " + params, "Receiver.java", "Receiver", null, Logger.INFO);
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch (Throwable t)
			{
				Logger.log("Error in getReceiverInfoChecker()","Receiver.java","Receiver", t, Logger.CRITICAL);
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in getReceiverInfoChecker()","Receiver.java","Receiver", t, Logger.CRITICAL);
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}
		return result;
	}
	
	public int updateReceiverData(ArrayList updateReceiver)
	{
	
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList quries							 = new ArrayList();
		StringBuffer updateQry 						 = null;
		ArrayList<Object> params				     = null;
		ArrayList<Integer> paramTypes			     = null;
		int insertResult						     = -1;	
		
		String groupId = "";
		if(updateReceiver.size() > 0)
		{
			int index = updateReceiver.size()-1;
			groupId = (String)updateReceiver.get(index);
		}
		
		try 
		{
			for(int x=1; x < updateReceiver.size()-1; x=x+4)
			{
				/** Query 1 **/
				updateQry 				 = new StringBuffer();
				params				     = new ArrayList<Object>();
				paramTypes			     = new ArrayList<Integer>();

				updateQry.append("	UPDATE a SET													"); 
				updateQry.append("		a.recvGroupId		 =	c.groupId,							"); 
				updateQry.append("		a.recvUserId		 =	c.userId,							"); 
				updateQry.append("		a.recvLoginId		 =	c.loginId,							"); 
				updateQry.append("		a.recvRoleId		 =	c.roleId,							"); 
				updateQry.append("		a.recvNickName		 =	c.nickName,							"); 
				updateQry.append("		a.recvFirstName		 =	c.firstName,						"); 
				updateQry.append("		a.recvMiddleName	 =	c.middleName,						"); 
				updateQry.append("		a.recvLastName		 =	c.lastName,							"); 
				updateQry.append("		a.recvGender		 =	c.gender,							"); 
				updateQry.append("		a.recvDob			 =	c.dob,								"); 
				updateQry.append("		a.recvAddress		 =	c.address1,							"); 
				updateQry.append("		a.recvCountryCode	 =	c.countryCode,						"); 
				updateQry.append("		a.recvState			 =	c.state,							"); 
				updateQry.append("		a.recvCity			 =	c.city,								"); 
				updateQry.append("		a.recvPinCode		 =	c.pinCode,							"); 
				updateQry.append("		a.recvEmailId		 =	c.emailId,							"); 
				updateQry.append("		a.recvResPhone		 =	c.resPhone,							"); 
				updateQry.append("		a.recvOffPhone		 =	c.offPhone,							"); 
				updateQry.append("		a.recvMobileNo		 =	c.mobile,							"); 
				updateQry.append("		a.recvFax		 	 =	c.fax,								"); 
				updateQry.append("		a.receiveModeCode	 =	c.receiveModeCode,					"); 
				updateQry.append("		a.recvAccHolderName	 =	c.accHolderName,					"); 
				updateQry.append("		a.recvAccNumber		 =	c.accNumber,						"); 
				updateQry.append("		a.recvAccType		 =	c.accType,							"); 
				updateQry.append("		a.recvMicr			 =	c.micr,								"); 
				updateQry.append("		a.recvBankName		 =	c.bankName,							"); 
				updateQry.append("		a.recvBankBranch	 =	c.bankBranch,						"); 
				updateQry.append("		a.recvBankCity		 =	c.bankCity,							"); 
				updateQry.append("		a.recvBankState		 =	c.bankState,						"); 
				updateQry.append("		a.recvIsSameBank	 =	c.isSameBank,						"); 
				updateQry.append("		a.recvNearestLogisticCity=	c.nearestLogisticCity			"); 
				updateQry.append("   FROM															"); 
				updateQry.append("        Transactions a,TxnReceiverChangeDetail b,Receiver c		"); 
				updateQry.append("   WHERE															"); 
				updateQry.append("			a.rgtn = b.rgtn											"); 
				updateQry.append("	AND		b.recvGroupId = c.groupId								"); 
				updateQry.append("	AND		b.recvUserId  = c.userId								"); 
				updateQry.append("	AND		b.recvLoginId = c.loginId								"); 
				updateQry.append("	AND		b.recvRoleId  = c.roleId								"); 
				updateQry.append("	AND		b.recvNickName = c.nickName								"); 
				updateQry.append("	AND		b.recordStatus = 'U'									"); 
				updateQry.append("	AND		a.rgtn = ?												"); 

				params.add((String)updateReceiver.get(x));//rgtn
				paramTypes.add(0);

				quries.add(updateQry.toString());
				paramsList.add(params);
				paramTypesList.add(paramTypes);
				/** Query 1 End **/
				/** Query 2 **/
				updateQry	= new StringBuffer();
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				updateQry.append(" UPDATE TxnReceiverChangeDetail SET	"); 
				updateQry.append("		recordStatus = 'A',				"); 
				updateQry.append("		checkerComments	= ?				"); 
				updateQry.append(" WHERE 								"); 
				updateQry.append("		rgtn = ?						");	
				updateQry.append(" AND	recordStatus = 'U'				"); 

				
				params.add((String)updateReceiver.get(x+3));//checkerComments
				paramTypes.add(0);

				params.add((String)updateReceiver.get(x));//rgtn
				paramTypes.add(0);

				quries.add(updateQry.toString());
				paramsList.add(params);
				paramTypesList.add(paramTypes);
				/** Query 2 End **/

				/** Query 3 **/
				
				int statusTemp =  ((Integer)updateReceiver.get(x+1));
				
				if (statusTemp  == 202 || statusTemp == 203 || statusTemp == 204 || statusTemp == 403 || statusTemp == 404)
				{						
					updateQry	= new StringBuffer();
					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();

					updateQry.append(" UPDATE TransactionStatusDetails	 SET    "); 
					updateQry.append("		statusCode = ?						"); 
					updateQry.append(" WHERE									"); 
					updateQry.append("		rgtn = ?							");	
					updateQry.append(" AND recordStatus = 'A'					"); 

					params.add((Integer)updateReceiver.get(x+2));//statusCode
					paramTypes.add(1);

					params.add((String)updateReceiver.get(x));//rgtn
					paramTypes.add(0);

					quries.add(updateQry.toString());
					paramsList.add(params);
					paramTypesList.add(paramTypes);
					/** Query 3 End**/
				}

				/** Query 4 **/

				updateQry	= new StringBuffer();
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				updateQry.append(" INSERT INTO TransactionRiskDecision								"); 
				updateQry.append("    (groupId,													"); 
				updateQry.append("    userId,														"); 
				updateQry.append("    loginId,														"); 
				updateQry.append("    rgtn,														"); 
				updateQry.append("    recordStatus,												"); 
				updateQry.append("    statusCode,													"); 
				updateQry.append("    comments,													"); 
				updateQry.append("    updatedBy,													"); 
				updateQry.append("    updatedDate)													"); 
				updateQry.append("    (															"); 
				updateQry.append("		SELECT														"); 
				updateQry.append("			a.sendGroupId,											"); 
				updateQry.append("			a.sendUserId,											"); 
				updateQry.append("			a.sendLoginId,											"); 
				updateQry.append("			a.rgtn,													"); 
				updateQry.append("			'A' recordStatus,										"); 
				updateQry.append("			b.statusCode ,											"); 
				updateQry.append("			? comments,												"); 
				updateQry.append("			? updatedBy,											"); 
				updateQry.append("			GETDATE() updatedDate									"); 
				updateQry.append("		FROM                                            			");
				updateQry.append("			     Transactions a, TransactionStatusDetails b 		");
				updateQry.append("		WHERE														");
				updateQry.append("				 a.rgtn = b.rgtn					        		");
				updateQry.append("		AND	 a.rgtn = ?						            			");
				updateQry.append("		AND	 b.recordStatus = 'A'						            			");
				updateQry.append("     )                                                  			");
				
				params.add("RC:"+(String)updateReceiver.get(x+3));//comments
				paramTypes.add(0);

				params.add((String)updateReceiver.get(0));//updatedBy
				paramTypes.add(0);	
				
				params.add((String)updateReceiver.get(x));//rgtn
				paramTypes.add(0);				
				
				quries.add(updateQry.toString());
				paramsList.add(params);
				paramTypesList.add(paramTypes);				
				
				/** Query 4 **/



			}// loop ends

			try 
			{			
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList, groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateReceiverData query outer try"+t, "changeReceiverChecKerAction.jsp", "changeReceiverChecterActionErr", t, Logger.CRITICAL);
				insertResult = -1;
			}
			finally
			{
				params         = null;
				paramTypes     = null;
				updateQry      = null;
				quries         = null;
				paramsList     = null;
				paramTypesList = null;
			}
		}
		catch(Exception e)
		{
			insertResult = -1;
			Logger.log("Exception in  updateReceiverData " + e+" "+insertResult, "changeReceiverChecterAction.jsp","changeReceiverChecterAction", null, Logger.INFO);
		}
		finally
		{
			params         = null;
			paramTypes     = null;
			updateQry      = null;
			quries         = null;
			paramsList     = null;
			paramTypesList = null;
		}

		return insertResult;
	}
	
	public ArrayList getReceiverChangeDetail(String groupId, String rgtn)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();

		try
		{
			selectQry.append(" SELECT											");  
			selectQry.append("		a.LoginId,									");//0   
			selectQry.append("		a.NickName,									");//1   
			selectQry.append("		a.FirstName,								");//2   
			selectQry.append("		a.LastName,									");//3   
			selectQry.append("		c.country,									");//4   
			selectQry.append("		a.State,									");//5   
			selectQry.append("		a.City,										");//6   
			selectQry.append("		a.PinCode,									");//7   
			selectQry.append("		a.EmailId,									");//8   
			selectQry.append("		a.mobile,									");//9   
			selectQry.append("		a.receiveModeCode,							");//10  
			selectQry.append("		a.AccHolderName,							");//11  
			selectQry.append("		a.AccNumber,								");//12  
			selectQry.append("		a.AccType,									");//13  
			selectQry.append("		a.Micr,										");//14  
			selectQry.append("		a.BankName,									");//15  
			selectQry.append("		a.BankBranch,								");//16  
			selectQry.append("		a.BankCity,									");//17  
			selectQry.append("		a.BankState,								");//18  
			selectQry.append("		a.IsSameBank,	                            ");//19  
			selectQry.append("		a.NearestLogisticCity,						");//20
			selectQry.append("		b.makerComments,							");//21
			selectQry.append("		a.uniqueIdentifierType,						");//22
			selectQry.append("		a.uniqueIdentifierValue,					");//23
			selectQry.append("		a.relationship,								");//24
			selectQry.append("		a.field1,									");//25
			selectQry.append("		a.field2									");//26
			selectQry.append(" FROM												");  
			selectQry.append(" 		Receiver  a,								");  
			selectQry.append("		TxnReceiverChangeDetail b,					");  
			selectQry.append("      Country c									");  
			selectQry.append(" WHERE											");  
			selectQry.append("			a.userId       = b.recvUserId			");  
			selectQry.append(" AND		a.groupId      = b.recvGroupId			");  
			selectQry.append(" AND		a.loginId      = b.recvLoginId			");
			selectQry.append(" AND	    a.roleId       = b.recvRoleId			");
			selectQry.append(" AND		a.nickName     = b.recvNickName			");  
			selectQry.append(" AND		b.rgtn		   =	?					");  
			selectQry.append(" AND		b.sendGroupId  =	?					"); 
			selectQry.append(" AND		c.countryCode  = a.countryCode			");
			selectQry.append(" AND		b.recordStatus = 'U'					");

			params.add(rgtn);
			paramTypes.add(0);
			params.add(groupId);
			paramTypes.add(0);
			
			try
			{
				Logger.log("getReceiverChangeDetail"+selectQry + " \n  params : " + params, "Receiver.java", "Receiver", null, Logger.INFO);
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch (Throwable t)
			{
				Logger.log("Error in getReceiverChangeDetail() ", "Receiver.java", "Receiver", t, Logger.CRITICAL);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getReceiverChangeDetail() ", "Receiver.java", "Receiver", t, Logger.CRITICAL);
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}
		return result;
	}

	//method used to retrive receiver names from rgtn
	public ArrayList getReceiverInfo(String rgtn, String groupId)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();

		try
		{
			selectQry.append(" SELECT							"); 
			selectQry.append(" 		nickName,					"); 
			selectQry.append(" 		groupId, 					"); 
			selectQry.append(" 		userId, 					"); 
			selectQry.append(" 		loginid, 					"); 
			selectQry.append(" 		nickName, 					"); 
			selectQry.append(" 		roleId						"); 
			selectQry.append(" FROM 							"); 
			selectQry.append(" 		Receiver a,					"); 
			selectQry.append(" 		Transactions b				"); 
			selectQry.append(" WHERE							"); 
			selectQry.append("		a.groupId = b.sendGroupId 	"); 
			selectQry.append(" AND	a.userId = b.sendUserId 	"); 
			selectQry.append(" AND	a.loginId = b.sendLoginId 	"); 
			selectQry.append(" AND	b.rgtn = ?					"); 

			params.add(rgtn);
			paramTypes.add(0);

			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
			}
			catch (Throwable t)
			{
				Logger.log("Error in getReceiverInfo() ", "changeReceiver.jsp", "changeReceiver", t, Logger.CRITICAL);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getReceiverInfo() ", "changeReceiver.jsp", "changeReceiver", t, Logger.CRITICAL);
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}

		return result;
	}


	//method used to retrive new Receiver Data
	public ArrayList newReceiverData(String rgtn,String nickName, String groupId)
	{
		StringBuffer selectQry			= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList   receiverData		= new ArrayList ();
		try
		{
			selectQry = new StringBuffer();
			selectQry.append(" SELECT																		");       
			selectQry.append("	       a.loginId,															");//0      
			selectQry.append("	       a.nickName,															");//1      
			selectQry.append("	       a.firstName,															");//2      
			selectQry.append("	       a.lastName,															");//3      
			selectQry.append("	       a.countryCode,														");//4   
			selectQry.append("         c.country,															");//5   
			selectQry.append("	       a.state,																");//6      
			selectQry.append("	       a.city,																");//7      
			selectQry.append("	       a.pinCode,															");//8      
			selectQry.append("	       a.emailId,															");//9      
			selectQry.append("	       a.mobile,															");//10     
			selectQry.append("	       a.receiveModeCode,													");//11     
			selectQry.append("	       a.accHolderName,														");//12     
			selectQry.append("	       a.accNumber,															");//13     
			selectQry.append("	       a.accType,															");//14     
			selectQry.append("	       a.micr,																");//15     
			selectQry.append("	       a.bankName,															");//16     
			selectQry.append("	       a.bankBranch,														");//17     
			selectQry.append("	       a.bankCity,															");//18     
			selectQry.append("	       a.bankState,															");//19     
			selectQry.append("	       a.nearestLogisticCity,												");//20     
			selectQry.append("	       b.roleName,															");//21     
			selectQry.append("	       b.roleType,															");//22   
			selectQry.append("	       a.uniqueIdentifierType,												");//23
			selectQry.append("	       a.uniqueIdentifierValue,												");//24
			selectQry.append("	       a.relationship,														");//25
			selectQry.append("	       a.field1,															");//26
			selectQry.append("	       a.field2																");//27
			selectQry.append("	FROM																		");    
			selectQry.append("			Receiver a ,role_mst b ,Country c WHERE a.nickName=?				");   
			selectQry.append("	AND																			"); 
			selectQry.append("			a.roleId = b.roleId													"); 
			selectQry.append("	AND 																		"); 
			selectQry.append("			a.countryCode=c.countryCode 										");
			selectQry.append("	AND		a.loginId  = (														");
			selectQry.append("	SELECT  d.sendLoginId from Transactions d where d.rgtn=?)					"); 
		
			params.add(nickName);
			paramTypes.add(0);
			params.add(rgtn);
			paramTypes.add(0);

			try
			{
				receiverData = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
			}
			catch(Throwable t)
			{
				Logger.log("Error in newReceiverData() in inner catch ", "changeReceiver.jsp", "newReceiverData", t, Logger.CRITICAL);
			}
		}	
		catch(Throwable  t)
		{
			Logger.log("Error in newReceiverData() in inner catch ", "changeReceiver.jsp", "newReceiverData", t, Logger.CRITICAL);
		}
		finally
		{
			params         = null;
			paramTypes     = null;
			selectQry         = null;
		}
		return receiverData;
	}

	public int changeReceiverData(ArrayList changeReceiver)
	{
		StringBuffer insQry 						 = new StringBuffer();
		ArrayList<Object> params					 = new ArrayList<Object>();
		ArrayList<Integer> paramTypes				 = new ArrayList<Integer> () ;
		int insertResult							 = -1;	

		insQry.append("	  BEGIN															 ");     

		insQry.append("	  DELETE														 ");     
		insQry.append("	  FROM															 ");     
		insQry.append("			TxnReceiverChangeDetail									 ");     
		insQry.append("	  WHERE															 ");     
		insQry.append("			rgtn			= ?										 ");     
		insQry.append("	  AND	recordStatus	= 'U'									 ");     
		
		insQry.append("	  INSERT into TxnReceiverChangeDetail							"); 
		insQry.append("			(rgtn,													");
		insQry.append("			sendGroupId,											");
		insQry.append("			sendUserId,												");
		insQry.append("			sendLoginId,											");
		insQry.append("			sendRoleId,												");
		insQry.append("			sendCountryCode,										");
		insQry.append("			sendCurrencyCode,										");
		insQry.append("			recvCountryCode,										");
		insQry.append("			recvCurrencyCode,										");
		insQry.append("			sendModeCode,											");
		insQry.append("			programCode,											");
		insQry.append("			bookingDate,											");
		insQry.append("			sendAmount,												");
		insQry.append("			recvAmount,												");
		insQry.append("			recvGroupId,											");
		insQry.append("			recvUserId,												");
		insQry.append("			recvLoginId,											");
		insQry.append("			recvRoleId,												");
		insQry.append("			recvNickName,											");
		insQry.append("			recvFirstName,											");
		insQry.append("			recvMiddleName,											");
		insQry.append("			recvLastName,											");
		insQry.append("			receiveModeCode,										");
		insQry.append("			prevStatusCode,											");
		insQry.append("			prevRecvGroupId,										");
		insQry.append("			prevRecvUserId,											");
		insQry.append("			prevRecvLoginId,										");
		insQry.append("			prevRecvRoleId,											");
		insQry.append("			prevRecvNickName,										");
		insQry.append("			prevRecvFirstName,										");
		insQry.append("			prevRecvMiddleName,										");
		insQry.append("			prevRecvLastName,										");
		insQry.append("			prevRecvGender,											");
		insQry.append("			prevRecvDob,											");
		insQry.append("			prevRecvAddress,										");
		insQry.append("			prevRecvCountry,										");
		insQry.append("			prevRecvState,											");
		insQry.append("			prevRecvCity,											");
		insQry.append("			prevRecvPinCode,										");
		insQry.append("			prevRecvEmailId,										");
		insQry.append("			prevRecvResPhone,										");
		insQry.append("			prevRecvOffPhone,										");
		insQry.append("			prevRecvMobileNo,										");
		insQry.append("			prevRecvFax,											");
		insQry.append("			prevReceiveModeCode,									");
		insQry.append("			prevRecvAccHolderName,									");
		insQry.append("			prevRecvAccNumber,										");
		insQry.append("			prevRecvAccType,										");
		insQry.append("			prevRecvMicr,											");
		insQry.append("			prevRecvBankName,										");
		insQry.append("			prevRecvBankBranch,										");
		insQry.append("			prevRecvBankCity,										");
		insQry.append("			prevRecvBankState,										");
		insQry.append("			prevRecvIsSameBank,										");
		insQry.append("			prevRecvNearestLogisticCity,							");
		insQry.append("			recordStatus,											");
		insQry.append("			makerComments,											");
		insQry.append("			checkerComments,										");
		insQry.append("			createdBy,												");
		insQry.append("			createdDate,											");
		insQry.append("			authorizedBy,											");
		insQry.append("			authorizedDate)											");
		insQry.append("	 (																");
		insQry.append("   SELECT														 ");     
		insQry.append("			a.rgtn,													 ");     
		insQry.append("			a.sendGroupId,											 ");     
		insQry.append("			a.sendUserId,											 ");     
		insQry.append("			a.sendLoginId,											 ");     
		insQry.append("			a.sendRoleId,											 ");     
		insQry.append("			a.sendCountryCode,										 ");     
		insQry.append("			a.sendCurrencyCode,										 ");     
		insQry.append("			a.recvCountryCode,										 ");     
		insQry.append("			a.recvCurrencyCode,										 ");     
		insQry.append("			a.sendModeCode,											 ");     
		insQry.append("			a.programCode,											 ");     
		insQry.append("			a.bookingDate,											 ");     
		insQry.append("			a.sendAmount,											 ");     
		insQry.append("			a.recvAmount,											 ");     
		insQry.append("			c.groupId,												 ");     
		insQry.append("			c.userId,												 ");     
		insQry.append("			c.loginId,												 ");     
		insQry.append("			c.roleId ,												 ");     
		insQry.append("			c.nickName,												 ");     
		insQry.append("			c.firstName ,											 ");     
		insQry.append("			c.middleName ,											 ");     
		insQry.append("			c.lastName ,											 ");     
		insQry.append("			c.receiveModeCode,										 ");     
		insQry.append("			b.statusCode ,											 ");     
		insQry.append("			a.RecvGroupId ,											 ");     
		insQry.append("			a.RecvUserId ,											 ");     
		insQry.append("			a.RecvLoginId ,											 ");     
		insQry.append("			a.RecvRoleId ,											 ");     
		insQry.append("			a.RecvNickName ,										 ");     
		insQry.append("			a.recvFirstName ,										 ");     
		insQry.append("			a.recvMiddleName ,										 ");     
		insQry.append("			a.recvLastName  ,										 ");     
		insQry.append("			a.recvGender ,											 ");     
		insQry.append("			a.recvDob   ,											 ");     
		insQry.append("			a.recvAddress as prevRecvAddress,						 ");     
		insQry.append("			a.recvCountry  as prevRecvCountry,						 ");     
		insQry.append("			a.recvState   as prevRecvState,							 ");     
		insQry.append("			a.recvCity  as prevRecvCity,							 ");     
		insQry.append("			a.recvPinCode as prevRecvPinCode,						 ");     
		insQry.append("			a.recvEmailId  as prevRecvEmailId,						 ");     
		insQry.append("			a.recvResPhone  as prevRecvResPhone,					 ");     
		insQry.append("			a.recvOffPhone  as prevRecvOffPhone,					 ");     
		insQry.append("			a.recvMobileNo as prevRecvMobileNo,						 ");     
		insQry.append("			a.recvFax    as prevRecvFax,							 ");     
		insQry.append("			a.receiveModeCode as prevReceiveModeCode,				 ");     
		insQry.append("			a.recvAccHolderName as prevRecvAccHolderName,			 ");     
		insQry.append("			a.recvAccNumber  as prevRecvAccNumber,					 ");     
		insQry.append("			a.recvAccType as prevRecvAccType,						 ");     
		insQry.append("			a.recvMicr as prevRecvMicr,								 ");     
		insQry.append("			a.recvBankName as prevRecvBankName,						 ");     
		insQry.append("			a.recvBankBranch as prevRecvBankBranch,					 ");     
		insQry.append("			a.recvBankCity as prevRecvBankCity,						 ");     
		insQry.append("			a.recvBankState as prevRecvBankState,					 ");     
		insQry.append("			a.recvIsSameBank as prevRecvIsSameBank,					 ");     
		insQry.append("			a.recvNearestLogisticCity as prevRecvNearestLogisticCity,");
		insQry.append("			'U' recordStatus,										 "); 		
		insQry.append("			?  makerComments,										 ");     
		insQry.append("			'' checkerComments,										 ");     
		insQry.append("			? createdBy,											 ");     
		insQry.append("			GETDATE() createdDate,									 ");     
		insQry.append("			'' authorizedBy,										 ");     
		insQry.append("			'' authorizedDate										 ");     
		insQry.append("	 FROM Transactions a, TransactionStatusDetails b,				 ");     
		insQry.append("			(SELECT													 ");     
		insQry.append("				groupId,											 ");     
		insQry.append("				userId,												 ");     
		insQry.append("				loginId,											 ");     
		insQry.append("				roleId ,											 ");     
		insQry.append("				nickName,											 ");     
		insQry.append("				firstName ,											 ");     
		insQry.append("				middleName ,										 ");     
		insQry.append("				lastName ,											 ");     
		insQry.append("				receiveModeCode										 ");     
		insQry.append("			FROM													 ");     
		insQry.append("				Receiver											 ");     
		insQry.append("			WHERE													 ");     
		insQry.append("				 groupId	= ?										 ");     
		insQry.append("			AND	 nickname	= ?										 ");     
		insQry.append("			AND	 loginId	= ? ) c									 ");     
		insQry.append("	 WHERE															 ");     
		insQry.append("			 a.rgtn = b.rgtn										 ");     
		insQry.append("	 AND	 b.recordStatus = 'A'									 ");     
		insQry.append("	 AND	 a.rgtn = ?					)							 ");  
		

		insQry.append(" INSERT INTO TransactionRiskDecision								"); 
		insQry.append("    (groupId,													"); 
		insQry.append("    userId,														"); 
		insQry.append("    loginId,														"); 
		insQry.append("    rgtn,														"); 
		insQry.append("    recordStatus,												"); 
		insQry.append("    statusCode,													"); 
		insQry.append("    comments,													"); 
		insQry.append("    updatedBy,													"); 
		insQry.append("    updatedDate)													"); 
		insQry.append("    (															"); 
		insQry.append("		SELECT														"); 
		insQry.append("			a.sendGroupId,											"); 
		insQry.append("			a.sendUserId,											"); 
		insQry.append("			a.sendLoginId,											"); 
		insQry.append("			a.rgtn,													"); 
		insQry.append("			'U' recordStatus,										"); 
		insQry.append("			b.statusCode ,											"); 
		insQry.append("			? comments,												"); 
		insQry.append("			? updatedBy,											"); 
		insQry.append("			GETDATE() updatedDate									"); 
		insQry.append("		FROM                                            			");
		insQry.append("			     Transactions a, TransactionStatusDetails b 		");
		insQry.append("		WHERE														");
		insQry.append("				 a.rgtn = b.rgtn					        		");
		insQry.append("		AND	 a.rgtn = ?						            			");
		insQry.append("		AND	 b.recordStatus = 'A'			            			");
		insQry.append("     )                                                  			");
		
		insQry.append("	 END															");   

		params.add((String)changeReceiver.get(0));//rgtn
		paramTypes.add(0);																																																		
		params.add((String)changeReceiver.get(4));//makerComments
		paramTypes.add(0);
		params.add((String)changeReceiver.get(5));//createdBy
		paramTypes.add(0);
		params.add((String)changeReceiver.get(1));//groupId
		paramTypes.add(0);
		params.add((String)changeReceiver.get(2));//nickName
		paramTypes.add(0);
		params.add((String)changeReceiver.get(3));//loginId
		paramTypes.add(0);
		params.add((String)changeReceiver.get(0));//rgtn
		paramTypes.add(0);
		params.add("RC:"+(String)changeReceiver.get(4));//comments
		paramTypes.add(0);
		params.add((String)changeReceiver.get(5));//updatedBy
		paramTypes.add(0);
		params.add((String)changeReceiver.get(0));//rgtn
		paramTypes.add(0);	

		try 
		{
			
			insertResult = repository.executeQuery(insQry, params, paramTypes,(String)changeReceiver.get(1));
		}
		catch (Throwable t) 
		{
			Logger.log("Error in changeReceiverData query outer try"+t, "changeReceiverMakerAction.jsp", "changeReceiverDataERR", t, Logger.CRITICAL);
			insertResult = -1;
		}
		finally
		{
			params         = null;
			paramTypes     = null;
			insQry         = null;
		}
		return insertResult;
	}
	
	public ArrayList getMerchantRevenueReport(ArrayList merchantDtls)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		query.append(" SELECT							");
		query.append("		a.rgtn,						");//0  
		query.append("		a.groupTransactionId,		");//1  
		query.append("		c.firstName, 				");//2  
		query.append("		c.middleName,				");//3  
		query.append("		c.lastName ,				");//4  
		query.append("		a.sendCountryCode,			");//5  
		query.append("		a.sendCurrencyCode,			");//6  
		query.append("		a.sendAmount,				");//7  
		query.append("		a.recvCountryCode,			");//8  
		query.append("		a.recvCurrencyCode,			");//9  
		query.append("		a.recvAmount,				");//10 
		query.append("		b.statusCode,				");//11 
		query.append("		d.description,				");//12 
		query.append("		b.subStatusCode,			");//13 
		query.append("		e.description,				");//14 
		query.append("		CONVERT(VARCHAR,a.bookingDate,120),");//15 
		query.append("		CONVERT(VARCHAR,b.amtArrivedDate,120),");//16
		query.append("		CONVERT(VARCHAR,b.payDate,120),");//17
		query.append("		a.txnRefNo					");//18
		query.append(" FROM								");
		query.append("		Transactions a,				");
		query.append("		TransactionStatusDetails b LEFT JOIN SubStatus e ");
		query.append("			ON b.subStatusCode = e.subStatusCode,		");
		query.append("		Sender c,					");
		query.append("		Status d					");		
		query.append(" WHERE							");
		query.append(" 			a.rgtn		  = b.rgtn			");  
		query.append("   AND	d.statusCode  = b.statusCode	");  
		query.append("   AND	a.sendGroupId = c.groupId		");  
		query.append("   AND	a.sendUserId = c.userId			");  
		query.append("   AND    a.sendLoginId = c.loginId		");  
		query.append("   AND    b.recordStatus 		= 'A'		");  
		query.append("   AND	a.recvRoleId		= 6  		");
		query.append("   AND	a.recvGroupId		= ?			");  
		query.append("   AND	a.recvUserId		= ?			");  
		query.append("   AND	a.recvLoginId		= ?			");  
		query.append("   AND	a.sendCountryCode	= ?			");  
		query.append("   AND	a.sendCurrencyCode	= ?			");  
		query.append("   AND	a.sendModeCode		= ?			");  
		query.append("   AND	a.programCode		= ?			");  
		query.append("   AND	a.recvCountryCode	= ?			");  
		query.append("   AND	a.recvCurrencyCode	= ?			");
		query.append("	 AND    a.bookingDate BETWEEN CONVERT(datetime, ? + ' 00:00',104) AND CONVERT(datetime,? + '  23:59',104) ");

		params.add((String)merchantDtls.get(0));
		paramTypes.add(0);
		params.add((String)merchantDtls.get(1));
		paramTypes.add(0);
		params.add((String)merchantDtls.get(2));
		paramTypes.add(0);
		
		params.add((String)merchantDtls.get(3));
		paramTypes.add(0);
		params.add((String)merchantDtls.get(4));
		paramTypes.add(0);
		params.add((String)merchantDtls.get(5));
		paramTypes.add(0);
		params.add((String)merchantDtls.get(6));
		paramTypes.add(0);
		params.add((String)merchantDtls.get(7));
		paramTypes.add(0);
		params.add((String)merchantDtls.get(8));
		paramTypes.add(0);
		params.add((String)merchantDtls.get(9)); 
		paramTypes.add(0);	
		params.add((String)merchantDtls.get(10)); 
		paramTypes.add(0);

		if (!((String)merchantDtls.get(11)).equals(""))	
		{
			if(((String)merchantDtls.get(11)).equals("101"))
				query.append("   AND	b.statusCode	between 100 and 200		");

			if(((String)merchantDtls.get(11)).equals("201"))
				query.append("   AND (	b.statusCode	between 201 and 202	or b.statusCode > 400) ");

			if(((String)merchantDtls.get(11)).equals("203"))
				query.append("   AND	b.statusCode	between 203 and 204		");

			if(((String)merchantDtls.get(11)).equals("301"))
				query.append("   AND	b.statusCode	between 301 and 400		");
		}

		if (!((String)merchantDtls.get(12)).equals(""))	
		{
			query.append("   AND	a.rgtn				= ?			");  

			params.add((String)merchantDtls.get(12));
			paramTypes.add(0);
		}

		if (!((String)merchantDtls.get(13)).equals(""))	
		{
			query.append("   AND	a.groupTransactionId = ? 		 ");  

			params.add((String)merchantDtls.get(13));
			paramTypes.add(0);
		}

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)merchantDtls.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getMerchantRevenueReport", "Receiver.java", "Receiver", t, Logger.CRITICAL);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}

	public ArrayList getRequestMoneyRecvList(String groupId,String loginId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		query.append(" SELECT							");
		query.append("		rmId,		 				");// 0				
		query.append("		groupId,	 				");// 1  
		query.append("		loginId, 					");// 2  
		query.append("		nickName,					");// 3
		query.append("		registrationDate, 			");// 4 
		query.append("		recvFirstName,				");// 5 
		query.append("		recvMiddleName,				");// 6
		query.append("		recvLastName,				");// 7   
		query.append("		gender,						");// 8  
		query.append("		dob,						");// 9  
		query.append("		address1,					");// 10
		query.append("		countryCode,				");// 11 
		query.append("		state,						");// 12
		query.append("		city,						");// 13
		query.append("		pinCode,					");// 14
		query.append("		emailId,					");// 15
		query.append("		resPhone,					");// 16
		query.append("		offPhone,					");// 17
		query.append("		recvMobileNo,				");// 18
		query.append("		fax,						");// 19
		query.append("		receiveModeCode,			");// 20
		query.append("		accHolderName,				");// 21
		query.append("		accNumber,					");// 22
		query.append("		accType,					");// 23
		query.append("		micr,						");// 24
		query.append("		bankName,					");// 25
		query.append("		bankBranch,					");// 26
		query.append("		bankCity,					");// 27
		query.append("		bankState,					");// 28
		query.append("		isSameBank,					");// 29
		query.append("		nearestLogisticCity,		");// 30
		query.append("		sendAmount,					");// 31
		query.append("		sendCountryCode,			");// 32
		query.append("		sendCurrencyCode,			");// 33
		query.append("		status,						");// 34
		query.append("		sendFirstName,				");// 35
		query.append("		sendLastName,				");// 36
		query.append("		sendMobileNo,				");// 37 
		query.append("		createdBy,					");// 38
		query.append("		CONVERT(VARCHAR, createdDate, 100)	");	// 39   
		query.append(" FROM								");
		query.append("		RequestMoney 				");  
		query.append(" WHERE							");			
		query.append("		groupId	= ?					");					
		query.append(" AND	loginId = ?					");	
		query.append(" AND	status = 'P'				");	
																
		params.add(groupId);										
		paramTypes.add(0);																			
		params.add(loginId);
		paramTypes.add(0);

		query.append(" ORDER BY createdDate DESC		");

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRequestMoneyRecvList", "Receiver.java", "Receiver", t, Logger.CRITICAL);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}

	public ArrayList getReceiverList(String groupId, String loginId, String sendCountryCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		


		query.append("	SELECT											");  
		query.append("		a.groupId,									"); //0  
		query.append("		a.userId,									"); //1  
		query.append("		a.loginId,									"); //2  
		query.append("		a.nickName,									"); //3  
		query.append("		a.accHolderName,							"); //4  
		query.append("		a.firstName,								"); //5  
		query.append("		a.lastName,									");  //6 
		query.append("		a.receiveModeCode,							");//7  
		query.append("		a.state,									"); //8  
		query.append("		a.city,										"); //9  
		query.append("		a.countryCode,								"); //10  
		query.append("		a.emailId,									"); //11
		query.append("		a.nearestLogisticCity,						");//12  
		query.append("		b.receiveModeDesc,							");//13  
		query.append("		a.bankName,									");//14  
		query.append("		a.bankBranch,								");//15 
		query.append("		a.roleId,									");//16  
		query.append("		c.roleType,									");//17  
		query.append("		d.currencyCode,								");//18  
		query.append("		e.country,									");//19  
		query.append("		a.accNumber									");//20
		query.append("	FROM	Receiver a,								");  
		query.append("			ReceiveMode b,							");  
		query.append("			role_mst c,								");
		query.append("			GroupRecvCountryCurrency d,				");
		query.append("			Country e,								");
		query.append("			GroupCountryCurrencyReceivingCountryCurrency f	");
		query.append("	WHERE											");  
		query.append("			a.receiveModeCode = b.receivemodeCode	");  
		query.append("	AND		a.roleId = c.roleId						");
		query.append("	AND		a.countryCode = d.countryCode			");
		query.append("	AND		a.countryCode = e.countryCode			");
		query.append("	AND		a.groupId = d.groupId					");
		query.append("	AND		d.isActive = 'Y'						");

		query.append("	AND		a.countryCode = f.recvCountryCode		");
		query.append("	AND		d.currencyCode = f.recvCurrencyCode		");
		query.append("	AND		a.groupId = f.groupId					");
		query.append("	AND		f.isActive = 'Y'						");	

		query.append("	AND		a.groupId=?								");  
		query.append("	AND		a.loginId=?								");  
		query.append("	AND		f.sendCountryCode = ?					");
		query.append("	ORDER BY a.registrationDate DESC				");  

		params.add(groupId);
		paramTypes.add(0);
		params.add(loginId);
		paramTypes.add(0);
		params.add(sendCountryCode);
		paramTypes.add(0);

		try
		{
			//Logger.log("getReceiverList"+query + " \n  params : " + params, "Receiver.java", "Receiver", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getReceiverList", "Receiver.java", "Receiver", t, Logger.CRITICAL);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getReceiverList(ArrayList recvData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		
		

		query.append("	SELECT											");  
		query.append("		a.groupId,									"); //0  
		query.append("		a.userId,									"); //1  
		query.append("		a.loginId,									"); //2  
		query.append("		a.nickName,									"); //3  
		query.append("		a.accHolderName,							"); //4  
		query.append("		a.firstName,								"); //5  
		query.append("		a.lastName,									");  //6 
		query.append("		a.receiveModeCode,							");//7  
		query.append("		a.state,									"); //8  
		query.append("		a.city,										"); //9  
		query.append("		a.countryCode,								"); //10  
		query.append("		a.emailId,									"); //11
		query.append("		a.nearestLogisticCity,						");//12  
		query.append("		b.receiveModeDesc,							");//13  
		query.append("		a.bankName,									");//14  
		query.append("		a.bankBranch,								");//15 
		query.append("		a.roleId,									");//16  
		query.append("		c.roleType,									");//17  
		query.append("		d.currencyCode,								");//18  
		query.append("		e.country,									");//19  
		query.append("		a.accNumber									");//20
		query.append("	FROM	Receiver a,								");  
		query.append("			ReceiveMode b,							");  
		query.append("			role_mst c,								");
		query.append("			GroupRecvCountryCurrency d,				");
		query.append("			Country e,								");
		query.append("			GroupCountryCurrencyReceivingCountryCurrency f	");
		query.append("	WHERE											");  
		query.append("			a.receiveModeCode = b.receivemodeCode	");  
		query.append("	AND		a.roleId = c.roleId						");
		query.append("	AND		a.countryCode = d.countryCode			");
		query.append("	AND		a.countryCode = e.countryCode			");
		query.append("	AND		a.groupId = d.groupId					");

		query.append("	AND		a.countryCode = f.recvCountryCode		");
		query.append("	AND		d.currencyCode = f.recvCurrencyCode		");
		query.append("	AND		a.groupId = f.groupId					");
		query.append("	AND		f.isActive = 'Y'						");	

		query.append("	AND		d.isActive = 'Y'						");
		query.append("	AND		a.groupId=?								");  
		query.append("	AND		a.loginId=?								");  
		query.append("	AND		f.sendCountryCode = ?					");
		query.append("	AND		f.recvCountryCode = ?					");
		query.append("	ORDER BY a.registrationDate DESC				");  

		params.add((String)recvData.get(0));
		paramTypes.add(0);
		params.add((String)recvData.get(1));
		paramTypes.add(0);
		params.add((String)recvData.get(2));
		paramTypes.add(0);
		params.add((String)recvData.get(3));
		paramTypes.add(0);

		try
		{
			//Logger.log("getReceiverList"+query + " \n  params : " + params, "Receiver.java", "Receiver", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)recvData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getReceiverList", "Receiver.java", "Receiver", t, Logger.CRITICAL);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}

	public ArrayList getRecvPurpose(ArrayList recvData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		query.append(" SELECT							");					
		query.append("		TOP 1 personalMsg				");
		query.append(" FROM								");
		query.append("		Transactions 				");  
		query.append(" WHERE							");			
		query.append("		sendGroupId	= ?				");	
		query.append("	AND	sendUserId	= ?				");
		query.append("	AND	sendLoginId	= ?				");
		query.append("	AND	recvNickName = ?			");	
		query.append("	AND	fircPurpose	= ?				");	
		query.append("	order by bookingDate desc		");
																
		params.add((String)recvData.get(0));										
		paramTypes.add(0);
		params.add((String)recvData.get(1));										
		paramTypes.add(0);
		params.add((String)recvData.get(2));										
		paramTypes.add(0);
		params.add((String)recvData.get(3));										
		paramTypes.add(0);
		params.add((String)recvData.get(4));										
		paramTypes.add(0);

		try
		{
			Logger.log("query : "+query + "\n params : "+params, "Receiver.java", "Receiver", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)recvData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRecvPurpose", "Receiver.java", "Receiver", t, Logger.CRITICAL);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public int addReceiverReqMoney(ReceiverDataObj receiverDataObj , ArrayList list)
	{ 
		ArrayList quries								= new ArrayList();
		ArrayList<ArrayList<Object>> paramsList 		= new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList 	= new ArrayList<ArrayList<Integer>>();		
		StringBuffer insQry								= new StringBuffer();
		ArrayList<Object> params						= null;
		ArrayList<Integer> paramTypes					= null;
		int insertResult								= -1;	
		String userId 									= "";

		Logger.log("receiverDataObj:"+receiverDataObj.toString(), "addReceiverAction.jsp", "addReceiverAction", null, Logger.INFO);
		try
		{
			insQry = new StringBuffer();
			insQry.append(" INSERT INTO RequestMoney ");  	
			insQry.append("	(groupId		");  // 0
			insQry.append("	,loginId		");  // 2
			insQry.append("	,nickName		");  // 3
			insQry.append("	,registrationDate	");  // 5
			insQry.append("	,recvFirstName		");  // 6
			insQry.append("	,recvMiddleName		");  // 7
			insQry.append("	,recvLastName		");  // 8
			insQry.append("	,gender			");  // 9
			insQry.append("	,dob			");  // 10
			insQry.append("	,address1		");  // 11
			insQry.append("	,countryCode	");  // 12
			insQry.append("	,state			");  // 13
			insQry.append("	,city			");  // 14
			insQry.append("	,pinCode		");  // 15
			insQry.append("	,emailId		");  // 16
			insQry.append("	,resPhone		");  // 17
			insQry.append("	,offPhone		");  // 18
			insQry.append("	,recvMobileNo			");  // 19
			insQry.append("	,fax			");  // 20
			insQry.append("	,receiveModeCode");  // 21
			insQry.append("	,accHolderName	");  // 22
			insQry.append("	,accNumber		");  // 23
			insQry.append("	,accType		");  // 24
			insQry.append("	,micr			");  // 25
			insQry.append("	,bankName		");  // 26
			insQry.append("	,bankBranch		");  // 27
			insQry.append("	,bankCity		");  // 28
			insQry.append("	,bankState		");  // 29
			insQry.append("	,isSameBank	");  // 30
			insQry.append("	,nearestLogisticCity	"); // 31
			insQry.append("	,sendAmount				"); // 32
			insQry.append("	,sendCountryCode 		"); // 33
			insQry.append("	,sendCurrencyCode 		"); // 34
			insQry.append("	,status 	"); // 35
			insQry.append("	,sendFirstName 	"); // 36
			insQry.append("	,sendLastName 	"); // 37
			insQry.append("	,sendMobileNo 	"); // 38
			insQry.append("	,createdBy 		"); // 39
			insQry.append("	,createdDate 	"); // 40
			insQry.append("	,remarks	 	"); // 41
			insQry.append("	,uniqueIdentifierType	 	"); // 42
			insQry.append("	,uniqueIdentifierValue	 	"); // 43
			insQry.append("	,relationship	 	"); // 44
			insQry.append("	,field1	 			"); // 45
			insQry.append("	,field2	 			"); // 46
			insQry.append("	 )	"); // 
			insQry.append("     VALUES	"); 
			insQry.append("    ( ?,?,?,GETDATE(),?,?,?,?,?,?,?,?,?,?,	");	
			insQry.append("		 ?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,  ?,?,?,?,?,?,?,?,GETDATE(),?,?,?,?,?,?)	");	

			quries.add(insQry.toString());

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add(receiverDataObj.getGroupIdRecv()); // 0  groupId
			paramTypes.add(0);

			params.add(receiverDataObj.getLoginId()); // 2  ,loginIdRecv	
			paramTypes.add(0);
																				//1	 userId  		
			params.add(receiverDataObj.getNickName());// 3  ,nickName						//2	 loginId              
			paramTypes.add(0);															//3	 nickName            													
			params.add(receiverDataObj.getFirstName()); // 6  ,firstName					//5	roleType      
			paramTypes.add(0);															//6	 firstName            
			params.add(receiverDataObj.getMiddleName()); // 7  ,middleName					//7	 middleName           
			paramTypes.add(0);															//8	 lastName	      
			params.add(receiverDataObj.getLastName()); // 8  ,lastName					//9	 gender	              
			paramTypes.add(0);															//10 dob	              
			params.add(receiverDataObj.getGender());// 9  ,gender						//11 address1	      
			paramTypes.add(0);															//12 countryCode	      
			params.add(receiverDataObj.getDob());// 10 ,dob	 						//13 state                    
			paramTypes.add(0);															//14  city                    
			params.add(receiverDataObj.getAddress1());  // 11 ,address1					//15 pincode	              
			paramTypes.add(0);															//16 emailId	              
			params.add(receiverDataObj.getCountryCode());// 12 ,countryCode					//17 resPhone	              
			paramTypes.add(0);															//18 offPhone	              
			params.add(receiverDataObj.getState()); // 13 ,state						//19 mobile		      
			paramTypes.add(0);															//20 fax		      
			params.add(receiverDataObj.getCity()); // 14 ,city						//21 receiveModeCode          
			paramTypes.add(0);															//22 accHolderName            
			params.add(receiverDataObj.getPincode()); // 15 ,pinCode					//23 accNumber                
			paramTypes.add(0);															//24 accType                  
			params.add(receiverDataObj.getEmailId()); // 16 ,emailId					//25 micr                     
			paramTypes.add(0);															//26 bankName                 
			params.add(receiverDataObj.getResPhone()); // 17 ,resPhone					//27 bankBranch               
			paramTypes.add(0);															//28 bankCity                 
			params.add(receiverDataObj.getOffPhone());// 18 ,offPhone					//29 bankState                
			paramTypes.add(0);															//30 isSameBank            
			params.add(receiverDataObj.getMobile());// 19 ,mobile						//31 nearestLogisticCity      
			paramTypes.add(0);															                              
			params.add(receiverDataObj.getFax()); // 20 ,fax	
			paramTypes.add(0);
			params.add(receiverDataObj.getReceiveModeCode());// 21 ,receiveModeCode
			paramTypes.add(0);
			params.add(receiverDataObj.getFirstName() + " " + receiverDataObj.getLastName());// 22 ,accHolderName	
			paramTypes.add(0);
			params.add(receiverDataObj.getAccNumber()); // 23 ,accNumber	
			paramTypes.add(0);		
			params.add(receiverDataObj.getAccType());// 24 ,accType	
			paramTypes.add(0);
			params.add(receiverDataObj.getMicr());	// 25 ,micr	
			paramTypes.add(0);
			params.add(receiverDataObj.getBankName());  // 26 ,bankName	
			paramTypes.add(0);
			params.add(receiverDataObj.getBankBranch()); // 27 ,bankBranch	
			paramTypes.add(0);		
			params.add(receiverDataObj.getBankCity());// 28 ,bankCity	
			paramTypes.add(0);
			params.add(receiverDataObj.getBankState());// 29 ,bankState	
			paramTypes.add(0);
			params.add(receiverDataObj.getIsPartnerBank());// 30 ,isSameBank	
			paramTypes.add(0);
			params.add(receiverDataObj.getNearestLogisticCity());// 31  ,nearestLogisticCity	
			paramTypes.add(0);

			params.add((String)list.get(0));// 32  ,sendAmount	
			paramTypes.add(0);
			params.add((String)list.get(1));// 33  ,sendCountryCode	
			paramTypes.add(0);
			params.add((String)list.get(2));// 34  ,sendCurrencyCode	
			paramTypes.add(0);
			params.add((String)list.get(3));// 35  ,status	
			paramTypes.add(0);
			params.add((String)list.get(4));// 36  ,sendFirstName	
			paramTypes.add(0);
			params.add((String)list.get(5));// 37  ,sendLastName	
			paramTypes.add(0);
			params.add((String)list.get(6));// 38  ,sendMobileNo	
			paramTypes.add(0);
			params.add(receiverDataObj.getEmailId()); // 39 ,emailId					//25 micr                     
			paramTypes.add(0);

			params.add((String)list.get(7)); // 39 ,remark					//25 micr                     
			paramTypes.add(0);
			params.add(receiverDataObj.getUniqueIdentifierType());// 40  ,uniqueIdentifierType	
			paramTypes.add(0);
			params.add(receiverDataObj.getUniqueIdentifierValue());// 41  ,uniqueIdentifierValue	
			paramTypes.add(0);
			params.add(receiverDataObj.getRelationshipValue());// 42  ,relationship	
			paramTypes.add(0);
			params.add(receiverDataObj.getField1Value());// 43  ,field1	
			paramTypes.add(0);
			params.add(receiverDataObj.getField2Value());// 44  ,field2	
			paramTypes.add(0);

			paramsList.add(params);
			paramTypesList.add(paramTypes);
		
			//Logger.log("Error in addReceiver step 1", "Receiver.java", "addReceiverAction", null, Logger.INFO);
			
			try 
			{
				//Logger.log("In addReceiver step 2 quries :" + quries + "\n paramsList = " + paramsList, "Receiver.java", "addReceiverAction", null, Logger.INFO);	

				insertResult = repository.executeBatch(quries, paramsList, paramTypesList,receiverDataObj.getGroupIdRecv());
				//insertResult = repository.executeQuery(insQry, params, paramTypes,receiverDataObj.getGroupIdRecv());

				/*if((receiverDataObj.getRoleIdRecv()).equals("3") )  // 4 roleIdRecv equals 3 
				{
					if(insertResult >= 0)
					{	
						//Send Receiver Addition Mail
						EventHandler eh = new EventHandler();
						eh.setGroupId(receiverDataObj.getGroupId());
						eh.setUserId(receiverDataObj.getUserId());
						eh.setLoginId(receiverDataObj.getLoginId());
						eh.setRecvNickName(receiverDataObj.getNickName());
						eh.setEventName(Constants.RECEIVERADD_MAIL);
						//eh.setSubject("Receiver Added");
						eh.raiseEvent();
						
						//Send Registration SMS
						eh.setEventName(Constants.RECEIVERADD_SMS);
						eh.raiseEvent();
					}	
				}*/
			}
			catch (Throwable t) 
			{
				Logger.log("Error in addReceiver catch 1", "Receiver.java", "addReceiverAction", t, Logger.CRITICAL);
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in addReceiver", "Receiver.java", "addReceiverAction", t, Logger.CRITICAL);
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
}
