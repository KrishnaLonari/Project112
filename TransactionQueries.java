/*
 * @(#)TransactionQuery.java	04-June-2012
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
import java.util.HashMap;

import com.api.remitGuru.component.controller.TransactionHandlerBean;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.TransactionDataObj;
import com.api.remitGuru.component.util.dao.SQLRepository;

/**
*  Class Name:			TransactionQuery

*  Class Description:	This class use to manage TransactionQuery details.

*  Methods List:  
  
    public int getTransactionCount(String groupId, String loginId);
	
	public ArrayList getTransactionDtl(String groupId, String loginId, String rgtn);
	
	public ArrayList getTransactionList(String groupId, String loginId, String rgtn, String receiver, String status, String fromDate, String toDate);
	
	public ArrayList getTransactionACHDetails(String rgtn, String groupId);
	
	public ArrayList getSenderTransactionDetails(String groupId, String userId, String loginId, String roleId, String sendCountryCode, String sendCurrencyCode, String recvCountryCode, String recvCurrencyCode);
    
    public ArrayList getTransactionDetailsList(String groupId, String loginId, String rgtn, String receiver, String status, String fromDate, String toDate);
    
    public ArrayList getSenderLastTxnDetail(ArrayList txnCorridorData);
    
    public ArrayList getSenderLastTxnStatus(ArrayList txnCorridorData);
    
    public int getDownloadFileId(ArrayList txnData);
    
    public ArrayList getDownloadFilesList(ArrayList fileInfo);
    
    public ArrayList getTransactionStatusHistoryDetails(String rgtn, String groupId);
    
    public ArrayList getTraceNo(String rgtn, String groupId);
    
    public int updateCustomerTraceNo(ArrayList traceData);
    
    public ArrayList getTxnAmtCollectionStatusDetails(String groupId, String rgtn,String status,String dateFrom,String dateTo, String sendCountryCode, String sendCurrencyCode);
    
    public int updateTxnCollStatus(ArrayList statusData);
    
    public ArrayList getRiskStatusComments(String rgtn, String groupId);
    
    public int updateTxnAmtCollectionStatus(ArrayList txnData);
    
    public ArrayList getTxnAmtCollectionStatus(String rgtn);
    
	public int getProcessedTransactionCount(String groupId, String loginId, Integer statusCodeFrom, Integer statusCodeTo);
    
    public ArrayList getTransactionReportDetails(ArrayList transactionValues);
    
    public ArrayList getTransactionTechnicalDetails(String sendGroupId, String sendCountryCode,String dateFrom,String dateTo);
	
	public ArrayList getTransactionKycDetail(String groupId, String countryCode ,String dateFrom,String dateTo);
	
	public ArrayList getLendProtectResponseDetails(ArrayList lendProtectInfo);
	
	public ArrayList getMobileResponseDetails(ArrayList mobileInfo);

	public ArrayList getSmsList(String groupId,String dateFrom,String dateTo,String loginId,String userId,String sendFlag,String mobile);
	
	public ArrayList getTxnDetails(String rgtn, String strGroupId);
	
	public ArrayList getAmtArrivedMTD(String groupId, String sendCountryCode);

	public ArrayList getScheduleRecurringDetails(ArrayList schRecData);
	
	public ArrayList getFIRCData(ArrayList fircData);
	
	public ArrayList getTxnRefNo(String rgtn, String groupId);
	
	public ArrayList getRGTNFromRefNo(String refNo, String groupId);

	public ArrayList getRGTN(String rgtn, String groupId);
	
	public ArrayList getTxnDetails_1(ArrayList txnInfo);
	
	public int updateTransactionStatus(ArrayList txnInfo);
   
   	public int addUpdateTransactionNotes(ArrayList notesData);
   	
   	public int updateTransactionNotes(ArrayList notesData);
   	
   	public ArrayList getTransactionNotes(ArrayList notesData);
   	
   	public String getFXConversion(ArrayList fxData);
   	
   	public HashMap getTxnNotesList(String rgtnList, String loginIdList, String groupId);
   	
   	public ArrayList getTransactionNotesHistory(ArrayList notesData);
   	
   	public int updateTxnPurpose(ArrayList lstTransactionUpdateList);

	public ArrayList getSender1stTxn(ArrayList txnCorridorData);
	
	public ArrayList getRequestMoneyDetails(String rmId, String groupId);
	
	public int updateUserTransactionStatus(String rgtn, String groupId);
	
	public int updateKotakUserStatus(ArrayList kotakUserData);
	
	public ArrayList txnRiskScoreData(String groupId, String rgtn);
	
	public ArrayList getSenderDtls(String groupId,String loginId, String userId)
	
	public int insertTransactionLimitDetails(ArrayList txnLimitData)
	
	public int addUserOTPDetails(ArrayList otpInfo);
	
	public int addTxnAcceptanceStatus(ArrayList txnStatus);
	
	public int updateUserOTPDetails(String url, String groupId,String userId,int ulId);
	
	public int updateTxnDetails(ArrayList formData);
	
	public String isNickNameExist(ArrayList txnData);
	
	public ArrayList getFERStatusLimit(ArrayList ferLimit);
	
	public ArrayList getRgtnStatus(String rgtn, String groupId);
	
	public ArrayList getRequestMoneyRecv(String rmId, String groupId);
	
	public ArrayList getTransactionStatusLimit(ArrayList txnLimit);
	
	public int modifySocialMediaDetails(String status, String rmId, String groupId);
	
	public int insertTxnAmtCollectionStatus(ArrayList txnData);
	
	public ArrayList getSsoFlagDtls(String groupId, String userId, String loginId);
	
	public boolean isACHAccountStatusActive(ArrayList listData);

*    *  Method Description:	

*  List of JSPs associated with this class:	 transfer/secure/addTransactionQuery.jsp

*  Version:				1.00, 04-June-2012

*  Author:				Shankar
*/


public class TransactionQueries implements Serializable{
	
	/**
	 * This represents a referance of DataAccessLayer class.
	 */

	SQLRepository repository;
	
	/**
	 *	Default no parameter constructor
	 */

	public TransactionQueries(){

		repository = new SQLRepository();
	}
	
	
	public int getTransactionCount(String groupId, String loginId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
		int count						= 0;

		query.append(" SELECT				");
		query.append("		COUNT(rgtn)		");
		query.append(" FROM					");
		query.append("		Transactions	");
		query.append(" WHERE				");
		query.append("		sendGroupId = ?	");
		query.append(" AND	sendLoginId = ?	");

		params.add(groupId);
		paramTypes.add(0);
		params.add(loginId);
		paramTypes.add(0);

		try
		{
			//Logger.log("getTransactionCount"+query + " \n  params : " + params, "TransactionQuery.java", "TransactionQuery", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			
			if(result != null && result.size() > 0)
			{		
				String [] temp	= (String [])result.get(0);
				count = Integer.parseInt(""+ temp[0]);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionCountry", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL);
			count = 0;
		}
		finally
		{
			result 	   = null;
			query      = null;
			params     = null;
			paramTypes = null;
		}		

		return count;
	}
	
	public ArrayList getSenderLastTxnDetail(ArrayList txnCorridorData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	
		
		query.append(" SELECT TOP 1							");
		query.append("		a.rgtn,							");//0
		query.append("		a.sendCountryCode,				");
		query.append("		a.sendCurrencyCode,				");
		query.append("		a.recvCountryCode,				");
		query.append("		a.recvCurrencyCode,				");
		query.append("		a.sendModeCode,					");//5
		query.append("		a.programCode,					");
		query.append("		a.sendAmount,					");
		query.append("		a.fircPurpose,					");
		query.append("		a.personalMsg,					");
		query.append("		a.recvGroupId,					");//10
		query.append("		a.recvUserId,					");
		query.append("		a.recvLoginId,					");
		query.append("		a.recvRoleId,					");
		query.append("		a.recvNickName,					");
		query.append("		a.recvCity,						");//15
		query.append("		a.receiveModeCode,				");		
		query.append("		b.roleType,						");
		query.append("		a.txnRefNo,						");//18
		query.append("		a.recvAmount 					");//19
		query.append("	FROM 								");
		query.append("		Transactions a,					");
		query.append("		role_mst b						");
		query.append("	WHERE 								");
		query.append("		a.recvRoleId	= b.roleId 		");
		query.append("	AND	a.sendGroupId		= ?			");
		query.append("	AND	a.sendLoginId		= ?			");		

		params.add((String)txnCorridorData.get(0));
		paramTypes.add(0);
		params.add((String)txnCorridorData.get(1));
		paramTypes.add(0);

		if(!((String)txnCorridorData.get(2)).equals(""))
		{
			query.append("	AND	a.sendCountryCode	= ?		");
			params.add((String)txnCorridorData.get(2));
			paramTypes.add(0);
		}

		if(!((String)txnCorridorData.get(3)).equals(""))
		{
			query.append("	AND	a.sendCurrencyCode	= ?		");
			params.add((String)txnCorridorData.get(3));
			paramTypes.add(0);
		}
		if(!((String)txnCorridorData.get(4)).equals(""))
		{
			query.append("	AND	a.recvCountryCode	= ?		");
			params.add((String)txnCorridorData.get(4));
			paramTypes.add(0);
		}
		if(!((String)txnCorridorData.get(5)).equals(""))
		{
			query.append("	AND	a.recvCurrencyCode	= ?		");
			params.add((String)txnCorridorData.get(5));
			paramTypes.add(0);
		}		
		
		query.append("	ORDER BY a.rgtn DESC				");
		
		try
		{
			//Logger.log("getSenderLastTxnDetail", "TransactionQuery.java", "TransactionQuery", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)txnCorridorData.get(0));
		}
		catch(Throwable t)
		{			 
			Logger.log("Error in getSenderLastTxnDetail", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query = null;
		}

		return result;
	}
	
	public ArrayList getSenderLastTxnStatus(ArrayList txnCorridorData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	
		
		query.append(" SELECT TOP 1							");
		query.append("		a.rgtn,							");//0
		query.append("		a.sendCountryCode,				");
		query.append("		a.sendCurrencyCode,				");
		query.append("		a.recvCountryCode,				");
		query.append("		a.recvCurrencyCode,				");
		query.append("		a.sendModeCode,					");//5
		query.append("		a.programCode,					");
		query.append("		a.sendAmount,					");
		query.append("		a.fircPurpose,					");
		query.append("		a.personalMsg,					");
		query.append("		a.recvGroupId,					");//10
		query.append("		a.recvUserId,					");
		query.append("		a.recvLoginId,					");
		query.append("		a.recvRoleId,					");
		query.append("		a.recvNickName,					");
		query.append("		a.recvCity,						");//15
		query.append("		a.receiveModeCode,				");		
		query.append("		b.roleType,						");
		query.append("		a.txnRefNo,						");//18
		query.append("		c.statusCode, 					");//19
		query.append("		c.statusRemarks, 				");//20
		query.append("		c.subStatusCode, 				");//21
		query.append("		d.description, 					");//22
		query.append("		d.userDescription,				");//23
		query.append("		e.description,					");//24
		query.append("		e.userDescription,				");//25		
		query.append("		a.bookingDate					");//26		
		query.append("	FROM 								");
		query.append("		Transactions a,					");
		query.append("		role_mst b,						");
		query.append("		TransactionStatusDetails c LEFT JOIN SubStatus e ON c.subStatusCode = e.subStatusCode, ");
		query.append("		Status d						");
		query.append("	WHERE 								");
		query.append("		a.recvRoleId	= b.roleId 		");
		query.append("	AND	c.statusCode = d.statusCode 	");
		query.append("	AND	a.rgtn = c.rgtn 				");
		query.append("	AND	a.sendGroupId		= ?			");
		query.append("	AND	a.sendLoginId		= ?			");		

		params.add((String)txnCorridorData.get(0));
		paramTypes.add(0);
		params.add((String)txnCorridorData.get(1));
		paramTypes.add(0);	
		
		query.append("	ORDER BY a.rgtn DESC				");
		
		try
		{
			//Logger.log("getSenderLastTxnDetail", "TransactionQuery.java", "TransactionQuery", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)txnCorridorData.get(0));
		}
		catch(Throwable t)
		{			 
			Logger.log("Error in getSenderLastTxnStatus", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query = null;
		}

		return result;
	}
	
	public ArrayList getTransactionDtl(String groupId, String loginId, String rgtn)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		query.append(" SELECT							");
		query.append("		a.rgtn,	 					");//0
		query.append("		b.statusCode, 				");
		query.append("		c.description, 				");
		query.append("		c.userDescription,			");
		query.append("		CONVERT(VARCHAR, a.bookingDate, 106),	");		// dd MMM yyyy
		query.append("		a.sendCountryCode,			");//5
		query.append("		a.sendCurrencyCode,			");
		query.append("		a.sendAmount,				");
		query.append("		a.sendModeCode,				");
		query.append("		d.programName,				");
		query.append("		a.recvNickName,				");//10
		query.append("		a.recvFirstName,			");
		query.append("		a.recvMiddleName,			");
		query.append("		a.recvLastName,				");
		query.append("		a.recvAddress,				");
		query.append("		a.recvMobileNo,				");//15
		query.append("		a.receiveModeCode,			");
		query.append("		e.receiveModeDesc,			");
		query.append("		a.recvAccNumber,			");
		query.append("		a.recvAccType,				");
		query.append("		a.recvBankName,				");//20
		query.append("		a.recvBankBranch,			");
		query.append("		b.subStatusCode,			");
		query.append("		a.recvAmount,				");
		query.append("		a.recvCountryCode,			");
		query.append("		a.recvCurrencyCode,			");//25
		query.append("		a.programCode,				");//26
		query.append("		a.groupTransactionId,		");//27
		query.append("		a.recvEmailId,				");//28
		query.append("		a.recvBankState,			");//29
		query.append("		a.recvNearestLogisticCity,	");//30	
		query.append("		b.payAmount,				");//31
		query.append("		b.serviceTaxAmt,			");//32
		query.append("		b.eduCessTaxAmt,			");//33
		query.append("		b.highEduCessTaxAmt,		");//34
		query.append("		a.txnRefNo,					");//35
		query.append("		CONVERT(VARCHAR, a.bookingDate, 106) + '@' + CONVERT(VARCHAR(5), a.bookingDate, 114),	");//36		// dd MMM yyyy@HH:mm
		query.append("		CONVERT(VARCHAR, b.updatedDate, 106) + '@' + CONVERT(VARCHAR(5), b.updatedDate, 114),	");//37		// dd MMM yyyy@HH:mm
		query.append("		a.groupTxnFee + a.custTxnFee fee		");//38
		query.append(" FROM								");
		query.append("		Transactions a,				");
		query.append("		TransactionStatusDetails b,	");
		query.append("		Status c,					");
		query.append("		GroupCountryCurrencySendModeProgram d,	");
		query.append("		ReceiveMode e				");
		query.append(" WHERE							");
		query.append("		a.rgtn	= b.rgtn			");
		query.append(" AND	b.statusCode = c.statusCode	");
		query.append(" AND	a.sendModeCode = d.sendModeCode		");
		query.append(" AND	a.sendCountryCode = d.countryCode	");
		query.append(" AND	a.sendCurrencyCode = d.currencyCode	");	
		query.append(" AND	a.programCode = d.programCode		");
		query.append(" AND	a.sendGroupId = d.groupId			");
		query.append(" AND	a.receiveModeCode = e.receiveModeCode	");
		query.append(" AND	b.recordStatus = 'A'		");
		query.append(" AND	a.sendGroupId = ?			");
		query.append(" AND  a.rgtn = ?					");		

		params.add(groupId);
		paramTypes.add(0);
		params.add(rgtn);
		paramTypes.add(0);
		
		if(!(loginId.equals("")))
		{
			query.append(" AND	a.sendLoginId = ?			");
			
			params.add(loginId);
			paramTypes.add(0);
		}

		try
		{
			//Logger.log("getTransactionDtl"+query + " \n  params : " + params, "TransactionQuery.java", "TransactionQuery", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionDtl", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getTransactionList(String groupId, String loginId, String rgtn, String receiver, String status, String fromDate, String toDate, String userId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		query.append(" SELECT							");					
		query.append("		a.rgtn,	 					");// 0   
		query.append("		b.statusCode, 				");// 1   
		query.append("		c.description, 				");// 2   
		query.append("		c.userDescription,			");// 3   
		query.append("		CONVERT(VARCHAR, a.bookingDate, 100),	");	// 4   
		query.append("		a.sendCountryCode,			");// 5   
		query.append("		a.sendCurrencyCode,			");// 6   
		query.append("		a.sendAmount,				");// 7   
		query.append("		a.sendModeCode,				");// 8   
		query.append("		d.programName,				");// 9   
		query.append("		a.recvNickName,				");// 10  
		query.append("		a.recvFirstName,			");// 11  
		query.append("		a.recvMiddleName,			");// 12  
		query.append("		a.recvLastName,				");// 13  
		query.append("		e.userId,					");// 14  
		query.append("		e.firstName,				");// 15  
		query.append("		e.lastName,					");// 16  
		query.append("		a.recvEmailId,				");// 17 
		query.append("		a.recvCountryCode,			");// 18
		query.append("		f.country,					");// 19
		query.append("		a.recvCurrencyCode,			");// 20
		query.append("		a.recvAmount,				");// 21
		query.append("		a.receiveModeCode,			");// 22
		query.append("		c.userDescription,			");// 23
		query.append("		b.payAmount,				");// 24
		query.append("		a.txnRefNo,					");// 25
		query.append("		a.programCode				");// 26
		query.append(" FROM								");
		query.append("		Transactions a,				");  
		query.append("		TransactionStatusDetails b,	");  
		query.append("		Status c,					");  
		query.append("		GroupCountryCurrencySendModeProgram d,	");  
		query.append("		Sender e,					");
		query.append("		Country f					"); 
		query.append(" WHERE							");			
		query.append("		a.rgtn	= b.rgtn			");			
		query.append(" AND	b.statusCode = c.statusCode	");			
		query.append(" AND	a.sendModeCode = d.sendModeCode		");	
		query.append(" AND	a.sendCountryCode = d.countryCode	");
		query.append(" AND	a.sendCurrencyCode = d.currencyCode	");	
		query.append(" AND	a.programCode = d.programCode		");
		query.append(" AND	a.sendGroupId = d.groupId			");
																	
		query.append(" AND	a.sendGroupId = e.groupId	");			
		query.append(" AND	a.sendUserId = e.userId		");				
		query.append(" AND	a.sendLoginId = e.loginId	");	
		query.append(" AND	a.recvCountryCode = f.countryCode	");	
																	
		query.append(" AND	b.recordStatus = 'A'		");			
		query.append(" AND	a.sendGroupId = ?			");			
		query.append(" AND	a.sendLoginId = ?			");			
																	
		params.add(groupId);										
		paramTypes.add(0);											
		params.add(loginId);										
		paramTypes.add(0);											
																	
		if (!rgtn.equals(""))										
		{															
			query.append(" AND	a.rgtn = ?			");				
			params.add(rgtn);										
			paramTypes.add(0);										
		}
		
		if (!receiver.equals(""))
		{
			query.append(" AND	a.recvNickName = ?			");
			params.add(receiver);
			paramTypes.add(0);
		}

		if (!status.equals(""))
		{
			query.append(" AND b.statusCode = ?			");
			params.add(status);
			paramTypes.add(0);
		}

		if (!fromDate.equals("") && !toDate.equals(""))
		{
			query.append(" AND a.bookingDate BETWEEN ? AND ? ");
			params.add(fromDate+" 00:00:00");
			paramTypes.add(0);
			params.add(toDate+" 23:59:59");
			paramTypes.add(0);
		}
		
		query.append(" AND e.userId = ?					");
		params.add(userId);
		paramTypes.add(0);

		query.append(" ORDER BY a.bookingDate DESC		");

		try
		{
			//Logger.log("getTransactionList"+query + " \n  params : " + params, "TransactionQuery.java", "TransactionQuery", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionList", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getTransactionACHDetails(String rgtn, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();	

		query.append(" SELECT						");		             
		query.append("		a.rgtn,					"); //0              
		query.append("		a.achAccId,				");                  
		query.append("		a.accountHolder,		");                  
		query.append("		a.bankName,				"); //3              
		query.append("		'*****' + substring(a.routingNumber,LEN(a.routingNumber) -3 ,4) routingNumber,		");                 
		//query.append("		LEFT(REPLICATE('*', LEN(substring(a.accountNo,0 ,LEN(a.accountNo)-3))), LEN(substring(a.accountNo,0 ,LEN(a.accountNo)-3)))+substring(a.accountNo,LEN(a.accountNo) -3 ,5) accountNo, 				");//5               
		query.append("		a.accountNo, 			");//5  
		query.append("		a.accountType,			");                  
		query.append("		a.isAccountVerified,	");                  
		query.append("		a.referenceNumber		"); //8                 
		query.append("	FROM						"); 			
		query.append("		TxnAchDtls a			");
		query.append("	WHERE						"); 
		query.append("		a.rgtn	= ?				"); 

		params.add(rgtn);
		paramTypes.add(0);

		try
		{
			//Logger.log("getTransactionACHDetails"+query + " \n  params : " + params, "Transactions.java", "Transactions", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionACHDetails", "Transactions.java", "Transactions", t, Logger.CRITICAL);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getSenderTransactionDetails(String groupId, String userId, String loginId, String roleId, String sendCountryCode, String sendCurrencyCode, String recvCountryCode, String recvCurrencyCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();	

		query.append(" SELECT						");		  
		query.append("		a.pendingAmt,			");//0		
		query.append("		a.pendingTxns,			");//1		
		query.append("		a.txnAmtAnnualLimit,	");//2
		query.append("		a.annualTxnNoLimit		");//3
		query.append("	FROM						"); 			
		query.append("		SenderTransactionDetails a ");
		query.append("	WHERE						"); 
		query.append("			a.groupId			= ?		"); 
		query.append("	AND		a.userId			= ?		"); 
		query.append("	AND		a.loginId			= ?		"); 
		query.append("	AND		a.roleId			= ?		"); 
		query.append("	AND		a.sendCountryCode	= ?		"); 
		query.append("	AND		a.sendCurrencyCode	= ?		"); 
		query.append("	AND		a.recvCountryCode	= ?		"); 
		query.append("	AND		a.recvCurrencyCode	= ?		"); 

		params.add(groupId);
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);
		params.add(loginId);
		paramTypes.add(0);
		params.add(roleId);
		paramTypes.add(0);
		params.add(sendCountryCode);
		paramTypes.add(0);
		params.add(sendCurrencyCode);
		paramTypes.add(0);
		params.add(recvCountryCode);
		paramTypes.add(0);
		params.add(recvCurrencyCode);
		paramTypes.add(0);

		try
		{
			//Logger.log("getSenderTransactionDetails"+query + " \n  params : " + params, "Transactions.java", "Transactions", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getSenderTransactionDetails", "Transactions.java", "Transactions", t, Logger.CRITICAL);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getTransactionDetailsList(String groupId, String loginId, String rgtn, String receiver, String status, String fromDate, String toDate)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		query.append(" SELECT							");
		query.append("		a.rgtn,	 					");//0
		query.append("		b.statusCode, 				");//1
		query.append("		c.description, 				");//2
		query.append("		c.userDescription,			");//3
		query.append("		CONVERT(VARCHAR, a.bookingDate, 106),	");//4
		query.append("		a.sendCountryCode,			");// 5  
		query.append("		a.sendCurrencyCode,			");// 6  
		query.append("		a.sendAmount,				");// 7  
		query.append("		a.sendModeCode,				");// 8  
		query.append("		d.sendModeDesc,				");// 9  
		query.append("		a.recvNickName,				");// 10 
		query.append("		a.recvFirstName,			");// 11 
		query.append("		a.recvMiddleName,			");// 12 
		query.append("		a.recvLastName,				");// 13 
		query.append("		a.recvAddress,				");// 14 
		query.append("		a.recvMobileNo,				");// 15 
		query.append("		a.receiveModeCode,			");// 16 
		query.append("		e.receiveModeDesc,			");// 17 
		query.append("		a.recvAccNumber,			");// 18 
		query.append("		a.recvAccType,				");// 19 
		query.append("		a.recvBankName,				");// 20 
		query.append("		a.recvBankBranch,			");// 21 
		query.append("		b.subStatusCode,			");// 22 
		query.append("		a.recvAmount,				");// 23 
		query.append("		a.recvCountryCode,			");// 24 
		query.append("		a.recvCurrencyCode,			");// 25 
		query.append("		a.txnRefNo,					");// 26
		query.append("		b.payAmount					");// 27
		query.append(" FROM								");
		query.append("		Transactions a,				");
		query.append("		TransactionStatusDetails b,	");
		query.append("		Status c,					");
		query.append("		SendMode d,					");
		query.append("		ReceiveMode e				");
		query.append(" WHERE							");
		query.append("		a.rgtn	= b.rgtn			");
		query.append(" AND	b.statusCode = c.statusCode	");
		query.append(" AND	a.sendModeCode = d.sendModeCode	        ");
		query.append(" AND	a.receiveModeCode = e.receiveModeCode	");
		query.append(" AND	b.recordStatus = 'A'		");
		query.append(" AND	a.sendGroupId = ?			");
		query.append(" AND	a.sendLoginId = ?			");
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(loginId);
		paramTypes.add(0);

		if (!rgtn.equals(""))
		{
			query.append(" AND	a.rgtn = ?			 ");
			params.add(rgtn);
			paramTypes.add(0);
		}
		
		if (!receiver.equals(""))
		{
			query.append(" AND	a.recvNickName = ?	 ");
			params.add(receiver);
			paramTypes.add(0);
		}

		if (!status.equals(""))
		{
			query.append(" AND b.statusCode = ?	     ");
			params.add(status);
			paramTypes.add(0);
		}

		if (!fromDate.equals("") && !toDate.equals(""))
		{
			query.append(" AND a.bookingDate BETWEEN ? AND ? ");
			params.add(fromDate+" 00:00:00");
			paramTypes.add(0);
			params.add(toDate+" 23:59:59");
			paramTypes.add(0);
		}

		query.append(" ORDER BY a.bookingDate DESC   ");


		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionDetailsList", "statusTracker.java", "statusTracker", t, Logger.CRITICAL);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}	
	
	public ArrayList getTransactionWIREDetails(String rgtn, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();	

		query.append(" SELECT						");		             
		query.append("		a.rgtn,					"); //0              
		query.append("		a.bankName,				");                  
		query.append("		a.bankBranch			");                  
		query.append("	FROM						"); 			
		query.append("		TxnWireDtls a			");
		query.append("	WHERE						"); 
		query.append("		a.rgtn	= ?				"); 

		params.add(rgtn);
		paramTypes.add(0);

		try
		{
			//Logger.log("getTransactionWireDetails"+query + " \n  params : " + params, "Transactions.java", "Transactions", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionWireDetails", "Transactions.java", "Transactions", t, Logger.CRITICAL);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}

	public ArrayList getTransactionIBTRDetails(String rgtn, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();	

		query.append(" SELECT						");		             
		query.append("		a.rgtn,					"); //0              
		query.append("		a.bankName,				");                  
		query.append("		a.bankBranch,			");                  
		query.append("		a.accountNo,			");                  
		query.append("		a.traceNo,				");
		query.append("		a.swiftCode,			");	
		query.append("		a.bsbCode				");
		query.append("	FROM						"); 			
		query.append("		TxnIbtrDtls a			");
		query.append("	WHERE						"); 
		query.append("		a.rgtn	= ?				"); 

		params.add(rgtn);
		paramTypes.add(0);

		try
		{
			//Logger.log("getTransactionIBTRDetails"+query + " \n  params : " + params, "Transactions.java", "Transactions", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionIBTRDetails", "Transactions.java", "Transactions", t, Logger.CRITICAL);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getTransactionCIPDetails(String rgtn, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();	

		query.append(" SELECT						");		             
		query.append("		a.rgtn,					"); //0              
		query.append("		a.bankName,				");                  
		query.append("		a.bankBranch,			");                  
		query.append("		a.accountNo,			");                  
		query.append("		a.traceNo,				");
		query.append("		a.swiftCode,			");	
		query.append("		a.bsbCode				");
		query.append("	FROM						"); 			
		query.append("		TxnCipDtls a			");
		query.append("	WHERE						"); 
		query.append("		a.rgtn	= ?				"); 

		params.add(rgtn);
		paramTypes.add(0);

		try
		{
			//Logger.log("getTransactionCIPDetails"+query + " \n  params : " + params, "Transactions.java", "Transactions", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionCIPDetails", "Transactions.java", "Transactions", t, Logger.CRITICAL);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public int getDownloadFileId(ArrayList txnData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		int intResult 					= -1;	

		query.append(" INSERT INTO DownloadFileParam	");  
		query.append("		(groupId,					"); 
		query.append("		queryType,					"); 
		query.append("		query,						"); 
		query.append("		params,						"); 
		query.append("		paramTypes,					"); 
		query.append("		noofRec,					"); 
		query.append("		createdBy,					"); 
		query.append("		createdDate)				"); 
		query.append(" VALUES (							"); 
		query.append(" 		? ,	 "); 
		query.append(" 		? ,	 "); 
		query.append(" 		? ,	 "); 
		query.append(" 		? ,	 "); 
		query.append(" 		? ,	 "); 
		query.append(" 		? ,	 "); 
		query.append(" 		? ,	 "); 
		query.append(" 		GETDATE())	 "); 

		params.add((String)txnData.get(1));
		paramTypes.add(0);
		params.add((String)txnData.get(2));
		paramTypes.add(0);
		params.add((String)txnData.get(3));
		paramTypes.add(0);
		params.add((String)txnData.get(4));
		paramTypes.add(0);
		params.add((String)txnData.get(5));
		paramTypes.add(0);
		params.add((String)txnData.get(6));
		paramTypes.add(0);
		params.add((String)txnData.get(0));
		paramTypes.add(0);

		try
		{
			//Logger.log("getDownloadFileId query : " + query +  "  \n params:  " + params, "Disbursement.java", "Disbursement", null, Logger.INFO);
			intResult = repository.retrieveIdentity(query, params, paramTypes,(String)txnData.get(1));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getDownloadFileId", "Disbursement.java", "Disbursement", t, Logger.CRITICAL);
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}	

		return intResult;
	}
	
	public ArrayList getDownloadFilesList(ArrayList fileInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		

		query.append(" SELECT									");
		query.append("		a.srNo,								");
		query.append("		a.queryType,						");
		query.append("		a.query,							");
		query.append("		a.params,							");
		query.append("		a.paramTypes,						");
		query.append("		a.noofRec,							");
		query.append("		a.createdBy,						");
		query.append("		CONVERT(VARCHAR, a.createdDate, 106)");
		query.append(" FROM										");
		query.append(" 		DownloadFileParam a					");
		query.append(" WHERE 									");
		query.append("		a.groupId		= ?					");

		params.add((String)fileInfo.get(0));
		paramTypes.add(0);


		if(!((String)fileInfo.get(1)).equals(""))
		{
			query.append(" AND	a.srNo	= ?				      ");

			params.add((String)fileInfo.get(1));
			paramTypes.add(0);
		}

		if(!((String)fileInfo.get(2)).equals(""))
		{
			query.append(" AND	a.createdBy	= ?				 ");

			params.add(((String)fileInfo.get(2)).toUpperCase());
			paramTypes.add(0);
		}
		
		if(!((String)fileInfo.get(3)).equals("")  && !(((String)fileInfo.get(4)).equals("")))
		{
			//query.append(" AND	a.createdDate	between CONVERT(datetime, ? + ' 00:00',113) and CONVERT(VARCHAR, ? + ' 23:59',113)	 ");				
			query.append(" AND	a.createdDate	between CONVERT(datetime, ? + ' 00:00',104) and CONVERT(datetime, ? + ' 23:59',104)	 ");	
			
			params.add((String)fileInfo.get(3));
			paramTypes.add(0);
			params.add((String)fileInfo.get(4));
			paramTypes.add(0);
		}

		query.append(" ORDER BY	a.createdDate DESC				");

		try
		{
			//Logger.log("getDownloadFilesList query : "+query + " \n params : " +params , "Bank.java", "Bank", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)fileInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getDownloadFilesList", "Bank.java", "Bank", t, Logger.CRITICAL);
		}

		return result;
	}
	
	public ArrayList getTransactionStatusHistoryDetails(String rgtn, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();	
		
		query.append(" SELECT									");		
		query.append("		a.rgtn, 							"); //0 
		query.append("		a.recordStatus, 					");     
		query.append("		a.statusCode, 						");     
		query.append("		b.description, 						"); 	
		query.append("		b.userDescription, 					");     
		query.append("		a.subStatusCode,					");     
		query.append("		a.statusRemarks, 					");		    
		query.append("		a.updatedBy, 						");
		query.append("		a.updatedDate, 						");     
		query.append("		a.authorizedBy, 					");     
		query.append("		a.authorizedDate,					"); 	
		query.append("		a.triggerDate 						");     
		query.append("	FROM 									");     
		query.append("		TransactionStatusDetailsHistory a, 	");		  
		query.append("		Status b							"); 
		query.append("	WHERE 									");     
		query.append("		a.statusCode	= b.statusCode 		");     
		query.append("	AND	a.rgtn			=  ? 				"); 	
		query.append("	ORDER BY a.triggerDate DESC				");     

		params.add(rgtn);
		paramTypes.add(0);

		try
		{
			//Logger.log("getTransactionStatusHistoryDetails : "+query + " \n  params : " + params, "Transactions.java", "Transactions", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionStatusHistoryDetails", "Transactions.java", "Transactions", t, Logger.CRITICAL);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getIBTRTraceNo(String rgtn, String groupId)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();

		try
		{
			selectQry.append("  SELECT			");
			selectQry.append("		traceNo		"); //0
			selectQry.append("  FROM			");
			selectQry.append("		TxnIbtrDtls	");
			selectQry.append("  WHERE			");
			selectQry.append("     rgtn	= ?		");

			params.add(rgtn);
			paramTypes.add(0);

			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
			}
			catch (Throwable t)
			{
				Logger.log("Error in getIBTRTraceNo() ", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL);
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in getIBTRTraceNo() ", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL);
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}

		return result;
	}
	
	public ArrayList getCIPTraceNo(String rgtn, String groupId)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();

		try
		{
			selectQry.append("  SELECT			");
			selectQry.append("		traceNo		"); //0
			selectQry.append("  FROM			");
			selectQry.append("		TxnCipDtls	");
			selectQry.append("  WHERE			");
			selectQry.append("     rgtn	= ?		");

			params.add(rgtn);
			paramTypes.add(0);

			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
			}
			catch (Throwable t)
			{
				Logger.log("Error in getCIPTraceNo() ", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL);
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in getCIPTraceNo() ", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL);
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}

		return result;
	}
	
	public ArrayList getTraceNo(String rgtn, String groupId)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();

		try
		{
			selectQry.append("  SELECT					");
			selectQry.append("     t.traceNo			"); 
			selectQry.append("  FROM					");
			selectQry.append("		TxnIbtrDtls t		");
			selectQry.append("  WHERE					");
			selectQry.append("     t.rgtn=?				");
			params.add(rgtn);
			paramTypes.add(0);


			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
			}
			catch (Throwable t)
			{
				Logger.log("Error in getTraceNo() ", "statusTrackerDtl.jsp", "getTraceNo", t, Logger.CRITICAL);
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in getTraceNo() ", "statusTrackerDtl.jsp", "getTraceNo", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			selectQry  = null;
		}

		return result;
	}
	
	public int updateCustomerTraceNo(ArrayList traceData)
	{
		StringBuffer insQry = new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		int result 						= -1;
		try
		{
			insQry.append("	Update TxnIbtrDtls           ");
			insQry.append(" set traceNo= ? where rgtn=? ");
			
			params.add((String)traceData.get(0));
			paramTypes.add(0);
			params.add((String)traceData.get(1));
			paramTypes.add(0);
			
			try
			{
				result = repository.executeQuery(insQry, params, paramTypes, (String)traceData.get(2));
			}
			catch(Throwable t)
			{
				Logger.log("Error in addCustomerTraceNo() in inner catch ", "statusTrackerDtl.jsp", "addCustomerTraceNo", t, Logger.CRITICAL);
			}
		}	
		catch(Throwable  t)
		{
			Logger.log("Error in addCustomerTraceNo() in inner catch ", "statusTrackerDtl.jsp", "addCustomerTraceNo", t, Logger.CRITICAL);
		}
		finally
		{
			params         = null;
			paramTypes     = null;
			insQry         = null;
		}
		
		return result;
	}
	
	public int updateCustomerCIPTraceNo(ArrayList traceData)
	{
		StringBuffer insQry = new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		int result 						= -1;
		try
		{
			insQry.append("	Update TxnCipDtls           ");
			insQry.append(" set traceNo= ? where rgtn=? ");
			
			params.add((String)traceData.get(0));
			paramTypes.add(0);
			params.add((String)traceData.get(1));
			paramTypes.add(0);
			
			try
			{
				result = repository.executeQuery(insQry, params, paramTypes, (String)traceData.get(2));
			}
			catch(Throwable t)
			{
				Logger.log("Error in updateCustomerCIPTraceNo() in inner catch ", "statusTrackerDtl.jsp", "addCustomerTraceNo", t, Logger.CRITICAL);
			}
		}	
		catch(Throwable  t)
		{
			Logger.log("Error in updateCustomerCIPTraceNo() in inner catch ", "statusTrackerDtl.jsp", "addCustomerTraceNo", t, Logger.CRITICAL);
		}
		finally
		{
			params         = null;
			paramTypes     = null;
			insQry         = null;
		}
		
		return result;
	}
	
	public ArrayList getAlertTxnData(String groupId, String loginId, int days)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();

		try
		{
			selectQry.append(" SELECT 						");
			selectQry.append(" 		a.rgtn, 				");
			selectQry.append(" 		a.sendModeCode, 		");
			selectQry.append(" 		a.bookingDate, 			");
			selectQry.append(" 		a.sendamount, 			");
			selectQry.append(" 		b.Statuscode,			");
			selectQry.append(" 		a.recvNickName, 		");
			selectQry.append(" 		a.recvFirstName, 		");
			selectQry.append(" 		a.recvLastName, 		");
			selectQry.append(" 		a.txnRefNo 				");
			selectQry.append(" FROM 						");
			selectQry.append(" 		Transactions a, 		");
			selectQry.append(" 		TransactionStatusDetails b 	");
			selectQry.append(" WHERE							");	
			selectQry.append(" 		a.rgtn = b.rgtn 			");
			selectQry.append(" AND	a.sendModecode in ('IBTR','WIRE','CIP')	");
			selectQry.append(" AND	b.statusCode	= '101'				");		
			selectQry.append(" AND	b.recordStatus	= 'A'				");		
			selectQry.append(" AND	a.sendGroupId	= ?					");
			selectQry.append(" AND	a.sendLoginId	= ?					");
			selectQry.append(" AND	a.bookingDate	<= GETDATE () - ?	");
			
			params.add(groupId);
			paramTypes.add(0);
			params.add(loginId);
			paramTypes.add(0);
			params.add(days);
			paramTypes.add(1);

			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch (Throwable t)
			{
				Logger.log("Error in getAlertTxnData() ", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getAlertTxnData() ", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			selectQry  = null;
		}

		return result;
	}
	
	public ArrayList getTxnAmtCollectionStatusDetails(String groupId, String rgtn,String status,String dateFrom,String dateTo, String sendCountryCode, String sendCurrencyCode)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result                = new ArrayList();
	
		try
		{
			selectQry.append("  SELECT									");	
			selectQry.append("		a.rgtn,                      		"); 
			selectQry.append("		a.amount,							"); 
			selectQry.append("		a.status,							"); 
			selectQry.append("		a.createdBy,						"); 
			selectQry.append("		CONVERT(VARCHAR, a.createdDate, 106) + '@' + CONVERT(VARCHAR(5), a.createdDate, 114),       "); 
			selectQry.append("		a.authorizedBy,						"); 
			selectQry.append("		CONVERT(VARCHAR, a.authorizedDate, 106) + '@' + CONVERT(VARCHAR(5), a.authorizedDate, 114), "); 
			selectQry.append("		CONVERT(VARCHAR, a.processDate, 106) + '@' + CONVERT(VARCHAR(5), a.processDate, 114),	    "); 
			selectQry.append("		b.sendAmount,	               		");
			selectQry.append("		CONVERT(VARCHAR, b.bookingDate, 106) + '@' + CONVERT(VARCHAR(5), b.bookingDate, 114),		"); //9
			selectQry.append("		b.sendCountryCode,					"); //10
			selectQry.append("		b.sendCurrencyCode,					"); //11
			selectQry.append("		c.country,							"); //12
			selectQry.append("		b.recvCountryCode,					"); //13
			selectQry.append("		b.recvCurrencyCode,					"); //14
			selectQry.append("		b.txnRefNo,							"); //15
			selectQry.append("		d.firstName,						"); //16
			selectQry.append("		d.lastName,							"); //17
			selectQry.append("		b.recvFirstName,					"); //18
			selectQry.append("		b.recvLastName,						"); //19
			selectQry.append(" CASE				   						");
			selectQry.append("		WHEN b.sendModeCode='CIP' THEN e.bankName	");
			selectQry.append("		WHEN b.sendModeCode='IBTR' THEN f.bankName	");
			selectQry.append("		WHEN b.sendModeCode='WIRE' THEN g.bankName	");
			selectQry.append(" END 'bankName',				   			");	//20
			selectQry.append(" CASE										");
			selectQry.append("		WHEN b.sendModeCode='CIP' THEN e.accountNo		");
			selectQry.append("		WHEN b.sendModeCode='IBTR' THEN f.accountNo		");
			selectQry.append("		WHEN b.sendModeCode='WIRE' THEN g.bankBranch	");
			selectQry.append(" END 'accountNo',							");	//21
			selectQry.append(" CASE										");
			selectQry.append("		WHEN b.sendModeCode='CIP' THEN e.traceNo	");
			selectQry.append("		WHEN b.sendModeCode='IBTR' THEN f.traceNo	");
			selectQry.append("		WHEN b.sendModeCode='WIRE' THEN ''	");
			selectQry.append(" END 'traceNo',							");	//22
			selectQry.append(" 		refNo								");	//23
			selectQry.append(" FROM TxnAmtCollectionStatusDetails a,	");
			selectQry.append("		Transactions b						");	
			selectQry.append("			LEFT JOIN TxnCipDtls e ON b.rgtn = e.rgtn   "); 
			selectQry.append("			LEFT JOIN TxnIbtrDtls f ON b.rgtn = f.rgtn  "); 
			selectQry.append("			LEFT JOIN TxnWireDtls g ON b.rgtn = g.rgtn, ");	
			selectQry.append("		Country c,							");
			selectQry.append("		Sender d							");
			selectQry.append(" WHERE									");	
			selectQry.append("		a.rgtn = b.rgtn						");	
			selectQry.append(" AND  b.sendCountryCode = c.countryCode	");	
			selectQry.append(" AND	b.sendGroupId = ?					");
			selectQry.append(" AND	b.sendGroupId = d.groupId			");
			selectQry.append(" AND	b.sendUserId = d.userId				");
			selectQry.append(" AND	b.sendLoginId = d.loginId			");
			
			params.add(groupId); 
			paramTypes.add(0);		
			
			if(!sendCountryCode.equals(""))
			{	
				if(sendCountryCode.equals("Eurozone"))
				{
					String euroCountries = EnvProperties.getValue("EURO_COUNTRIES") == null ? "EU" : EnvProperties.getValue("EURO_COUNTRIES");
					selectQry.append(" AND	b.sendCountryCode IN ('EU','DE','" + euroCountries.replaceAll("," ,"','") + "')	"); 
				}
				else
				{
					selectQry.append(" AND	b.sendCountryCode	= ?			"); 
					params.add(sendCountryCode);
					paramTypes.add(0);
				}		
			}
			
			if(!sendCurrencyCode.equals(""))
			{
				selectQry.append("	AND	b.sendCurrencyCode = ?			");
				params.add(sendCurrencyCode); 
				paramTypes.add(0);		
			}
			
			if(!rgtn.equals(""))
			{
				if(sendCountryCode.equals("SG"))
				{
					selectQry.append("	AND	b.txnRefNo LIKE ?				");
					params.add(rgtn + "%"); 
					paramTypes.add(0);	
				}
				else
				{
					selectQry.append("	AND	b.txnRefNo = ?					");
					params.add(rgtn); 
					paramTypes.add(0);	
				}
				
			}
	
			if(!status.equals(""))
			{
				selectQry.append("	AND	a.status in ('" + status + "')	");
			}
	
			if((!dateFrom.equals("")) && (!dateTo.equals("")))
			{
				selectQry.append("	AND a.createdDate BETWEEN CONVERT(datetime, ? + ' 00:00',104) and CONVERT(datetime, ? + ' 23:59',104) ");
				
				params.add(dateFrom); 
				paramTypes.add(0);	
				params.add(dateTo); 
				paramTypes.add(0);	
			}
			
			selectQry.append(" ORDER BY a.createdDate DESC	 			");
			
			try
			{
				//Logger.log("getTxnAmtCollectionStatusDetails"+selectQry + " \n  params : " + params, "TransactionQueries.java", "TransactionQueries", null, Logger.INFO);
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch (Throwable t)
			{
				Logger.log("Error in getTxnAmtCollectionStatusDetails()","TransactionQueries.java","TransactionQueries", t, Logger.CRITICAL);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTxnAmtCollectionStatusDetails()","TransactionQueries.java","TransactionQueries", t, Logger.CRITICAL);
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}
	
		return result;
	}
	
	public int updateTxnCollStatus(ArrayList statusData)
	{      
		ArrayList queries	            = new ArrayList();
		ArrayList<Object> params		= new ArrayList();
		ArrayList<Integer> paramTypes	= new ArrayList();		
		StringBuffer query				= new StringBuffer();
		int result 						= -1;	
		ArrayList<ArrayList<Object>> paramsList       = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList  = new ArrayList<ArrayList<Integer>>();

		String groupId = "";
		if(statusData.size() > 0)
		{
			int index = statusData.size()-1;
			groupId = (String)statusData.get(index);
		}
		
		for(int x=1; x < statusData.size()-1; x = x+3)
		{				   
			query		= new StringBuffer();
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			if(((String)statusData.get(x+2)).equals("A"))
			{
				query.append(" UPDATE	TxnAmtCollectionStatusDetails SET		");
				query.append("			status	= ?,							");
				query.append("			authorizedBy	= ?,					");
				query.append("			authorizedDate	= GETDATE()				");
				query.append(" WHERE	rgtn	= ?								");
				
				params.add((String)statusData.get(x+1));
				paramTypes.add(0);	
				params.add((String)statusData.get(0));
				paramTypes.add(0);
				params.add((String)statusData.get(x));
				paramTypes.add(0);				
			}
			else if(((String)statusData.get(x+2)).equals("R"))
			{
				query.append(" DELETE FROM	TxnAmtCollectionStatusDetails		");
				query.append(" WHERE rgtn	= ?									");

				params.add((String)statusData.get(x));
				paramTypes.add(0);
			}

			queries.add(query.toString());
			paramsList.add(params);
			paramTypesList.add(paramTypes); 
		}

		try 
		{
			//Logger.log("statusData>>"+statusData.toString()+"updateTxnCollStatus : "+queries.toString()+"\nparamsList:"+paramsList.toString(), "getTxnAmtCollectionStatusDetailsAction.java", "groupTxnAmtCollStatusAction", null, Logger.INFO);
			if(queries!=null && queries.size() > 0)
				result = repository.executeBatch(queries, paramsList, paramTypesList, groupId);
			
		}
		catch (Throwable t) 
		{
			Logger.log("Error in updateTxnCollStatus", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL);
			result = -1;
		}
		finally
		{
			params         = null;
			paramTypes     = null;
			query          = null;
		}
		
		return result;
	}	

	
	public ArrayList getRiskStatusComments(String rgtn, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	
		
		query.append(" SELECT									    ");
		query.append(" 		a.comments,							    ");
		query.append(" 		a.recordStatus,						    ");
		query.append(" 		a.updatedDate,						    ");
		query.append(" 		a.statusCode,							");
		query.append(" 		a.updatedBy,							");
		query.append(" 		a.rgtn,								    ");
		query.append(" 		b.txnRefNo								");
		query.append(" FROM 									    ");
		query.append(" 		TransactionRiskDecision	a,				");
		query.append(" 		Transactions b							");
		query.append(" WHERE 									    ");
		query.append(" 		b.sendGroupId = a.groupId				");
		query.append(" AND  b.sendUserId = a.userId					");
		query.append(" AND  b.sendLoginId = a.loginId				");
		query.append(" AND  b.rgtn = a.rgtn							");
		query.append(" AND	userId		=	?			 		    ");
		query.append(" ORDER BY										");
		query.append("		updatedDate	DESC						");
		
		params.add(rgtn.substring(0, 10));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRiskStatusComments", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public int updateTxnAmtCollectionStatus(ArrayList txnData)
	{
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer insQry		                     = new StringBuffer();
		int dataArrayStart							 = 2;
		int insertResult		                     = -1;		

		try
		{
			for(int x=dataArrayStart; x < txnData.size(); x = x+4)
			{
				insQry		= new StringBuffer();

				insQry.append(" INSERT INTO  TxnAmtCollectionStatusDetails ( ");
				insQry.append("		rgtn,					");		
				insQry.append("		amount,					");		
				insQry.append("		status,					");		
				insQry.append("		createdBy,				");	
				insQry.append("		createdDate,			");
				insQry.append("		refNo)					");
				insQry.append("	VALUES	(					");
				insQry.append("	?,			"); 
				insQry.append("	?,			"); 
				insQry.append("	?,			"); 
				insQry.append("	?,			");
				insQry.append("	GETDATE(),  ");
				insQry.append("	?)			");

				quries.add(insQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
					
				params.add((String)txnData.get(x));
				paramTypes.add(0);
				params.add((String)txnData.get(x+1));
				paramTypes.add(0);
				params.add((String)txnData.get(x+2));
				paramTypes.add(0);
				params.add((String)txnData.get(0));
				paramTypes.add(0);
				params.add((String)txnData.get(x+3));
				paramTypes.add(0);
					
				paramsList.add(params);
				paramTypesList.add(paramTypes);
			}	

			try 
			{
				//Logger.log("TransactionReconciliation Maker Final Queries : "+ quries +  "  \n  paramsList : "  + paramsList , "TransactionQueries.java", "TransactionQueries", null, Logger.INFO);
				
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)txnData.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateTxnAmtCollectionStatus", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL);
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateTxnAmtCollectionStatus", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL);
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
	
	public int getProcessedTransactionCount(String groupId, String loginId, Integer statusCodeFrom, Integer statusCodeTo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
		int count						= 0;

		query.append(" SELECT				");
		query.append("		COUNT(a.rgtn)	");
		query.append(" FROM					");
		query.append("		Transactions a,	");
		query.append("		TransactionStatusDetails b	");
		query.append(" WHERE				");
		query.append(" 		a.rgtn = b.rgtn 	");
		query.append(" AND	a.sendGroupId = ?	");
		query.append(" AND	a.sendLoginId = ?	");
		query.append(" AND	b.statusCode BETWEEN ? AND ?	");
		query.append(" AND	b.recordStatus = 'A'			");

		params.add(groupId);
		paramTypes.add(0);
		params.add(loginId);
		paramTypes.add(0);
		params.add(statusCodeFrom);
		paramTypes.add(1);
		params.add(statusCodeTo);
		paramTypes.add(1);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			
			if(result != null && result.size() > 0)
			{		
				String [] temp	= (String [])result.get(0);
				count = Integer.parseInt(""+ temp[0]);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getProcessedTransactionCount", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL);
			count = 0;
		}
		finally
		{
			result 	   = null;
			query      = null;
			params     = null;
			paramTypes = null;
		}		

		return count;
	}
	
	
	public ArrayList getDisbTraceNoHistory(String rgtn, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	
		
		query.append(" SELECT									    ");
		query.append(" 		serviceProvider,					    ");
		query.append(" 		traceNo,							    ");
		query.append(" 		remark,								    ");
		query.append(" 		createdDate,						    ");
		query.append(" 		createdBy							    ");
		query.append(" FROM 									    ");
		query.append(" 		TransactionDisbursmentDetailsHistory	");
		query.append(" WHERE 									    ");
		query.append(" 		rgtn		=	?			 		    ");
		query.append(" ORDER BY										");
		query.append("		createdDate	DESC						");
		
		params.add(rgtn);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getDisbTraceNoHistory", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public ArrayList getTxnAmtArrivedMakerRecords(ArrayList txnInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		
		
		query.append(" SELECT									");
		query.append(" 		a.rgtn,								");//0
		query.append(" 		a.sendGroupId,						"); 
		query.append(" 		a.sendUserId,						"); 
		query.append(" 		a.sendLoginId,						"); 
		query.append(" 		a.sendRoleId,						"); 
		query.append("		d.firstName,						");//5
		query.append("		d.middleName,						");
		query.append("		d.lastName, 						");
		query.append(" 		a.sendCountryCode,					"); 
		query.append(" 		a.sendCurrencyCode,					"); 
		query.append(" 		a.sendAmount, 						");//10
		query.append(" 		CONVERT(VARCHAR, a.bookingDate, 106) + '@' + CONVERT(VARCHAR(5), a.bookingDate, 114), ");
		query.append(" 		a.recvNickName,						"); 
		query.append(" 		a.recvFirstName,					");
		query.append(" 		a.recvMiddleName,					");
		query.append(" 		a.recvLastName, 					");//15
		query.append(" 		a.recvCountryCode,					");  
		query.append(" 		a.recvCurrencyCode,					"); 
		query.append(" 		a.recvAmount,						"); 
		query.append(" 		a.receiveModeCode,					"); 
		query.append(" 		b.statusCode, 						");//20
		query.append(" 		e.description,	 					");		
		query.append(" 		b.recordStatus,	 					");		
		query.append(" 		b.amtArrived,	 					");		
		query.append(" 		CONVERT(VARCHAR, b.amtArrivedDate, 106) + '@' + CONVERT(VARCHAR(5), b.amtArrivedDate, 114), "); //24		
		query.append(" 		b.amtCalculated,	 				"); //25
		query.append(" 		b.payAmount,	 					");
		query.append(" 		b.conversionRate,	 				");
		query.append(" 		b.groupTxnSpread,	 				");
		query.append(" 		b.rgTxnSpread,	 					"); 
		query.append(" 		b.merchTxnSpread,	 				"); //30
		query.append(" 		b.totalspread,	 					");
		query.append(" 		b.conversionRateApplied,	 		");
		query.append(" 		b.serviceTaxAmt,	 				");
		query.append(" 		b.eduCessTaxAmt,	 				"); 
		query.append(" 		b.highEduCessTaxAmt, 				"); //35
		query.append(" 		a.recvAccNumber,					");
		query.append(" 		CONVERT(VARCHAR, h.dob, 105),		");
		query.append(" 		d.address1,	 						");
		query.append(" 		d.address2,	 						");
		query.append(" 		d.address3,	 						"); //40
		query.append(" 		d.street,	 						");
		query.append(" 		d.city,	 							");
		query.append(" 		d.state,	 						");
		query.append(" 		d.zip,	 							");
		query.append(" 		a.recvAddress,	 					"); //45
		query.append(" 		a.recvCity,							");
		query.append(" 		a.recvState,	 					");
		query.append(" 		a.recvPinCode,	 					");
		query.append(" 		a.txnRefNo,	 						");
		query.append(" CASE				   						");
		query.append("		WHEN a.sendModeCode='CIP' THEN c.bankName	");
		query.append("		WHEN a.sendModeCode='IBTR' THEN f.bankName	");
		query.append("		WHEN a.sendModeCode='WIRE' THEN g.bankName	");
		query.append(" END 'bankName',				   			");	//50
		query.append(" CASE										");
		query.append("		WHEN a.sendModeCode='CIP' THEN c.accountNo	 ");
		query.append("		WHEN a.sendModeCode='IBTR' THEN f.accountNo	 ");
		query.append("		WHEN a.sendModeCode='WIRE' THEN g.bankBranch ");
		query.append(" END 'accountNo',						");	//51
		query.append(" CASE										");
		query.append("		WHEN a.sendModeCode='CIP' THEN c.traceNo	");
		query.append("		WHEN a.sendModeCode='IBTR' THEN f.traceNo	");
		query.append("		WHEN a.sendModeCode='WIRE' THEN ''	");
		query.append(" END 'traceNo',							");	//52
		query.append(" 		a.programCode	 					"); //53
		query.append(" FROM 									");
		query.append(" 		Transactions a						");
		query.append("			LEFT JOIN TxnCipDtls c ON a.rgtn = c.rgtn   "); 
		query.append("			LEFT JOIN TxnIbtrDtls f ON a.rgtn = f.rgtn  "); 
		query.append("			LEFT JOIN TxnWireDtls g ON a.rgtn = g.rgtn, ");	
		query.append(" 		TransactionStatusDetails b, 		");
		query.append(" 		Sender d,							");
		query.append(" 		Status e,							");
		query.append(" 		UserMaster h						");
		query.append(" WHERE 									");
		query.append(" 		a.rgtn = b.rgtn 					");
		query.append(" AND	a.sendGroupId = d.groupId			");
		query.append(" AND	a.sendUserId = d.userId				");
		query.append(" AND	a.sendLoginId  = d.loginId			");
		query.append(" AND  a.sendGroupId = h.groupId			");
		query.append(" AND	a.sendUserId = h.userId				");
		query.append(" AND	a.sendLoginId = h.loginId			");
		query.append(" AND	b.statusCode = e.statusCode			");	
		query.append(" AND	a.rgtn NOT IN						");		
		query.append("	(SELECT rgtn FROM TxnAmtCollectionStatusDetails) ");		

		if(!((String)txnInfo.get(6)).equals("All"))
		{
			query.append(" AND	b.statusCode  = ? 				");
			params.add((String)txnInfo.get(6));
			paramTypes.add(0);
		}
		else
		{
			query.append(" AND (b.statusCode  = 101 OR b.statusCode  = 152 OR b.statusCode  = 301 OR b.statusCode  = 401 OR b.statusCode  = 122)  	");
		}

		if(((String)txnInfo.get(1)).equals("Eurozone"))
		{
			String euroCountries = EnvProperties.getValue("EURO_COUNTRIES") == null ? "EU" : EnvProperties.getValue("EURO_COUNTRIES");
			query.append(" AND	a.sendCountryCode IN ('EU','DE','" + euroCountries.replaceAll("," ,"','") + "')	"); 
		}
		else
		{
			query.append(" AND	a.sendCountryCode	= ?			"); 
			params.add((String)txnInfo.get(1));
			paramTypes.add(0);
		}
		
		query.append(" AND	a.sendGroupId		= ?				");		
		query.append(" AND	a.sendCurrencyCode	= ?				"); 
		query.append(" AND	a.recvCountryCode	= ?				");  
		query.append(" AND	a.recvCurrencyCode	= ?				"); 
		query.append(" AND	a.sendModeCode		= ?				"); 
		query.append(" AND	b.recordStatus		= 'A'			"); 
		query.append(" AND	a.sendRoleId IN						");
		query.append("		(SELECT roleId FROM role_mst		");
		query.append("		WHERE roleType = 'SEND')			");
		
		params.add((String)txnInfo.get(0));
		paramTypes.add(0);
		params.add((String)txnInfo.get(2));
		paramTypes.add(0);
		params.add((String)txnInfo.get(4));
		paramTypes.add(0);
		params.add((String)txnInfo.get(5));
		paramTypes.add(0);
		params.add((String)txnInfo.get(3));
		paramTypes.add(0);

		if((!((String)txnInfo.get(7)).equals("")) && (!((String)txnInfo.get(8)).equals("")))
		{
				query.append("	AND a.bookingDate BETWEEN CONVERT(datetime, ? + ' 00:00',104) and CONVERT(datetime, ? + ' 23:59',104) ");
				
				params.add((String)txnInfo.get(7)); 
				paramTypes.add(0);	
				params.add((String)txnInfo.get(8)); 
				paramTypes.add(0);	
		}

		if(!((String)txnInfo.get(9)).equals(""))
		{
			query.append("	AND a.rgtn = ?		");
				
			params.add((String)txnInfo.get(9)); 
			paramTypes.add(0);	
		}
		
		if(!((String)txnInfo.get(10)).equals(""))
		{
			if(((String)txnInfo.get(1)).equals("SG"))
			{
				query.append("	AND a.txnRefNo LIKE ? ");
				params.add((String)txnInfo.get(10) + "%"); 
				paramTypes.add(0);	
			}
			else
			{
				if(((String)txnInfo.get(11)).equals("Y"))
					query.append("	AND a.sendUserId IN (SELECT i.sendUserId from Transactions i where i.txnRefNo = ?)	");
				else
					query.append("	AND a.txnRefNo = ?	");
				
				params.add((String)txnInfo.get(10)); 
				paramTypes.add(0);	
			}
		}

		query.append(" ORDER BY a.bookingDate DESC, a.rgtn, b.recordStatus");
		
	
		try
		{
			//Logger.log("getManualRecon"+query + " \n params : " +params , "TransactionQueries.java", "TransactionQueries", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)txnInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getManualRecon", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL);
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}

		return result;
	}
	
	public ArrayList getTransactionReportDetails(ArrayList transactionValues)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{	
			selectQry.append(" SELECT							");                                                     
			selectQry.append("	a.rgtn,							");//0                                             
			selectQry.append("	a.sendUserId,					");//1                                                  
			selectQry.append("	a.sendLoginId,					");//2                                                  
			selectQry.append("  a.sendCountryCode,				");//3                                                
			selectQry.append("	a.bookingdate,					");//4
			selectQry.append("	a.sendModeCode,					");//5
			selectQry.append("	a.programCode,					");//6 
			selectQry.append("	a.sendAmount,					");//7
			selectQry.append("	a.receiveModeCode,				");//8
			selectQry.append("	a.recvNickName,					");//9
			selectQry.append("	a.recvFirstName,				");//10
			selectQry.append("	a.recvMiddleName,				");//11
			selectQry.append("	a.recvLastName,					");//12
			selectQry.append("	a.recvEmailId,					");//13
			selectQry.append("	a.recvResPhone,					");//14
			selectQry.append("	a.recvAmount,					");//15
			selectQry.append("	a.recvMobileNo,					");//16
			selectQry.append("	a.recvCity,						");//17
			selectQry.append("	a.recvState,					");//18
			selectQry.append("	a.conversionRate,				");//19
			selectQry.append("	a.groupTxnFee,					");//20
			selectQry.append("	a.custTxnFee,					");//21
			selectQry.append("	a.fircPurpose,					");//22 
			selectQry.append("	b.statusCode,					");//23
			selectQry.append("	c.description,					");//24
			selectQry.append("	a.sendGroupId,					");//25
			
			selectQry.append("	CASE WHEN e.riskScoreDtls IS NOT NULL 									");
			selectQry.append("			THEN (CASE WHEN e.riskScoreDtls LIKE '%\"NEWRECEIVER\":\"1\"%' 	");
			selectQry.append("			THEN '1' WHEN e.riskScoreDtls LIKE '%\"NEWRECEIVER\":\"0\"%' 	");
			selectQry.append("			THEN '0' ELSE 'NA' END) ELSE 'NA' END NewReceiver,				");//26
			
			selectQry.append("	d.marketingRef,					");//27
			selectQry.append("	d.pageReferer,					");//28
			selectQry.append("	f.subStatusCode,				");//29
			selectQry.append("	f.description,					");//30
			selectQry.append("	b.amtArrivedDate,				");//31
			selectQry.append("	b.payDate,						");//32
			selectQry.append("	b.payAmount,					");//33
			selectQry.append("	a.txnRefNo,						");//34	
			selectQry.append("	d.address5,						");//35	
			selectQry.append("	d.firstName,					");//36	
			selectQry.append("	d.middleName,					");//37	
			selectQry.append("	d.lastName,						");//38
			
			selectQry.append("	CASE WHEN e.riskScoreDtls IS NOT NULL 									");
			selectQry.append("			THEN (CASE WHEN e.riskScoreDtls LIKE '%\"NEWCORRIDOR\":\"1\"%' 	");
			selectQry.append("			THEN '1' WHEN e.riskScoreDtls LIKE '%\"NEWCORRIDOR\":\"0\"%' 	");
			selectQry.append("			THEN '0' ELSE 'NA' END) ELSE 'NA' END NewCorridor				");//39
			
			
			selectQry.append(" FROM								");
			selectQry.append("  Transactions a  LEFT JOIN TxnRiskScoreDetails e  on a.rgtn = e.rgtn,	"); 
			selectQry.append("  TransactionStatusDetails b LEFT JOIN SubStatus f ON b.subStatusCode = f.subStatusCode,		"); 
			selectQry.append("  Status c,						"); 
			selectQry.append("  Sender d						");
			selectQry.append(" WHERE							");
			selectQry.append("  a.rgtn	= b.rgtn				");
			selectQry.append(" AND b.statusCode	= c.statusCode	");
			selectQry.append(" AND b.recordStatus = 'A'			");
			selectQry.append(" AND sendGroupId = ?				");
			selectQry.append(" AND d.userId = a.sendUserId	    ");
			selectQry.append(" AND d.groupId = a.sendGroupId      "); 
			selectQry.append(" AND bookingDate BETWEEN CONVERT(datetime, ? + ' 00:00',104) and CONVERT(datetime, ? + ' 23:59',104)");
			if(!((String)transactionValues.get(3)).equals(""))
			{	
				selectQry.append(" AND b.statusCode = ?			");              	
			}
			selectQry.append(" AND a.sendCountryCode  = ?		");  
			selectQry.append("    ORDER BY bookingdate desc		"); 

			
			params.add((String)transactionValues.get(0));
			paramTypes.add(0);

			params.add((String)transactionValues.get(1)); 
			paramTypes.add(0);
			
			params.add((String)transactionValues.get(2)); 
			paramTypes.add(0);	

			if(!((String)transactionValues.get(3)).equals(""))
			{
				params.add((String)transactionValues.get(3)); 
				paramTypes.add(0);              	
			}
			
			params.add((String)transactionValues.get(4));
			paramTypes.add(0);

			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,(String)transactionValues.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getTransactionReportDetails() ", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL);				
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionReportDetails() ", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL);			
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		return result;
	}
	
	public ArrayList getTransactionTechnicalDetails(String sendGroupId, String sendCountryCode,String dateFrom,String dateTo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();		

		query.append("  SELECT					");	
		query.append("  a.rgtn ,				"); 
		query.append("  a.groupId ,				"); 
		query.append("  a.webName ,				"); 
		query.append("  a.txnType ,				"); 
		query.append("  a.ipAddress ,			"); 
		query.append("  CONVERT(VARCHAR,b.bookingDate,105) , "); 
		query.append("  b.sendCountryCode ,			"); 
		query.append("  a.country_code ,			"); 
		query.append("  a.country_name ,			"); 
		query.append("  a.region ,					"); 
		query.append("  a.city ,					"); 
		query.append("  a.latitude ,				"); 
		query.append("  a.longitude ,				"); 
		query.append("  a.zipcode ,					"); 
		query.append("  a.time_zone ,				"); 
		query.append("  a.isp_name ,				"); 
		query.append("  a.domain_name ,				"); 
		query.append("  a.netspeed ,				"); 
		query.append("  a.idd_code ,				"); 
		query.append("  a.area_code  				"); 
		query.append("  FROM 						"); 
		query.append("  TransactionTechnicalDetails a,	"); 
		query.append("  Transactions b 					"); 
		query.append("  WHERE							"); 
		query.append("	     a.rgtn	   = b.rgtn 		"); 
		query.append("  AND  a.groupId = b.sendGroupId 	"); 
		query.append("  AND b.sendGroupId	= ? 		"); 

			params.add(sendGroupId);
			paramTypes.add(0);

		if (!sendCountryCode.equals(""))	
		{
			query.append(" AND b.sendCountryCode = ?	");

			params.add(sendCountryCode);
			paramTypes.add(0);
		}


		if((!dateFrom.equals("")) && (!dateTo.equals("")))
		{
				query.append("	 AND b.bookingDate between CONVERT(datetime, ? + ' 00:00',104) and CONVERT(datetime, ? + ' 23:59',104) ");
				
				params.add(dateFrom); 
				paramTypes.add(0);	
				params.add(dateTo); 
				paramTypes.add(0);	
		}

		query.append("  ORDER BY b.bookingDate			");	


		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,sendGroupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionTechnicalDetails", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getTransactionKycDetail(String groupId, String countryCode ,String dateFrom,String dateTo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();		

		query.append(" SELECT								");											
		query.append("		a.groupId,						");	//0						 
		query.append("		a.rgtn,							");	//1				     
		query.append("		a.userId,						");	//2	
		query.append("		a.loginId,						");	//3	
		query.append("		CONVERT(VARCHAR(10),a.callingDate,120) callingDate, "); //4	
		query.append("		a.timeFrom,						");	//5	
		query.append("		a.timeFrom1,					");	//6	
		query.append("		CONVERT(VARCHAR(10),a.senderCallingDate,120) senderCallingDate,	"); //7		
		query.append("		a.senderTimeFrom,				"); //8	
		query.append("		a.senderTimeFrom1,				"); //9	
		query.append("		a.senderTimeZone,				"); //10	
		query.append("		b.mobile,						");	//11
		query.append("		b.countryCode					");	//12
		query.append(" FROM									");									     
		query.append("		TransactionKYCCallingDetails a, ");			  
		query.append("		Sender b						");	
		query.append(" WHERE								");
		query.append("		a.groupId	= b.groupId			");
		query.append(" AND	a.userId	= b.userId			");
		query.append(" AND b.groupId		= ?				");

			params.add(groupId);
			paramTypes.add(0);

		if (!countryCode.equals(""))	
		{
			query.append(" AND	b.countryCode	= ?			");

			params.add(countryCode);
			paramTypes.add(0);
		}
		
		if((!dateFrom.equals("")) && (!dateTo.equals("")))
		{
				query.append("	AND a.callingDate between CONVERT(datetime, ? + ' 00:00',104) and CONVERT(datetime, ? + ' 23:59',104) ");
				
				params.add(dateFrom); 
				paramTypes.add(0);	
				params.add(dateTo); 
				paramTypes.add(0);	
		}

		query.append(" ORDER BY a.callingDate				");

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionKycDetail", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
			
		}

		return result;
	}
	
	public ArrayList getLendProtectResponseDetails(ArrayList lendProtectInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		

		query.append(" SELECT														");
		query.append("		a.groupId,												");//0          
		query.append("		a.userId,												");//1          
		query.append("		a.loginId,												");//2          
		query.append("		a.requestId,											");//3          
		query.append("		a.rgtn,													");//4          
		query.append("		a.mobileNumber,											");//5          
		query.append("		a.gender,												");//6          
		query.append("		a.foreName,												");//7          
		query.append("		a.middleName,											");//8          
		query.append("		a.surname,												");//9          
		query.append("		a.ipAddress,											");//10         
		query.append("		a.dlNumber,												");//11         
		query.append("		a.dlMailSort,											");//12         
		query.append("		CONVERT(VARCHAR,a.dateOfBirth,105),						");//13         
		query.append("		a.buildingName,											");//14     
		query.append("		a.buildingNumber,										");//15 //new added      
		query.append("		a.flatNumber,											");//16         
		query.append("		a.street,												");//17         
		query.append("		a.city,													");//18         
		query.append("		a.county,												");//19         
		query.append("		a.postCode,												");//20         
		query.append("		a.country,												");//21         
		query.append("		a.homePhone,											");//22         
		query.append("		a.nin,													");//23         
		query.append("		a.mrzLine2,												");//24 //passportMRZ
		query.append(" CASE WHEN a.accNumber!='' THEN LEFT(REPLICATE('*', LEN(substring(a.accNumber,0 ,LEN(a.accNumber)-3))), LEN(substring(a.accNumber,0 ,LEN(accNumber)-3)))+substring(a.accNumber,LEN(a.accNumber) -3 ,5) ELSE a.accNumber  END,	");//25
		query.append("		a.accType,												");//26 
		query.append("		a.sortCode,												");//27 
		query.append("		a.bankName,												");//28 
		query.append("		a.postedFlag,											");//29 
		query.append("		a.createdDate,											");//30 
		query.append("		a.postedDate,											");//31 
		query.append("		b.responseId,											");//32 
		query.append("		b.response,												");//33 
		query.append("		b.createdDate,											");//34 
		query.append("		c.resultId,												");//35 
		query.append("		c.applicationId,										"); 
		query.append("		c.storeIdentifier,										"); 
		query.append("		c.merchantIdentifier,									"); 
		query.append("		c.clientTransactionID,									"); 
		query.append("		c.transactionStatus,									");//40 
		query.append("		c.approvedAmount,										"); 
		query.append("		c.transactionScore,										"); 
		query.append("		c.riskScore,											"); 
		query.append("		c.processedServicesStatus,								"); 
		query.append("		c.reportLink,											");//45 
		query.append("		c.responseCodes,										"); 
		query.append("		c.addressPart,											"); 
		query.append("		c.deathScreenResult,									"); 
		query.append("		c.telephonePart,										"); 
		query.append("		c.drivingLicencePart,									");//50 
		query.append("		c.nHSPart,												"); 
		query.append("		c.nIPart,												"); 
		query.append("		c.sanctionPart,											"); 
		query.append("		c.passportPart,											"); 
		query.append("		c.birthPart,											");//55 
		query.append("		c.bankAccountPart,										"); 
		query.append("		c.bankAccountVerify,									"); 
		query.append("		c.insolvencyResult,										"); 
		query.append("		c.iPGEO,												"); 
		query.append("		c.other,												");//60 
		query.append("		c.createdDate,											");//61 
		query.append("		a.request,												");//62 
		query.append("		a.sin,													");//63 
		query.append("		a.uniqueIdentifierType,									");//64 
		query.append("		a.uniqueIdentifierValue									");//65 
		query.append(" FROM															");
		query.append(" 		UserVerificationRequest a 								");
		query.append(" 		LEFT OUTER JOIN UserVerificationResponse b ON a.requestId = b.requestId	");
		query.append(" 		LEFT OUTER JOIN UserVerificationResult c ON a.requestId = c.requestId	");
		query.append(" WHERE														");
		query.append("		    a.groupId		= ?									");
		query.append(" AND	    a.country		= ?									");
		
		if(!((String)lendProtectInfo.get(3)).equals(""))
		{
			query.append("	AND 	a.postedFlag	= ?								");
		}
		
		if((((String)lendProtectInfo.get(3)).equals("C")  || ((String)lendProtectInfo.get(3)).equals("F")))
		{
			query.append(" AND	a.responseDate	between CONVERT(datetime, ? + ' 00:00',104) and CONVERT(datetime, ? + ' 23:59',104)	 ");
			query.append(" ORDER BY														");
			query.append("		a.responseDate desc										");	

		}
		else if(((String)lendProtectInfo.get(3)).equals("P"))
		{
			query.append(" AND	a.createdDate	between CONVERT(datetime, ? + ' 00:00',104) and CONVERT(datetime, ? + ' 23:59',104)	 ");
			query.append(" ORDER BY														");
			query.append("		a.createdDate desc										");	

		}
		else if(((String)lendProtectInfo.get(3)).equals("W"))
		{
			query.append(" AND	a.updatedDate	between CONVERT(datetime, ? + ' 00:00',104) and CONVERT(datetime, ? + ' 23:59',104)	 ");
			query.append(" ORDER BY														");
			query.append("		a.updatedDate desc										");	

		}
		else
		{
			query.append(" AND	a.createdDate	between CONVERT(datetime, ? + ' 00:00',104) and CONVERT(datetime, ? + ' 23:59',104)	 ");
			query.append(" ORDER BY														");
			query.append("		a.createdDate desc										");	
		}
		
		params.add((String)lendProtectInfo.get(0));
		paramTypes.add(0);
		params.add((String)lendProtectInfo.get(4));
		paramTypes.add(0);
		
		if(!((String)lendProtectInfo.get(3)).equals(""))
		{
			params.add((String)lendProtectInfo.get(3));
			paramTypes.add(0);
		}

		params.add((String)lendProtectInfo.get(1));
		paramTypes.add(0);
		params.add((String)lendProtectInfo.get(2));
		paramTypes.add(0);
	

		try
		{
			Logger.log("getLendProtectResponseDetails query : "+query + " \n params : " +params , "TransactionQueries.java", "TransactionQueries", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)lendProtectInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getLendProtectResponseDetails", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;	
		}

		return result;
	}
	
	public ArrayList getMobileResponseDetails(ArrayList mobileInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		

		query.append(" SELECT															");
		query.append("		a.trdId AS ReqestResponseId,								");//0
		query.append("		a.requestId AS RequestId,									");//1
		query.append("		requestType AS RequestResponseType,							");//2
		query.append("		requestData AS RequestData,									");//3
		query.append("		CONVERT(VARCHAR(20), a.createdDate, 113) AS RequestDate,	");//4
		query.append("		a.loginId AS LoginId,										");//5
		query.append("		userId AS UserId,											");//6
		query.append("		responseId AS UserId,										");//7
		query.append("		responseData AS ResponseData,								");//8
		query.append("		reason AS Reason,											");//9
		query.append("		CONVERT(varchar(20), b.createdDate, 113) AS ResponseDate,	");	//10	
		query.append("		b.status													");	//11	
		query.append("	FROM															");		
		query.append(" 		TransferRequestDetails a LEFT OUTER JOIN					");
		query.append(" 		TransferResponseDetails b									");
		query.append(" 		ON a.trdId = b.trdId										");
		query.append(" WHERE															");
		query.append("		a.groupId		= ?											");
	

		if(!((String)mobileInfo.get(1)).equals(""))
		{
			query.append(" AND	b.status		= ?										");
		}


		if(!((String)mobileInfo.get(2)).equals("")  && !(((String)mobileInfo.get(3)).equals("")))
		{
			query.append(" AND	a.createdDate	between CONVERT(datetime, ? + ' 00:00',104) and CONVERT(datetime, ? + ' 23:59',104)	 ");					
		}

		query.append(" ORDER BY														");
		query.append("		a.createdDate desc										");	


		params.add((String)mobileInfo.get(0));
		paramTypes.add(0);

		if(!((String)mobileInfo.get(1)).equals(""))
		{
			params.add((String)mobileInfo.get(1));
			paramTypes.add(0);
		}
		
		if(!((String)mobileInfo.get(2)).equals("")  && !(((String)mobileInfo.get(3)).equals("")))
		{
			params.add((String)mobileInfo.get(2));
			paramTypes.add(0);
			params.add((String)mobileInfo.get(3));
			paramTypes.add(0);
		}

		try
		{
			Logger.log("getMobileResponseDetails query : "+query + " \n params : " +params , "TransactionQuery.java", "TransactionQuery", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)mobileInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getMobileResponseDetails", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;	
		}

		return result;
	}


	public ArrayList getSmsList(String groupId,String dateFrom,String dateTo,String loginId,String userId,String sendFlag,String mobile,String mobileCountryCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		query.append("	SELECT													"); 
		query.append("		a.sms_id,											");//0 
		query.append("		a.groupId,											");//1 
		query.append("		a.msg,												");//2 
		query.append("		a.sms_to,											");//3 
		query.append("		a.send_flag,										");//4 
		query.append("		a.response,											");//5 
		query.append("		a.smsProviderId,									");//6 
		query.append("		b.reasonCode,										");//7 
		query.append("		c.reasonDesc,										");//8 
		query.append("		d.smsStatusCode,									");//9 
		query.append("		d.smsStatusDesc,									");//10  
		query.append("		a.created_date,										");//11 
		query.append("		a.send_date,										");//12  
		query.append("		b.ipAddress,										");//13 
		query.append("		a.userId,											");//14
		query.append("		a.sms_From,											");//15
		query.append("		b.smsDeliveryDate,									");//16
		query.append("		e.loginId											");//17
		query.append("	FROM													"); 
		query.append("		sms_pool a 											"); 
		query.append("		LEFT OUTER JOIN valuefirst_SmsResponse b ON a.sms_id = b.sms_id					"); 
		query.append("		LEFT OUTER JOIN valuefirst_SmsFailureReason c ON b.reasonCode = c.reasonCode	"); 
		query.append("		LEFT OUTER JOIN valuefirst_SmsStatus d ON b.smsStatusCode = d.smsStatusCode,	"); 
		query.append("		UserMaster e										"); 
		query.append("  WHERE													");      
		query.append("		    a.userId=e.userId								"); 
		query.append("  AND    a.groupId= ?										"); 
		if (!userId.equals(""))	
		{
			query.append(" AND    a.userId= ?                   "); 
		}
		if (!loginId.equals(""))	
		{
			query.append(" AND    e.loginId= ?                  ");  
		}
		if (!mobileCountryCode.equals("") && mobile.equals(""))	
		{
			query.append(" AND    a.sms_to like  '"+mobileCountryCode+"-%'");  
		}
		if (!mobile.equals(""))	
		{
			query.append(" AND    e.mobile= ?                   ");  
		}
		if (!sendFlag.equals(""))	
		{
			query.append(" AND    a.send_flag= ?                   "); 
		}
		
		if(!dateFrom.equals("") && !dateTo.equals(""))
		{
			query.append(" AND a.created_date BETWEEN CONVERT(datetime, ? + ' 00:00',104) AND CONVERT(datetime, ? + ' 23:59',104)");
		}

		params.add(groupId);
		paramTypes.add(0);

		if (!userId.equals(""))	
		{		
			params.add(userId);
			paramTypes.add(0);
		}

		if (!loginId.equals(""))	
		{
			params.add(loginId);
			paramTypes.add(0);
		}

		if (!mobile.equals(""))	
		{
			params.add(mobile);
			paramTypes.add(0);
		}

		if(!sendFlag.equals(""))
		{
			params.add(sendFlag);
			paramTypes.add(0);
		}
		
		if(!dateFrom.equals("") && !dateTo.equals(""))
		{
			params.add(dateFrom);
			paramTypes.add(0);

			params.add(dateTo);
			paramTypes.add(0);
		}
		
		query.append("	 order by  a.created_date desc	"); 

		try
		{
			result = repository.getRepositoryItems(query,params,paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getSmsList", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL);
		}
		finally
		{
			query 		= null;
			params 		= null;
			paramTypes  = null;
		}
		return result;
	}
	
	public String getTxnCountMailContent(String groupId,int dateRange)
	{
		ArrayList<Object> params		     = null;
		ArrayList<Integer> paramTypes	     = null;
		ArrayList  selectResult				 = new ArrayList();
		StringBuffer mailContent			 = new StringBuffer();
		
		params		= new ArrayList<Object>();
		paramTypes	= new ArrayList<Integer>();
		params.add(groupId);
		paramTypes.add(0);
		params.add(dateRange);
		paramTypes.add(1);

		params.add(groupId);
		paramTypes.add(0);
		params.add(dateRange);
		paramTypes.add(1);

		params.add(groupId);
		paramTypes.add(0);
		params.add(dateRange);
		paramTypes.add(1);
		
		try 
		{
			selectResult = repository.getRepositoryItemsFromFile("DB_TXN_CNT_AND_TXN_AMT_HTML_QRY", params, paramTypes,groupId);
		}
		catch (Throwable t) 
		{
			Logger.log("Error in sendTxnCountMail."+selectResult + " params : "+ params, "StartOfDayDaemon.java", "StartOfDayDaemon",t, Logger.CRITICAL);
		}		
		finally
		{
			params         = null;						
			paramTypes     = null;						
		}

		
		if(selectResult != null && selectResult.size() > 0)
		{
			for(int x=1;x<selectResult.size();x++)
			{
				String [] temp				 =	(String [])selectResult.get(x);	
				//mailContent.append(String.format("%-20s", temp[1])+String.format("%-8s", temp[2])+String.format("%-20s", (temp[4] + " " + temp[3]))+String.format("%-8s", temp[5])+String.format("%-20s", (temp[4] + " " + temp[6]))+String.format("%-8s", temp[7])+"\r\n");											
				mailContent.append(temp[0]);
			}
		}
		
		return mailContent.toString();
	}
	
	public ArrayList getTxnDetails(String rgtn, String strGroupId)
	{
		ArrayList result   = new ArrayList();
		StringBuffer query = new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append("  SELECT						"); 
		query.append(" 		sendGroupId,            ");// 0 
		query.append(" 		sendUserId,             ");// 1 
		query.append(" 		sendLoginId,            ");// 2 
		query.append(" 		sendAmount,            	");// 3 
		query.append(" 		sendModeCode,           ");// 4
		query.append(" 		programCode,            ");// 5
		query.append(" 		receiveModeCode,        ");// 6
		query.append(" 		sendRoleId              ");// 7
		query.append(" 	FROM						");
		query.append(" 		Transactions			");
		query.append(" 	WHERE						");
		query.append(" 		rgtn = ?				");
		query.append(" 	AND	sendGroupId = ?			");
	
		params.add(rgtn);
		paramTypes.add(0);

		params.add(strGroupId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,strGroupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in select getTxnDetails", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL);
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getAmtArrivedMTD(String groupId, String sendCountryCode)
	{
		ArrayList result   = new ArrayList();
		StringBuffer query = new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT					");
		query.append("		a.sendCountryCode,	");
		query.append("		COUNT(b.authorizedDate) AS No_of_Txn,	");
		query.append("		SUM(sendAmount) AS totalAmountArrived,	");
		query.append("		c.country			");
		query.append(" FROM						");
		query.append("		Transactions a, 	");
		query.append("		TxnAmtCollectionStatusDetails b, ");
		query.append("		Country c 			");
		query.append(" WHERE				    ");
		query.append("		a.sendGroupId = ?	");
		query.append("	AND a.rgtn = b.rgtn		");
		query.append("	AND b.authorizedDate BETWEEN cast(cast(DATEADD(dd,-(DAY(GETDATE())-1),GETDATE()) as varchar(12)) as datetime)");
		query.append("	AND CONVERT(VARCHAR, GETDATE(), 121)");
		query.append("	AND (b.status='A' OR b.status='P') ");
		query.append("	AND a.sendCountryCode = ? ");
		query.append("	AND a.sendCountryCode = c.countryCode ");
		query.append(" GROUP BY					");
		query.append("		a.sendCountryCode,c.country	");

		params.add(groupId);
		paramTypes.add(0);
		params.add(sendCountryCode);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getAmtArrivedMTD", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL);
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;
		}
		return result;
	}

	public ArrayList getTxnAmtCollectionStatusPullDetails(ArrayList txnInfo)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result                = new ArrayList();
	
		try
		{
			selectQry.append("  SELECT									");	
			selectQry.append("			a.rgtn,                      	"); 
			selectQry.append("			a.amount,                       "); 
			selectQry.append("			a.status,                       "); 
			selectQry.append("			a.createdBy,                    "); 
			selectQry.append("			CONVERT(VARCHAR, a.createdDate, 106) + '@' + CONVERT(VARCHAR(5), a.createdDate, 114),       "); 
			selectQry.append("			a.authorizedBy,                 "); 
			selectQry.append("			CONVERT(VARCHAR, a.authorizedDate, 106) + '@' + CONVERT(VARCHAR(5), a.authorizedDate, 114), "); 
			selectQry.append("			CONVERT(VARCHAR, a.processDate, 106) + '@' + CONVERT(VARCHAR(5), a.processDate, 114),	    "); 
			selectQry.append("			b.sendAmount,	               	");
			selectQry.append("			CONVERT(VARCHAR, b.bookingDate, 106) + '@' + CONVERT(VARCHAR(5), b.bookingDate, 114),		"); //9
			selectQry.append("			b.sendCountryCode,				"); //10
			selectQry.append("			b.sendCurrencyCode,				"); //11
			selectQry.append("			c.country,						"); //12
			selectQry.append("			b.recvCountryCode,				"); //13
			selectQry.append("			b.recvCurrencyCode,				"); //14
			selectQry.append("			f.reasonCode,					"); //15
			selectQry.append("			g.reasonDesc,					"); //16
			selectQry.append("			f.createdDate,					"); //17
			selectQry.append("			d.firstName,					"); //18
			selectQry.append("			d.middleName,					"); //19
			selectQry.append("			d.lastName,						"); //20
			selectQry.append("			b.sendLoginId,				    "); //21
			selectQry.append("			b.recvFirstName,				"); //22
			selectQry.append("			b.recvMiddleName,				"); //23
			selectQry.append("			b.recvLastName,				    "); //24
			selectQry.append("			b.txnRefNo,				    	"); //25
			selectQry.append("			b.recvBankName			    	"); //26
			selectQry.append("	FROM	TxnAmtCollectionStatusDetails a,");
			selectQry.append("			Transactions b					");
			selectQry.append("			LEFT JOIN  PaylynxACHResponse f ON b.rgtn=f.rgtn	AND  f.refType='T'					");
			selectQry.append("			LEFT JOIN  PaylynxACHReason g ON f.reasonCode=g.reasonCode,								");
			selectQry.append("			Country c,						 ");
			selectQry.append("			Sender d						 ");
			selectQry.append("	WHERE									 ");	
			selectQry.append("			a.rgtn=b.rgtn					 ");	
			selectQry.append("	AND 	b.sendCountryCode = c.countryCode");	
			selectQry.append("	AND		b.sendGroupId = ?				 ");
			selectQry.append("	AND		b.sendUserId=d.userId			 ");
			selectQry.append("	AND		b.sendLoginId=d.loginId			 ");
			selectQry.append("	AND		b.sendGroupId=d.groupId			 ");
			
			params.add((String)txnInfo.get(0)); // groupId
			paramTypes.add(0);		
			
			if(!((String)txnInfo.get(5)).equals(""))
			{
				selectQry.append("	AND	b.sendCountryCode = ?			");
				params.add((String)txnInfo.get(5)); 
				paramTypes.add(0);		
			}
			
			if(!((String)txnInfo.get(6)).equals(""))
			{
				selectQry.append("	AND	b.sendCurrencyCode = ?			");
				params.add((String)txnInfo.get(6)); 
				paramTypes.add(0);		
			}
			
			if(!((String)txnInfo.get(1)).equals(""))
			{
				selectQry.append("	AND	a.rgtn = ?						");
				params.add((String)txnInfo.get(1)); 
				paramTypes.add(0);		
			}
	
			if(!((String)txnInfo.get(2)).equals(""))
			{
				selectQry.append("	AND	a.status in ('" + (String)txnInfo.get(2) + "')	");
			}
	
			if((!((String)txnInfo.get(3)).equals("")) && (!((String)txnInfo.get(4)).equals("")))
			{
				selectQry.append("	AND a.createdDate BETWEEN CONVERT(datetime, ? + ' 00:00',104) and CONVERT(datetime, ? + ' 23:59',104) ");
				
				params.add((String)txnInfo.get(3)); 
				paramTypes.add(0);	
				params.add((String)txnInfo.get(4)); 
				paramTypes.add(0);	
			}

			if(!((String)txnInfo.get(7)).equals(""))
			{
				selectQry.append(" AND a.rgtn IN								"); 
				selectQry.append(" 		(SELECT 								"); 
				selectQry.append("			transferNo 							"); 
				selectQry.append(" 		FROM 									"); 
				selectQry.append(" 			TransferFileGenerationDetails a, 	"); 
				selectQry.append(" 			TransferFileGeneration b 			"); 
				selectQry.append(" 		WHERE  									"); 
				selectQry.append("			a.srNo = b.srNo 					"); 
				selectQry.append(" 		AND b.groupId		= ? 				"); 
				selectQry.append(" 		AND b.countryCode	= ? 				"); 
				selectQry.append("		AND b.currencyCode	= ? 				"); 
				selectQry.append(" 		AND b.fileNumber	= ? 				"); 
				selectQry.append(" 		AND b.fileType		= 'T')				"); 

				
				params.add((String)txnInfo.get(0)); 
				paramTypes.add(0);
				params.add((String)txnInfo.get(5)); 
				paramTypes.add(0);		
				params.add((String)txnInfo.get(6)); 
				paramTypes.add(0);		
				params.add((String)txnInfo.get(7)); 
				paramTypes.add(0);		
			}
			
			selectQry.append(" ORDER BY a.createdDate DESC	 			");
			
			try
			{
				//Logger.log("getTxnAmtCollectionStatusPullDetails"+selectQry + " \n  params : " + params, "TransactionQueries.java", "TransactionQueries", null, Logger.INFO);
				result = repository.getRepositoryItems(selectQry, params, paramTypes,(String)txnInfo.get(0));
			}
			catch (Throwable t)
			{
				Logger.log("Error in getTxnAmtCollectionStatusPullDetails()","TransactionQueries.java","TransactionQueries", t, Logger.CRITICAL);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTxnAmtCollectionStatusPullDetails()","TransactionQueries.java","TransactionQueries", t, Logger.CRITICAL);
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}
	
		return result;
	}

	public ArrayList getTxnAmtArrivedPullMakerRecords(ArrayList txnInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		
		

		query.append(" SELECT									");
		query.append(" 		a.rgtn,								");//0
		query.append(" 		a.sendGroupId,						"); 
		query.append(" 		a.sendUserId,						"); 
		query.append(" 		a.sendLoginId,						"); 
		query.append(" 		a.sendRoleId,						"); 
		query.append("		d.firstName,						");//5
		query.append("		d.middleName,						");
		query.append("		d.lastName, 						");
		query.append(" 		a.sendCountryCode,					"); 
		query.append(" 		a.sendCurrencyCode,					"); 
		query.append(" 		a.sendAmount, 						");//10
		query.append(" 		CONVERT(VARCHAR, a.bookingDate, 106) + '@' + CONVERT(VARCHAR(5), a.bookingDate, 114), ");
		query.append(" 		a.recvNickName,						"); 
		query.append(" 		a.recvFirstName,					");
		query.append(" 		a.recvMiddleName,					");
		query.append(" 		a.recvLastName, 					");//15
		query.append(" 		a.recvCountryCode,					");  
		query.append(" 		a.recvCurrencyCode,					"); 
		query.append(" 		a.recvAmount,						"); 
		query.append(" 		a.receiveModeCode,					"); 
		query.append(" 		b.statusCode, 						");//20
		query.append(" 		e.description,	 					");		
		query.append(" 		b.recordStatus,	 					");		
		query.append(" 		b.amtArrived,	 					");		
		query.append(" 		CONVERT(VARCHAR, b.amtArrivedDate, 106) + '@' + CONVERT(VARCHAR(5), b.amtArrivedDate, 114), "); //24		
		query.append(" 		b.amtCalculated,	 				"); //25
		query.append(" 		b.payAmount,	 					");
		query.append(" 		b.conversionRate,	 				");
		query.append(" 		b.groupTxnSpread,	 				");
		query.append(" 		b.rgTxnSpread,	 					"); 
		query.append(" 		b.merchTxnSpread,	 				"); //30
		query.append(" 		b.totalspread,	 					");
		query.append(" 		b.conversionRateApplied,	 		");
		query.append(" 		b.serviceTaxAmt,	 				");
		query.append(" 		b.eduCessTaxAmt,	 				"); 
		query.append(" 		b.highEduCessTaxAmt, 				"); //35
		query.append(" 		f.reasonCode,						"); //36
		query.append(" 		g.reasonDesc,						"); //37
		query.append("		f.createdDate,						"); //38
		query.append("		a.txnRefNo,							"); //39
		query.append("		a.recvBankName			    		"); //40
		query.append(" FROM 									");
		query.append(" 		Transactions a	 					");
		query.append(" 		LEFT JOIN  PaylynxACHResponse f ON a.rgtn=f.rgtn  AND  f.refType='T'");
		query.append(" 		LEFT JOIN  PaylynxACHReason g ON f.reasonCode=g.reasonCode,");
		query.append(" 		TransactionStatusDetails b, 		");
		query.append(" 		Sender d,							");
		query.append(" 		Status e							");
		query.append(" WHERE 									");
		query.append(" 		a.rgtn = b.rgtn 					");
		query.append(" AND	a.sendGroupId = d.groupId			");
		query.append(" AND	a.sendUserId = d.userId				");
		query.append(" AND	a.sendLoginId  = d.loginId			");
		query.append(" AND	b.statusCode = e.statusCode			");		
		query.append(" AND	a.rgtn NOT IN						");		
		query.append("	(SELECT rgtn FROM TxnAmtCollectionStatusDetails) ");		

		if(!((String)txnInfo.get(6)).equals("All"))
		{
			query.append(" AND	b.statusCode  = ? 				");
			params.add((String)txnInfo.get(6));
			paramTypes.add(0);
		}
		else
		{
			query.append(" AND (b.statusCode  = 101 OR b.statusCode  = 152 OR b.statusCode  = 301 OR b.statusCode  = 401 OR b.statusCode  = 122)  	");
		}

		query.append(" AND	a.sendGroupId		= ?				"); 
		query.append(" AND	a.sendCountryCode	= ?				"); 
		query.append(" AND	a.sendCurrencyCode	= ?				"); 
		query.append(" AND	a.recvCountryCode	= ?				");  
		query.append(" AND	a.recvCurrencyCode	= ?				"); 
		query.append(" AND	a.sendModeCode		= ?				"); 
		query.append(" AND	b.recordStatus		= 'A'			"); 
		query.append(" AND	a.sendRoleId IN						");
		query.append("			(SELECT roleId FROM role_mst	");
		query.append("			WHERE roleType = 'SEND')		");

		
		if(!((String)txnInfo.get(9)).equals(""))// fileNumber
		{
			query.append(" AND a.rgtn IN								"); 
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
			query.append(" 		AND b.fileType		= 'T')				"); 
		}
		
		
		params.add((String)txnInfo.get(0));
		paramTypes.add(0);
		params.add((String)txnInfo.get(1));
		paramTypes.add(0);
		params.add((String)txnInfo.get(2));
		paramTypes.add(0);
		params.add((String)txnInfo.get(4));
		paramTypes.add(0);
		params.add((String)txnInfo.get(5));
		paramTypes.add(0);
		params.add((String)txnInfo.get(3));
		paramTypes.add(0);
		
		if(!((String)txnInfo.get(9)).equals(""))// fileNumber
		{
			params.add((String)txnInfo.get(0));
			paramTypes.add(0);
			params.add((String)txnInfo.get(1));
			paramTypes.add(0);
			params.add((String)txnInfo.get(2));
			paramTypes.add(0);
			params.add((String)txnInfo.get(9));
			paramTypes.add(0);
		}

		if((!((String)txnInfo.get(7)).equals("")) && (!((String)txnInfo.get(8)).equals("")))
		{
				query.append("	AND a.bookingDate BETWEEN CONVERT(datetime, ? + ' 00:00',104) and CONVERT(datetime, ? + ' 23:59',104) ");
				
				params.add((String)txnInfo.get(7)); 
				paramTypes.add(0);	
				params.add((String)txnInfo.get(8)); 
				paramTypes.add(0);	
		}

		query.append(" ORDER BY a.bookingDate DESC, a.rgtn, b.recordStatus");
		
	
		try
		{
			//Logger.log("getManualRecon"+query + " \n params : " +params , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)txnInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getManualRecon", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL);
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}

		return result;
	}

	public ArrayList getScheduleRecurringDetails(ArrayList schRecData)
	{
		ArrayList result   = new ArrayList();
		StringBuffer query = new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT										");

		if(((String)schRecData.get(2)).equals("R"))
		{
			query.append("		rpId AS RP_ID,						");
		}
		else if(((String)schRecData.get(2)).equals("S"))
		{
			query.append("		strId AS SR_ID,						");
		}

		query.append("		sendUserId AS SendUserId,				");
		query.append("		sendLoginId AS SendLoginId,				");
		query.append("		sendRoleId AS SendRoleId,				");
		query.append("		sendCountryCode AS SendCountryCode,		");
		query.append("		sendCurrencyCode AS SendCurrencyCode,	");
		query.append("		recvCountryCode AS RecvCountryCode,		");
		query.append("		recvCurrencyCode AS recvCurrencyCode,	");
		query.append("		sendModeCode AS SendModeCode,			");
		query.append("		programCode AS ProgramCode,				");
		query.append("		recvGroupId AS RecvGroupId,				");
		query.append("		recvUserId AS RecvUserId,				");
		query.append("		recvLoginId AS RecvLoginId,				");
		query.append("		recvRoleId AS RecvRoleId,				");
		query.append("		recvNickName AS RecvNickName,			");
		query.append("		amount AS Amt,							");
		query.append("		bankName AS BankName,					");
		query.append("		accountNo AS AccountNo,					");

		if(((String)schRecData.get(2)).equals("R"))
		{
			query.append("		achAccId AS ACHAccId,				");
			query.append("		routingNumber AS RoutingNumber,		");
			query.append("		accountType AS AccountType,			");
			query.append("		accountHolder AS AccountHolder,		");
		}

		query.append("		noOfTransactions AS NoOfTxn,			");
		query.append("		CONVERT(VARCHAR(10),nextDueDate,120) AS NextDueDate,				");
		query.append("		CONVERT(VARCHAR(10),startDate,120) AS StartDate,					");
		query.append("		frequency AS Frequency,					");
		query.append("		purpose AS Purpose,						");
		query.append("		personalMsg AS Msg,						");
		query.append("		status AS Status,						");

		if(((String)schRecData.get(2)).equals("R"))
		{
			query.append("		rpBookingDate AS rpBookingDate,		");
		}
		else if(((String)schRecData.get(2)).equals("S"))
		{
			query.append("		srBookingDate AS srBookingDate,		");
		}

		query.append("		updatedBy AS updatedBy,					");
		query.append("		updatedDate	AS updatedDate				");
		query.append(" FROM											");

		if(((String)schRecData.get(2)).equals("R"))
		{
			query.append("		RecurringPaymentsDetail				");
		}
		else if(((String)schRecData.get(2)).equals("S"))
		{
			query.append("		ScheduleTxnReminderDetail			");
		}

		query.append(" WHERE										");
		query.append("		sendGroupId = ?							");
		query.append(" AND	sendCountryCode = ?						");

		params.add((String)schRecData.get(0));
		paramTypes.add(0);
		params.add((String)schRecData.get(1));
		paramTypes.add(0);

		if(((String)schRecData.get(2)).equals("R"))
		{
			query.append(" AND	rpBookingDate BETWEEN CONVERT(datetime, ? + ' 00:00',104) AND CONVERT(datetime, ? + ' 23:59',104)	");
		}
		else if(((String)schRecData.get(2)).equals("S"))
		{
			query.append(" AND	srBookingDate BETWEEN CONVERT(datetime, ? + ' 00:00',104) AND CONVERT(datetime, ? + ' 23:59',104)	");
		}

		params.add((String)schRecData.get(3));
		paramTypes.add(0);
		params.add((String)schRecData.get(4));
		paramTypes.add(0);

		if(!((String)schRecData.get(5)).equals(""))
		{
			query.append(" AND	sendLoginId = ?			");
			params.add((String)schRecData.get(5));
			paramTypes.add(0);
		}
		if(!((String)schRecData.get(6)).equals(""))
		{
			query.append(" AND	status = ?				");
			params.add((String)schRecData.get(6));
			paramTypes.add(0);
		}

		try
		{
			result = repository.getRepositoryItemsWithHeader(query, params, paramTypes,(String)schRecData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getScheduleRecurringDetails", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL);
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;
		}
		return result;
	}
	
	public ArrayList getFIRCData(ArrayList fircData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append(" SELECT								");
		query.append("	   a.rgtn,							");//0
		query.append("	   c.firstName,						");
		query.append("	   c.middleName,					");
		query.append("	   c.lastName,						");
		query.append("	   c.address1,						");
		query.append("	   c.address2,						");//5
		query.append("	   c.city,							");
		query.append("	   c.state,							");
		query.append("	   c.zip,							");
		query.append("	   a.recvFirstName,					");
		query.append("	   a.recvMiddleName,				");//10
		query.append("	   a.recvLastName,					");
		query.append("	   a.recvAddress,					");
		query.append("	   a.recvCity,						");
		query.append("	   a.recvState,						");
		query.append("	   a.recvPinCode,					");//15
		query.append("	   a.sendCountryCode,				");
		query.append("	   a.sendCurrencyCode,				");
		query.append("	   a.bookingDate,					");
		query.append("	   a.sendAmount,					");
		query.append("	   b.payAmount,						");//20
		query.append("	   b.conversionRateApplied,			");
		query.append("	   a.groupTxnFee + a.custTxnFee fee,");
		query.append("	   a.recvBankName,					");
		query.append("	   a.recvBankBranch,				");
		query.append("	   a.recvBankCity,					");//25
		query.append("	   a.recvBankState,					");
		query.append("	   a.recvMicr,						");
		query.append("	   a.recvAccNumber,					");
		query.append("	   a.fircPurpose,					");
		query.append("	   b.payDate,						");//30
		query.append("	   c.address3,						");//31
		query.append("	   c.street,						");//32
		query.append("	   a.txnRefNo						");//33
		query.append(" FROM									");
		query.append("	   Transactions a,					");
		query.append("	   TransactionStatusDetails b,		");
		query.append("     Sender c							");
		query.append(" WHERE								");
		query.append("     a.rgtn = b.rgtn					");
		query.append(" AND a.sendGroupId = c.groupId		");
		query.append(" AND a.sendUserId = c.userId			");
		query.append(" AND a.sendLoginId = c.loginId		");
		query.append(" AND a.sendGroupId = ?				");
		query.append(" AND a.rgtn IN ("+ (String)fircData.get(1) +") ");
		query.append(" AND b.statuscode = '203'				");

		params.add((String)fircData.get(0));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)fircData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getFIRCData", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL);
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}

		return result;
	}
	
	public ArrayList getTxnRefNo(String rgtn, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append(" SELECT						");
		query.append("		rgtn,					");
		query.append("		txnRefNo				");
		query.append(" FROM							");
		query.append("		Transactions			");
		query.append(" WHERE						");
		query.append("		rgtn = ?				");

		params.add(rgtn);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionCountry", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	public ArrayList getRGTNFromRefNo(String refNo, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append(" SELECT						");
		query.append("		rgtn,					");
		query.append("		txnRefNo				");
		query.append(" FROM							");
		query.append("		Transactions			");
		query.append(" WHERE						");
		query.append("		txnRefNo = ?			");

		params.add(refNo);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRGTNFromRefNo", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}

	public ArrayList getRGTN(String rgtn, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append(" SELECT						");
		query.append("		rgtn,					");
		query.append("		txnRefNo				");
		query.append(" FROM							");
		query.append("		Transactions			");
		query.append(" WHERE						");
		query.append("		txnRefNo = ?			");

		params.add(rgtn);
		paramTypes.add(0);

		if(rgtn.matches("[0-9]+"))
		{		
			query.append("	OR	rgtn = ?			");

			params.add(rgtn);
			paramTypes.add(0);
		}

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRGTNFromRefNo", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getTxnDealDtls(String rgtn, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append(" SELECT						");
		query.append("		rgtn,					");
		query.append("		sendGroupId,			");
		query.append("		sendCountryCode,		");
		query.append("		sendCurrencyCode,		");
		query.append("		recvCountryCode,		");
		query.append("		recvCurrencyCode,		");
		query.append("		bankId,					");
		query.append("		dealDate,				");
		query.append("		utlisationDate,			");
		query.append("		coverRate,				");//9
		query.append("		ticketNo,				");//10
		query.append("		margin,					");
		query.append("		defaultMarginFlat		");
		query.append(" FROM							");
		query.append("		TransactionDealRate		");
		query.append(" WHERE						");
		query.append("		rgtn = ?				");

		params.add(rgtn);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTxnDealDtls", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getTxnDetails_1(ArrayList txnInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		

		query.append(" SELECT									");
		query.append(" 		a.rgtn,								");//0
		query.append(" 		a.sendGroupId,						"); 
		query.append(" 		a.sendUserId,						"); 
		query.append(" 		a.sendLoginId,						"); 
		query.append("		d.firstName,						");
		query.append("		d.middleName,						");//5
		query.append("		d.lastName, 						");
		query.append(" 		a.sendCountryCode,					"); 
		query.append(" 		a.sendCurrencyCode,					"); 
		query.append(" 		a.sendAmount, 						");
		query.append(" 		CONVERT(VARCHAR, a.bookingDate, 106) + '@' + CONVERT(VARCHAR(5), a.bookingDate, 114), ");//10
		query.append(" 		a.recvNickName,						"); 
		query.append(" 		a.recvFirstName,					");
		query.append(" 		a.recvMiddleName,					");
		query.append(" 		a.recvLastName, 					");
		query.append(" 		a.recvCountryCode,					");  //15
		query.append(" 		a.recvCurrencyCode,					"); 
		query.append(" 		a.recvAmount,						"); 
		query.append(" 		b.payAmount,						"); 
		query.append(" 		a.receiveModeCode,					"); 
		query.append(" 		a.recvAccHolderName,				");//20
		query.append(" 		a.recvAccNumber,					");
		query.append(" 		a.recvAccType,						");
		query.append(" 		a.recvMicr,							");
		query.append(" 		a.recvBankName,						");
		query.append(" 		a.recvBankBranch,					");//25
		query.append(" 		a.recvBankCity,						");
		query.append(" 		a.recvBankState,					");
		query.append(" 		a.recvIsSameBank,					");
		query.append(" 		a.recvNearestLogisticCity,			");
		query.append(" 		b.statusCode, 						");//30
		query.append(" 		e.description,	 					");
		query.append(" 		b.recordStatus,	 					");		
		query.append(" 		b.amtArrived,	 					");		
		query.append(" 		CONVERT(VARCHAR, b.amtArrivedDate, 106) + '@' + CONVERT(VARCHAR(5), b.amtArrivedDate, 114), "); //34
		query.append(" 		a.txnRefNo,							"); //35
		query.append(" 		a.fircPurpose,						"); //36
		query.append(" 		b.statusRemarks						"); //37
		query.append(" FROM 									");
		query.append(" 		Transactions a, 					");
		query.append(" 		TransactionStatusDetails b, 		");
		query.append(" 		Sender d,							");
		query.append(" 		Status e							");
		query.append(" WHERE 									");
		query.append(" 		a.rgtn = b.rgtn 					");
		query.append(" AND	a.sendGroupId = d.groupId			");
		query.append(" AND	a.sendUserId = d.userId				");
		query.append(" AND	a.sendLoginId  = d.loginId			");
		query.append(" AND	b.statusCode = e.statusCode			");		

		query.append(" AND	a.sendGroupId		= ?				"); 
		query.append(" AND	a.rgtn	IN	("+ ((String)txnInfo.get(1)) +")	"); 
		query.append(" AND	a.sendRoleId IN						");
		query.append("			(SELECT roleId FROM role_mst	");
		query.append("			WHERE roleType = 'SEND')		");
		query.append(" ORDER BY a.bookingDate	asc				");


		params.add((String)txnInfo.get(0));
		paramTypes.add(0);
		
		try
		{
			//Logger.log("getDisbFileMakerRecords"+query + " \n params : " +params , "Disbursement.java", "Disbursement", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)txnInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTxnDetails", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL);
		}
		finally
		{
			params      = null;
			paramTypes  = null;
			query 		= null;
		}

		return result;
	}
	
	public int updateTransactionStatus(ArrayList txnInfo)
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = new ArrayList<Object>();
		ArrayList<Integer> paramTypes	             = new ArrayList<Integer>();
		StringBuffer updQry		                     = new StringBuffer();
		int dataArrayStart							 = 4;
		int insertResult		                     = -1;		

		try
		{
		
			updQry		= new StringBuffer();

			updQry.append(" DELETE FROM TransactionStatusDetails	"); 
			updQry.append(" WHERE							");
			updQry.append(" 	rgtn	IN	("+ ((String)txnInfo.get(1)) +")	");
			updQry.append(" AND	recordStatus  = 'U'				");

			quries.add(updQry.toString());

			paramsList.add(params);
			paramTypesList.add(paramTypes);
			
			updQry		= new StringBuffer();

			updQry.append(" UPDATE	 TransactionStatusDetails	SET	"); 
			updQry.append("		   statusCode = ?,			"); 
			updQry.append("		   updatedBy	= ? ,		"); 
			updQry.append("		   updatedDate	= GETDATE()	"); 
			updQry.append(" WHERE							");
			updQry.append(" rgtn IN	("+ (((String)txnInfo.get(1))) +")	"); 


			quries.add(updQry.toString());

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			params.add((String)txnInfo.get(2));
			paramTypes.add(0);
			params.add((String)txnInfo.get(3));
			paramTypes.add(0);
			
			paramsList.add(params);
			paramTypesList.add(paramTypes);
			
			Logger.log("updateTransactionStatus : "+ updQry.toString() +  "  \n  params : "  + params , "TransactionQuery.java", "TransactionQuery", null, Logger.INFO);

			try 
			{
				//Logger.log("in achBankAccountAddAction nested try quries: " + quries + " \n paramsList : " + paramsList, "RGAccount.java", "Account", null, Logger.INFO);
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)txnInfo.get(0));
			}
			catch(Throwable t)
			{
				Logger.log("Error in updateTransactionStatus", "TransactionQuery.java", "TransactionQuery", null, Logger.INFO);
			}
		}	

		catch(Throwable t)
		{
			Logger.log("Error in updateTransactionStatus", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL);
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
	
	public int addUpdateTransactionNotes(ArrayList notesData)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer query			= new StringBuffer();
		int result				= -1;
		try
		{
			if(((String)notesData.get(11)).equals(""))
			{
				query.append("	INSERT INTO TransactionNotes(	");
				query.append("		groupId,					");
				query.append("		loginId,					");
				query.append("		rgtn,						");
				query.append("		achId,						");
				query.append("		leadId,						");
				query.append("		notes,						");
				query.append("		height,						");
				query.append("		width,						");
				query.append("		status,						");
				query.append("		priority,					");
				query.append("		createdBy,					");
				query.append("		createdDate,				");
				query.append("		userId,						");
				query.append("		updatedBy,					");
				query.append("		updatedDate )				");
				query.append("	VALUES(							");
				query.append("		?,							");
				query.append("		?,							");
				query.append("		?,							");
				query.append("		?,							");
				query.append("		?,							");
				query.append("		?,							");
				query.append("		?,							");
				query.append("		?,							");
				query.append("		?,							");
				query.append("		?,							");
				query.append("		?,							");
				query.append("		GETDATE(),					");
				query.append("		?,							");
				query.append("		?,							");
				query.append("		GETDATE())					");

				params.add((String)notesData.get(0));   
				paramTypes.add(0);                                                                    
				params.add((String)notesData.get(1));                   
				paramTypes.add(0);                                        
				params.add((String)notesData.get(2));   
				paramTypes.add(0);                                        
				params.add((String)notesData.get(3));                   
				paramTypes.add(0);                                        
				params.add((String)notesData.get(4));                   
				paramTypes.add(0);                                        
				params.add((String)notesData.get(5));                   
				paramTypes.add(0);
				params.add((String)notesData.get(6));                   
				paramTypes.add(0);
				params.add((String)notesData.get(7));                   
				paramTypes.add(0);
				params.add((String)notesData.get(8));                   
				paramTypes.add(0);
				params.add((String)notesData.get(9));                   
				paramTypes.add(0);
				params.add((String)notesData.get(10));                   
				paramTypes.add(0);
				params.add((String)notesData.get(12));                   
				paramTypes.add(0);
				params.add((String)notesData.get(10));                   
				paramTypes.add(0);

				try
				{
					result = repository.retrieveIdentity(query, params, paramTypes,(String)notesData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in addUpdateTransactionNotes()", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL);
					result = -1;
				}
			}
			else
			{
				query.append(" UPDATE TransactionNotes SET	");
				query.append("		notes		= ?,		");  
				query.append("		height		= ?,		");	 
				query.append("		width		= ?,		");  
				query.append("		updatedBy	= ?,		");  
				query.append("		updatedDate	= GETDATE()	");  
				query.append(" WHERE tnId	= ?				");

				params.add(((String)notesData.get(5)).replaceAll("\n","<br/>"));                   
				paramTypes.add(0);
				params.add((String)notesData.get(6));                   
				paramTypes.add(0);
				params.add((String)notesData.get(7));                   
				paramTypes.add(0);
				params.add((String)notesData.get(10));                   
				paramTypes.add(0);
				params.add((String)notesData.get(11));                   
				paramTypes.add(0);

				try 
				{
					result = repository.executeQuery(query, params, paramTypes, (String)notesData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in addUpdateTransactionNotes()", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL);
					result = -1;
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in addUpdateTransactionNotes()", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL);
			result = -1;
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query  = null;
		}
		return result;
	}

	public int updateTransactionNotes(ArrayList notesData)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		int result						= -1;
		
		try
		{
			query.append(" UPDATE TransactionNotes SET	");
			query.append("		status		= ?,		");
			query.append("		height		= ?,		");
			query.append("		width		= ?,		");
			query.append("		updatedBy	= ?,		");
			query.append("		updatedDate	= GETDATE()	");
			query.append(" WHERE tnId	= ?				");

			params.add((String)notesData.get(0));                 
			paramTypes.add(0);
			params.add((String)notesData.get(1));
			paramTypes.add(0);
			params.add((String)notesData.get(2));
			paramTypes.add(0);
			params.add((String)notesData.get(3));
			paramTypes.add(0);
			params.add((String)notesData.get(4));
			paramTypes.add(0);

			try 
			{
				result = repository.executeQuery(query, params, paramTypes, (String)notesData.get(5));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateTransactionNotes()", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL);
				result = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateTransactionNotes()", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL);
			result = -1;
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query  = null;
		}
		return result;
	}
	
	public ArrayList getTransactionNotes(ArrayList notesData)
	{
		ArrayList result 	= new ArrayList();
		StringBuffer query 	= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT					");
		query.append("		tnId,				");//0
		query.append("		groupId,			");//1
		query.append("		loginId,			");//2
		query.append("		rgtn,				");//3
		query.append("		achId,				");//4
		query.append("		leadId,				");//5
		query.append("		notes,				");//6
		query.append("		height,				");//7
		query.append("		width,				");//8
		query.append("		status,				");//9
		query.append("		priority,			");//10
		query.append("		createdBy,			");//11
		query.append("		createdDate,		");//12
		query.append("		updatedBy,			");//13
		query.append("		updatedDate			");//14
		query.append(" FROM						");
		query.append("		TransactionNotes	");
		query.append(" WHERE				    ");
		query.append("		status = ?			");

		params.add((String)notesData.get(0));
		paramTypes.add(0);

		if(!((String)notesData.get(1)).equals(""))//loginId
		{
			query.append(" AND	loginId = ?			");

			params.add((String)notesData.get(1));
			paramTypes.add(0);
		}
		if(!((String)notesData.get(2)).equals(""))//rgtn
		{
			query.append(" AND	rgtn = ?			");

			params.add((String)notesData.get(2));
			paramTypes.add(0);
		}
		if(!((String)notesData.get(3)).equals(""))//achId
		{
			query.append(" AND	achId = ?			");

			params.add((String)notesData.get(3));
			paramTypes.add(0);
		}
		if(!((String)notesData.get(4)).equals(""))//leadId
		{
			query.append(" AND	leadId = ?			");

			params.add((String)notesData.get(4));
			paramTypes.add(0);
		}

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String)notesData.get(5));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionNotes", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL);
		}
		finally
		{
			query = null;
		}
		return result;
	}
	
	public String getFXConversion(ArrayList fxData)
	{
		TransactionDataObj txnDataObj = new TransactionDataObj();
		TransactionHandlerBean thb = new TransactionHandlerBean();
		GroupCurrencyRate groupCurrRate = new GroupCurrencyRate();

		txnDataObj.setTxnErrCode(null);
		txnDataObj.setTxnErrMsg(null);
		txnDataObj.setTxnErrParam(null);

		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();

		String programCode = "NORMAL", sendAmtMsg = " ", sendAmtErrCode = " ";

		String groupId	= (String)fxData.get(0);
		String sendMode	= (String)fxData.get(1); 
		String receiver	= (String)fxData.get(2); 
		String amount	= (String)fxData.get(3); 
		String deliveryOption = (String)fxData.get(4); 
		String sendCountry = (String)fxData.get(5);
		String recvCountry = (String)fxData.get(6);
		String loginId = (String)fxData.get(7);
		String userId = (String)fxData.get(8);
		String destAmount = (String)fxData.get(9);

		if(amount.equals(""))
		{
			amount = destAmount;

			if((sendCountry.split("-")[0]).equals("CA"))
				sendMode	= "PAD-FDA"; 
			else if((sendCountry.split("-")[0]).equals("US"))
				sendMode	= "ACH-FDA"; 			
			else
				sendMode	= "CIP-FDA";
		}

		if(loginId.equals("DUMMYLOGINID"))
		{
			deliveryOption = recvCountry.split("-")[0] + "-" + recvCountry.split("-")[1] + "-DC-Direct Credit";
		}

		Logger.log("Login ID : "  + loginId + "\n" + "sendMode : " + sendMode + "\n" + "receiver : " + receiver + "\n" + "amount : " + amount + "\n" + "deliveryOption : " + deliveryOption, "TransactionQueries.java", "TransactionQueries", null, Logger.INFO);

		programCode = sendMode.split("-")[1];
		sendMode	= sendMode.split("-")[0];
		//Validate Parameter

		if(!programCode.equals("FDA"))
		{
			if(receiver.equals("NewRecv"))
			{	
				receiver = groupId + "~" + userId + "~" + loginId + "~" + "DUMMY" +"~3~"+ deliveryOption + "~DUMMY~RECV";
			}
	
			Logger.log("Login ID : "  + loginId + "\n" + "sendMode : " + sendMode + "\n" + "receiver : " + receiver + "\n" + "amount : " + amount + "\n" + "deliveryOption : " + deliveryOption, "TransactionQueries.java", "TransactionQueries", null, Logger.INFO);
	
			//Transaction Part
			//TransactionController txnControllerSTS = new TransactionController();
			String recvGroupId			= receiver.split("~")[0];
			String recvUserId			= receiver.split("~")[1];
			String recvLoginId			= receiver.split("~")[2];
			String recvNickName			= receiver.split("~")[3];
			String recvRoleId			= receiver.split("~")[4];
			String receiveModeCode		= receiver.split("~")[5];
			String receiveRoleType		= receiver.split("~")[7];
	
			//Set Sender Details
			txnDataObj.setSendGroupId(groupId);
			txnDataObj.setSendLoginId(loginId);
			txnDataObj.setSendUserId(userId);
	
			if(!loginId.equals("DUMMYLOGINID"))
			{
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
				query       = new StringBuffer();
	
				query.append(" SELECT					");
				query.append("		b.roleId,			");
				query.append("		b.roleName,			");
				query.append("		b.roleType			");		
				query.append(" FROM						");
				query.append(" 		UserMaster a, role_mst b ");
				query.append(" WHERE					");
				query.append("		a.roleId = b.roleId	");
				query.append(" AND	a.groupId = ?		");
				query.append(" AND  a.loginId = ?		");
				query.append(" AND  a.userId = ?		");
	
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
					Logger.log("Error in getFXConversion", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL);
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
	
					txnDataObj.setSendRoleId(temp[0]);
					txnDataObj.setSendRoleName(temp[1]);
					txnDataObj.setSendRoleType(temp[2]);
				}
			}
			else
			{
				txnDataObj.setSendRoleId("2");
				txnDataObj.setSendRoleName("SENDER");
				txnDataObj.setSendRoleType("SEND");
			}
	
			//Set Receiver Details
			txnDataObj.setRecvGroupId(recvGroupId);
			txnDataObj.setRecvUserId(recvUserId);
			txnDataObj.setRecvLoginId(recvLoginId);
			txnDataObj.setRecvNickName(recvNickName);
			txnDataObj.setRecvRoleId(recvRoleId);
			txnDataObj.setRecvRoleType(receiveRoleType);
	
			//Set Transaction Details
			txnDataObj.setProgramCode(programCode);
	
			txnDataObj.setSendCountryCode(sendCountry.split("-")[0]);
			txnDataObj.setSendCurrencyCode(sendCountry.split("-")[1]);
			txnDataObj.setRecvCountryCode(recvCountry.split("-")[0]);
			txnDataObj.setRecvCurrencyCode(recvCountry.split("-")[1]);
	
			if(programCode.equals("FDA") || programCode.equals("PAYMENTFDA"))
			{
				txnDataObj.setTransactionDestinationAmount(""+amount); //Set Destination Amount
	
				if(txnDataObj.getTransactionDestinationAmount() == null || txnDataObj.getTransactionDestinationAmount().equals("null"))
					txnDataObj.setTransactionDestinationAmount("0");
			}
			else
			{
				txnDataObj.setTransactionAmount(amount);
	
				if(txnDataObj.getTransactionAmount() == null || txnDataObj.getTransactionAmount().equals("null"))
					txnDataObj.setTransactionAmount("0");
			}
	
			txnDataObj.setSendModeCode(sendMode);		
	
			txnDataObj.setReceiveModeCode(receiveModeCode);
	
			boolean isRiskLimitCompatible = false;
	
			try
			{
				if(programCode.equals("FDA") || programCode.equals("PAYMENTFDA"))
				{
					thb.getFixDestAmtTransactionData(txnDataObj); 
					txnDataObj.setTransactionDestinationAmount(""+amount); //Set Destination Amount
				}
				else
				{
					thb.getTransactionData(txnDataObj); 
				}
	
				isRiskLimitCompatible = txnDataObj.isRiskLimitCompatible();			
			}
			catch(Throwable t)
			{
				sendAmtMsg = "Error: Record Not Added. " + t;
			}
	
			Logger.log("Login ID : "  + loginId + "\n" + "isRiskLimitCompatible : " + isRiskLimitCompatible + "\n" + "txnDataObj.isFeeDefine() : " + txnDataObj.isFeeDefine() + "\n" + "txnDataObj.isCurrencyRateDefine() : " + txnDataObj.isCurrencyRateDefine() + "\n" + "txnDataObj.isServiceChargeDefine() : " + txnDataObj.isServiceChargeDefine() + "\n" + "txnDataObj.getTxnErrCode() : " + txnDataObj.getTxnErrCode() + "\n" + "txnDataObj.getTxnErrMsg() : " + txnDataObj.getTxnErrMsg(), "TransactionQueries.java", "TransactionQueries", null, Logger.INFO);
	
			Logger.log("Txn : Login ID : "  + loginId + "\n" 
						+ "sendModeCode : " + txnDataObj.getSendModeCode() + "\n" 
						+ "programCode : " + txnDataObj.getProgramCode() + "\n" 
						+ "sendAmount : " + txnDataObj.getTransactionAmount() + "\n" 
						+ "recvAmount : " + txnDataObj.getTransactionDestinationAmount() + "\n" 
						+ "conversionRate : " + txnDataObj.getConversionRate() + "\n" 
						+ "groupTxnSpread : " + txnDataObj.getGroupTxnSpread() + "\n" 
						+ "rgTxnSpread : " + txnDataObj.getRgTxnSpread() + "\n" 
						+ "totalSpread : " + txnDataObj.getTotalSpread() + "\n" 
						+ "merchTxnSpread : " + txnDataObj.getMerchTxnSpread()  + "\n" 
						+ "spreadflatPercFlag : " + txnDataObj.getCurrRateFlatPercFlag() + "\n" 
						+ "groupTxnFee : " + txnDataObj.getGroupTxnFee() + "\n" 
						+ "custTxnFee : " + txnDataObj.getCustTxnFee() + "\n" 
						+ "feeFlatPercFlag : " + txnDataObj.getFeeFlatPercFlag() + "\n" 
						+ "groupServiceCharge : " + txnDataObj.getGroupServiceCharge() + "\n" 
						+ "custServiceCharge : " + txnDataObj.getCustServiceCharge() + "\n" 
						+ "serviceChargeFlatPercFlag : " + txnDataObj.getServiceChargeFlatPercFlag() + "\n" 
						+ "fircFlag : " + txnDataObj.getFircFlag() + "\n" 
						+ "fircFee : " + txnDataObj.getFircFee() + "\n" 
						+ "recvLoginId : " + txnDataObj.getRecvLoginId() + "\n" 
						+ "recvRoleId : " + txnDataObj.getRecvRoleId() + "\n" 
						+ "groupTransactionId : " + txnDataObj.getGroupTransactionId()
						, "TransactionQueries.java", "TransactionQueries", null, Logger.INFO);
	
			if(isRiskLimitCompatible)
			{
				if(txnDataObj.isFeeDefine() && txnDataObj.isCurrencyRateDefine() && txnDataObj.isServiceChargeDefine() && (txnDataObj.getTxnErrCode() == null || txnDataObj.getTxnErrCode().equals("")))
				{
					//Final Send Amount				
				}
				else
				{
					sendAmtMsg = txnDataObj.getTxnErrMsg();
					sendAmtErrCode = txnDataObj.getTxnErrCode();
				}
			}
			else
			{
				sendAmtMsg = txnDataObj.getTxnErrMsg();
				sendAmtErrCode = txnDataObj.getTxnErrCode();
			}
			//End Transaction Part
	
			DecimalFormat df = new DecimalFormat("0.00");
//			DecimalFormat df 			= new DecimalFormat("#.00#############"); // added by Rohan Lad to match client requirement of no rounding off given on email 12/Dec/2024
	
			String conversionRate = "0.0";
				
			conversionRate = String.valueOf(Double.parseDouble("" + txnDataObj.getConversionRate()) - (Double.parseDouble("" + txnDataObj.getConversionRate()) * Double.parseDouble("" + txnDataObj.getTotalSpread())));
	
			if(conversionRate.substring(conversionRate.indexOf('.')+1,conversionRate.length()).length() > 2)
			{
				conversionRate = conversionRate.substring(0,conversionRate.indexOf('.')+3);
			}
	
			if(programCode.equals("FDA") || programCode.equals("PAYMENTFDA"))
			{
				return df.format(Double.parseDouble(""+txnDataObj.getTransactionDestinationAmount())) +  
				"|" + df.format(Double.parseDouble(""+conversionRate)) + 
				"|" + df.format(Double.parseDouble(""+(Double.parseDouble("" + txnDataObj.getGroupTxnFee()) + Double.parseDouble("" + txnDataObj.getCustTxnFee())))) +  
				"|" + df.format(Double.parseDouble(""+ txnDataObj.getTransactionAmount())) +
				"|" + sendAmtMsg + 
				"|" + isRiskLimitCompatible + 
				"|" + recvCountry.split("-")[1] + 
				"|" + sendAmtErrCode;
			}
			else
			{
				return df.format(Double.parseDouble(""+txnDataObj.getTransactionDestinationAmount())) +  
				"|" + df.format(Double.parseDouble(""+conversionRate)) + 
				"|" + df.format(Double.parseDouble(""+(Double.parseDouble("" + txnDataObj.getGroupTxnFee()) + Double.parseDouble("" + txnDataObj.getCustTxnFee())))) +  
				"|" + df.format(Double.parseDouble(""+ (Double.parseDouble("" + amount) - (Double.parseDouble("" + txnDataObj.getGroupTxnFee()) + Double.parseDouble("" + txnDataObj.getCustTxnFee()))))) +
				"|" + sendAmtMsg + 
				"|" + isRiskLimitCompatible + 
				"|" + sendCountry.split("-")[1] + 
				"|" + sendAmtErrCode;
			}
		}
		else
		{	
			String conversionRate = "0.0";
			String totalSpread = "0.0";
			String totalFee = "0.0";
			
			if((sendCountry.split("-")[0]).equals("CA"))
			{
				sendMode = "PAD"; 
				totalFee = "4.0";
			}
			else
			{
				sendMode = "CIP";
				totalFee = "0.0";
			}

			result = new ArrayList();	

			try
			{
				result = groupCurrRate.getExchangeRate(groupId, sendCountry.split("-")[0], sendCountry.split("-")[1],recvCountry.split("-")[0],recvCountry.split("-")[1],sendMode,"NORMAL","MIN","2");//groupCurrencyrateCntrl
			}
			catch(Throwable t)
			{
				Logger.log("Error in getExchangeRate : ", "getQTStatistics.jsp", "getQTStatistics", t, Logger.CRITICAL);
			}

			DecimalFormat df = new DecimalFormat("0.00");

			if(result != null && result.size() > 0)
			{
				String [] temp	= (String [])result.get(0);
				conversionRate	= temp[0];
				totalSpread	= temp[5];
				//Conversion rate after applying the total spread
				conversionRate = String.valueOf(Double.parseDouble(conversionRate) - (Double.parseDouble(conversionRate) * Double.parseDouble(totalSpread)));

				if(conversionRate.substring(conversionRate.indexOf('.')+1,conversionRate.length()).length() > 2)
				{
					conversionRate = conversionRate.substring(0,conversionRate.indexOf('.')+3);
				}
			}
			
			return ("0" +  
			"|" + df.format(Double.parseDouble(""+conversionRate)) + 
			"|" + totalFee +  
			"|" + Math.round((Double.parseDouble(""+amount) / Double.parseDouble(""+conversionRate))+Double.parseDouble(totalFee)) +
			"|" + "0" + 
			"|" + "0" + 
			"|" + EnvProperties.getFieldName("label.common.currency." + recvCountry.split("-")[1], "en") +
			"|" + "0");	
		}
	}
	
	public HashMap getTxnNotesList(String rgtnList, String loginIdList, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();
		HashMap txnNotesMap			= new HashMap();

		if(rgtnList!=null && !rgtnList.equals(""))
		{
			String [] rgtnListArr = rgtnList.split(",");
			String [] loginIdListArr = loginIdList.split(",");

			query.append(" SELECT							");
			query.append("		tnId,						");//0
			query.append("		groupId,					");//1
			query.append("		loginId,					");//2
			query.append("		rgtn,						");//3
			query.append("		achId,						");//4
			query.append("		leadId,						");//5
			query.append("		notes,						");//6
			query.append("		height,						");//7
			query.append("		width,						");//8
			query.append("		status,						");//9
			query.append("		priority,					");//10
			query.append("		createdBy,					");//11
			query.append("		createdDate,				");//12
			query.append("		updatedBy,					");//13
			query.append("		updatedDate					");//14
			query.append(" FROM								");
			query.append("		TransactionNotes			");
			query.append(" WHERE							");
			query.append("		status = 'A'				");
			query.append(" AND	(							");
				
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

			query.append("  OR											");

			if(loginIdListArr.length > 0)
			{
				query.append("loginId IN	( ");

				for(int count = 0 ; count < loginIdListArr.length ; count++)
				{
					if(count == (loginIdListArr.length-1))	
						query.append("? )	");
					else if((count+1) % 999 == 0)
						query.append("? ) OR	loginId	IN ( ");
					else
						query.append("?, ");
				
					params.add(loginIdListArr[count]);
					paramTypes.add(0);
				}
			}
			
			query.append("  )											");

			try
			{
				result = repository.getRepositoryItems(query,params,paramTypes, groupId);

				ArrayList docUploadListKYC = new ArrayList();

				if(result != null && result.size() > 0)
				{
					for(int x=0; x < result.size(); x++)
					{
						String [] temp	= (String [])result.get(x);

						if(temp[2] != null && !temp[2].equals(""))//loginId
							txnNotesMap.put(temp[2],temp);
						else if(temp[3] != null && !temp[3].equals("") && !temp[3].equals("0"))//rgtn
							txnNotesMap.put(temp[3],temp);
					}
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in getTxnNotesList", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL);
			}
			finally
			{
				params     = null;
				paramTypes = null;
				query = null;
			}
		}
		return txnNotesMap;
	}
	
	public ArrayList getTransactionNotesHistory(ArrayList notesData)
	{
		ArrayList result 	= new ArrayList();
		StringBuffer query 	= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT					");
		query.append("		tnhId,				");//0
		query.append("		tnId,				");//1
		query.append("		groupId,			");//2
		query.append("		userId,				");//3
		query.append("		loginId,			");//4
		query.append("		rgtn,				");//5
		query.append("		achId,				");//6
		query.append("		leadId,				");//7
		query.append("		notes,				");//8
		query.append("		height,				");//9
		query.append("		width,				");//10
		query.append("		status,				");//11
		query.append("		priority,			");//12
		query.append("		triggerDate,		");//13
		query.append("		updatedBy,			");//14
		query.append("		updatedDate			");//15
		query.append(" FROM						");
		query.append("		TransactionNotesHistory	");
		query.append(" WHERE				    ");
		query.append("		groupId = ?			");
		query.append(" AND	userId = ?			");
		query.append(" ORDER BY					");
		query.append("		updatedDate desc	");

		params.add((String)notesData.get(0));
		paramTypes.add(0);
		params.add((String)notesData.get(1));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)notesData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionNotes", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL);
		}
		finally
		{
			query = null;
		}
		return result;
	}
	
	public int updateTxnPurpose(ArrayList lstTransactionUpdateList)
	{
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updateQry		        = new StringBuffer();
		ArrayList quries	                = new ArrayList();
		int updateResult		            = -1;

		try
		{
			updateQry		= new StringBuffer();

			updateQry.append(" UPDATE Transactions SET	");
			updateQry.append("		fircPurpose = ?		");
			updateQry.append(" WHERE rgtn = ?			");	
			updateQry.append(" AND sendGroupId = ?		");
			updateQry.append(" AND sendUserId = ?		");
			updateQry.append(" AND sendLoginId = ?		");
			
			quries.add(updateQry.toString());

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)lstTransactionUpdateList.get(3));
			paramTypes.add(0);

			params.add((String)lstTransactionUpdateList.get(2));
			paramTypes.add(0);	
			
			params.add((String)lstTransactionUpdateList.get(4));
			paramTypes.add(0);	

			params.add((String)lstTransactionUpdateList.get(5));
			paramTypes.add(0);	

			params.add((String)lstTransactionUpdateList.get(6));
			paramTypes.add(0);	

			paramsList.add(params);
			paramTypesList.add(paramTypes);
			
			updateQry		= new StringBuffer();

			updateQry.append(" UPDATE TransactionStatusDetails SET		");
			updateQry.append("		statusRemarks = ?,					");
			updateQry.append("		updatedBy = ?,						");
			updateQry.append("		updatedDate = GETDATE()				");
			updateQry.append(" WHERE rgtn = ?							");		
			
			quries.add(updateQry.toString());

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)lstTransactionUpdateList.get(0));
			paramTypes.add(0);

			params.add((String)lstTransactionUpdateList.get(1));
			paramTypes.add(0);

			params.add((String)lstTransactionUpdateList.get(2));
			paramTypes.add(0);
			
			paramsList.add(params);
			paramTypesList.add(paramTypes);

			try 
			{				
				updateResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)lstTransactionUpdateList.get(4));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateTxnPurpose", "TransactionQueries.jsp", "TransactionQueries", t, Logger.CRITICAL);
				updateResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateTxnPurpose", "TransactionQueries.jsp", "TransactionQueries", t, Logger.CRITICAL);
			updateResult = -1;
		}
		finally
		{
			params     = null;
			paramTypes = null;
			updateQry  = null;
			quries	   = null;
			paramsList = null;
			paramTypesList = null;
		}
		return updateResult;
	}

	public ArrayList getSender1stTxn(ArrayList txnCorridorData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	
		
		query.append(" SELECT 												");
		query.append("		CONVERT(VARCHAR,MIN(a.bookingDate),106),		 ");//0
		query.append("		a.sendLoginId					");//1
		query.append("	FROM 								");
		query.append("		Transactions a					");
		query.append("	WHERE 								");
		query.append("		a.sendGroupId		= ?			");
		query.append("	AND	a.sendLoginId		= ?			");		

		params.add((String)txnCorridorData.get(0));
		paramTypes.add(0);
		params.add((String)txnCorridorData.get(1));
		paramTypes.add(0);

		if(!((String)txnCorridorData.get(2)).equals(""))
		{
			query.append("	AND	a.sendCountryCode	= ?		");
			params.add((String)txnCorridorData.get(2));
			paramTypes.add(0);
		}

		if(!((String)txnCorridorData.get(3)).equals(""))
		{
			query.append("	AND	a.sendCurrencyCode	= ?		");
			params.add((String)txnCorridorData.get(3));
			paramTypes.add(0);
		}
		if(!((String)txnCorridorData.get(4)).equals(""))
		{
			query.append("	AND	a.recvCountryCode	= ?		");
			params.add((String)txnCorridorData.get(4));
			paramTypes.add(0);
		}
		if(!((String)txnCorridorData.get(5)).equals(""))
		{
			query.append("	AND	a.recvCurrencyCode	= ?		");
			params.add((String)txnCorridorData.get(5));
			paramTypes.add(0);
		}		
		
		query.append("	GROUP by a.sendLoginId				");
		
		try
		{
			//Logger.log("getSender1stTxn", "TransactionQueries.java", "TransactionQueries", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)txnCorridorData.get(0));
		}
		catch(Throwable t)
		{			 
			Logger.log("Error in getSender1stTxn", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query = null;
		}

		return result;
	}

	public ArrayList getCustBankAccDetails(ArrayList custData)
	{
		ArrayList<Object> params			= new ArrayList<Object>();
		ArrayList<Integer> paramTypes		= new ArrayList<Integer>();
		StringBuffer query					= new StringBuffer();
		ArrayList result					= new ArrayList();
		
		query.append(" SELECT DISTINCT						");
		query.append("		bankName,						");//0
		query.append("		accountNo,						");//1
		query.append("		bankBranch,						");//2
		query.append("		traceNo,						");//3
		query.append("		swiftCode,						");//4
		query.append("		bsbCode,						");//5
		query.append("		countryCode						");//6
		query.append("	FROM								");
		query.append("		TxnCipDtls a,			 		");
		query.append("		TransactionS b, 				");
		query.append("		TransactionStatusDetails c 		");
		query.append("	WHERE								");
		query.append("		 a.rgtn = b.rgtn				");
		query.append("	AND	 a.rgtn = c.rgtn				");
		query.append("	AND  c.recordStatus ='A'			");
		query.append("	AND  c.statusCode not in(301,302,303)");
		query.append("	AND  b.sendLoginId = ?				");
		query.append("	AND  b.sendCountryCode = ?			");
		query.append("	AND  b.sendModeCode = ?				");

		params.add((String)custData.get(0));
		paramTypes.add(0);
		params.add((String)custData.get(1));
		paramTypes.add(0);
		params.add((String)custData.get(2));
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)custData.get(3));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCustBankAccDetails", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}

	public boolean isCheckUserLastTxn(String groupId, String userId, String loginId, String CountryCode, String CurrencyCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData 			= new ArrayList();
		boolean result 					= true;
		StringBuffer selectQry			= new StringBuffer();

		selectQry.append("  select a.rgtn from transactions a , TransactionStatusDetails b  ");
		selectQry.append("  where a.sendGroupId = ?      									");
		selectQry.append("  AND a.sendUserId = ?			      							");
		selectQry.append("  AND a.sendLoginId = ?					      					");
		selectQry.append("  AND a.sendCountryCode 	= ?					      				");
		selectQry.append("  AND a.sendCurrencyCode  = ?					      				");
		selectQry.append("  AND a.rgtn = b.rgtn      										");
		selectQry.append("  AND b.statusCode = 203      									");

		params.add(groupId.toUpperCase());
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);
		params.add(loginId);
		paramTypes.add(0);
		params.add(CountryCode);
		paramTypes.add(0);
		params.add(CurrencyCode);
		paramTypes.add(0);

		try
		{			
			recordData = repository.getRepositoryItems(selectQry, params, paramTypes,groupId.toUpperCase());		

			if(recordData != null && recordData.size() > 0)
			{	
				result = false;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in isCheckUserLastTxn", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL);
			recordData = null;
		}
		finally
		{
			params          = null;
			paramTypes      = null;
			recordData      = null;
			selectQry		= null;
		}	

		return result;
	}
	
	public ArrayList getRequestMoneyDetails(String rmId, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		insQry.append(" SELECT  ");
		insQry.append("		recvFirstName,	");  
		insQry.append("		recvLastName,	");  
		insQry.append("		sendFirstName,	");  
		insQry.append("		sendLastName,	");  
		insQry.append("		nickName,		");  
		insQry.append("		emailId,		"); 
		insQry.append("		recvMobileNo	"); 
		insQry.append("	FROM RequestMoney "); 		
		insQry.append("	WHERE rmId = ?	");																	
																				
		params.add(rmId);
		paramTypes.add(0);

		insQry.append(" ORDER BY createdDate DESC ");

		try
		{
			result = repository.getRepositoryItems(insQry, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRequestMoneyDetails", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL);
		}
		finally
		{
			insQry      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	public ArrayList txnRiskScoreData(String groupId, String rgtn)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
		
		query.append(" SELECT								");
		query.append("		riskScoreDtls	 				");				
		query.append(" FROM									");
		query.append("		TxnRiskScoreDetails				");  
		query.append(" WHERE								");			
		query.append("		rgtn	= ?						");
																					
		params.add(rgtn);
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in TransactionQueries.java", "TransactionQueries.jsp", "TransactionQueries", t, Logger.CRITICAL);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		
		return result;	
	}
	
	public int insertTransactionLimitDetails(ArrayList txnLimitData)
	{  
		ArrayList quries		        = new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;
		
		try
		{		
			insQry.append(" INSERT INTO TransactionLimitDetails (	");
			insQry.append(" rgtn,						");		//0	
			insQry.append(" groupId,					");		//1
			insQry.append(" userId,						");		
			insQry.append(" loginId,					");		
			insQry.append(" roleId,						");			
			insQry.append(" bookingDate,				");		
			insQry.append(" sendCountryCode,			");		
			insQry.append(" sendCurrencyCode,			");	
			insQry.append(" sendAmount,					");	
			insQry.append(" conversionRate,				");		
			insQry.append(" countryCodeUS,				");
			insQry.append(" currencyCodeUS,				");	
			insQry.append(" sendAmountUS,				");	
			insQry.append(" conversionRateUS			");		
			insQry.append(" ) VALUES (					");
			insQry.append(" ? ,							");
			insQry.append(" ? ,							");
			insQry.append(" ? ,							");
			insQry.append(" ? ,							");
			insQry.append(" ? ,							");
			insQry.append(" ? ,							");
			insQry.append(" ? ,							");
			insQry.append(" ? ,							");
			insQry.append(" ? ,							");
			insQry.append(" ? ,							");
			insQry.append(" ? ,							");
			insQry.append(" ? ,							");
			insQry.append(" ? ,							");
			insQry.append(" ?)							");							     
																																																																																   
			params.add((String)txnLimitData.get(0));//rgtn
			paramTypes.add(0);
			params.add((String)txnLimitData.get(1));//groupId
			paramTypes.add(0);
			params.add((String)txnLimitData.get(2));//userId
			paramTypes.add(0);
			params.add((String)txnLimitData.get(3));//loginId
			paramTypes.add(0);
			params.add((String)txnLimitData.get(4));//roleId
			paramTypes.add(0);
			params.add((String)txnLimitData.get(5));//bookingDate
			paramTypes.add(0);
			params.add((String)txnLimitData.get(6));//sendCountryCode
			paramTypes.add(0);
			params.add((String)txnLimitData.get(7));//sendCurrencyCode
			paramTypes.add(0);
			params.add((String)txnLimitData.get(8));//sendAmount
			paramTypes.add(0);
			params.add((String)txnLimitData.get(9));//conversionRate
			paramTypes.add(0);
			params.add((String)txnLimitData.get(10));//countryCodeUS
			paramTypes.add(0);
			params.add((String)txnLimitData.get(11));//currencyCodeUS
			paramTypes.add(0);
			params.add((String)txnLimitData.get(12));//sendAmountUS
			paramTypes.add(0);
			params.add((String)txnLimitData.get(13));//conversionRateUS
			paramTypes.add(0);
				
			try 
			{
				insertResult = repository.executeQuery(insQry, params, paramTypes, (String)txnLimitData.get(1));
				
			}
			catch (Throwable t) 
			{
				Logger.log("Error in insertTransactionLimitDetailsInsert", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL);
				insertResult = -1;
			}
			
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertTransactionLimitDetails", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL);
			insertResult = -1;
		}
		finally
		{
			insQry      = null;
			params      = null;
			paramTypes  = null;
		}
		return insertResult;
	}
	
	public int addUserOTPDetails(ArrayList otpInfo)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;

		try
		{
				insQry.append(" INSERT INTO UserOTPDetails (");
				insQry.append("		groupId,				");
				insQry.append("		userId,					");
				insQry.append("		txnType,				");
				insQry.append("		URL,					");
				insQry.append("		expiryDate,				");
				insQry.append("		statusFlag,				");
				insQry.append("		createdBy,				"); 
				insQry.append("		createdDate,			");								
				insQry.append("		updatedBy,				"); 
				insQry.append("		updatedDate) VALUES (	"); 
				insQry.append("		?, ?, ? , ?, ?, ?, ?,GETDATE(), ?,GETDATE())	    ");

				params.add((String)otpInfo.get(0));
				paramTypes.add(0);
				params.add((String)otpInfo.get(1));
				paramTypes.add(0);
				params.add((String)otpInfo.get(2));
				paramTypes.add(0);
				params.add((String)otpInfo.get(3));
				paramTypes.add(0);
				params.add((String)otpInfo.get(4));
				paramTypes.add(0);
				params.add((String)otpInfo.get(5));
				paramTypes.add(0);
				params.add((String)otpInfo.get(6));
				paramTypes.add(0);
				params.add((String)otpInfo.get(7));
				paramTypes.add(0);
		
				try 
				{
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)otpInfo.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in addUserOTPDetails", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL);
					insertResult = -1;
				}
				finally
				{
					insQry	   = null;
					params     = null;
					paramTypes = null;	
				}
		}
		catch(Throwable t)
		{
			Logger.log("Error in addUserOTPDetails", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL);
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
	
	public int addTxnAcceptanceStatus(ArrayList txnStatus)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;

		try
		{
			insQry.append(" INSERT INTO transactionAcceptanceStatus(	");
			insQry.append("		rgtn,									");
			insQry.append("		sendGroupId,							");
			insQry.append("		sendUserId,								");
			insQry.append("		sendLoginId,							");
			insQry.append("		createdDate,							");
			insQry.append("		accptStatus,createdBy) VALUES (			"); 
			insQry.append("		?, ?, ?, ?, GETDATE(),?,?)				");

			params.add((String)txnStatus.get(0));
			paramTypes.add(0);
			params.add((String)txnStatus.get(1));
			paramTypes.add(0);
			params.add((String)txnStatus.get(2));
			paramTypes.add(0);
			params.add((String)txnStatus.get(3));
			paramTypes.add(0);
			params.add((String)txnStatus.get(4));
			paramTypes.add(0);
			params.add((String)txnStatus.get(3));
			paramTypes.add(0);

			try 
			{
				insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)txnStatus.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in addTxnAcceptanceStatus", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL);
				insertResult = -1;
			}
			finally
			{
				insQry	   = null;
				params     = null;
				paramTypes = null;	
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in addTxnAcceptanceStatus", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL);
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
	
	public int updateUserOTPDetails(String url, String groupId,String userId,int ulId)
	{ 
		ArrayList<Object> params					= new ArrayList<Object>();
		ArrayList<Integer> paramTypes				= new ArrayList<Integer>();
		StringBuffer updQry		                    = new StringBuffer();	
		int updateResult 							= -1;

		try
		{		
			updQry.append(" UPDATE UserOTPDetails SET	");
			updQry.append("		URL				= ?		");
			updQry.append("	WHERE 						");
			updQry.append("		groupId			= ?		");	
			updQry.append("	AND	userId			= ?		");	
			updQry.append("	AND	ulId			= ?		");	
			
			params.add(url);
			paramTypes.add(0);
			params.add(groupId);
			paramTypes.add(0);
			params.add(userId);
			paramTypes.add(0);
			params.add(ulId);
			paramTypes.add(1);
			
			Logger.log("updateUserOTPDetails update queryyyyyyyy "+updQry+" params " +params, "TransactionQueries.java", "TransactionQueries", null, Logger.INFO);

			updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateUserOTPDetails update", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL);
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
	
	public int updateTxnDetails(ArrayList formData)
	{      
		ArrayList<ArrayList<Object>> paramsList 		= new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList 	= new ArrayList<ArrayList<Integer>>();
		ArrayList quries	            				= new ArrayList();
		StringBuffer updQry             				= new StringBuffer();
		ArrayList<Object> params						= null;
		ArrayList<Integer> paramTypes					= null;
		int updateResult                				= -1;
		
		try
		{
			int result = checkPromoDtls((String)formData.get(3),(String)formData.get(0));

			if (result == 1)
			{
				updQry.append(" UPDATE	transactions  SET		");

				if(((String)formData.get(7)).equals("FD"))
				{	
					updQry.append("		groupTxnFee		= '0',		");
				}
				else if(((String)formData.get(7)).equals("FW"))
				{
					updQry.append("		groupTxnFee		= '0',		");
					updQry.append("		custTxnFee		= '0',		");
				}
				else if(((String)formData.get(7)).equals("EP") && ((String)formData.get(8)).equals("TECHMAHINDRA"))
				{
					updQry.append("		groupTxnFee		= '236',		");
					updQry.append("		custTxnFee		= '0',		");
				}

				updQry.append("		sendAmount		= ?,		");
				updQry.append("		conversionRate	= ?			");	
				updQry.append(" WHERE	sendGroupId	= ?			");
				updQry.append(" AND	sendUserId		= ?			");
				updQry.append(" AND	sendLoginId		= ?			");
				updQry.append(" AND	rgtn			= ?			");

				quries.add(updQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();


				params.add((String)formData.get(6));//sendAmount
				paramTypes.add(0);
				params.add((String)formData.get(4));//conversionRate
				paramTypes.add(0);
				params.add((String)formData.get(0));//sendGroupId
				paramTypes.add(0);
				params.add((String)formData.get(1));//sendUserId
				paramTypes.add(0);
				params.add((String)formData.get(2));//sendLoginId
				paramTypes.add(0);						
				params.add((String)formData.get(3));//rgtn
				paramTypes.add(0);

				paramsList.add(params);
				paramTypesList.add(paramTypes);

				updQry = new StringBuffer();

				updQry.append(" UPDATE TransactionStatusDetails SET			");
				updQry.append(" 	serviceTaxAmt	= ? 					");	
				updQry.append(" WHERE	rgtn	= ?							");

				quries.add(updQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)formData.get(5));//serviceTaxAmt
				paramTypes.add(0);
				params.add((String)formData.get(3));//rgtn
				paramTypes.add(0);

				paramsList.add(params);
				paramTypesList.add(paramTypes);
				
				try 
				{
					updateResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)formData.get(0));
					Logger.log("query :"+quries + " \nparams : "+paramsList, "TransactionQueries.java", "TransactionQueries", null, Logger.INFO);
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateTxnDetails", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL);
					updateResult = -1;
				}	
			}
			else
			{
				updateResult = -1;
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in updateTxnDetails", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL);
			updateResult = -1;
		}
		finally{
			
			updQry     = null;
			params     = null;
			paramTypes = null;
		}

		return updateResult;
	}
	
	public int checkPromoDtls(String rgtn,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result 						= 1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT rgtn, promoId, value FROM PromoBenefits WHERE rgtn = ?");

		params.add(rgtn);
		paramTypes.add(0);

		try
		{
			//Logger.log("checkPromoDtls : "+selectRecordQry.toString(), "TransactionQueries.java", "TransactionQueries", null, Logger.INFO);
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);
			
			if(recordData != null && recordData.size() > 0)
			{	
				result = 1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkPromoDtls", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL);
			recordData = null;
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			recordData 	= null;			
		}		

		return result;
	}	
	
	public ArrayList getRequestMoneyRecv(String rmId, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		query.append(" SELECT							");					
		query.append("		groupId,	 				");// 0   
		query.append("		loginId, 					");// 1  
		query.append("		nickName,					");// 2
		query.append("		registrationDate, 			");// 3 
		query.append("		recvFirstName,				");// 4 
		query.append("		recvMiddleName,				");// 5
		query.append("		recvLastName,				");// 6   
		query.append("		gender,						");// 7  
		query.append("		dob,						");// 8  
		query.append("		address1,					");// 9
		query.append("		countryCode,				");// 10 
		query.append("		state,						");// 11
		query.append("		city,						");// 12
		query.append("		pinCode,					");// 13
		query.append("		emailId,					");// 14
		query.append("		resPhone,					");// 15
		query.append("		offPhone,					");// 16
		query.append("		recvMobileNo,				");// 17
		query.append("		fax,						");// 18
		query.append("		receiveModeCode,			");// 19
		query.append("		accHolderName,				");// 20
		query.append("		accNumber,					");// 21
		query.append("		accType,					");// 22
		query.append("		micr,						");// 23
		query.append("		bankName,					");// 24
		query.append("		bankBranch,					");// 25
		query.append("		bankCity,					");// 26
		query.append("		bankState,					");// 27
		query.append("		isSameBank,					");// 28
		query.append("		nearestLogisticCity,		");// 29
		query.append("		sendAmount,					");// 30
		query.append("		sendCountryCode,			");// 31
		query.append("		sendCurrencyCode,			");// 32
		query.append("		status,						");// 33
		query.append("		sendFirstName,				");// 34
		query.append("		sendLastName,				");// 35
		query.append("		sendMobileNo,				");// 36 
		query.append("		createdBy,					");// 37
		query.append("		CONVERT(VARCHAR, createdDate, 100)	");	// 38   
		query.append(" FROM								");
		query.append("		RequestMoney 				");  
		query.append(" WHERE							");			
		query.append("		rmId	= ?					");						
		query.append(" ORDER BY createdDate DESC		");
																
		params.add(rmId);										
		paramTypes.add(0);																				

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRequestMoneyRecvList", "TransactionQuery.java", "TransactionQueries", t, Logger.CRITICAL);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getTransactionStatusLimit(ArrayList txnLimit)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		query.append(" select isnull(sum(a.sendAmountUS),0)							");					
		query.append("		from TransactionLimitDetails a,TransactionStatusDetails b 	");// 0   
		query.append("		where 														");// 1  
		query.append("		a.rgtn = b.rgtn 											");// 2
		query.append("		and a.groupId = ? 										");// 3 
		query.append("		and b.recordstatus ='A'										");// 4 
		query.append("		and b.statusCode <> '301' 									");// 5
		query.append("		and a.loginId = ?											");// 6 
		query.append("		and a.userId = ?											");// 7 
		query.append(" AND	a.bookingDate between CONVERT(datetime, ? + ' 00:00',104) and CONVERT(datetime, ? + ' 23:59',104)	 ");

		params.add((String)txnLimit.get(0));
		paramTypes.add(0);																			
		params.add((String)txnLimit.get(1));
		paramTypes.add(0);
		params.add((String)txnLimit.get(2));
		paramTypes.add(0);
		params.add((String)txnLimit.get(3));
		paramTypes.add(0);
		params.add((String)txnLimit.get(4));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String)txnLimit.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionStatusLimit", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		
		return result;
	}
	
	public ArrayList getRgtnStatus(String rgtn, String groupId)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{	
			selectQry.append(" SELECT statusCode FROM TransactionStatusDetails where rgtn = ? ");  
				
			params.add(rgtn); 
			paramTypes.add(0);	
			
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getRgtnStatus() ", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL);				
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in getRgtnStatus() ", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL);
			
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		return result;
	}
	
	public ArrayList getFERStatusLimit(ArrayList ferLimit)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		query.append(" select isnull(sum(a.sendAmount),0)					");					
		query.append("		from transactions a,TransactionStatusDetails b 	");// 0   
		query.append("		where 											");// 1  
		query.append("		a.rgtn = b.rgtn 								");// 2
		query.append("		and a.sendGroupId = ? 							");// 3 
		query.append("		and b.recordstatus ='A'							");// 4 
		query.append("		and b.statusCode <= '152' 						");// 5
		query.append("		and a.sendCountryCode = ? 						");// 6   
		query.append("		and a.programCode = 'FER'						");// 7  
														
		params.add((String)ferLimit.get(0));
		paramTypes.add(0);																			

		params.add((String)ferLimit.get(1));
		paramTypes.add(0);
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String)ferLimit.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getFERStatusLimit", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getSenderDtls(String groupId,String loginId, String userId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		query.append(" SELECT	top 1						");
		query.append("		a.emailId,		 				");// 0				
		query.append("		a.firstName,	 				");// 1  
		query.append("		a.lastName ,					");// 2
		query.append("		b.txnRefNo						");// 3	
		query.append(" FROM									");
		query.append("		Sender a, Transactions b		");  
		query.append(" WHERE								");			
		query.append("		groupId	= ?						");					
		query.append(" AND	loginId = ?						");
		query.append(" AND	userId  = ?						");
		query.append(" AND a.groupId = b.sendGroupId		");	
		query.append(" AND a.loginId = b.sendLoginId		");	
		query.append(" AND a.userId = b.sendUserId			");	
		query.append(" AND a.roleId = b.sendRoleId			");	
		query.append(" order by b.bookingDate desc			");	
																
		params.add(groupId);										
		paramTypes.add(0);																			
		params.add(loginId);
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in TransactionQueries.java", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	public int updateUserTransactionStatus(String rgtn, String groupId)
	{ 
		ArrayList<Object> params					= new ArrayList<Object>();
		ArrayList<Integer> paramTypes				= new ArrayList<Integer>();
		StringBuffer updQry		                    = new StringBuffer();	
		int updateResult 							= -1;

		try
		{		
			updQry.append(" UPDATE TransactionStatusDetails SET		");
			updQry.append("		statusCode				= '105'		");
			updQry.append("	WHERE 									");
			updQry.append("		rgtn			= ?					");	
			
			params.add(rgtn);
			paramTypes.add(0);
			
			Logger.log("inside updateUserTransactionStatus update queryyyyyyyy "+updQry+" params " +params, "TransactionQueries.java", "TransactionQueries", null, Logger.INFO);

			updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateUserTransactionStatus update", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL);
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
	
	public int updateKotakUserStatus(ArrayList kotakUserData)
	{ 
		ArrayList<Object> params					= new ArrayList<Object>();
		ArrayList<Integer> paramTypes				= new ArrayList<Integer>();
		StringBuffer updQry		                    = new StringBuffer();	
		int updateResult 							= -1;

		try
		{		
			updQry.append(" UPDATE TransactionStatusDetails SET			");
			updQry.append("		statusCode				= '153',		");
			updQry.append("		updatedBy				=  ?,			");
			updQry.append("		updatedDate				= GETDATE()		");
			updQry.append("	WHERE 										");
			updQry.append("		rgtn					= ?			    ");	
			
			
			params.add((String)kotakUserData.get(2));//loginId
			paramTypes.add(0);
			params.add((String)kotakUserData.get(1));//rgtn
			paramTypes.add(0);
			
			
			Logger.log("inside updateKotakUserStatus update queryyyyyyyy "+updQry+" params " +params, "TransactionQueries.java", "TransactionQueries", null, Logger.INFO);

			updateResult = repository.executeQuery(updQry, params, paramTypes, (String)kotakUserData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateKotakUserStatus update", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL);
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
	
	public String isNickNameExist(ArrayList txnData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList 	 result             = new ArrayList();	
		String isNickNameExist 		    = "false";
		
		query.append(" SELECT 									");
		query.append("		a.rgtn,	   							");
		query.append("		b.statusCode	   					");
		query.append("	FROM 									");
		query.append("		Transactions a ,TransactionStatusDetails b, ACHAccount c	");
		query.append("	WHERE 									");
		query.append("	    a.rgtn = b.rgtn						");
		query.append("	AND a.sendloginId 	  = c.loginId		");
		query.append("	AND a.sendgroupId 	  = ?				");
		query.append("	AND a.sendloginId 	  = ?				");
		query.append("	AND a.senduserId 	  = ?				");
		query.append("	AND a.recvNickName 	  = ?				");
		query.append("	AND a.sendCountryCode = 'US'			");
		query.append("	AND a.programCode 	  = 'FERINST'		");
		query.append("	AND c.recordStatus 	  = 'R'				");
		query.append("	AND b.statusCode IN ('101' 	,'203')		");
		query.append("	AND c.achAccId		  = ?				");
		
		params.add((String)txnData.get(0));										
		paramTypes.add(0);											
		params.add((String)txnData.get(1));										
		paramTypes.add(0);	
		params.add((String)txnData.get(2));										
		paramTypes.add(0);
		params.add((String)txnData.get(3));										
		paramTypes.add(0);
		params.add((String)txnData.get(4));										
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)txnData.get(0));
		
			Logger.log(" result : " + result + " isNickNameExist query : "+query + " \n params : " +params , "TransactionQueries.java", "TransactionQueries", null, Logger.INFO);
		
			if(result == null  || result.size() <= 0)
			{
				isNickNameExist = "true";
			}
		}
		catch(Throwable t)
		{			 
			Logger.log("Error in isNickNameExist : ", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query 	   = null;
		}

		return isNickNameExist;
	}
	
	public int modifySocialMediaDetails(String status, String rmId, String groupId)
	{    
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;

		try
		{				
			updQry.append(" UPDATE	RequestMoney  SET ");
			updQry.append("		status		= ?	");  		
			updQry.append(" WHERE	rmId = ?	"); 

			params.add(status);
			paramTypes.add(0);	
			
			params.add(rmId);
			paramTypes.add(0);	

			updateResult = repository.executeQuery(updQry, params, paramTypes,groupId);					
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifySocialMediaDetails", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL);
			updateResult = -1;
		}
		finally
		{
			updQry      = null;
			params      = null;
			paramTypes  = null;
		}
		
		return updateResult;
	}
	
	public int insertTxnAmtCollectionStatus(ArrayList txnData)
	{
		
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer insQry		                     = new StringBuffer();
		int insertResult		                     = -1;		
		
		try
		{		
				insQry.append(" INSERT INTO  TxnAmtCollectionStatusDetails ( ");
				insQry.append("		rgtn,					");		
				insQry.append("		amount,					");		                           
				insQry.append("		status,					");		
				insQry.append("		createdBy,				");	
				insQry.append("		createdDate,			");
				insQry.append("		refNo)					");
				insQry.append("	VALUES	(					");
				insQry.append("	?,			"); 
				insQry.append("	?,			"); 
				insQry.append("	?,			"); 
				insQry.append("	?,			");
				insQry.append("	GETDATE(),  ");
				insQry.append("	?)			");

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
					
				params.add((String)txnData.get(1));
				paramTypes.add(0);
				params.add((String)txnData.get(2));
				paramTypes.add(0);
				params.add((String)txnData.get(3));
				paramTypes.add(0);
				params.add((String)txnData.get(4));
				paramTypes.add(0);
				params.add((String)txnData.get(5));
				paramTypes.add(0);

			try 
			{
				//Logger.log("TransactionReconciliation Maker Final Queries : "+ insQry +  "  \n  params : "  + params , "TransactionQueries.java", "TransactionQueries", null, Logger.INFO);
				
				insertResult = repository.executeQuery(insQry,params,paramTypes,(String)txnData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateTxnAmtCollectionStatus", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL);
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateTxnAmtCollectionStatus", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL);
			insertResult = -1;
		}
		finally
		{
			insQry         = null;
			params         = null;
			paramTypes     = null;
			
		}

		return insertResult;
	}
	
	public ArrayList getSsoFlagDtls(String groupId, String userId, String loginId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		
		

		query.append("	SELECT											");  
		query.append("		CRNAccountNumbers,							"); //0  
		query.append("		SSOUserFlag									"); //1  
		query.append("	FROM	SenderKYCDetails						");  
		query.append("	WHERE											");  
		query.append("			isSameBank = 'Y'						");  
		query.append("	AND		groupId = ?								");
		query.append("	AND		userId 	= ?								");
		query.append("	AND		loginId = ?								");

		params.add(groupId);
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);
		params.add(loginId);
		paramTypes.add(0);

		try
		{
			Logger.log("getSsoFlagDtls : "+query + " \n  params : " + params, "TransactionQueries.java", "TransactionQueries", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getSsoFlagDtls", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public boolean isACHAccountStatusActive(ArrayList listData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData 			= new ArrayList();
		boolean result 					= false;
		StringBuffer selectQry			= new StringBuffer();

		selectQry.append("  SELECT  recordStatus  							");
		selectQry.append("	FROM	ACHAccount								");  
		selectQry.append("	WHERE											");  
		selectQry.append("			recordStatus = 'R'						");  
		selectQry.append("	AND		groupId = ?								");
		selectQry.append("	AND		userId 	= ?								");
		selectQry.append("	AND		loginId = ?								");
		selectQry.append("	AND		countryCode = 'US'						");

		params.add((String)listData.get(0));
		paramTypes.add(0);
		params.add((String)listData.get(1));
		paramTypes.add(0);
		params.add((String)listData.get(2));
		paramTypes.add(0);

		try
		{
			recordData = repository.getRepositoryItems(selectQry, params, paramTypes,(String)listData.get(0));		

			if(recordData != null && recordData.size() > 0)
			{	
				result = true;
				Logger.log("selectQry : "+selectQry + " \n  params : " + params + "\n result : " + result, "TransactionQueries.java", "TransactionQueries", null, Logger.INFO);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in isCheckUserLastTxn", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL);
			recordData = null;
		}
		finally
		{
			params          = null;
			paramTypes      = null;
			recordData      = null;
			selectQry		= null;
		}	

		return result;
	}
}