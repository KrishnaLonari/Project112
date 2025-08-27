/*
 * @(#)TransactionDisbursement.java	11-June-2012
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

import com.api.remitGuru.component.util.EventHandler;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.dao.SQLRepository;

/**
*  Class Name:			TransactionDisbursement

*  Class Description:	This class use to manage TransactionDisbursement details.

*  Methods List:   
  
    public ArrayList getDisbFileCheckerRecords(ArrayList txnInfo);
	
	public int updateDisbFileDownloadChecker(ArrayList txnData);
	
	public int getDisbFileGenerationQuery(ArrayList txnData);
	
	public ArrayList getTxnFileGenerationDetailQuery(int srNo, String rgtn, String amount, String groupId);
	
	public ArrayList getDisbFileMakerRecords(ArrayList txnInfo);
	
	public int updateDisbFileDownloadMaker(ArrayList txnData);
	
	public ArrayList getDisbursementFilesList(ArrayList fileInfo);
	
	public ArrayList getDisbFileMakerRecordsList(ArrayList txnInfo);
	
	public int updateDisbFileDownload(ArrayList txnData);
	
	public int updateDisbStatusMaker(ArrayList txnData);
  
  						
*  Method Description:	

*  List of JSPs associated with this class:	 transfer/secure/.jsp

*  Version:				1.00, 11-June-2012

*  Author:				Shankar
*/

public class TransactionDisbursement implements Serializable{
	
	/**
	 * This represents a referance of DataAccessLayer class.
	 */

	SQLRepository repository;
	
	/**
	 *	Default no parameter constructor
	 */

	public TransactionDisbursement(){

		repository = new SQLRepository();
	}
	
	public ArrayList getDisbFileCheckerRecords(ArrayList txnInfo)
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
		query.append(" 		b.subStatusCode, 					");//35
		query.append(" 		f.userDescription, 					");//36
		query.append(" 		a.txnRefNo,		 					");//37
		query.append(" 		a.programCode		 				");//38
		query.append(" FROM 									");
		query.append(" 		Transactions a, 					");
		query.append(" 		TransactionStatusDetails b  		");
		query.append(" 		LEFT JOIN SubStatus f ON b.subStatusCode = f.subStatusCode, 		");
		query.append(" 		Sender d,							");
		query.append(" 		Status e							");
		query.append(" WHERE 									");
		query.append(" 		a.rgtn = b.rgtn 					");
		query.append(" AND	a.sendGroupId = d.groupId			");
		query.append(" AND	a.sendUserId = d.userId				");
		query.append(" AND	a.sendLoginId  = d.loginId			");
		query.append(" AND	b.statusCode = e.statusCode			");
		query.append(" AND	b.statusCode		= ? 			");
		query.append(" AND	b.recordStatus		= 'U'			");
		query.append(" AND	a.sendGroupId		= ?				"); 
		query.append(" AND	a.sendCountryCode	= ?				"); 
		query.append(" AND	a.sendCurrencyCode	= ?				"); 
		query.append(" AND	a.recvCountryCode	= ?				");  
		query.append(" AND	a.recvCurrencyCode	= ?				"); 
		query.append(" AND	a.receiveModeCode	= ?				"); 
		query.append(" AND	a.sendRoleId IN						");
		query.append("			(SELECT roleId FROM role_mst	");
		query.append("			WHERE roleType = 'SEND')		");
		query.append(" ORDER BY a.bookingDate DESC, a.rgtn, b.recordStatus");


		params.add((String)txnInfo.get(6));
		paramTypes.add(0);
		params.add((String)txnInfo.get(0));
		paramTypes.add(0);
		params.add((String)txnInfo.get(1));
		paramTypes.add(0);
		params.add((String)txnInfo.get(2));
		paramTypes.add(0);
		params.add((String)txnInfo.get(3));
		paramTypes.add(0);
		params.add((String)txnInfo.get(4));
		paramTypes.add(0);
		params.add((String)txnInfo.get(5));
		paramTypes.add(0);
	
		try
		{
			//Logger.log("getDisbFileCheckerRecords"+query + " \n params : " +params , "Disbursement.java", "Disbursement", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)txnInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getDisbFileCheckerRecords", "Disbursement.java", "Disbursement", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public int updateDisbFileDownloadChecker(ArrayList txnData)
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		StringBuffer updQry		        			 = new StringBuffer();
		StringBuffer delQry		        			 = new StringBuffer();
		ArrayList<Object> params					 = null;
		ArrayList<Integer> paramTypes				 = null;
		int insertResult		                     = -1;		
		int dataArrayStart				             = 8;
		int srNo						             = -1;
		String status					             = "";

		try
		{
			for(int x=dataArrayStart; x < txnData.size(); x = x+6)
			{
				status		= (String)txnData.get(x+2);

				delQry		= new StringBuffer();

				delQry.append(" DELETE FROM  TransactionStatusDetails ");
				delQry.append("	WHERE 								");
				delQry.append("		rgtn				= (SELECT rgtn FROM TransactionStatusDetails WHERE rgtn  =  ?  AND recordStatus  = 'U' )			");
				delQry.append("	AND	recordStatus		= 'A'		");

				quries.add(delQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
		
				params.add((String)txnData.get(x));
				paramTypes.add(0);
				
				paramsList.add(params);
				paramTypesList.add(paramTypes);

				//Logger.log("Delete Unauthorised : "+ delQry.toString() +  "  \n  params : "  + params , "Disbursement.java", "Disbursement", null, Logger.INFO);

				updQry		= new StringBuffer();

				updQry.append(" UPDATE  TransactionStatusDetails SET	");
				updQry.append("		recordStatus		= 'A',		");
				updQry.append("		authorizedBy		= ? ,		");
				updQry.append("		authorizedDate		= GETDATE()	");
				updQry.append("	WHERE 								");
				updQry.append("		rgtn				= ?			");
				updQry.append("	AND	recordStatus		= 'U'		");

				quries.add(updQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
		
				//params.add((String)txnData.get(0));
				//paramTypes.add(0);
				params.add((String)txnData.get(0));
				paramTypes.add(0);
				params.add((String)txnData.get(x));
				paramTypes.add(0);
				
				paramsList.add(params);
				paramTypesList.add(paramTypes);

				//Logger.log("update to A : "+ updQry.toString() +  "  \n  params : "  + params , "Disbursement.java", "Disbursement", null, Logger.INFO);
				
				//Logger.log("inside Status Code " +  (String)txnData.get(x+2) + "  for RGTN : " + (String)txnData.get(x), "Disbursement.java", "Disbursement", null, Logger.INFO);	

				if(x == dataArrayStart)
				{	
					Logger.log("Creating file number", "Disbursement.java", "Disbursement", null, Logger.INFO);
					
					ArrayList dataAL = new ArrayList();
					dataAL.add((String)txnData.get(0));
					dataAL.add((String)txnData.get(1));
					dataAL.add((String)txnData.get(4));
					dataAL.add((String)txnData.get(5));

					if(((String)txnData.get(x+2)).equals("202")) //Disbursement File Generated
					{
						dataAL.add("NEFT");
					}
					else
					{
						dataAL.add("NEFT");
					}
				
					srNo = getDisbFileGenerationQuery(dataAL);
					dataAL = null;

					//Logger.log("File number Generated srNo : " + srNo, "Disbursement.java", "Disbursement", null, Logger.INFO);
				}
				
				ArrayList txnFileGenerationDtlQuery = new ArrayList();

				txnFileGenerationDtlQuery = getTxnFileGenerationDetailQuery(srNo, (String)txnData.get(x), (String)txnData.get(x+3), (String)txnData.get(1));

				if(txnFileGenerationDtlQuery != null)
				{
				//	Logger.log("Transaction File Generated insert Query : "+ (String)txnFileGenerationDtlQuery.get(0) +  "  \n  params : "  + (ArrayList)txnFileGenerationDtlQuery.get(1) , "Disbursement.java", "Disbursement", null, Logger.INFO);

					quries.add((String)txnFileGenerationDtlQuery.get(0));
					paramsList.add((ArrayList)txnFileGenerationDtlQuery.get(1));
					paramTypesList.add((ArrayList)txnFileGenerationDtlQuery.get(2));
				}
				
				txnFileGenerationDtlQuery = null;				
			}				

			try 
			{
				//Logger.log("Disbursement Checker Final Queries : "+ quries +  "  \n  paramsList : "  + paramsList , "Disbursement.java", "Disbursement", null, Logger.INFO);

				insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)txnData.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateDisbFileDownloadChecker", "Disbursement.java", "Disbursement", t, Logger.CRITICAL);
				insertResult = -1;
			}

			if(insertResult == -1)
			{
				int revertResult = -1;
				
				quries			= new ArrayList();
				paramsList      = new ArrayList<ArrayList<Object>>();
				paramTypesList	= new ArrayList<ArrayList<Integer>>();

				if(status.equals("202")) //Disbursement File Generated
				{						
					delQry		= new StringBuffer();

					delQry.append(" DELETE FROM DisbursementFileGeneration							");
					delQry.append(" WHERE srno IN (												    ");
					delQry.append(" 		SELECT a.srno										    ");
					delQry.append("			FROM DisbursementFileGeneration a						");		
					delQry.append(" 		LEFT OUTER JOIN DisbursementFileGenerationDetails b		");
					delQry.append(" 		ON a.srno = b.srno									    ");	
					delQry.append(" 		WHERE b.srno  IS null)								    ");

					quries.add(delQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
			
					paramsList.add(params);
					paramTypesList.add(paramTypes);	
					
					//Logger.log("Status Code 122 Exception Query : "+ delQry.toString() +  "  \n  params : "  + params , "Disbursement.java", "Disbursement", null, Logger.INFO);

					try 
					{
						//Logger.log("Disbursement Final Queries : "+ quries +  "  \n  paramsList : "  + paramsList , "Disbursement.java", "Disbursement", null, Logger.INFO);

						revertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)txnData.get(1));
					}
					catch (Throwable t) 
					{
						Logger.log("Error in updateDisbFileDownloadChecker", "Disbursement.java", "Disbursement", t, Logger.CRITICAL);
						revertResult = -1;
					}
				}			

			}
			else
			{
				insertResult = srNo;
				for(int x=dataArrayStart; x < txnData.size(); x = x+6)
				{
					//Send Mail and SMS
					EventHandler eh = new EventHandler();
					eh.setGroupId((String)txnData.get(1)); //Group Id
					eh.setUserId((String)txnData.get(x+4));
					eh.setLoginId((String)txnData.get(x+5));
					eh.setRgtn((String)txnData.get(x));

					//Disbursement File Generated
					eh.setEventName("MAIL_TXN_STATUS_"+(String)txnData.get(x+2));
					eh.raiseEvent();

					eh.setEventName("SMS_TXN_STATUS_"+(String)txnData.get(x+2));
					eh.raiseEvent();
					
					if(((String)txnData.get(x+2)).equals("202")) 
					{
						eh.setEventName("MAIL_TXN_STATUS_RECV_"+(String)txnData.get(x+2));
						eh.raiseEvent();

						eh.setEventName("SMS_TXN_STATUS_RECV_"+(String)txnData.get(x+2));
						eh.raiseEvent();
					}

				}

				
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateDisbFileDownloadChecker", "Disbursement.java", "Disbursement", t, Logger.CRITICAL);
			insertResult = -1;
		}
		finally
		{
			delQry            = null;
			updQry            = null;
			quries	          = null;
			params            = null;
			paramTypes        = null;
			paramsList        = null;
			paramTypesList    = null;
		}

		return insertResult;
	}


	public int getDisbFileGenerationQuery(ArrayList txnData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
		int fileNumber 					= 1;

		query.append(" SELECT							");  
		query.append("		max(fileNumber)				"); 
		query.append(" FROM 							"); 
		query.append(" 		DisbursementFileGeneration	"); 
		query.append(" WHERE 							"); 
		query.append("		groupId				= ?		"); 
		query.append(" AND	countryCode			= ?		");
		query.append(" AND	currencyCode		= ?		");
		query.append(" AND	fileType			= ?		");
			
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
			//Logger.log("getDisbFileGenerationQuery query : " + query +  "  \n params:  " + params, "Disbursement.java", "Disbursement", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)txnData.get(1));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getDisbFileGenerationQuery ", "Disbursement.java", "Disbursement", t, Logger.CRITICAL);
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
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

		query.append(" INSERT INTO DisbursementFileGeneration	");  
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
		query.append(" 		? ,  "); 
		query.append(" 		GETDATE())	 "); 

		params.add((String)txnData.get(1));
		paramTypes.add(0);
		params.add((String)txnData.get(2));
		paramTypes.add(0);
		params.add((String)txnData.get(3));
		paramTypes.add(0);
		params.add(""+fileNumber);
		paramTypes.add(0);
		params.add((String)txnData.get(4));
		paramTypes.add(0);

		try
		{
			//Logger.log("getDisbFileGenerationQuery query : " + query +  "  \n params:  " + params, "Disbursement.java", "Disbursement", null, Logger.INFO);
			intResult = repository.retrieveIdentity(query, params, paramTypes,(String)txnData.get(1));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getDisbFileGenerationQuery", "Disbursement.java", "Disbursement", t, Logger.CRITICAL);
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}	

		return intResult;
	}	


	public ArrayList getTxnFileGenerationDetailQuery(int srNo, String rgtn, String amount, String groupId)
	{
		ArrayList queries 				= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		
		try
		{
			query.append(" INSERT INTO DisbursementFileGenerationDetails	");  
			query.append("		(srNo,		"); 
			query.append("		rgtn,		"); 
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
			
			//Logger.log("getTxnFileGenerationDetailQuery query : " + query +  "  \n params:  " + params, "Disbursement.java", "Disbursement", null, Logger.INFO);

		}
		catch(Throwable t)
		{
			Logger.log("Error in getTxnFileGenerationDetailQuery", "Disbursement.java", "Disbursement", t, Logger.CRITICAL);
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}	

		return queries;
	}
	
	public ArrayList getDisbFileMakerRecords(ArrayList txnInfo)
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
		query.append(" 		a.programCode						"); //36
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
		query.append(" AND	((b.recordStatus  = 'A'				");
		query.append("			AND	b.statusCode  = ? )			");
		
		query.append("		 OR (b.recordStatus  = 'U' 			");
		query.append("		 AND (b.statusCode  = 202)) ) 		");			

		query.append(" AND	a.sendGroupId		= ?				"); 
		query.append(" AND	a.sendCountryCode	= ?				"); 
		query.append(" AND	a.sendCurrencyCode	= ?				"); 
		query.append(" AND	a.recvCountryCode	= ?				");  
		query.append(" AND	a.recvCurrencyCode	= ?				"); 
		query.append(" AND	a.receiveModeCode	= ?				"); 
		query.append(" AND	a.sendRoleId IN						");
		query.append("			(SELECT roleId FROM role_mst	");
		query.append("			WHERE roleType = 'SEND')		");
		
		if((!((String)txnInfo.get(7)).equals("")) && (!((String)txnInfo.get(8)).equals("")))
		{
			query.append("	AND b.authorizedDate BETWEEN CONVERT(datetime, ? + ' 00:00',104) and CONVERT(datetime, ? + ' 23:59',104) ");
		}
		
		query.append(" ORDER BY a.bookingDate DESC, a.rgtn, b.recordStatus");


		params.add((String)txnInfo.get(6));
		paramTypes.add(0);
		params.add((String)txnInfo.get(0));
		paramTypes.add(0);
		params.add((String)txnInfo.get(1));
		paramTypes.add(0);
		params.add((String)txnInfo.get(2));
		paramTypes.add(0);
		params.add((String)txnInfo.get(3));
		paramTypes.add(0);
		params.add((String)txnInfo.get(4));
		paramTypes.add(0);
		params.add((String)txnInfo.get(5));
		paramTypes.add(0);
		
		if((!((String)txnInfo.get(7)).equals("")) && (!((String)txnInfo.get(8)).equals("")))
		{
			params.add((String)txnInfo.get(7)); 
			paramTypes.add(0);	
			params.add((String)txnInfo.get(8)); 
			paramTypes.add(0);	
		}
		
		try
		{
			//Logger.log("getDisbFileMakerRecords"+query + " \n params : " +params , "Disbursement.java", "Disbursement", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)txnInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getDisbFileMakerRecords", "Disbursement.java", "Disbursement", t, Logger.CRITICAL);
		}
		finally
		{
			params      = null;
			paramTypes  = null;
			query 		= null;
		}

		return result;
	}
	
	public int updateDisbFileDownloadMaker(ArrayList txnData)
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer updQry		                     = new StringBuffer();
		StringBuffer insQry		                     = new StringBuffer();
		int dataArrayStart							 = 8;
		int insertResult		                     = -1;		

		try
		{
			for(int x=dataArrayStart; x < txnData.size(); x = x+6)
			{
				Logger.log("inside Status Code " +  (String)txnData.get(x+2) + "  for RGTN : " + (String)txnData.get(x), "Disbursement.java", "Disbursement", null, Logger.INFO);	
				
				if(((String)txnData.get(x+1)).equals("A"))
				{
					insQry		= new StringBuffer();

					insQry.append(" INSERT INTO  TransactionStatusDetails	");
					insQry.append("		(rgtn,							");
					insQry.append("		recordStatus,					");
					insQry.append("		statusCode,						");
					insQry.append("		subStatusCode,					");
					insQry.append("		amtArrived,						");
					insQry.append("		amtArrivedDate,					");
					insQry.append("		amtCalculated,					");
					insQry.append("		payAmount,						");
					insQry.append("		payDate,						");
					insQry.append("		conversionRate,					");
					insQry.append("		groupTxnSpread,					");
					insQry.append("		rgTxnSpread,					");
					insQry.append("		merchTxnSpread,					");
					insQry.append("		totalspread,					");
					insQry.append("		spreadFlatPercFlag,				");
					insQry.append("		conversionRateApplied,			");
					insQry.append("		serviceTaxAmt,					");
					insQry.append("		eduCessTaxAmt,					");
					insQry.append("		highEduCessTaxAmt,				");
					insQry.append("		statusRemarks,					");
					insQry.append("		updatedBy,						");
					insQry.append("		updatedDate,					");
					insQry.append("		authorizedBy,					");
					insQry.append("		authorizedDate)					");
					insQry.append("		SELECT 							");
					insQry.append("			  rgtn, 					");
					insQry.append("		      'U',						");
					insQry.append("		      ? ,						"); //status
					insQry.append("		      subStatusCode,			");
					insQry.append("		      amtArrived,				");
					insQry.append("		      amtArrivedDate,			");
					insQry.append("		      amtCalculated,			");
					insQry.append("		      payAmount,				");
					insQry.append("		      payDate,					");
					insQry.append("		      conversionRate,			");
					insQry.append("		      groupTxnSpread,			");
					insQry.append("		      rgTxnSpread,				");
					insQry.append("		      merchTxnSpread,			");
					insQry.append("		      totalspread,				");
					insQry.append("		      spreadflatPercFlag,		");
					insQry.append("		      conversionRateApplied,	");
					insQry.append("		      serviceTaxAmt,			");
					insQry.append("		      eduCessTaxAmt,			");
					insQry.append("		      highEduCessTaxAmt,		");
					insQry.append("		      statusRemarks,			");
					insQry.append("		      ? ,						"); //updatedBy
					insQry.append("		      GETDATE(),				");	
					insQry.append("		      authorizedBy,				");
					insQry.append("		      authorizedDate			");
					insQry.append("		FROM							");
					insQry.append("			  TransactionStatusDetails	");
					insQry.append("		WHERE							");		
			        insQry.append("			  rgtn			= ?			");
			        insQry.append("		AND	  recordStatus	= 'A'		");

					quries.add(insQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					
					params.add((String)txnData.get(x+2));
					paramTypes.add(0);
					params.add((String)txnData.get(0));
					paramTypes.add(0);
					params.add((String)txnData.get(x));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					//Logger.log("updateDisbFileDownloadMaker : "+ insQry.toString() +  "  \n  params : "  + params , "Disbursement.java", "Disbursement", null, Logger.INFO);
				}
				else
				{
					updQry		= new StringBuffer();

					updQry.append(" UPDATE  TransactionStatusDetails SET	");
					updQry.append("		statusCode			= ? ,		");
					updQry.append("		updatedBy			= ? ,		");
					updQry.append("		updatedDate			= GETDATE()	");	
					updQry.append("	WHERE 								");
					updQry.append("		rgtn				= ?			");
					updQry.append("	AND	recordStatus		= 'U'		");

					quries.add(updQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					
					params.add((String)txnData.get(x+2));
					paramTypes.add(0);
					params.add((String)txnData.get(0));
					paramTypes.add(0);
					params.add((String)txnData.get(x));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					//Logger.log("updateDisbFileDownloadMaker : "+ updQry.toString() +  "  \n  params : "  + params , "Disbursement.java", "Disbursement", null, Logger.INFO);
				}
			}	

			try 
			{
				//Logger.log("Disbursement Maker Final Queries : "+ quries +  "  \n  paramsList : "  + paramsList , "Disbursement.java", "Disbursement", null, Logger.INFO);

				insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)txnData.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateDisbFileDownloadMaker", "Disbursement.java", "Disbursement", t, Logger.CRITICAL);
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateDisbFileDownloadMaker", "Disbursement.java", "Disbursement", t, Logger.CRITICAL);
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
	
	public ArrayList getDisbursementFilesList(ArrayList fileInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		

		query.append(" SELECT									");
		query.append("		a.srNo,								");
		query.append("		a.countryCode,						");
		query.append("		a.currencyCode,						");
		query.append("		a.fileNumber,						");
		query.append("		a.fileType,							");
		query.append("		CONVERT(VARCHAR, a.createdDate, 106),");
		query.append("		COUNT(b.srNo) AS transactionCount,	");
		query.append("		SUM(b.amount) AS transactionAmount	");
		query.append(" FROM										");
		query.append(" 		DisbursementFileGeneration a,		");
		query.append(" 		DisbursementFileGenerationDetails b,");
		query.append(" 		Transactions c						");
		query.append(" WHERE 									");
		query.append(" 		a.srNo			= b.srNo			");
		query.append(" AND	b.rgtn			= c.rgtn			");
		query.append(" AND	a.groupId		= ?					");
		query.append(" AND	a.countryCode	= ?					");
		query.append(" AND	a.currencyCode	= ?					");
		query.append(" AND	a.fileType		= ?					");
		
		if(!((String)fileInfo.get(7)).equals("") && !(((String)fileInfo.get(8)).equals("")))
		{
			query.append(" AND	c.sendCountryCode   = ?				");
			query.append(" AND	c.sendCurrencyCode  = ?				");
		}

		if(!((String)fileInfo.get(5)).equals("")  && !(((String)fileInfo.get(6)).equals("")))
		{
			//query.append(" AND	a.createdDate	between CONVERT(datetime, ? + ' 00:00',113) and CONVERT(VARCHAR, ? + ' 23:59',113)	 ");
			query.append(" AND	a.createdDate between CONVERT(datetime, ? + ' 00:00',104) and CONVERT(datetime, ? + ' 23:59',104)	");
		}

		query.append(" Group by									");
		query.append("		a.srNo, a.countryCode,				");
		query.append("		a.currencyCode, a.fileNumber,		");	
		query.append("		a.fileType, a.createdDate			");

		params.add((String)fileInfo.get(0));
		paramTypes.add(0);
		params.add((String)fileInfo.get(1));
		paramTypes.add(0);
		params.add((String)fileInfo.get(2));
		paramTypes.add(0);
		params.add((String)fileInfo.get(4));
		paramTypes.add(0);

		if(!((String)fileInfo.get(7)).equals("") && !(((String)fileInfo.get(8)).equals("")))
		{
			params.add((String)fileInfo.get(7));
			paramTypes.add(0);
			params.add((String)fileInfo.get(8));
			paramTypes.add(0);
		}

		if(!((String)fileInfo.get(5)).equals("")  && !(((String)fileInfo.get(6)).equals("")))
		{
			params.add((String)fileInfo.get(5));
			paramTypes.add(0);
			params.add((String)fileInfo.get(6));
			paramTypes.add(0);
		}

		try
		{
			//Logger.log("getDisbursementFilesList query : "+query + " \n params : " +params , "Bank.java", "Bank", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)fileInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getDisbursementFilesList", "Bank.java", "Bank", t, Logger.CRITICAL);
		}

		return result;
	}
	
	public ArrayList getDisbursementFilesListWithReturn(ArrayList fileInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		

		query.append(" SELECT									");
		query.append("		a.srNo,								");//0
		query.append("		a.countryCode,						");//1
		query.append("		a.currencyCode,						");//2
		query.append("		a.fileNumber,						");//3
		query.append("		a.fileType,							");//4
		query.append("		CONVERT(VARCHAR, a.createdDate, 106),");//5
		query.append("		COUNT(b.srNo) AS transactionCount,	");//6
		query.append("		SUM(b.amount) AS transactionAmount,	");//7
		query.append("		COUNT(c.rgtn) as RGTNCount,			");//8
		query.append("		d.sendCountryCode,					");//9
		query.append("		d.sendCurrencyCode,					");//10
		query.append("		e.fileStatus,						");//11
		query.append("		e.ftpFileId,						");//12
		query.append("		e.ackFileName						");//13
		query.append(" FROM										");
		query.append(" 		DisbursementFileGeneration a		");
		query.append(" 		LEFT JOIN FTPFileDetails e ON a.srNo = e.srNo AND a.groupId = e.groupId AND e.batchType = 'DISB',		");
		query.append(" 		DisbursementFileGenerationDetails b	");
		query.append(" 		LEFT Join (							");			
		query.append(" 			SELECT rgtn,  COUNT(rgtn) RGTNCount FROM DisbursementFileGenerationDetails "); 
		query.append(" 			GROUP BY rgtn HAVING COUNT(rgtn) > 1	");
		query.append(" 			) c ON c.rgtn = b.rgtn,			");
		query.append(" 		Transactions d  		 			");
		query.append(" WHERE 									");
		query.append(" 		a.srNo			= b.srNo			");
		query.append(" AND	b.rgtn          = d.rgtn			");
		query.append(" AND	a.groupId		= ?					");
		query.append(" AND	a.countryCode	= ?					");
		query.append(" AND	a.currencyCode	= ?					");
		query.append(" AND	a.fileType		= ?					");

		if(!((String)fileInfo.get(7)).equals("") && !(((String)fileInfo.get(8)).equals("")))
		{
			query.append(" AND	d.sendCountryCode   = ?				");
			query.append(" AND	d.sendCurrencyCode  = ?				");
		}

		if(!((String)fileInfo.get(5)).equals("") && !(((String)fileInfo.get(6)).equals("")))
		{
			//query.append(" AND	a.createdDate	between CONVERT(datetime, ? + ' 00:00',113) and CONVERT(VARCHAR, ? + ' 23:59',113)	 ");				
			query.append(" AND	a.createdDate	between CONVERT(datetime, ? + ' 00:00',104) and CONVERT(datetime, ? + ' 23:59',104)	 ");					
		}

		query.append(" Group by									");
		query.append("		a.srNo, a.countryCode,				");
		query.append("		a.currencyCode, a.fileNumber,		");	
		query.append("		a.fileType, a.createdDate,			");
		query.append("		d.sendCountryCode,					");
		query.append("		d.sendCurrencyCode,					");
		query.append("		e.fileStatus,						");
		query.append("		e.createdDate,						");
		query.append("		e.ftpFileId,						");
		query.append("		e.ackFileName						");
		query.append(" ORDER BY a.srNo asc, e.createdDate desc	");

		params.add((String)fileInfo.get(0));
		paramTypes.add(0);
		params.add((String)fileInfo.get(1));
		paramTypes.add(0);
		params.add((String)fileInfo.get(2));
		paramTypes.add(0);
		params.add((String)fileInfo.get(4));
		paramTypes.add(0);

		if(!((String)fileInfo.get(7)).equals("") && !(((String)fileInfo.get(8)).equals("")))
		{
			params.add((String)fileInfo.get(7));
			paramTypes.add(0);
			params.add((String)fileInfo.get(8));
			paramTypes.add(0);
		}

		if(!((String)fileInfo.get(5)).equals("") && !(((String)fileInfo.get(6)).equals("")))
		{
			params.add((String)fileInfo.get(5));
			paramTypes.add(0);
			params.add((String)fileInfo.get(6));
			paramTypes.add(0);
		}

		try
		{
			//Logger.log("getDisbursementFilesList query : "+query + " \n params : " +params , "Bank.java", "Bank", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)fileInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getDisbursementFilesList", "TransactionDisbursement.java", "TransactionDisbursement", t, Logger.CRITICAL);
		}

		return result;
	}

	public ArrayList getDisbursementFilesListWithBenefits(ArrayList fileInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		

		query.append(" SELECT									");
		query.append("		a.srNo,								");
		query.append("		a.countryCode,						");
		query.append("		a.currencyCode,						");
		query.append("		a.fileNumber,						");
		query.append("		a.fileType,							");
		query.append("		CONVERT(VARCHAR, a.createdDate, 106),");
		query.append("		COUNT(c.rgtn) AS transactionCount,	");
		query.append("		SUM(c.amount) AS transactionAmount,	");
		query.append("		d.sendCountryCode,					");//8
		query.append("		d.sendCurrencyCode					");//9
		query.append(" FROM										");
		query.append(" 		DisbursementFileGeneration a,		");
		query.append(" 		DisbursementFileGenerationDetails b,");
		query.append(" 		Transactions d,						");
		query.append(" 		(SELECT rgtn, SUM(value) AS amount FROM PromoBenefits WHERE promoType ='ER' AND isActive in ('Y','P','R') GROUP BY rgtn) c ");
		query.append(" WHERE 									");
		query.append(" 		a.srNo			= b.srNo			");
		query.append(" AND	b.rgtn			= c.rgtn			");
		query.append(" AND	b.rgtn          = d.rgtn			");
		query.append(" AND	a.groupId		= ?					");
		query.append(" AND	a.countryCode	= ?					");
		query.append(" AND	a.currencyCode	= ?					");
		query.append(" AND	a.fileType		= ?					");	

		if(!((String)fileInfo.get(7)).equals("") && !(((String)fileInfo.get(8)).equals("")))
		{
			query.append(" AND	d.sendCountryCode   = ?				");
			query.append(" AND	d.sendCurrencyCode  = ?				");
		}

		if(!((String)fileInfo.get(5)).equals("") && !(((String)fileInfo.get(6)).equals("")))
		{
			//query.append(" AND	a.createdDate	between CONVERT(datetime, ? + ' 00:00',113) and CONVERT(VARCHAR, ? + ' 23:59',113)	 ");				
			query.append(" AND	a.createdDate	between CONVERT(datetime, ? + ' 00:00',104) and CONVERT(datetime, ? + ' 23:59',104)	 ");					
		}

		query.append(" Group by									");
		query.append("		a.srNo, a.countryCode,				");
		query.append("		a.currencyCode, a.fileNumber,		");	
		query.append("		a.fileType, a.createdDate,			");
		query.append("		d.sendCountryCode,					");
		query.append("		d.sendCurrencyCode					");

		params.add((String)fileInfo.get(0));
		paramTypes.add(0);
		params.add((String)fileInfo.get(1));
		paramTypes.add(0);
		params.add((String)fileInfo.get(2));
		paramTypes.add(0);
		params.add((String)fileInfo.get(4));
		paramTypes.add(0);

		if(!((String)fileInfo.get(7)).equals("") && !(((String)fileInfo.get(8)).equals("")))
		{
			params.add((String)fileInfo.get(7));
			paramTypes.add(0);
			params.add((String)fileInfo.get(8));
			paramTypes.add(0);
		}

		if(!((String)fileInfo.get(5)).equals("") && !(((String)fileInfo.get(6)).equals("")))
		{
			params.add((String)fileInfo.get(5));
			paramTypes.add(0);
			params.add((String)fileInfo.get(6));
			paramTypes.add(0);
		}

		try
		{
			//Logger.log("getDisbursementFilesListWithBenefits query : "+query + " \n params : " +params , "Bank.java", "Bank", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)fileInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getDisbursementFilesListWithBenefits", "TransactionDisbursement.java", "TransactionDisbursement", t, Logger.CRITICAL);
		}

		return result;
	}
	
	public int updateAmtDeliveredChecker(ArrayList txnData)
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		StringBuffer updQry		        			 = new StringBuffer();
		StringBuffer delQry		        			 = new StringBuffer();
		ArrayList<Object> params					 = null;
		ArrayList<Integer> paramTypes				 = null;
		int insertResult		                     = -1;		
		int dataArrayStart				             = 8;
		int srNo						             = -1;
		String status					             = "";
		String recvNickName				             = "";

		try
		{
			for(int x=dataArrayStart; x < txnData.size(); x = x+7)
			{
				status		= (String)txnData.get(x+2);
				recvNickName= (String)txnData.get(x+6);
				
				delQry		= new StringBuffer();

				delQry.append(" DELETE FROM  TransactionStatusDetails ");
				delQry.append("	WHERE 								");
				delQry.append("		rgtn				= (SELECT rgtn FROM TransactionStatusDetails WHERE rgtn  =  ?  AND recordStatus  = 'U' )		");
				delQry.append("	AND	recordStatus		= 'A'		");

				quries.add(delQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
		
				params.add((String)txnData.get(x));
				paramTypes.add(0);
				
				paramsList.add(params);
				paramTypesList.add(paramTypes);

				//Logger.log("Delete Unauthorised : "+ delQry.toString() +  "  \n  params : "  + params , "Disbursement.java", "Disbursement", null, Logger.INFO);

				updQry		= new StringBuffer();

				updQry.append(" UPDATE  TransactionStatusDetails SET	");
				updQry.append("		recordStatus		= 'A',		");
				updQry.append("		authorizedBy		= ? ,		");
				updQry.append("		authorizedDate		= GETDATE()	");
				updQry.append("	WHERE 								");
				updQry.append("		rgtn				= ?			");
				updQry.append("	AND	recordStatus		= 'U'		");

				quries.add(updQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
		
				//params.add((String)txnData.get(0));
				//paramTypes.add(0);
				params.add((String)txnData.get(0));
				paramTypes.add(0);
				params.add((String)txnData.get(x));
				paramTypes.add(0);
				
				paramsList.add(params);
				paramTypesList.add(paramTypes);

				//Logger.log("update to A : "+ updQry.toString() +  "  \n  params : "  + params , "Disbursement.java", "Disbursement", null, Logger.INFO);
				
				//Logger.log("inside Status Code " +  (String)txnData.get(x+2) + "  for RGTN : " + (String)txnData.get(x), "Disbursement.java", "Disbursement", null, Logger.INFO);
			}				

			try 
			{
				//Logger.log("Disbursement Checker Final Queries : "+ quries +  "  \n  paramsList : "  + paramsList , "Disbursement.java", "Disbursement", null, Logger.INFO);
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)txnData.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateDisbFileDownloadChecker", "Disbursement.java", "Disbursement", t, Logger.CRITICAL);
				insertResult = -1;
			}
			
			if (insertResult != -1)
			{
				for(int x=dataArrayStart; x < txnData.size(); x = x+7)
				{
					status		= (String)txnData.get(x+2);
					recvNickName= (String)txnData.get(x+6);
					
					//Send Transaction Booked Mail and SMS
					EventHandler eh = new EventHandler();
					eh.setGroupId((String)txnData.get(1)); //Group Id
					eh.setUserId((String)txnData.get(x+4));
					eh.setLoginId((String)txnData.get(x+5));
					eh.setRgtn((String)txnData.get(x));

					eh.setEventName("MAIL_TXN_STATUS_"+status);
					eh.raiseEvent();

					eh.setEventName("SMS_TXN_STATUS_"+status);
					eh.raiseEvent();

					if(status.equals("203") || status.equals("204") || status.equals("403") || status.equals("404")) //Amount Delivered for DC and DD
					{
						if(recvNickName.equalsIgnoreCase("JustRechargeIt")) 
						{
							eh.setEventName("MAIL_MERCH_TXN_STATUS_203");
							eh.raiseEvent();
						}
						else
						{
							eh.setEventName("MAIL_TXN_STATUS_RECV_"+status);
							eh.raiseEvent();

							eh.setEventName("SMS_TXN_STATUS_RECV_"+status);
							eh.raiseEvent();
						}
					}					
				}
			}
			
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateDisbFileDownloadChecker", "Disbursement.java", "Disbursement", t, Logger.CRITICAL);
			insertResult = -1;
		}
		finally
		{
			delQry            = null;
			updQry            = null;
			quries	          = null;
			params            = null;
			paramTypes        = null;
			paramsList        = null;
			paramTypesList    = null;
		}

		return insertResult;
	}


	public ArrayList getDisbStatusUpdateMakerRecords(ArrayList txnInfo)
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
		query.append(" 		b.subStatusCode, 					");//35	
		query.append(" 		a.txnRefNo		 					");//36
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
		query.append(" AND	((b.recordStatus  = 'A'				");
		query.append("			AND	b.statusCode  = ? )			");
		query.append("		 OR (b.recordStatus  = 'U' 			");

		if(((String)txnInfo.get(5)).equals("DD"))
		{
			query.append("		 AND (b.statusCode  = 204 OR b.statusCode  = 404)) ) 		");			
		}
		else
		{
			query.append("		 AND (b.statusCode  = 203 OR b.statusCode  = 403)) ) 		");
		}


		query.append(" AND	a.sendGroupId		= ?				"); 
		query.append(" AND	a.sendCountryCode	= ?				"); 
		query.append(" AND	a.sendCurrencyCode	= ?				"); 
		query.append(" AND	a.recvCountryCode	= ?				");  
		query.append(" AND	a.recvCurrencyCode	= ?				"); 
		query.append(" AND	a.receiveModeCode	= ?				"); 
		query.append(" AND	a.sendRoleId IN						");
		query.append("			(SELECT roleId FROM role_mst	");
		query.append("			WHERE roleType = 'SEND')		");
		
		if((!((String)txnInfo.get(7)).equals("")) && (!((String)txnInfo.get(8)).equals("")))
		{
			query.append("	AND b.authorizedDate BETWEEN CONVERT(datetime, ? + ' 00:00',104) and CONVERT(datetime, ? + ' 23:59',104) ");
		}
		
		query.append(" ORDER BY a.bookingDate DESC, a.rgtn, b.recordStatus");

		params.add((String)txnInfo.get(6));
		paramTypes.add(0);
		params.add((String)txnInfo.get(0));
		paramTypes.add(0);
		params.add((String)txnInfo.get(1));
		paramTypes.add(0);
		params.add((String)txnInfo.get(2));
		paramTypes.add(0);
		params.add((String)txnInfo.get(3));
		paramTypes.add(0);
		params.add((String)txnInfo.get(4));
		paramTypes.add(0);
		params.add((String)txnInfo.get(5));
		paramTypes.add(0);
		
		if((!((String)txnInfo.get(7)).equals("")) && (!((String)txnInfo.get(8)).equals("")))
		{
			params.add((String)txnInfo.get(7)); 
			paramTypes.add(0);	
			params.add((String)txnInfo.get(8)); 
			paramTypes.add(0);	
		}
		
		try
		{
			//Logger.log("getDisbStatusUpdateMakerRecords"+query + " \n params : " +params , "Disbursement.java", "Disbursement", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)txnInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getDisbStatusUpdateMakerRecords", "Disbursement.java", "Disbursement", t, Logger.CRITICAL);
		}
		finally
		{
			params      = null;
			paramTypes  = null;
			query 		= null;
		}

		return result;
	}
	
	public ArrayList getDisbFileMakerRecordsList(ArrayList txnInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		

		query.append(" SELECT									");	//0					
		query.append("		a.rgtn,								");
		query.append("		a.sendGroupId,						");
		query.append("		a.sendUserId,						");
		query.append("		a.sendLoginId,						");
		query.append("		d.firstName,						");//5
		query.append("		d.middleName,						");
		query.append("		d.lastName, 						");
		query.append("		a.sendCountryCode,					");
		query.append("		a.sendCurrencyCode,					");
		query.append("		a.sendAmount, 						");//10
		query.append("		CONVERT(VARCHAR, a.bookingDate, 106) + '@' + CONVERT(VARCHAR(5), a.bookingDate, 114),  ");
		query.append("		a.recvNickName,						");
		query.append("		a.recvFirstName,					");
		query.append("		a.recvMiddleName,					");
		query.append("		a.recvLastName, 					");
		query.append("		a.recvCountryCode,  				");//15
		query.append("		a.recvCurrencyCode,					");
		query.append("		a.recvAmount,						");
		query.append("		b.payAmount,						");
		query.append("		a.receiveModeCode,					");
		query.append("		a.recvAccHolderName,				");//20
		query.append("		a.recvAccNumber,					");
		query.append("		a.recvAccType,						");
		query.append("		a.recvMicr,							");
		query.append("		a.recvBankName,						");
		query.append("		a.recvBankBranch,					");//25
		query.append("		a.recvBankCity,						");
		query.append("		a.recvBankState,					");
		query.append("		a.recvIsSameBank,					");
		query.append("		a.recvNearestLogisticCity,			");
		query.append("		b.statusCode, 						");//30
		query.append("		e.description,	 					");
		query.append("		b.recordStatus,						");	
		query.append("		b.amtArrived,	 					"); 
		query.append("		CONVERT(VARCHAR, b.amtArrivedDate, 106) + '@' + CONVERT(VARCHAR(5), b.amtArrivedDate, 114),	"); 
		query.append("		c.serviceProvider,					"); 
		query.append("		c.traceNo,							"); //36
		query.append("		c.remark,							"); //37
		query.append("		a.txnRefNo							"); //38
		query.append(" FROM 									"); 
		query.append("		Transactions a, 					"); 
		query.append("		TransactionStatusDetails b			"); 
		query.append("		LEFT JOIN (SELECT rgtn,serviceProvider,traceNo,remark FROM TransactionDisbursmentDetails) c	"); 
		query.append("		ON b.rgtn = c.rgtn , 				");//40 
		query.append("		Sender d,							"); 
		query.append("		Status e 							"); 
		query.append(" WHERE 									"); 
		query.append("		a.rgtn = b.rgtn 					"); 
		query.append(" AND	a.sendGroupId = d.groupId			"); 
		query.append(" AND	a.sendUserId = d.userId				"); 
		query.append(" AND	a.sendLoginId  = d.loginId			"); 
		query.append(" AND	b.statusCode = e.statusCode			"); 
		query.append(" AND b.recordStatus  = 'A' 				"); 
		query.append(" AND b.statusCode  = 202 					");
		query.append(" AND	a.sendGroupId		= ?				"); 
		query.append(" AND	a.sendCountryCode	= ?				"); 
		query.append(" AND	a.sendCurrencyCode	= ?				"); 
		query.append(" AND	a.recvCountryCode	= ?				"); 
		query.append(" AND	a.recvCurrencyCode	= ?				"); 
		query.append(" AND	a.receiveModeCode	= ?				"); 
		query.append(" AND	a.sendRoleId IN						"); 
		query.append(" 		(SELECT roleId FROM role_mst		"); 
		query.append(" 		WHERE roleType = 'SEND')			");
		
		if((!((String)txnInfo.get(7)).equals("")) && (!((String)txnInfo.get(8)).equals("")))
		{
			query.append("	AND b.authorizedDate BETWEEN CONVERT(datetime, ? + ' 00:00',104) and CONVERT(datetime, ? + ' 23:59',104) ");
		}
		
		query.append(" ORDER BY a.bookingDate DESC, a.rgtn, b.recordStatus	"); //65


		
		params.add((String)txnInfo.get(0));
		paramTypes.add(0);
		params.add((String)txnInfo.get(1));
		paramTypes.add(0);
		params.add((String)txnInfo.get(2));
		paramTypes.add(0);
		params.add((String)txnInfo.get(3));
		paramTypes.add(0);
		params.add((String)txnInfo.get(4));
		paramTypes.add(0);
		params.add((String)txnInfo.get(5));
		paramTypes.add(0);
		
		if((!((String)txnInfo.get(7)).equals("")) && (!((String)txnInfo.get(8)).equals("")))
		{
			params.add((String)txnInfo.get(7)); 
			paramTypes.add(0);	
			params.add((String)txnInfo.get(8)); 
			paramTypes.add(0);	
		}
		
		try
		{
			//Logger.log("getDisbFileMakerRecordsList"+query + " \n params : " +params , "Disbursement.java", "Disbursement", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)txnInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getDisbFileMakerRecordsList", "Disbursement.java", "Disbursement", t, Logger.CRITICAL);
		}
		finally
		{
			params      = null;
			paramTypes  = null;
			query 		= null;
		}

		return result;
	}
	
	public int updateDisbFileDownload(ArrayList txnData)
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer updQry		                     = new StringBuffer();
		StringBuffer insQry		                     = new StringBuffer();
		int insertResult		                     = -1;	
		
		String groupId = "";
		if(txnData.size() > 0)
		{
			int index = txnData.size()-1;
			groupId = (String)txnData.get(index);
		}
		
		try
		{
			for(int x=1; x < txnData.size()-1; x = x+5)
			{
				int result = checkDisbFileExits((String)txnData.get(x), groupId);

				if (result != -9)
				{
					insQry		                     = new StringBuffer();

					insQry.append(" INSERT INTO TransactionDisbursmentDetails (	");
					insQry.append("		rgtn,									");
					insQry.append("		serviceProvider,						");
					insQry.append("		traceNo,			 					");
					insQry.append("		remark,			 						");
					insQry.append("		createdBy,								");
					insQry.append("		createdDate)VALUES (					");
					insQry.append("     ? , ? , ? , ? , ? , GETDATE())          ");

					quries.add(insQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();

					params.add((String)txnData.get(x));//rgtn 
					paramTypes.add(0);
					params.add((String)txnData.get(x+1));//serviceProvider
					paramTypes.add(0);
					params.add((String)txnData.get(x+2));//traceNo
					paramTypes.add(0);
					params.add((String)txnData.get(x+3));//remark
					paramTypes.add(0);
					params.add((String)txnData.get(0));//createdBy
					paramTypes.add(0);

					paramsList.add(params);
					paramTypesList.add(paramTypes);					
				}
				else
				{
					updQry		= new StringBuffer();

					updQry.append(" UPDATE	TransactionDisbursmentDetails  SET		");
					updQry.append("		serviceProvider		= ?,	"); 
					updQry.append("		traceNo				= ?,	"); 
					updQry.append("		remark				= ?		"); 
					updQry.append(" WHERE	rgtn			= ?		"); 

					quries.add(updQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					 					
					params.add(((String)txnData.get(x+1)));//serviceProvider
					paramTypes.add(0);
					params.add(((String)txnData.get(x+2)));//traceNo
					paramTypes.add(0);
					params.add(((String)txnData.get(x+3)));//remark
					paramTypes.add(0);
					params.add(((String)txnData.get(x)));//rgtn
					paramTypes.add(0);

					paramsList.add(params);
					paramTypesList.add(paramTypes);					

				}
			}			
			try 
			{				
				//Logger.log("groupDisbFileDownloadMaker paramsList : " + paramsList +  " paramTypesList :  " +  paramTypesList + " quries : " + quries , "DisFileDownloadMaker.java", "DisFileDownloadMaker", null, Logger.INFO);
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList, groupId);	
			}
			catch(Throwable t)
			{
				Logger.log("Error in groupDisbFileDownloadMaker", "DisFileDownloadMaker.java", "DisFileDownloadMaker", t, Logger.CRITICAL);
				insertResult = -1;
			}				
		}
		catch(Throwable t)
		{
			Logger.log("Error in groupDisbFileDownloadMaker", "DisFileDownloadMaker.java", "DisFileDownloadMaker", t, Logger.CRITICAL);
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
			
		public int checkDisbFileExits(String rgtn, String groupId)
		{
			ArrayList<Object> params		= new ArrayList<Object>();
			ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
			ArrayList recordData			= new ArrayList();
			int result                      = 1;

			StringBuffer selectRecordQry = new StringBuffer("SELECT rgtn FROM TransactionDisbursmentDetails WHERE upper(rgtn) = upper( ? )");

			params.add(rgtn);
			paramTypes.add(0);
		
			try
			{
				recordData = repository.getRepositoryItems(selectRecordQry,params, paramTypes, groupId);	
				
				if(recordData != null && recordData.size() > 0)
				{	
					result = -9;
				}

			}
			catch(Throwable t)
			{
				recordData = null;
			}
			finally
			{
				params     = null;
				paramTypes = null;	
			}
			
			return result;
		}
		
		public int updateDisbStatusMaker(ArrayList txnData)
		{  
			ArrayList quries	                         = new ArrayList();
			ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
			ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
			ArrayList<Object> params		             = null;
			ArrayList<Integer> paramTypes	             = null;
			StringBuffer updQry		                     = new StringBuffer();
			StringBuffer insQry		                     = new StringBuffer();
			int dataArrayStart							 = 8;
			int insertResult		                     = -1;		

			try
			{
				for(int x=dataArrayStart; x < txnData.size(); x = x+7)
				{
					Logger.log("inside Status Code " +  (String)txnData.get(x+2) + "  for RGTN : " + (String)txnData.get(x), "Disbursement.java", "Disbursement", null, Logger.INFO);	
					
					if(((String)txnData.get(x+1)).equals("A"))
					{
						insQry		= new StringBuffer();

						insQry.append(" INSERT INTO  TransactionStatusDetails	");
						insQry.append("		(rgtn,							");
						insQry.append("		recordStatus,					");
						insQry.append("		statusCode,						");
						insQry.append("		subStatusCode,					");
						insQry.append("		amtArrived,						");
						insQry.append("		amtArrivedDate,					");
						insQry.append("		amtCalculated,					");
						insQry.append("		payAmount,						");
						insQry.append("		payDate,						");
						insQry.append("		conversionRate,					");
						insQry.append("		groupTxnSpread,					");
						insQry.append("		rgTxnSpread,					");
						insQry.append("		merchTxnSpread,					");
						insQry.append("		totalspread,					");
						insQry.append("		spreadFlatPercFlag,				");
						insQry.append("		conversionRateApplied,			");
						insQry.append("		serviceTaxAmt,					");
						insQry.append("		eduCessTaxAmt,					");
						insQry.append("		highEduCessTaxAmt,				");
						insQry.append("		statusRemarks,					");
						insQry.append("		updatedBy,						");
						insQry.append("		updatedDate,					");
						insQry.append("		authorizedBy,					");
						insQry.append("		authorizedDate)					");
						insQry.append("		SELECT 							");
						insQry.append("			  rgtn, 					");
						insQry.append("		      'U',						");
						insQry.append("		      ? ,						"); //status
						insQry.append("		      ?,						");//subStatusCode
						insQry.append("		      amtArrived,				");
						insQry.append("		      amtArrivedDate,			");
						insQry.append("		      amtCalculated,			");
						insQry.append("		      payAmount,				");
						insQry.append("		      GETDATE(),				");
						insQry.append("		      conversionRate,			");
						insQry.append("		      groupTxnSpread,			");
						insQry.append("		      rgTxnSpread,				");
						insQry.append("		      merchTxnSpread,			");
						insQry.append("		      totalspread,				");
						insQry.append("		      spreadflatPercFlag,		");
						insQry.append("		      conversionRateApplied,	");
						insQry.append("		      serviceTaxAmt,			");
						insQry.append("		      eduCessTaxAmt,			");
						insQry.append("		      highEduCessTaxAmt,		");
						insQry.append("		      statusRemarks,			");
						insQry.append("		      ? ,						"); //updatedBy
						insQry.append("		      GETDATE(),				");	
						insQry.append("		      authorizedBy,				");
						insQry.append("		      authorizedDate			");
						insQry.append("		FROM							");
						insQry.append("			  TransactionStatusDetails	");
						insQry.append("		WHERE							");		
				        insQry.append("			  rgtn			= ?			");
				        insQry.append("		AND	  recordStatus	= 'A'		");

						quries.add(insQry.toString());

						params		= new ArrayList<Object>();
						paramTypes	= new ArrayList<Integer>();
						
						params.add((String)txnData.get(x+2));
						paramTypes.add(0);
						params.add((String)txnData.get(x+6));//subStatusCode
						paramTypes.add(0);
						params.add((String)txnData.get(0));
						paramTypes.add(0);
						params.add((String)txnData.get(x));
						paramTypes.add(0);
						
						paramsList.add(params);
						paramTypesList.add(paramTypes);

						//Logger.log("updateDisbStatusMaker : "+ insQry.toString() +  "  \n  params : "  + params , "Disbursement.java", "Disbursement", null, Logger.INFO);
					}
					else
					{
						updQry		= new StringBuffer();

						updQry.append(" UPDATE  TransactionStatusDetails SET	");
						updQry.append("		statusCode			= ? ,		");
						updQry.append("		subStatusCode		= ? ,		");
						updQry.append("		updatedBy			= ? ,		");
						updQry.append("		updatedDate			= GETDATE()	");	
						updQry.append("	WHERE 								");
						updQry.append("		rgtn				= ?			");
						updQry.append("	AND	recordStatus		= 'U'		");

						quries.add(updQry.toString());

						params		= new ArrayList<Object>();
						paramTypes	= new ArrayList<Integer>();
						
						params.add((String)txnData.get(x+2));
						paramTypes.add(0);
						params.add((String)txnData.get(x+6));
						paramTypes.add(0);
						params.add((String)txnData.get(0));
						paramTypes.add(0);
						params.add((String)txnData.get(x));
						paramTypes.add(0);
						
						paramsList.add(params);
						paramTypesList.add(paramTypes);

						//Logger.log("updateDisbStatusMaker : "+ updQry.toString() +  "  \n  params : "  + params , "Disbursement.java", "Disbursement", null, Logger.INFO);
					}
				}	

				try 
				{
					//Logger.log("Disbursement Maker Final Queries : "+ quries +  "  \n  paramsList : "  + paramsList , "Disbursement.java", "Disbursement", null, Logger.INFO);

					insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)txnData.get(1));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateDisbStatusMaker", "Disbursement.java", "Disbursement", t, Logger.CRITICAL);
					insertResult = -1;
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in updateDisbStatusMaker", "Disbursement.java", "Disbursement", t, Logger.CRITICAL);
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
}
