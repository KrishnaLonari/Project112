/*
 * @(#)Account.java	04-May-2012
 *
 * Copyright 2012 Avenues. All Rights Reserved.
 * 
 * This software is the proprietary information of Avenues.
 * Use is subject to license terms.
 * 
 */
package com.api.remitGuru.component.domain;

import java.io.Serializable;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashSet;

import com.api.remitGuru.component.environment.Constants;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.EventHandler;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.dao.SQLRepository;

/**
*  Class Name:			Account

*  Class Description:	This class use to manage Account details.

*  Methods List:         
 
 
	public int accountExists(String groupId,String routingNo,String accountNo);
	
	public int [] addAccount(ArrayList accInfo);
	
	public ArrayList getACHAccDtlforVerification(String groupId, String loginId, String achAccId);
	
	public int verifyAccount(ArrayList accInfo);
	
	public ArrayList getACHAccountList(String groupId, String loginId, String countryCode);
	
	public ArrayList getACHAccontDtl(String groupId, String loginId, String achAccId, String countryCode, String currencyCode);
	
	public ArrayList getACHAccountDetail(String groupId, String loginId, String achAccId);
	
	public ArrayList getACHAccCancelCheckerRecords(ArrayList accInfo);
	
	public int updateACHAccountChecker(ArrayList accData);
	
	public ArrayList getACHAccCancelMakerRecords(ArrayList accInfo);
	
	public int updateACHAccountMaker(ArrayList accData);
	
	public ArrayList getACHAccDeleteMakerRecords(ArrayList accInfo);
	
	public ArrayList getACHAccVerificationCheckerRecords(ArrayList accInfo);
	
	public int getVerificationFileGenerationQuery(ArrayList txnData);
	
	public ArrayList getVerificationFileGenerationDetailQuery(int srNo, String rgtn, String amount);
	
	public ArrayList getACHAccVerificationMakerRecords(ArrayList accInfo);
	
	public ArrayList getACHAccDeleteCheckerRecords(ArrayList accInfo);
	
	public ArrayList getACHAccVerificationCheckerRecordsDetail(ArrayList accInfo);
	
	public ArrayList getAccountList(String groupId, String loginId, String countryCode);

	public int achAccountsChecker(ArrayList grpCtryCurrencyInfo);

	public int rejectACHAccountVerificationChecker(ArrayList accDataDel)

	public int  addAchRefType(ArrayList solInfoList)

	public int refIdExists(String refId, String groupId)
	
	public ArrayList getACHAccountDetails(ArrayList achAccDtl)
	
	public ArrayList getCustomerAccountList(ArrayList accInfo)
	
	 						
*  Method Description:	

*  List of JSPs associated with this class:	 transfer/secure/achBankAccount.jsp

*  Version:				1.00, 04-May-2012

*  Author:				Shankar
*/

public class Account implements Serializable {
	
	/**
	 * This represents a referance of DataAccessLayer class.
	 */

	SQLRepository repository;
	
	
	/**
	 *	Default no parameter constructor
	 */

	public Account(){

		repository = new SQLRepository();
	}
	
	
	public int accountExists(String groupId,String routingNo,String accountNo,String processType)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		StringBuffer selectRecordQry	= new StringBuffer("");
		int result                      = -1;

		selectRecordQry.append(" SELECT 				 ");
		selectRecordQry.append("		groupId,		 ");//0
		selectRecordQry.append("		routingNumber,	 ");//1
		selectRecordQry.append("		accountNo		 ");//2
		selectRecordQry.append(" FROM 					 ");
		selectRecordQry.append("		ACHAccount		 ");
		selectRecordQry.append(" WHERE					 ");
		selectRecordQry.append("		groupId =?		 ");
		selectRecordQry.append(" AND	routingNumber=?  ");
		selectRecordQry.append(" AND	accountNo=?	     ");
		selectRecordQry.append(" AND	recordStatus <> 'D' ");
		selectRecordQry.append(" AND    processType = ?		");

		params.add(groupId);
		paramTypes.add(0);
		params.add(routingNo);
		paramTypes.add(0);
		params.add(accountNo);
		paramTypes.add(0);
		params.add(processType);
		paramTypes.add(0);
		
		try
		{
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes,groupId);
			
			if(recordData != null && recordData.size() > 0)
			{	
				result = -9; //an account with same details exists
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in achBankAccountAddAction", "RGAccount.java", "Account", t, Logger.CRITICAL);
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

	/**
	 * This method provides functionality to insert the table AchAccount
	 * 
	 */
	public int [] addAccount(ArrayList accInfo)
	{     
		ArrayList quries								= new ArrayList();
		ArrayList<ArrayList<Object>> paramsList 		= new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList 	= new ArrayList<ArrayList<Integer>>();
		StringBuffer insQry								= new StringBuffer();
		ArrayList resultCheckFlag 						= new ArrayList();
		RGUser rgUser 									= new RGUser();
		boolean result									= false;
		ArrayList<Object> params						= null;
		ArrayList<Integer> paramTypes					= null;
		String accAddFlag 								= "";
		int insertResult = -1, resultExists = 0;
		int[] returnResult = new int[2];
		returnResult[0] = insertResult;		

		try
		{
			result = rgUser.isUserExists((String)accInfo.get(0), (String)accInfo.get(2));//groupId,loginId //rgUserCntrl1
			
			resultExists = accountExists((String)accInfo.get(0),(String)accInfo.get(7),(String)accInfo.get(8),(String)accInfo.get(14)); //groupId,routingNo,accountNo,processType
			
			resultCheckFlag = rgUser.getAccessFlagsForSender((String)accInfo.get(0),(String)accInfo.get(1),(String)accInfo.get(2));//groupId,userId,loginId

			if(resultCheckFlag != null && resultCheckFlag.size() > 0)
			{
				for(int x = 0; x < resultCheckFlag.size(); x++)
				{
					String [] temp	= (String [])resultCheckFlag.get(x);
					accAddFlag		= temp[2];
					
				}
			}
			
			// below if will be executed if user exists, is allowed to add a/c and same a/c n routing no.
			//already DONOT exist in ACHAccount table
			if (result && resultExists == -1 && accAddFlag.equalsIgnoreCase("Y"))
			{
				insQry		= new StringBuffer();
			
				DecimalFormat formatter = new DecimalFormat("#0.00");
				int creditDebitNo = EnvProperties.getValue("ACH_ACC_VERIFICATION_CREDIT_COUNT",((String)accInfo.get(0)).toUpperCase()) == null ? 1 : Integer.parseInt(""+EnvProperties.getValue("ACH_ACC_VERIFICATION_CREDIT_COUNT",((String)accInfo.get(0)).toUpperCase()));
				
				String creditAmt 	= "0.00";
				String creditAmt2 	= "0.00";
				String creditAmt3   = "0.00";

				if(creditDebitNo == 1)
				{
					creditAmt 	= generateDebitCreditAmount();					
				}
				else if(creditDebitNo == 2)
				{
					creditAmt 	= generateDebitCreditAmount();
					creditAmt2 	= generateDebitCreditAmount();					
				}
				else if(creditDebitNo == 3)
				{
					creditAmt 	= generateDebitCreditAmount();
					creditAmt2 	= generateDebitCreditAmount();	
					creditAmt3 	= generateDebitCreditAmount();					
				}
				String debitAmt = "" + formatter.format((Double.parseDouble("" + creditAmt) + Double.parseDouble("" + creditAmt2) + Double.parseDouble("" + creditAmt3)));

				insQry.append(" INSERT INTO ACHAccount			"); 
				insQry.append("		   (groupId,				"); 
				insQry.append("		   userId,					"); 
				insQry.append("		   loginId,					"); 
				insQry.append("		   roleId,					"); 
				insQry.append("		   countryCode,				"); 
				insQry.append(" 	   currencyCode,			"); 
				insQry.append("		   accountHolder,			"); //6
				insQry.append("		   bankName,				"); //7
				insQry.append("		   routingNumber,			"); //8
				insQry.append("		   accountNo,				"); //9
				insQry.append("		   accountType,				"); //10
				insQry.append("		   tncAgree,				"); //11
				insQry.append("		   creditValue,				"); 
				insQry.append("		   creditValue2,			"); 
				insQry.append("		   creditValue3,			"); 
				insQry.append(" 	   debitValue,				"); 
				insQry.append("		   noOfAttempts,			"); 
				insQry.append("		   authStatus,				"); 
				insQry.append("		   recordStatus,			"); 
				insQry.append("		   remark,					"); 
				insQry.append("		   createdBy,				"); 
				insQry.append(" 	   createdDate,				"); //19
				insQry.append("		   updatedBy,				"); //20
				insQry.append("		   updatedDate,				"); //21
				insQry.append("		   processType)				"); //22
				insQry.append("	     VALUES						"); 
				insQry.append("		( ?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,GETDATE(),?,GETDATE(),?)");

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
				
				params.add(((String)accInfo.get(0)).toUpperCase());//0
				paramTypes.add(0);
				params.add((String)accInfo.get(1));
				paramTypes.add(0);
				params.add(((String)accInfo.get(2)).toUpperCase());
				paramTypes.add(0);
				params.add((String)accInfo.get(3));
				paramTypes.add(0);
				params.add((String)accInfo.get(10));
				paramTypes.add(0);
				params.add((String)accInfo.get(11)); 
				paramTypes.add(0);
				params.add((String)accInfo.get(5)); //6
				paramTypes.add(0);
				params.add((String)accInfo.get(6));//7
				paramTypes.add(0);
				params.add((String)accInfo.get(7));//8
				paramTypes.add(0);
				params.add((String)accInfo.get(8));//9
				paramTypes.add(0);
				params.add((String)accInfo.get(9));//10
				paramTypes.add(0);
				params.add((String)accInfo.get(12));//11
				paramTypes.add(0);
				params.add(creditAmt);//12
				paramTypes.add(0);
				params.add(creditAmt2);//13
				paramTypes.add(0);
				params.add(creditAmt3);//14
				paramTypes.add(0);
				params.add(debitAmt);//15
				paramTypes.add(0);
				params.add(0);//14 no of attemps
				paramTypes.add(1);
				params.add("A"); //15 auth
				paramTypes.add(0);
				params.add("P");//16 record
				paramTypes.add(0);
				params.add("");//17 rmk
				paramTypes.add(0);
				params.add((String)accInfo.get(2));// created by
				paramTypes.add(0);
				params.add((String)accInfo.get(2));// updatedBy
				paramTypes.add(0);
				params.add((String)accInfo.get(14));// processingMode
				paramTypes.add(0);
					
				try 
				{
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes,((String)accInfo.get(0)).toUpperCase());
					
					returnResult[0] = insertResult;
					returnResult[1] = insertResult;
					
					if (insertResult != -1)
					{
						//Send Account Addition Mail
						EventHandler eh = new EventHandler();
						eh.setGroupId((String)accInfo.get(0));
						eh.setLoginId((String)accInfo.get(2));
						eh.setSendAccountId(""+insertResult);
						eh.setEventName(Constants.ACHACCADD_MAIL);
						//eh.setSubject("ACH Account Added");
						eh.raiseEvent();
						
						//Send Registration SMS
						eh.setEventName(Constants.ACHACCADD_SMS);
						eh.raiseEvent();
					}
				}
				catch (Throwable t) 
				{
					Logger.log("Error in achBankAccountAddAction retrieveIdentity", "RGAccount.java", "Account", t, Logger.CRITICAL);
					insertResult = -1;
					returnResult[0] = insertResult;
				}
				
				if(!((String)accInfo.get(13)).equals("") && insertResult > 0) // SSN Check
				{
					insQry		= new StringBuffer();				
					insQry.append(" UPDATE Sender	SET		");
					insQry.append("		ssn			= ? 	");   
					insQry.append("	WHERE					");   
					insQry.append("		groupId		= ?		");   
					insQry.append("	AND	userId		= ?		");   
					insQry.append("	AND	loginId		= ?		");  

					quries.add(insQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					
					params.add((String)accInfo.get(13));
					paramTypes.add(0);
					params.add((String)accInfo.get(0));
					paramTypes.add(0);
					params.add((String)accInfo.get(1));
					paramTypes.add(0);
					params.add((String)accInfo.get(2));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					try 
					{
						insertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)accInfo.get(0));
						returnResult[0] = insertResult;
					}
					catch (Throwable t) 
					{
						Logger.log("Error in achBankAccountAddAction SSN Update paramsList : " + paramsList, "RGAccount.java", "Account", t, Logger.CRITICAL);
						insertResult = -1;
						returnResult[0] = insertResult;
					}

					insertResult = 1;
					returnResult[0] = insertResult;
				}
				else if(!((String)accInfo.get(15)).equals("") && insertResult > 0) //SIN check
				{
					insQry		= new StringBuffer();				
					insQry.append(" UPDATE Sender	SET		");
					insQry.append("		sin			= ? 	");   
					insQry.append("	WHERE					");   
					insQry.append("		groupId		= ?		");   
					insQry.append("	AND	userId		= ?		");   
					insQry.append("	AND	loginId		= ?		");  

					quries.add(insQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					
					params.add((String)accInfo.get(15));
					paramTypes.add(0);
					params.add((String)accInfo.get(0));
					paramTypes.add(0);
					params.add((String)accInfo.get(1));
					paramTypes.add(0);
					params.add((String)accInfo.get(2));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					try 
					{
						insertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)accInfo.get(0));
						returnResult[0] = insertResult;
					}
					catch (Throwable t) 
					{
						Logger.log("Error in achBankAccountAddAction SIN Update paramsList : " + paramsList, "RGAccount.java", "Account", t, Logger.CRITICAL);
						insertResult = -1;
						returnResult[0] = insertResult;
					}

					insertResult = 1;
					returnResult[0] = insertResult;
					
				}
			}
			else
			{
				if(resultExists == -9)
				{
					insertResult = -9;
					returnResult[0] = insertResult;
				}
				else
				{
					insertResult = -1;
					returnResult[0] = insertResult;
				}
			}	
		}
		catch(Throwable t)
		{
			Logger.log("Error in achBankAccountAddAction try", "RGAccount.java", "Account", t, Logger.CRITICAL);
			insertResult = -1;
			returnResult[0] = insertResult;
		}
		finally
		{
			rgUser	   = null;
			params     = null;
			paramTypes = null;
			insQry     = null;
		}
		
		return returnResult; //0 - result and 1 - achAccountId
	}

	private String generateDebitCreditAmount()
	{
		int START = 1;
		int END = 99;
	    java.util.Random random = new java.util.Random();
		String debitCreditAmt = "";

		//get the range, casting to long to avoid overflow problems
	    long range = (long)END - (long)START + 1;
		// compute a fraction of the range, 0 <= frac < range
	    long fraction = (long)(range * random.nextDouble());
		int randomNumber =  (int)(fraction + START);    
		
		if(randomNumber < 10){

			debitCreditAmt = "0.0" + ("" + randomNumber);
		}
		else{

			debitCreditAmt = "0." + ("" + randomNumber);
		}

	    return debitCreditAmt;
	}
	
	
	public ArrayList getACHAccDtlforVerification(String groupId, String loginId, String achAccId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		query.append(" SELECT						");	
		query.append("		countryCode, 			");
		query.append("		currencyCode, 			");
		query.append("		accountHolder, 			");
		query.append("		bankName, 				");
		query.append("		'*****' + substring(routingNumber,LEN(routingNumber) -3 ,4) routingNumber, 			");
		query.append("		LEFT(REPLICATE('*', LEN(substring(accountNo,0 ,LEN(accountNo)-3))), LEN(substring(accountNo,0 ,LEN(accountNo)-3)))+substring(accountNo,LEN(accountNo) -3 ,5) accountNo, 				");
		query.append("		accountType, 			");
		query.append("		authStatus,				");
		query.append("		recordStatus			");
		query.append(" FROM							");
		query.append("		ACHAccount 				");
		query.append(" WHERE						");
		query.append("		achAccId = ?			");
		query.append(" AND	groupId = ?				");
		query.append(" AND	loginId = ?				");
		query.append(" AND	recordStatus = 'V'		");
		query.append(" AND	authStatus = 'A'		");
		
		params.add(achAccId);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);
		params.add(loginId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getACHAccDtlforVerification", "RGAccount.java", "Account", t, Logger.CRITICAL);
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
	 * This method provides functionality to check if account with same a/c no. & routing no. exists in ACHAccount Table
	 * 
	 */
	public int verifyAccount(ArrayList accInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		StringBuffer selectRecordQry	= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int result 						= -1;
		int insertResult  				= -1;

		selectRecordQry.append(" SELECT 					");
		selectRecordQry.append("		creditValue,		");//0
		selectRecordQry.append("		creditValue2,		");//1
		selectRecordQry.append("		creditValue3,		");//2
		selectRecordQry.append("		debitValue,			");//3
		selectRecordQry.append("		noOfAttempts		");//4
		selectRecordQry.append(" FROM 						");
		selectRecordQry.append("		ACHAccount			");
		selectRecordQry.append(" WHERE						");
		selectRecordQry.append("		groupId  = ?		");
		selectRecordQry.append(" AND	userId	 = ?		");
		selectRecordQry.append(" AND	loginId  = ?		");
		selectRecordQry.append(" AND	achAccId = ?		");
		selectRecordQry.append(" AND	authStatus = 'A'	");
		selectRecordQry.append(" AND	recordStatus = 'V'	");
		
		params.add((String)accInfo.get(0));
		paramTypes.add(0);
		params.add((String)accInfo.get(1));
		paramTypes.add(0);
		params.add((String)accInfo.get(2));
		paramTypes.add(0);
		params.add((String)accInfo.get(5));
		paramTypes.add(0);
		
		try
		{
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes,(String)accInfo.get(0));

			if(recordData != null && recordData.size() > 0)
			{	
				String [] temp	= (String [])recordData.get(0);

				ArrayList<String> amntDtaBsList=new ArrayList<String>();
				ArrayList<String> amntDtaUserList=new ArrayList<String>();

				amntDtaBsList.add(temp[0]);
				amntDtaBsList.add(temp[1]);
				amntDtaBsList.add(temp[2]);

				amntDtaUserList.add((String)accInfo.get(6));
				amntDtaUserList.add((String)accInfo.get(7));
				amntDtaUserList.add((String)accInfo.get(8));

				HashSet<String> hmAmntDtaBsList=new HashSet<String>(amntDtaBsList);
				HashSet<String> hmAmntDtaUserList=new HashSet<String>(amntDtaUserList);
				
				if((hmAmntDtaBsList.equals(hmAmntDtaUserList)) && (hmAmntDtaBsList.size()==hmAmntDtaUserList.size())
					&& Integer.parseInt(temp[4]) <= Integer.parseInt(EnvProperties.getValue("ACH_ACCOUNT_VERIFICATION_ATTEMPTS")))
				{
					ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
					ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
					ArrayList quries							 = new ArrayList();

					updQry		= new StringBuffer();

					updQry.append(" UPDATE	 ACHAccount	SET			"); 
					updQry.append("		   recordStatus = 'R',		"); 
					updQry.append("		   updatedBy	= ? ,		"); 
					updQry.append("		   updatedDate	= GETDATE()	"); 
					updQry.append(" WHERE							");
					updQry.append("		groupId  = ?				");
					updQry.append(" AND	userId	 = ?				");
					updQry.append(" AND	loginId  = ?				");
					updQry.append(" AND	achAccId = ?				");
					updQry.append(" AND	authStatus = 'A'			");
					updQry.append(" AND	recordStatus = 'V'			");

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					
					params.add((String)accInfo.get(2));
					paramTypes.add(0);
					params.add((String)accInfo.get(0));
					paramTypes.add(0);
					params.add((String)accInfo.get(1));
					paramTypes.add(0);
					params.add((String)accInfo.get(2));
					paramTypes.add(0);
					params.add((String)accInfo.get(5));
					paramTypes.add(0);

					quries.add(updQry.toString());
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					updQry		= new StringBuffer();
					
					updQry.append(" UPDATE TransactionStatusDetails SET ");
					updQry.append(" 	statusCode	= 103, 				");
					updQry.append(" 	updatedBy	= ? ,				");
					updQry.append(" 	updatedDate	= GETDATE()			");
					updQry.append(" WHERE rgtn IN (						");
					updQry.append(" 	SELECT 							");
					updQry.append(" 		a.rgtn 						");
					updQry.append(" 	FROM 							");
					updQry.append(" 		Transactions a, 			");
					updQry.append(" 		TransactionStatusDetails b,	");
					updQry.append(" 		TxnAchDtls c				");
					updQry.append(" 	WHERE 							");
					updQry.append(" 		a.rgtn = b.rgtn 			");
					updQry.append(" 	AND	a.rgtn = c.rgtn 			");
					updQry.append(" 	AND	b.recordStatus	= 'A'		");
					updQry.append(" 	AND	b.statusCode	IN (102,151)");
					updQry.append(" 	AND	c.achAccId		= ?			");
					updQry.append(" 	AND	a.sendGroupId   = ?			");
					updQry.append(" 	AND	a.sendUserId 	= ?			");
					updQry.append(" 	AND	a.sendloginId	= ? )		");

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					
					params.add((String)accInfo.get(2));
					paramTypes.add(0);
					params.add((String)accInfo.get(5));
					paramTypes.add(0);
					params.add((String)accInfo.get(0));
					paramTypes.add(0);
					params.add((String)accInfo.get(1));
					paramTypes.add(0);
					params.add((String)accInfo.get(2));
					paramTypes.add(0);					

					quries.add(updQry.toString());
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					try 
					{
						//Logger.log("in achBankAccountAddAction nested try quries: " + quries + " \n paramsList : " + paramsList, "RGAccount.java", "Account", null, Logger.INFO);
						insertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)accInfo.get(0));
						result = insertResult;
						
						if (insertResult != -1)
						{
							//Send ACH Account Verified Mail
							EventHandler eh = new EventHandler();
							eh.setGroupId((String)accInfo.get(0));
							eh.setLoginId((String)accInfo.get(2));
							eh.setSendAccountId((String)accInfo.get(5));
							eh.setEventName(Constants.ACHACCVERIFY_MAIL);
							//eh.setSubject("ACH Account Verification");
							eh.raiseEvent();
							
							eh.setEventName(Constants.ACHACCVERIFY_SMS);
							eh.raiseEvent();
						}	
					}
					catch (Throwable t) 
					{
						Logger.log("Error in achBankAccountAddAction nested try", "RGAccount.java", "Account", t, Logger.CRITICAL);
						insertResult = -1;
					}
					finally
					{
						paramsList		= null;
						paramTypesList  = null;
						quries			= null;
					}
				}	
				else
				{
					updQry		= new StringBuffer();

					updQry.append(" UPDATE	 ACHAccount	SET					"); 
					updQry.append("		   noOfAttempts = noOfAttempts + 1,	"); 

					if(Integer.parseInt(temp[4]) >= (Integer.parseInt(EnvProperties.getValue("ACH_ACCOUNT_VERIFICATION_ATTEMPTS")) -1))
					{
						updQry.append("		recordStatus = 'L',		"); 
					}

					updQry.append("		   updatedDate	= GETDATE()	"); 
					updQry.append(" WHERE							");
					updQry.append("		groupId  = ?				");
					updQry.append(" AND	userId	 = ?				");
					updQry.append(" AND	loginId  = ?				");
					updQry.append(" AND	achAccId = ?				");
					updQry.append(" AND	authStatus = 'A'			");
					updQry.append(" AND	recordStatus = 'V'			");

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					
					params.add((String)accInfo.get(0));
					paramTypes.add(0);
					params.add((String)accInfo.get(1));
					paramTypes.add(0);
					params.add((String)accInfo.get(2));
					paramTypes.add(0);
					params.add((String)accInfo.get(5));
					paramTypes.add(0);

					try 
					{
						insertResult = repository.executeQuery(updQry, params, paramTypes,(String)accInfo.get(0));
					}
					catch (Throwable t) 
					{
						Logger.log("Error in achBankAccountAddAction nested try", "RGAccount.java", "Account", t, Logger.CRITICAL);
						insertResult = -1;
					}

					result = -1;
				}
			}
			else
			{
				result = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in achBankAccountAddAction", "RGAccount.java", "Account", t, Logger.CRITICAL);
			recordData = null;
		}
		finally
		{			
			updQry          = null;
			recordData      = null;
			selectRecordQry = null;
			params          = null;
			paramTypes      = null;			
		}
		
		return result;
	}
	
	public ArrayList getACHAccountList(String groupId, String loginId, String countryCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		query.append(" SELECT						");
		query.append("		achAccId, 				");//0
		query.append("		groupId, 				");
		query.append("		userId, 				");
		query.append("		loginId, 				");
		query.append("		roleId, 				");
		query.append("		countryCode, 			");//5
		query.append("		currencyCode, 			");
		query.append("		accountHolder, 			");//7
		query.append("		bankName, 				");
		query.append("		accountType, 			");//9
		query.append("		recordStatus			");
		query.append(" FROM							");
		query.append("		ACHAccount 				");
		query.append(" WHERE						");
		query.append("		groupId		= ?			");
		query.append(" AND	loginId		= ?			");
		query.append(" AND	countryCode = ?			");
		query.append(" AND	recordStatus = 'R'		");
		query.append(" AND	authStatus = 'A'		");

		params.add(groupId);
		paramTypes.add(0);
		params.add(loginId);
		paramTypes.add(0);
		params.add(countryCode);
		paramTypes.add(0);

		try
		{
			//Logger.log("getACHAccountList"+query + " \n  params : " + params, "RGAccount.java", "Account", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupDetails", "RGAccount.java", "Account", t, Logger.CRITICAL);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getACHAccontDtl(String groupId, String loginId, String achAccId, String countryCode, String currencyCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
		
		query.append(" SELECT					"); 
		query.append("		a.achAccID,			"); 
		query.append("		a.groupId,     		"); 
		query.append("		a.userId,			"); 
		query.append("		a.loginId,			"); 
		query.append("		a.roleId,			"); 
		query.append("		a.countryCode,		"); 
		query.append("		a.currencyCode,		"); 
		query.append("		a.accountHolder,	"); 
		query.append("		a.bankName,			"); 
		query.append("		a.routingNumber,	"); 
		query.append("		a.accountNo,		"); 
		query.append("		a.accountType,		"); 
		query.append("		a.tncAgree,			"); 
		query.append("		a.creditValue,		"); 
		query.append("		a.debitValue,		"); 
		query.append("		a.noOfAttempts,		"); 
		query.append("		a.authStatus,		"); 
		query.append("		a.recordStatus,		"); 
		query.append("		a.remark			"); 
		query.append(" FROM 					"); 
		query.append(" 		ACHAccount	a		"); 
		query.append(" WHERE 					"); 
		query.append("		a.groupId		= ?	"); 
		query.append(" AND	a.loginId		= ?	");
		query.append(" AND	a.achAccId		= ?	");
		query.append(" AND	a.countryCode	= ?	");
		query.append(" AND	a.currencyCode	= ?	");

		params.add(groupId);
		paramTypes.add(0);
		params.add(loginId);
		paramTypes.add(0);
		params.add(achAccId);
		paramTypes.add(0);
		params.add(countryCode);
		paramTypes.add(0);
		params.add(currencyCode);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getACHAccontDtl", "RGAccount.java", "Account", t, Logger.CRITICAL);
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}

		return result;
	}
	
	public ArrayList getACHAccountDetail(String groupId, String loginId, String achAccId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		query.append(" SELECT						");	
		query.append("		countryCode, 			");
		query.append("		currencyCode, 			");
		query.append("		accountHolder, 			");
		query.append("		bankName, 				");
		query.append("		'*****' + substring(routingNumber,LEN(routingNumber) -3 ,4) routingNumber, 			");
		query.append("		LEFT(REPLICATE('*', LEN(substring(accountNo,0 ,LEN(accountNo)-3))), LEN(substring(accountNo,0 ,LEN(accountNo)-3)))+substring(accountNo,LEN(accountNo) -3 ,5) accountNo, 				");
		query.append("		accountType, 			");
		query.append("		authStatus,				");
		query.append("		recordStatus			");
		query.append(" FROM							");
		query.append("		ACHAccount 				");
		query.append(" WHERE						");
		query.append("		achAccId = ?			");
		query.append(" AND	groupId = ?				");
		query.append(" AND	loginId = ?				");
		
		params.add(achAccId);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);
		params.add(loginId);
		paramTypes.add(0);

		try
		{
			//Logger.log("getACHAccountDetail"+query + " \n  params : " + params, "RGAccount.java", "Account", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getACHAccountDetail", "RGAccount.java", "Account", t, Logger.CRITICAL);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getACHAccCancelCheckerRecords(ArrayList accInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		

		query.append(" SELECT					");
		query.append("		a.achAccId,			");
		query.append("		a.groupId,     		");
		query.append("		a.userId,			");
		query.append("		a.loginId,			");
		query.append("		a.roleId,			");
		query.append("		a.countryCode,		");
		query.append("		a.currencyCode,		");
		query.append("		a.accountHolder,	");
		query.append("		a.bankName,			");
		query.append("		'*****' + substring(a.routingNumber,LEN(a.routingNumber) -3 ,4) routingNumber, 			");
		/*query.append("		LEFT(REPLICATE('*', LEN(substring(a.accountNo,0 ,LEN(a.accountNo)-3))), LEN(substring(a.accountNo,0 ,LEN(a.accountNo)-3)))+substring(a.accountNo,LEN(a.accountNo) -3 ,5) accountNo, 				");*/
		query.append("		a.accountNo,		");
		query.append("		a.accountType,		");	
		query.append("		a.authStatus,		");
		query.append("		a.recordStatus,		");
		query.append("		a.remark,			");
		query.append("		CONVERT(VARCHAR, a.createdDate, 106),	");
		query.append("		b.firstName,		");
		query.append("		b.middleName,		");
		query.append("		b.lastName,			");
		query.append("		c.reasonCode,		");//19
		query.append("		d.reasonDesc,		");//20
		query.append("		c.createdDate		");//21
		query.append(" FROM 					");
		query.append(" 		ACHAccount a		");
		query.append(" 		LEFT JOIN  PaylynxACHResponse c ON a.achAccId=c.achId	 AND c.refType='V' ");
		query.append(" 		LEFT JOIN  PaylynxACHReason d ON c.reasonCode like d.reasonCode,		   ");
		query.append(" 		Sender b			");
		query.append(" WHERE 								");
		query.append(" 		a.groupId = b.groupId			");
		query.append(" AND	a.userId = b.userId				");
		query.append(" AND	a.loginId = b.loginId			");
		query.append(" AND	a.recordStatus  = 'C'			");
		query.append(" AND	a.authStatus	= 'U'			");
		query.append(" AND	a.groupId		= ?				"); 
		query.append(" AND	a.countryCode	= ?				"); 
		query.append(" AND	a.currencyCode	= ?				"); 

		query.append(" ORDER BY a.createdDate DESC, a.achAccId, a.authStatus");

		params.add((String)accInfo.get(0));
		paramTypes.add(0);
		params.add((String)accInfo.get(1));
		paramTypes.add(0);
		params.add((String)accInfo.get(2));
		paramTypes.add(0);

		try
		{
			//Logger.log("getACHAccCancelCheckerRecords"+query + " \n params : " +params , "Account.java", "Account", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)accInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getACHAccCancelCheckerRecords", "Account.java", "Account", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public int updateACHAccountChecker(ArrayList accData)
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer updQry		                     = new StringBuffer();
		int dataArrayStart							 = 4;
		int insertResult		                     = -1;		

		try
		{
			for(int x=dataArrayStart; x < accData.size(); x = x+4)
			{
				updQry		= new StringBuffer();

				updQry.append(" UPDATE  ACHAccount SET				");
				updQry.append("		authStatus			= ? ,		");
				updQry.append("		recordStatus		= ? ,		");
				updQry.append("		remark				= ? ,		");
				updQry.append("		updatedBy			= ? ,		");
				updQry.append("		updatedDate			= GETDATE()	");	
				updQry.append("	WHERE 								");
				updQry.append("		achAccId			= ?			");

				quries.add(updQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
				
				params.add((String)accData.get(x+1));
				paramTypes.add(0);
				params.add((String)accData.get(x+2));
				paramTypes.add(0);
				params.add((String)accData.get(x+3));
				paramTypes.add(0);
				params.add((String)accData.get(0));
				paramTypes.add(0);
				params.add((String)accData.get(x));
				paramTypes.add(0);				
				
				paramsList.add(params);
				paramTypesList.add(paramTypes);
				
				Logger.log("updateACHAccountChecker : "+ updQry.toString() +  "  \n  params : "  + params , "Account.java", "Account", null, Logger.INFO);
			}	

			try 
			{
				//Logger.log("updateACHAccountChecker Checker Final Queries : "+ quries +  "  \n  paramsList : "  + paramsList , "Account.java", "Account", null, Logger.INFO);

				insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)accData.get(1));
				
				if (insertResult != -1) {
				
					for(int x=dataArrayStart; x < accData.size(); x = x+4)
					{
						//Send Account Verification  Mail
						EventHandler eh = new EventHandler();
						eh.setGroupId((String)accData.get(1));
						eh.setSendAccountId((String)accData.get(x));
						
						if (((String)accData.get(x+2)).equalsIgnoreCase("V"))
						{
							eh.setEventName(Constants.ACHACCVALID_MAIL);
							eh.raiseEvent();
						}
						else if (((String)accData.get(x+2)).equalsIgnoreCase("I")) {
							eh.setEventName(Constants.ACHACCINVALID_MAIL);
							eh.raiseEvent();
						}
						
						
						
						//Send Account Verification  SMS
						if (((String)accData.get(x+2)).equalsIgnoreCase("V"))
						{
							eh.setEventName(Constants.ACHACCVALID_SMS);
							eh.raiseEvent();
						}
						else if (((String)accData.get(x+2)).equalsIgnoreCase("I")) {
							eh.setEventName(Constants.ACHACCINVALID_SMS);
							eh.raiseEvent();
						}
							
	
					}
				}					
				
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateACHAccountChecker", "Account.java", "Account", t, Logger.CRITICAL);
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateACHAccountChecker", "Account.java", "Account", t, Logger.CRITICAL);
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
	
	public ArrayList getACHAccCancelMakerRecords(ArrayList accInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		

		query.append(" SELECT					");
		query.append("		a.achAccId,			");
		query.append("		a.groupId,     		");
		query.append("		a.userId,			");
		query.append("		a.loginId,			");
		query.append("		a.roleId,			");
		query.append("		a.countryCode,		");
		query.append("		a.currencyCode,		");
		query.append("		a.accountHolder,	");
		query.append("		a.bankName,			");
		query.append("		'*****' + substring(a.routingNumber,LEN(a.routingNumber) -3 ,4) routingNumber, 			");
		/*query.append("		LEFT(REPLICATE('*', LEN(substring(a.accountNo,0 ,LEN(a.accountNo)-3))), LEN(substring(a.accountNo,0 ,LEN(a.accountNo)-3)))+substring(a.accountNo,LEN(a.accountNo) -3 ,5) accountNo, 				");*/
		query.append("		a.accountNo,		");
		query.append("		a.accountType,		");	
		query.append("		a.authStatus,		");
		query.append("		a.recordStatus,		");
		query.append("		a.remark,			");
		query.append("		CONVERT(VARCHAR, a.createdDate, 106),	");
		query.append("		b.firstName,		");
		query.append("		b.middleName,		");
		query.append("		b.lastName,			");
		query.append("		c.reasonCode,		");//19
		query.append("		d.reasonDesc,		");//20
		query.append("		c.createdDate		");//21
		query.append(" FROM 					");
		query.append(" 		ACHAccount a		");
		query.append(" 		LEFT JOIN  PaylynxACHResponse c ON a.achAccId=c.achId	 AND c.refType='V' ");
		query.append(" 		LEFT JOIN  PaylynxACHReason d ON c.reasonCode like d.reasonCode,		   ");
		query.append(" 		Sender b			");
		query.append(" WHERE 								");
		query.append(" 		a.groupId = b.groupId			");
		query.append(" AND	a.userId = b.userId				");
		query.append(" AND	a.loginId = b.loginId			");
		query.append(" AND	((a.recordStatus  = 'P'			");
		query.append("			AND	a.authStatus  = 'A'))	");
		query.append(" AND	a.groupId		= ?				"); 
		query.append(" AND	a.countryCode	= ?				"); 
		query.append(" AND	a.currencyCode	= ?				"); 

		query.append(" ORDER BY a.createdDate DESC, a.achAccId, a.authStatus");

		params.add((String)accInfo.get(0));
		paramTypes.add(0);
		params.add((String)accInfo.get(1));
		paramTypes.add(0);
		params.add((String)accInfo.get(2));
		paramTypes.add(0);

		try
		{
			//Logger.log("getACHAccCancelMakerRecords"+query + " \n params : " +params , "Account.java", "Account", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)accInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getACHAccCancelMakerRecords", "Account.java", "Account", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public int updateACHAccountMaker(ArrayList accData)
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer updQry		                     = new StringBuffer();
		int dataArrayStart							 = 4;
		int insertResult		                     = -1;		

		try
		{
			for(int x=dataArrayStart; x < accData.size(); x = x+4)
			{
				updQry		= new StringBuffer();

				updQry.append(" UPDATE  ACHAccount SET				");
				updQry.append("		authStatus			= ? ,		");
				updQry.append("		recordStatus		= ? ,		");
				updQry.append("		remark				= ? ,		");
				updQry.append("		updatedBy			= ? ,		");
				updQry.append("		updatedDate			= GETDATE()	");	
				updQry.append("	WHERE 								");
				updQry.append("		achAccId			= ?			");

				quries.add(updQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
				
				params.add((String)accData.get(x+1));
				paramTypes.add(0);
				params.add((String)accData.get(x+2));
				paramTypes.add(0);
				params.add((String)accData.get(x+3));
				paramTypes.add(0);
				params.add((String)accData.get(0));
				paramTypes.add(0);
				params.add((String)accData.get(x));
				paramTypes.add(0);				
				
				paramsList.add(params);
				paramTypesList.add(paramTypes);

				//Logger.log("updateACHAccountMaker : "+ updQry.toString() +  "  \n  params : "  + params , "Account.java", "Account", null, Logger.INFO);
			}	

			try 
			{
				//Logger.log("updateACHAccountMaker Maker Final Queries : "+ quries +  "  \n  paramsList : "  + paramsList , "Account.java", "Account", null, Logger.INFO);

				insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)accData.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateACHAccountMaker", "Account.java", "Account", t, Logger.CRITICAL);
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateACHAccountMaker", "Account.java", "Account", t, Logger.CRITICAL);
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
	
	public ArrayList getACHAccDeleteMakerRecords(ArrayList accInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		

		query.append(" SELECT					");
		query.append("		a.achAccId,			");
		query.append("		a.groupId,     		");
		query.append("		a.userId,			");
		query.append("		a.loginId,			");
		query.append("		a.roleId,			");
		query.append("		a.countryCode,		");
		query.append("		a.currencyCode,		");
		query.append("		a.accountHolder,	");
		query.append("		a.bankName,			");
		query.append("		'*****' + substring(a.routingNumber,LEN(a.routingNumber) -3 ,4) routingNumber,		");
		/*query.append("		LEFT(REPLICATE('*', LEN(substring(a.accountNo,0 ,LEN(a.accountNo)-3))), LEN(substring(a.accountNo,0 ,LEN(a.accountNo)-3)))+substring(a.accountNo,LEN(a.accountNo) -3 ,5) accountNo, 				");*/
		query.append("		a.accountNo,		");
		query.append("		a.accountType,		");	
		query.append("		a.authStatus,		");
		query.append("		a.recordStatus,		");
		query.append("		a.remark,			");
		query.append("		CONVERT(VARCHAR, a.createdDate, 106),	");
		query.append("		b.firstName,		");
		query.append("		b.middleName,		");
		query.append("		b.lastName			");
		query.append(" FROM 					");
		query.append(" 		ACHAccount a,		");
		query.append(" 		Sender b			");
		query.append(" WHERE 								");
		query.append(" 		a.groupId = b.groupId			");
		query.append(" AND	a.userId = b.userId				");
		query.append(" AND	a.loginId = b.loginId			");
		query.append(" AND	((a.recordStatus IN ('P', 'C', 'I')	");
		query.append("			AND	a.authStatus  = 'A'))	");
		query.append(" AND	a.groupId		= ?				"); 
		query.append(" AND	a.countryCode	= ?				"); 
		query.append(" AND	a.currencyCode	= ?				"); 
		query.append(" ORDER BY a.createdDate DESC, a.achAccId, a.authStatus");
		params.add((String)accInfo.get(0));
		paramTypes.add(0);
		params.add((String)accInfo.get(1));
		paramTypes.add(0);
		params.add((String)accInfo.get(2));
		paramTypes.add(0);

		try
		{
			//Logger.log("getACHAccDeleteMakerRecords"+query + " \n params : " +params , "Account.java", "Account", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)accInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getACHAccDeleteMakerRecords", "Account.java", "Account", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public ArrayList getACHAccVerificationCheckerRecords(ArrayList accInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		

		query.append(" SELECT					");
		query.append("		a.achAccId,			");//0
		query.append("		a.groupId,			");
		query.append("		a.userId,			");
		query.append("		a.loginId,			");
		query.append("		a.roleId,			");
		query.append("		a.countryCode,		");//5
		query.append("		a.currencyCode,		");
		query.append("		a.accountHolder,	");
		query.append("		a.bankName,			");
		query.append("		'*****' + substring(a.routingNumber,LEN(a.routingNumber) -3 ,4) routingNumber,		");
		/*query.append("		LEFT(REPLICATE('*', LEN(substring(a.accountNo,0 ,LEN(a.accountNo)-3))), LEN(substring(a.accountNo,0 ,LEN(a.accountNo)-3)))+substring(a.accountNo,LEN(a.accountNo) -3 ,5) accountNo, 				"); */
		query.append("		a.accountNo,		");//10
		query.append("		a.accountType,		");	
		query.append("		a.authStatus,		");
		query.append("		a.recordStatus,		");
		query.append("		a.remark,			");
		query.append("		CONVERT(VARCHAR, a.createdDate, 106),	"); //15
		query.append("		b.firstName,		");
		query.append("		b.middleName,		");
		query.append("		b.lastName,			");
		query.append("		a.creditValue,		");
		query.append("		a.creditValue2,		");//20
		query.append("		a.creditValue3,		");
		query.append("		a.debitValue		");//22
		query.append(" FROM 					");
		query.append(" 		ACHAccount a,		");
		query.append(" 		Sender b			");
		query.append(" WHERE 								");
		query.append(" 		a.groupId = b.groupId			");
		query.append(" AND	a.userId = b.userId				");
		query.append(" AND	a.loginId = b.loginId			");
		query.append(" AND	a.recordStatus  = 'P'			");
		query.append(" AND	a.authStatus	= 'U'			");
		query.append(" AND	a.groupId		= ?				"); 
		query.append(" AND	a.countryCode	= ?				"); 
		query.append(" AND	a.currencyCode	= ?				"); 
		query.append(" ORDER BY a.createdDate DESC, a.achAccId, a.authStatus");
		params.add((String)accInfo.get(0));
		paramTypes.add(0);
		params.add((String)accInfo.get(1));
		paramTypes.add(0);
		params.add((String)accInfo.get(2));
		paramTypes.add(0);

		try
		{
			//Logger.log("getACHAccVerificationCheckerRecords"+query + " \n params : " +params , "Account.java", "Account", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)accInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getACHAccVerificationCheckerRecords", "Account.java", "Account", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public int updateACHAccountVerificationFileChecker(ArrayList accData)
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer updQry		                     = new StringBuffer();
		StringBuffer delQry		                     = new StringBuffer();
		int dataArrayStart							 = 4;
		int srNo									 = -1;
		int insertResult		                     = -1;		

		try
		{
			for(int x=dataArrayStart; x < accData.size(); x = x+5)
			{
				updQry		= new StringBuffer();

				updQry.append(" UPDATE  ACHAccount SET				");
				updQry.append("		authStatus			= ? ,		");
				updQry.append("		recordStatus		= ? ,		");
				updQry.append("		remark				= ? ,		");
				updQry.append("		updatedBy			= ? ,		");
				updQry.append("		updatedDate			= GETDATE()	");	
				updQry.append("	WHERE 								");
				updQry.append("		achAccId			= ?			");

				quries.add(updQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
				
				params.add((String)accData.get(x+1));
				paramTypes.add(0);
				params.add((String)accData.get(x+2));
				paramTypes.add(0);
				params.add((String)accData.get(x+3));
				paramTypes.add(0);
				params.add((String)accData.get(0));
				paramTypes.add(0);
				params.add((String)accData.get(x));
				paramTypes.add(0);				
				
				paramsList.add(params);
				paramTypesList.add(paramTypes);

				Logger.log("updateACHAccountVerificationFileChecker : "+ updQry.toString() +  "  \n  params : "  + params , "Account.java", "Account", null, Logger.INFO);


				if(x == dataArrayStart)
				{	
					Logger.log("Creating file number", "Account.java", "Account", null, Logger.INFO);
					
					ArrayList dataAL = new ArrayList();
					dataAL.add((String)accData.get(0));
					dataAL.add((String)accData.get(1));
					dataAL.add((String)accData.get(2));
					dataAL.add((String)accData.get(3));
				
					srNo = getVerificationFileGenerationQuery(dataAL);
					dataAL = null;

					Logger.log("File number Generated srNo : " + srNo, "Account.java", "Account", null, Logger.INFO);
				}

				ArrayList verificationFileGenerationDtlQuery = new ArrayList();

				verificationFileGenerationDtlQuery = getVerificationFileGenerationDetailQuery(srNo, (String)accData.get(x), (String)accData.get(x+4), (String)accData.get(1)); //ACH ID , amount

				if(verificationFileGenerationDtlQuery != null)
				{
					Logger.log("Transaction File Generated insert Query : "+ (String)verificationFileGenerationDtlQuery.get(0) +  "  \n  params : "  + (ArrayList)verificationFileGenerationDtlQuery.get(1) , "Account.java", "Account", null, Logger.INFO);

					quries.add((String)verificationFileGenerationDtlQuery.get(0));
					paramsList.add((ArrayList)verificationFileGenerationDtlQuery.get(1));
					paramTypesList.add((ArrayList)verificationFileGenerationDtlQuery.get(2));
				}
				
				verificationFileGenerationDtlQuery = null;
			}	

			try 
			{
				Logger.log("updateACHAccountVerificationFileChecker Checker Final Queries : "+ quries +  "  \n  paramsList : "  + paramsList , "Account.java", "Account", null, Logger.INFO);

				insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)accData.get(1));
				
				insertResult = srNo;
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateACHAccountVerificationFileChecker", "Account.java", "Account", t, Logger.CRITICAL);
				insertResult = -1;
			}

			if(insertResult == -1)
			{
				int revertResult = -1;
				
				quries			= new ArrayList();
				paramsList      = new ArrayList<ArrayList<Object>>();
				paramTypesList	= new ArrayList<ArrayList<Integer>>();

				delQry		= new StringBuffer();

				delQry.append(" DELETE FROM TransferFileGeneration							");
				delQry.append(" WHERE srno IN (												");
				delQry.append(" 		SELECT a.srno										");
				delQry.append("			FROM TransferFileGeneration a						");		
				delQry.append(" 		LEFT OUTER JOIN TransferFileGenerationDetails b		");
				delQry.append(" 		ON a.srno = b.srno									");	
				delQry.append(" 		WHERE b.srno  IS null)								");

				quries.add(delQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
		
				paramsList.add(params);
				paramTypesList.add(paramTypes);	
					
				Logger.log("Failure Exception Query : "+ delQry.toString() +  "  \n  params : "  + params , "Account.java", "Account", null, Logger.INFO);

				try 
				{
					Logger.log("Account Final Revert Queries : "+ quries +  "  \n  paramsList : "  + paramsList , "Account.java", "Account", null, Logger.INFO);

					revertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)accData.get(1));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateAccountChecker", "Account.java", "Account", t, Logger.CRITICAL);
					revertResult = -1;
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateACHAccountVerificationFileChecker", "Account.java", "Account", t, Logger.CRITICAL);
			insertResult = -1;
		}
		finally
		{
			delQry		   = null;
			updQry         = null;
			quries	       = null;
			params         = null;
			paramTypes     = null;
			paramsList     = null;
			paramTypesList = null;
		}

		return insertResult;
	}
	
	public int getVerificationFileGenerationQuery(ArrayList txnData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
		int fileNumber 					= 1;

		query.append(" SELECT							");  
		query.append("		max(fileNumber)				"); 
		query.append(" FROM 							"); 
		query.append(" 		TransferFileGeneration		"); 
		query.append(" WHERE 							"); 
		query.append("		groupId				= ?		"); 
		query.append(" AND	countryCode			= ?		");
		query.append(" AND	currencyCode		= ?		");
		query.append(" AND	fileType			= 'V'	");
			
		params.add((String)txnData.get(1));
		paramTypes.add(0);
		params.add((String)txnData.get(2));
		paramTypes.add(0);
		params.add((String)txnData.get(3));
		paramTypes.add(0);

		try
		{			
			//Logger.log("getVerificationFileGenerationQuery query : " + query +  "  \n params:  " + params, "Account.java", "Account", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)txnData.get(1));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getVerificationFileGenerationQuery ", "Account.java", "Account", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		if(result != null && result.size() > 0)
		{
			String [] temp	= (String [])result.get(0);

			if(temp[0] != null)
				fileNumber = Integer.parseInt("" + temp[0]) + 1;
			else
				fileNumber = 1;
		}

		params			= new ArrayList<Object>();
		paramTypes		= new ArrayList<Integer>();
		query 			= new StringBuffer();
		int intResult 	= -1;	

		query.append(" INSERT INTO TransferFileGeneration	");  
		query.append("		(groupId,					"); 
		query.append("		countryCode,				"); 
		query.append("		currencyCode,				"); 
		query.append("		fileNumber,					"); 
		query.append("		fileType,					"); 
		query.append("		createdDate)				"); 
		query.append(" VALUES (							"); 
		query.append(" 		? ,	 "); 
		query.append(" 		? ,	 "); 
		query.append(" 		? ,	 "); 
		query.append(" 		? ,	 "); 
		query.append(" 		'V', "); 
		query.append(" 		GETDATE())	 "); 

		params.add((String)txnData.get(1));
		paramTypes.add(0);
		params.add((String)txnData.get(2));
		paramTypes.add(0);
		params.add((String)txnData.get(3));
		paramTypes.add(0);
		params.add(""+fileNumber);
		paramTypes.add(0);

		try
		{
			//Logger.log("getVerificationFileGenerationQuery query : " + query +  "  \n params:  " + params, "Account.java", "Account", null, Logger.INFO);
			intResult = repository.retrieveIdentity(query, params, paramTypes,(String)txnData.get(1));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getVerificationFileGenerationQuery", "Account.java", "Account", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}	

		return intResult;
	}
	
	public ArrayList getVerificationFileGenerationDetailQuery(int srNo, String rgtn, String amount, String groupId)
	{
		ArrayList queries 				= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		
		try
		{
			query.append(" INSERT INTO TransferFileGenerationDetails	");  
			query.append("		(srNo,		"); 
			query.append("		transferNo,	"); 
			query.append("		amount)		"); 
			query.append(" VALUES (			"); 
			query.append(" 		? ,	 "); 
			query.append(" 		? ,	 "); 
			query.append(" 		?)	 "); 

			queries.add(query.toString());

			params.add("" + srNo);
			paramTypes.add(0);
			params.add(rgtn);
			paramTypes.add(0);
			params.add(amount);
			paramTypes.add(0);
			
			queries.add(params);
			queries.add(paramTypes);
			
			//Logger.log("getVerificationFileGenerationDetailQuery query : " + query +  "  \n params:  " + params, "Account.java", "Account", null, Logger.INFO);

		}
		catch(Throwable t)
		{
			Logger.log("Error in getVerificationFileGenerationDetailQuery", "Account.java", "Account", t, Logger.CRITICAL);
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}	

		return queries;
	}
	
	public ArrayList getACHAccVerificationMakerRecords(ArrayList accInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		
		String fileNumber 				= (String)accInfo.get(3);

		query.append(" SELECT					");
		query.append("		a.achAccId,			");
		query.append("		a.groupId,     		");
		query.append("		a.userId,			");
		query.append("		a.loginId,			");
		query.append("		a.roleId,			");
		query.append("		a.countryCode,		");
		query.append("		a.currencyCode,		");
		query.append("		a.accountHolder,	");
		query.append("		a.bankName,			");
		query.append("		'*****' + substring(a.routingNumber,LEN(a.routingNumber) -3 ,4) routingNumber,		");
		query.append("		LEFT(REPLICATE('*', LEN(substring(a.accountNo,0 ,LEN(a.accountNo)-3))), LEN(substring(a.accountNo,0 ,LEN(a.accountNo)-3)))+substring(a.accountNo,LEN(a.accountNo) -3 ,5) accountNo, 				");
		query.append("		a.accountType,		");	
		query.append("		a.authStatus,		");
		query.append("		a.recordStatus,		");
		query.append("		a.remark,			");
		query.append("		CONVERT(VARCHAR, a.createdDate, 106),	");
		query.append("		b.firstName,		");
		query.append("		b.middleName,		");
		query.append("		b.lastName,			");
		query.append("		c.reasonCode,		");//19
		query.append("		d.reasonDesc,		");//20
		query.append("		c.createdDate		");//21
		query.append(" FROM 					");
		query.append(" 		ACHAccount a		");
		query.append(" 		LEFT JOIN  PaylynxACHResponse c ON a.achAccId=c.achId	 AND c.refType='V'	");
		query.append(" 		LEFT JOIN  PaylynxACHReason d ON c.reasonCode like d.reasonCode,		     ");
		query.append(" 		Sender b			");
		query.append(" WHERE 								");
		query.append(" 		a.groupId = b.groupId			");
		query.append(" AND	a.userId = b.userId				");
		query.append(" AND	a.loginId = b.loginId			");
		query.append(" AND	((a.recordStatus  = 'Y'			");
		query.append("			AND	a.authStatus  = 'A'))	");
		//query.append("		 OR a.authStatus  = 'U')		");
		query.append(" AND	a.groupId		= ?				"); 
		query.append(" AND	a.countryCode	= ?				"); 
		query.append(" AND	a.currencyCode	= ?				"); 

		if(!fileNumber.equals(""))
		{
			query.append(" AND a.achAccId IN							"); 
			query.append(" 		(SELECT 								"); 
			query.append("			transferNo 							"); 
			query.append(" 		FROM 									"); 
			query.append(" 			TransferFileGenerationDetails a, 	");  
			query.append(" 			TransferFileGeneration b 			"); 
			query.append(" 		WHERE  									"); 
			query.append("			a.srNo = b.srNo 					"); 
			query.append(" 		AND b.groupId		= ? 				"); 
			query.append(" 		AND b.countryCode	= ? 				"); 
			query.append("		AND b.currencyCode	= ? 				"); 
			query.append(" 		AND b.fileNumber	= ? 				"); 
			query.append(" 		AND b.fileType		= 'V')				"); 
		}

		query.append(" ORDER BY a.createdDate DESC, a.achAccId, a.authStatus");

		params.add((String)accInfo.get(0));
		paramTypes.add(0);
		params.add((String)accInfo.get(1));
		paramTypes.add(0);
		params.add((String)accInfo.get(2));
		paramTypes.add(0);

		if(!fileNumber.equals(""))
		{
			params.add((String)accInfo.get(0));
			paramTypes.add(0);
			params.add((String)accInfo.get(1));
			paramTypes.add(0);
			params.add((String)accInfo.get(2));
			paramTypes.add(0);
			params.add((String)accInfo.get(3));
			paramTypes.add(0);
		}

		try
		{
			//Logger.log("getACHAccVerificationMakerRecords"+query + " \n params : " +params , "Account.java", "Account", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)accInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getACHAccVerificationMakerRecords", "Account.java", "Account", t, Logger.CRITICAL);
		}
		finally
		{
			query	   = null;
			params     = null;
			paramTypes = null;			
		}

		return result;
	}
	
	public ArrayList getACHAccDeleteCheckerRecords(ArrayList accInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		

		query.append(" SELECT					");
		query.append("		a.achAccId,			");
		query.append("		a.groupId,     		");
		query.append("		a.userId,			");
		query.append("		a.loginId,			");
		query.append("		a.roleId,			");
		query.append("		a.countryCode,		");
		query.append("		a.currencyCode,		");
		query.append("		a.accountHolder,	");
		query.append("		a.bankName,			");
		query.append("		'*****' + substring(a.routingNumber,LEN(a.routingNumber) -3 ,4) routingNumber,		");
		/*query.append("		LEFT(REPLICATE('*', LEN(substring(a.accountNo,0 ,LEN(a.accountNo)-3))), LEN(substring(a.accountNo,0 ,LEN(a.accountNo)-3)))+substring(a.accountNo,LEN(a.accountNo) -3 ,5) accountNo, 				");*/
		query.append("		a.accountNo,		");
		query.append("		a.accountType,		");	
		query.append("		a.authStatus,		");
		query.append("		a.recordStatus,		");
		query.append("		a.remark,			");
		query.append("		CONVERT(VARCHAR, a.createdDate, 106),	");
		query.append("		b.firstName,		");
		query.append("		b.middleName,		");
		query.append("		b.lastName			");
		query.append(" FROM 					");
		query.append(" 		ACHAccount a,		");
		query.append(" 		Sender b			");
		query.append(" WHERE 								");
		query.append(" 		a.groupId = b.groupId			");
		query.append(" AND	a.userId = b.userId				");
		query.append(" AND	a.loginId = b.loginId			");
		query.append(" AND	a.recordStatus  = 'D'			");
		query.append(" AND	a.authStatus	= 'U'			");
		query.append(" AND	a.groupId		= ?				"); 
		query.append(" AND	a.countryCode	= ?				"); 
		query.append(" AND	a.currencyCode	= ?				"); 

		query.append(" ORDER BY a.createdDate DESC, a.achAccId, a.authStatus");

		params.add((String)accInfo.get(0));
		paramTypes.add(0);
		params.add((String)accInfo.get(1));
		paramTypes.add(0);
		params.add((String)accInfo.get(2));
		paramTypes.add(0);

		try
		{
			Logger.log("getACHAccDeleteCheckerRecords"+query + " \n params : " +params , "Account.java", "Account", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)accInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getACHAccDeleteCheckerRecords", "Account.java", "Account", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public ArrayList getACHAccVerificationCheckerRecordsDetail(ArrayList accInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		

		query.append(" SELECT					");
		query.append("		a.achAccId,			");
		query.append("		a.groupId,     		");
		query.append("		a.userId,			");
		query.append("		a.loginId,			");
		query.append("		a.roleId,			");
		query.append("		a.countryCode,		");
		query.append("		a.currencyCode,		");
		query.append("		a.accountHolder,	");
		query.append("		a.bankName,			");
		query.append("		'*****' + substring(a.routingNumber,LEN(a.routingNumber) -3 ,4) routingNumber,		");
		query.append("		LEFT(REPLICATE('*', LEN(substring(a.accountNo,0 ,LEN(a.accountNo)-3))), LEN(substring(a.accountNo,0 ,LEN(a.accountNo)-3)))+substring(a.accountNo,LEN(a.accountNo) -3 ,5) accountNo, 				");
		query.append("		a.accountType,		");	
		query.append("		a.authStatus,		");
		query.append("		a.recordStatus,		");
		query.append("		a.remark,			");
		query.append("		CONVERT(VARCHAR, a.createdDate, 106),	");
		query.append("		b.firstName,		");
		query.append("		b.middleName,		");
		query.append("		b.lastName,			");
		query.append("		c.reasonCode,		");//19
		query.append("		d.reasonDesc,		");//20
		query.append("		c.createdDate		");//21
		query.append(" FROM 					");
		query.append(" 		ACHAccount a		");
		query.append(" 		LEFT JOIN  PaylynxACHResponse c ON a.achAccId=c.achId	 AND c.refType='V'	");
		query.append(" 		LEFT JOIN  PaylynxACHReason d ON c.reasonCode like d.reasonCode,		    ");
		query.append(" 		Sender b			");
		query.append(" WHERE 								");
		query.append(" 		a.groupId = b.groupId			");
		query.append(" AND	a.userId = b.userId				");
		query.append(" AND	a.loginId = b.loginId			");
		query.append(" AND	a.recordStatus  IN ('V','I')	");
		query.append(" AND	a.authStatus	= 'U'			");
		query.append(" AND	a.groupId		= ?				"); 
		query.append(" AND	a.countryCode	= ?				"); 
		query.append(" AND	a.currencyCode	= ?				"); 

		query.append(" ORDER BY a.createdDate DESC, a.achAccId, a.authStatus");

		params.add((String)accInfo.get(0));
		paramTypes.add(0);
		params.add((String)accInfo.get(1));
		paramTypes.add(0);
		params.add((String)accInfo.get(2));
		paramTypes.add(0);

		try
		{
			//Logger.log("getACHAccVerificationCheckerRecordsDetail"+query + " \n params : " +params , "Account.java", "Account", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)accInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getACHAccVerificationCheckerRecordsDetail", "Account.java", "Account", t, Logger.CRITICAL);
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}

		return result;
	}
	
	public ArrayList getACHAccVerificationFileMakerRecords(ArrayList accInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();		

		query.append(" SELECT					");
		query.append("		a.achAccId,			");
		query.append("		a.groupId,			");
		query.append("		a.userId,			");
		query.append("		a.loginId,			");
		query.append("		a.roleId,			");
		query.append("		a.countryCode,		");
		query.append("		a.currencyCode,		");
		query.append("		a.accountHolder,	");
		query.append("		a.bankName,			");
		query.append("		'*****' + substring(a.routingNumber,LEN(a.routingNumber) -3 ,4) routingNumber,		");
		/*query.append("		LEFT(REPLICATE('*', LEN(substring(a.accountNo,0 ,LEN(a.accountNo)-3))), LEN(substring(a.accountNo,0 ,LEN(a.accountNo)-3)))+substring(a.accountNo,LEN(a.accountNo) -3 ,5) accountNo, 				");*/
		query.append("		a.accountNo,		");
		query.append("		a.accountType,		");	
		query.append("		a.authStatus,		");
		query.append("		a.recordStatus,		");
		query.append("		a.remark,			");
		query.append("		CONVERT(VARCHAR, a.createdDate, 106),	");
		query.append("		b.firstName,		");
		query.append("		b.middleName,		");
		query.append("		b.lastName			");
		query.append(" FROM 					");
		query.append(" 		ACHAccount a,		");
		query.append(" 		Sender b			");
		query.append(" WHERE 								");
		query.append(" 		a.groupId = b.groupId			");
		query.append(" AND	a.userId = b.userId				");
		query.append(" AND	a.loginId = b.loginId			");
		query.append(" AND	((a.recordStatus  = 'P'			");
		query.append("			AND	a.authStatus  = 'A'))	");
		//query.append("		 OR a.authStatus  = 'U')		");
		query.append(" AND	a.groupId		= ?				"); 
		query.append(" AND	a.countryCode	= ?				"); 
		query.append(" AND	a.currencyCode	= ?				"); 
		query.append(" AND	a.createdDate <= CONVERT(datetime,CONVERT(VARCHAR(11), GETDATE(), 106) + ' ' + ?,113) "); 
		query.append(" ORDER BY a.createdDate DESC, a.achAccId, a.authStatus");

		params.add((String)accInfo.get(0));
		paramTypes.add(0);
		params.add((String)accInfo.get(1));
		paramTypes.add(0);
		params.add((String)accInfo.get(2));
		paramTypes.add(0);
		params.add((String)accInfo.get(3));
		paramTypes.add(0);

		try
		{
			//Logger.log("getACHAccVerificationFileMakerRecords"+query + " \n params : " +params , "Account.java", "Account", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)accInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getACHAccVerificationFileMakerRecords", "Account.java", "Account", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query = null;
		}

		return result;
	}
	
	public ArrayList getAccountList(String groupId, String loginId,String countryCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		query.append(" SELECT													");
		query.append("		achAccId,											");//0
		query.append("		groupId,											");
		query.append("		userId,												");
		query.append("		loginId,											");
		query.append("		roleId,												");
		query.append("		countryCode,										");//5
		query.append("		currencyCode,										");
		query.append("		accountHolder,										");
		query.append("		bankName,											");
		query.append("		accountType,										");
		query.append("		recordStatus,										");//10
		query.append("		authStatus,											");//11
		query.append("		LEFT(REPLICATE('*', LEN(substring(accountNo,0 ,LEN(accountNo)-3))), LEN(substring(accountNo,0 ,LEN(accountNo)-3)))+substring(accountNo,LEN(accountNo) -3 ,5) accountNo ,");//12
		query.append("		'*****' + substring(routingNumber,LEN(routingNumber) -3 ,4) routingNumber		");//13
		query.append(" FROM														");
		query.append("		ACHAccount											");
		query.append(" WHERE													");
		query.append("		groupId = ?											");
		query.append(" AND	loginId = ?											");
		query.append(" AND	countryCode = ?										");
		query.append(" AND	recordStatus NOT IN ('D')							");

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
			Logger.log("Error in getGroupDetails", "Account.java", "Account", t, Logger.CRITICAL);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}

	public int achAccountsChecker(ArrayList grpCtryCurrencyInfo) // Not used any where
	{  
		ArrayList quries	= new ArrayList();
		ArrayList<ArrayList<Object>> paramsList = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		= null;
		ArrayList<Integer> paramTypes	= null;
		StringBuffer updQry		= new StringBuffer();
		StringBuffer delQry		= new StringBuffer();
		int insertResult		= -1;		

		try
		{
			for(int x=1; x < grpCtryCurrencyInfo.size(); x = x+2)
			{
				//Logger.log("X : "+ x + " - " + (String)grpCtryCurrencyInfo.get(x+1), "achAccountsChecker.java", "achAccountsChecker", null, Logger.INFO);

				if(((String)grpCtryCurrencyInfo.get(x+2)).equals("U"))
				{
					delQry		= new StringBuffer();

					delQry.append(" DELETE FROM  ACHAccount 		");
					delQry.append("	WHERE 							");
					delQry.append("		achAccId	= ?				");

					quries.add(delQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
			
					params.add((String)grpCtryCurrencyInfo.get(x+1));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					//Logger.log("Delete : "+ delQry.toString() +  "  \n  params : "  + params , "achAccountsChecker.java", "achAccountsChecker", null, Logger.INFO);
				}
				else
				{
					delQry		= new StringBuffer();

					delQry.append(" DELETE FROM  ACHAccount 		");
					delQry.append("	WHERE 							");
					delQry.append("		achAccId			= (SELECT achAccId FROM ACHAccount WHERE achAccId = ? AND recordStatus  = 'U' )	");
					delQry.append("	AND	recordStatus		= 'A'	");

					quries.add(delQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
			
					params.add((String)grpCtryCurrencyInfo.get(x+1));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					//Logger.log("Delete Unauthorised : "+ delQry.toString() +  "  \n  params : "  + params , "achAccountsChecker.java", "achAccountsChecker", null, Logger.INFO);

					updQry		= new StringBuffer();

					updQry.append(" UPDATE  ACHAccount SET							");
					updQry.append("		recordStatus		= 'A',					");
					updQry.append("		updatedBy			= ? ,					");
					updQry.append("		updatedDate			= GETDATE(),			");
					updQry.append("		authorizedBy		= ? ,					");
					updQry.append("		authorizedDate		= GETDATE()				");
					updQry.append("	WHERE 											");
					updQry.append("		achAccId			= ?						");
					updQry.append("	AND	recordStatus		= 'U'					");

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

					//Logger.log("update to A : "+ updQry.toString() +  "  \n  params : "  + params , "achAccountsChecker.java", "achAccountsChecker", null, Logger.INFO);
				}				
			}	

			try 
			{
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)grpCtryCurrencyInfo.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in achAccountsChecker", "achAccountsChecker.java", "achAccountsChecker", t, Logger.CRITICAL);
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in achAccountsChecker", "achAccountsChecker.java", "achAccountsChecker", t, Logger.CRITICAL);
			insertResult = -1;
		}
		finally
		{
			delQry = null;
			updQry = null;
			quries	= null;
			params   = null;
			paramTypes = null;
			paramsList = null;
			paramTypesList = null;
		}

		return insertResult;
	} 

	public int rejectACHAccountVerificationChecker(ArrayList accDataDel)
	{

		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer updQry		                     = new StringBuffer();
		int dataArrayStart							 = 0;
		int updateResult		                     = -1;		
		
		for(int x=0; x < accDataDel.size()-1; x = x+5)
		{
			updQry		= new StringBuffer();

			updQry.append(" UPDATE  ACHAccount SET				");
			updQry.append("		authStatus			= ? ,		");
			updQry.append("		recordStatus		= ? ,		");
			updQry.append("		remark				= ? ,		");
			updQry.append("		updatedBy			= ? ,		");
			updQry.append("		updatedDate			= GETDATE()	");	
			updQry.append("	WHERE 								");
			updQry.append("		achAccId			= ?			");

			quries.add(updQry.toString());

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
				
			params.add((String)accDataDel.get(x+1));
			paramTypes.add(0);
			params.add((String)accDataDel.get(x+2));
			paramTypes.add(0);
			params.add((String)accDataDel.get(x+3));
			paramTypes.add(0);
			params.add((String)accDataDel.get(x+4));
			paramTypes.add(0);
			params.add((String)accDataDel.get(x));
			paramTypes.add(0);				
				
			paramsList.add(params);
			paramTypesList.add(paramTypes);

		}

		try 
		{
			updateResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)accDataDel.get(5));
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateACHAccountVerificationFileChecker", "Account.java", "Account", t, Logger.CRITICAL);
			updateResult = -1;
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

		return updateResult;
	
	}

	public int  addAchRefType(ArrayList solInfoList)
	{
		ArrayList quries	            = new ArrayList();
		ArrayList<Object> params		= null;
		ArrayList<Integer> paramTypes	= null;
		StringBuffer insQuery		= new StringBuffer();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		int result		= -1;	

		int resultExists = 0;

		for(int x=0; x < solInfoList.size(); x = x+7)
		{
		
			insQuery		= new StringBuffer();		
			resultExists    = refIdExists((String)solInfoList.get(x+0),(String)solInfoList.get(7));	

			if(resultExists!=-9)
			{
				insQuery.append(" INSERT INTO PAYLYNXACHRESPONSE	");
				insQuery.append("		(refId,						");
				insQuery.append("		refType,					");
				insQuery.append("		rgtn,						");
				insQuery.append("		achId,						");
				insQuery.append("		reasonCode,					");
				insQuery.append("		createdBy,					");
				insQuery.append("		createdDate ,				");
				insQuery.append("		srDtlNo    )				");
				insQuery.append(" VALUES(							");
				insQuery.append("		? ,							");
				insQuery.append("		? ,							");
				insQuery.append("		? ,							");
				insQuery.append("		? ,							");
				insQuery.append("		? ,							");
				insQuery.append("		? ,							");
				insQuery.append("		GETDATE() ,					");
				insQuery.append("		? )							");
				
				quries.add(insQuery.toString());


				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)solInfoList.get(x+0));
				paramTypes.add(0);
				params.add((String)solInfoList.get(x+1));
				paramTypes.add(0);
				params.add((String)solInfoList.get(x+2));
				paramTypes.add(0);
				params.add((String)solInfoList.get(x+3));
				paramTypes.add(0);
				params.add((String)solInfoList.get(x+4));
				paramTypes.add(0);
				params.add((String)solInfoList.get(x+5));
				paramTypes.add(0);
				params.add((String)solInfoList.get(x+6));
				paramTypes.add(0);
				
				paramsList.add(params);
				paramTypesList.add(paramTypes);		
			}
			else
			{
				insQuery.append(" UPDATE  PAYLYNXACHRESPONSE	");
				insQuery.append(" SET							");
				insQuery.append("		reasonCode = ?,			");
				insQuery.append("		createdBy = ?,			");
				insQuery.append("		createdDate = GETDATE()	");
				insQuery.append(" WHERE	refId = ?				");
				
				quries.add(insQuery.toString());


				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)solInfoList.get(x+4));
				paramTypes.add(0);
				params.add((String)solInfoList.get(x+5));
				paramTypes.add(0);
				params.add((String)solInfoList.get(x+0));
				paramTypes.add(0);

				paramsList.add(params);
				paramTypesList.add(paramTypes);	

			}		
		}
		
		try
		{
			result = repository.executeBatch(quries, paramsList, paramTypesList, (String)solInfoList.get(7));
		}
		catch(Throwable t)
		{
			Logger.log("Error in addAchRefType", "Account.java", "Account", t, Logger.CRITICAL);
		}
		finally
		{
			quries			= null;
			insQuery		= null;
			params			= null;
			paramTypes		= null;
			paramsList		= null;
			paramTypesList	= null;
		}

		return result;
	}

	public int refIdExists(String refId, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		StringBuffer selectRecordQry	= new StringBuffer("");
		int result                      = -1;

		selectRecordQry.append(" SELECT 					 ");
		selectRecordQry.append("		refId				 ");//0
		selectRecordQry.append(" FROM 						 ");
		selectRecordQry.append("		PaylynxACHResponse	 ");
		selectRecordQry.append(" WHERE					     ");
		selectRecordQry.append("		refId =?		     ");

		params.add(refId);
		paramTypes.add(0);
		
		try
		{
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);
			
			if(recordData != null && recordData.size() > 0)
			{	
				result = -9; //a refId with same details exists
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in refIdExists", "Account.java", "Account", t, Logger.CRITICAL);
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

	public ArrayList getLockedACHAccCheckerRecords(ArrayList accInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		

		query.append(" SELECT					");
		query.append("		a.achAccId,			");
		query.append("		a.groupId,     		");
		query.append("		a.userId,			");
		query.append("		a.loginId,			");
		query.append("		a.roleId,			");
		query.append("		a.countryCode,		");
		query.append("		a.currencyCode,		");
		query.append("		a.accountHolder,	");
		query.append("		a.bankName,			");
		query.append("		'*****' + substring(routingNumber,LEN(routingNumber) -3 ,4) routingNumber, 			");
		/*query.append("		LEFT(REPLICATE('*', LEN(substring(accountNo,0 ,LEN(accountNo)-3))), LEN(substring(accountNo,0 ,LEN(accountNo)-3)))+substring(accountNo,LEN(accountNo) -3 ,5) accountNo, 				");*/
		query.append("		a.accountNo,		");
		query.append("		a.accountType,		");	
		query.append("		a.authStatus,		");
		query.append("		a.recordStatus,		");
		query.append("		a.remark,			");
		query.append("		CONVERT(VARCHAR, a.createdDate, 106),	");
		query.append("		b.firstName,		");
		query.append("		b.middleName,		");
		query.append("		b.lastName,			");
		query.append("		c.reasonCode,		");//19
		query.append("		d.reasonDesc,		");//20
		query.append("		c.createdDate		");//21
		query.append(" FROM 					");
		query.append(" 		ACHAccount a		");
		query.append(" 		LEFT JOIN  PaylynxACHResponse c ON a.achAccId=c.achId	 AND c.refType='V' ");
		query.append(" 		LEFT JOIN  PaylynxACHReason d ON c.reasonCode like d.reasonCode,		   ");
		query.append(" 		Sender b			");
		query.append(" WHERE 								");
		query.append(" 		a.groupId = b.groupId			");
		query.append(" AND	a.userId = b.userId				");
		query.append(" AND	a.loginId = b.loginId			");
		query.append(" AND	a.recordStatus  = 'L'			");
		query.append(" AND	a.authStatus	= 'U'			");
		query.append(" AND	a.groupId		= ?				"); 
		query.append(" AND	a.countryCode	= ?				"); 
		query.append(" AND	a.currencyCode	= ?				"); 

		query.append(" ORDER BY a.createdDate DESC, a.achAccId, a.authStatus");

		params.add((String)accInfo.get(0));
		paramTypes.add(0);
		params.add((String)accInfo.get(1));
		paramTypes.add(0);
		params.add((String)accInfo.get(2));
		paramTypes.add(0);

		try
		{
			//Logger.log("getLockedACHAccCheckerRecords"+query + " \n params : " +params , "Account.java", "Account", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)accInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getLockedACHAccCheckerRecords", "Account.java", "Account", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}

	public int unlockACHAccountChecker(ArrayList accData)
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer updQry		                     = new StringBuffer();
		int dataArrayStart							 = 4;
		int insertResult		                     = -1;		

		try
		{
			for(int x=dataArrayStart; x < accData.size(); x = x+5)
			{
				updQry		= new StringBuffer();

				updQry.append(" UPDATE  ACHAccount SET				");
				updQry.append("		authStatus			= ? ,		");
				updQry.append("		recordStatus		= ? ,		");
				updQry.append("		noOfAttempts		= ? ,		");
				updQry.append("		remark				= ? ,		");
				updQry.append("		updatedBy			= ? ,		");
				updQry.append("		updatedDate			= GETDATE()	");	
				updQry.append("	WHERE 								");
				updQry.append("		achAccId			= ?			");

				quries.add(updQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
				
				params.add((String)accData.get(x+1));
				paramTypes.add(0);
				params.add((String)accData.get(x+2));
				paramTypes.add(0);
				params.add((String)accData.get(x+4));
				paramTypes.add(0);
				params.add((String)accData.get(x+3));
				paramTypes.add(0);
				params.add((String)accData.get(0));
				paramTypes.add(0);
				params.add((String)accData.get(x));
				paramTypes.add(0);				
				
				paramsList.add(params);
				paramTypesList.add(paramTypes);

				//Logger.log("unlockACHAccountChecker : "+ updQry.toString() +  "  \n  params : "  + params , "Account.java", "Account", null, Logger.INFO);
			}	

			try 
			{
				//Logger.log("unlockACHAccountChecker Maker Final Queries : "+ quries +  "  \n  paramsList : "  + paramsList , "Account.java", "Account", null, Logger.INFO);

				insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)accData.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in unlockACHAccountChecker", "Account.java", "Account", t, Logger.CRITICAL);
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in unlockACHAccountChecker", "Account.java", "Account", t, Logger.CRITICAL);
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

	public ArrayList getLockedACHAccMakerRecords(ArrayList accInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		

		query.append(" SELECT					");
		query.append("		a.achAccId,			");
		query.append("		a.groupId,     		");
		query.append("		a.userId,			");
		query.append("		a.loginId,			");
		query.append("		a.roleId,			");
		query.append("		a.countryCode,		");
		query.append("		a.currencyCode,		");
		query.append("		a.accountHolder,	");
		query.append("		a.bankName,			");
		query.append("		'*****' + substring(routingNumber,LEN(routingNumber) -3 ,4) routingNumber, 			");
		/*query.append("		LEFT(REPLICATE('*', LEN(substring(accountNo,0 ,LEN(accountNo)-3))), LEN(substring(accountNo,0 ,LEN(accountNo)-3)))+substring(accountNo,LEN(accountNo) -3 ,5) accountNo, 				");*/
		query.append("		a.accountNo,		");
		query.append("		a.accountType,		");	
		query.append("		a.authStatus,		");
		query.append("		a.recordStatus,		");
		query.append("		a.remark,			");
		query.append("		CONVERT(VARCHAR, a.createdDate, 106),	");
		query.append("		b.firstName,		");
		query.append("		b.middleName,		");
		query.append("		b.lastName,			");
		query.append("		c.reasonCode,		");//19
		query.append("		d.reasonDesc,		");//20
		query.append("		c.createdDate		");//21
		query.append(" FROM 					");
		query.append(" 		ACHAccount a		");
		query.append(" 		LEFT JOIN  PaylynxACHResponse c ON a.achAccId=c.achId	 AND c.refType='V' ");
		query.append(" 		LEFT JOIN  PaylynxACHReason d ON c.reasonCode like d.reasonCode,		   ");
		query.append(" 		Sender b			");
		query.append(" WHERE 								");
		query.append(" 		a.groupId = b.groupId			");
		query.append(" AND	a.userId = b.userId				");
		query.append(" AND	a.loginId = b.loginId			");
		query.append(" AND	((a.recordStatus  = 'L'			");
		query.append("			AND	a.authStatus  = 'A' AND a.noOfAttempts  = '3'))	");
		query.append(" AND	a.groupId		= ?				"); 
		query.append(" AND	a.countryCode	= ?				"); 
		query.append(" AND	a.currencyCode	= ?				"); 

		query.append(" ORDER BY a.createdDate DESC, a.achAccId, a.authStatus");

		params.add((String)accInfo.get(0));
		paramTypes.add(0);
		params.add((String)accInfo.get(1));
		paramTypes.add(0);
		params.add((String)accInfo.get(2));
		paramTypes.add(0);

		try
		{
			//Logger.log("getACHAccCancelMakerRecords"+query + " \n params : " +params , "Account.java", "Account", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)accInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getLockedACHAccMakerRecords", "Account.java", "Account", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public ArrayList getACHAccountDetails(ArrayList achAccDtl)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		query.append(" SELECT										");	
		query.append("		a.achAccId,								");
		query.append("		a.groupId,								");
		query.append("		a.userId,								");
		query.append("		a.loginId,								");
		query.append("		a.achAccId,								");
		query.append("		a.roleId,								");
		query.append("		a.countryCode,							");
		query.append("		a.currencyCode,							");
		query.append("		a.accountHolder,						");
		query.append("		a.bankName,								");
		query.append("		'*****' + substring(a.routingNumber,LEN(a.routingNumber) -3 ,4) routingNumber,					");
		/*query.append("		LEFT(REPLICATE('*', LEN(substring(accountNo,0 ,LEN(accountNo)-3))), LEN(substring(accountNo,0 ,LEN(accountNo)-3)))+substring(accountNo,LEN(accountNo) -3 ,5) accountNo, 											");*/
		query.append("		a.accountNo,							"); //11
		query.append("		a.accountType,							");
		query.append("		a.authStatus,							");
		query.append("		a.recordStatus,							");
		query.append("		a.remark,								"); //15		
		query.append("		CONVERT(VARCHAR, a.createdDate, 120),	"); 
		query.append("		CONVERT(VARCHAR, a.updatedDate, 120),	"); 
		query.append("		b.ssn									"); //18
		query.append(" FROM										");
		query.append("		ACHAccount a, Sender b				");
		query.append(" WHERE									");
		query.append(" 		a.groupId = b.groupId				");
		query.append(" AND	a.userId = b.userId					");
		query.append(" AND	a.loginId = b.loginId				");
		query.append(" AND	a.groupId = ?						");
		query.append(" AND	a.countryCode = ?					");
		query.append(" AND	a.currencyCode = ?					");
		query.append(" AND	a.createdDate between CONVERT(datetime, ? + ' 00:00',104) and CONVERT(datetime, ? + ' 23:59',104)	 ");

		if(!((String)achAccDtl.get(5)).equals(""))
		{
			query.append(" AND	a.recordStatus = ?				");
		}
		if(!((String)achAccDtl.get(6)).equals(""))
		{
			query.append(" AND	a.loginId = ?						");
		}
		
		query.append(" AND a.loginId NOT LIKE 'rg^_%' ESCAPE '^'		");
		query.append(" AND a.loginId NOT LIKE '%@remit.in'			");
		query.append(" AND a.loginId NOT LIKE '%@remitguru.com'		");
		
		params.add((String)achAccDtl.get(0));
		paramTypes.add(0);
		params.add((String)achAccDtl.get(1));
		paramTypes.add(0);
		params.add((String)achAccDtl.get(2));
		paramTypes.add(0);
		params.add((String)achAccDtl.get(3));
		paramTypes.add(0);
		params.add((String)achAccDtl.get(4));
		paramTypes.add(0);

		if(!((String)achAccDtl.get(5)).equals(""))
		{
			params.add((String)achAccDtl.get(5));
			paramTypes.add(0);
		}

		if(!((String)achAccDtl.get(6)).equals(""))
		{
			params.add((String)achAccDtl.get(6));
			paramTypes.add(0);
		}

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)achAccDtl.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getACHAccountDetails", "Account.java", "Account", t, Logger.CRITICAL);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}

	/* This method is for future use*/
	public ArrayList getACHAccountsList(String groupId, String loginId,String countryCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		query.append(" SELECT													");
		query.append("		achAccId,											");//0
		query.append("		groupId,											");
		query.append("		userId,												");
		query.append("		loginId,											");
		query.append("		roleId,												");
		query.append("		countryCode,										");//5
		query.append("		currencyCode,										");
		query.append("		accountHolder,										");
		query.append("		bankName,											");
		query.append("		accountType,										");
		query.append("		recordStatus,										");//10
		query.append("		authStatus,											");//11
		query.append("		LEFT(REPLICATE('*', LEN(substring(accountNo,0 ,LEN(accountNo)-3))), LEN(substring(accountNo,0 ,LEN(accountNo)-3)))+substring(accountNo,LEN(accountNo) -3 ,5) accountNo ,");//12
		query.append("		'*****' + substring(routingNumber,LEN(routingNumber) -3 ,4) routingNumber		");//13
		query.append(" FROM														");
		query.append("		ACHAccount											");
		query.append(" WHERE													");
		query.append("		groupId = ?											");
		query.append(" AND	loginId = ?											");
		query.append(" AND	countryCode = ?										");
		query.append(" AND	recordStatus NOT IN ('D','C')						");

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
			Logger.log("Error in getGroupDetails", "Account.java", "Account", t, Logger.CRITICAL);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getCustomerAccountList(ArrayList accInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();		

		query.append(" SELECT					");
		query.append("		a.achAccId,			");
		query.append("		a.groupId,			");
		query.append("		a.userId,			");
		query.append("		a.loginId,			");
		query.append("		a.roleId,			");
		query.append("		a.countryCode,		");
		query.append("		a.currencyCode,		");
		query.append("		a.accountHolder,	");
		query.append("		a.bankName,			");
		query.append("		'*****' + substring(a.routingNumber,LEN(a.routingNumber) -3 ,4) routingNumber,		");
		/*query.append("		LEFT(REPLICATE('*', LEN(substring(a.accountNo,0 ,LEN(a.accountNo)-3))), LEN(substring(a.accountNo,0 ,LEN(a.accountNo)-3)))+substring(a.accountNo,LEN(a.accountNo) -3 ,5) accountNo, 				");*/
		query.append("		a.accountNo,		");
		query.append("		a.accountType,		");	
		query.append("		a.authStatus,		");
		query.append("		a.recordStatus,		");
		query.append("		a.remark,			");
		query.append("		CONVERT(VARCHAR, a.createdDate, 106),	");
		query.append("		b.firstName,		");
		query.append("		b.middleName,		");
		query.append("		b.lastName			");
		query.append(" FROM 					");
		query.append(" 		ACHAccount a,		");
		query.append(" 		Sender b			");
		query.append(" WHERE 								");
		query.append(" 		a.groupId = b.groupId			");
		query.append(" AND	a.userId = b.userId				");
		query.append(" AND	a.loginId = b.loginId			");
		query.append(" AND	a.groupId		= ?				"); 
		query.append(" AND	a.loginId		= ?				");
		query.append(" ORDER BY a.createdDate desc			"); 

		params.add((String)accInfo.get(0));
		paramTypes.add(0);
		params.add((String)accInfo.get(1));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)accInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCustomerAccountList", "Account.java", "Account", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query = null;
		}

		return result;
	}
	
	public ArrayList getAccountDtls(String groupId,String achAccId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
		
		query.append(" SELECT					"); 
		query.append("		a.achAccID,			"); //0
		query.append("		a.groupId,     		"); 
		query.append("		a.userId,			"); 
		query.append("		a.loginId,			"); 
		query.append("		a.roleId,			"); 
		query.append("		a.countryCode,		"); //5
		query.append("		a.currencyCode,		"); 
		query.append("		a.accountHolder,	"); 
		query.append("		a.bankName,			"); 
		query.append("		a.routingNumber,	"); 
		query.append("		a.accountNo,		"); //10
		query.append("		a.accountType,		"); 
		query.append("		a.tncAgree,			"); 
		query.append("		a.creditValue,		"); 
		query.append("		a.creditValue2,		"); 
		query.append("		a.creditValue3,		"); //15
		query.append("		a.debitValue,		"); 
		query.append("		a.noOfAttempts,		"); 
		query.append("		a.authStatus,		"); 
		query.append("		a.recordStatus,		"); 
		query.append("		a.remark,			"); //20
		query.append("		a.createdBy,		");
		query.append("		a.createdDate,		");
		query.append("		a.updatedBy,		");
		query.append("		a.updatedDate,		");	
		query.append("		a.authorizedBy,		");	//25
		query.append("		a.authorizedDate,	");
		query.append("		a.processType		"); //27
		query.append(" FROM 					"); 
		query.append(" 		ACHAccount	a		"); 
		query.append(" WHERE 					"); 
		query.append("		a.groupId		= ?	");		
		query.append(" AND	a.achAccId		= ?	");		

		params.add(groupId);
		paramTypes.add(0);		
		params.add(achAccId);
		paramTypes.add(0);	

		try
		{
			//Logger.log("query : " + query +  "  params:  " + params, "RGAccount.java", "Account", null, Logger.CRITICAL);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getACHAccontDtl", "RGAccount.java", "Account", t, Logger.CRITICAL);
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}

		return result;
	}
}
