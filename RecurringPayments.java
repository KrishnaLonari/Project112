/*
 * @(#)RecurringPayments.java	13-July-2012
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

import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.dao.SQLRepository;

/**
*  Class Name:			RecurringPayments

*  Class Description:	This class use to manage RecurringPayments details.

*  Methods List:         
 
    public ArrayList getRecurringPaymentsList(String sendGroupId, String sendUserId, String sendLoginId, String sendRoleId);
	
	public int addRecurringPayments(ArrayList payments);
	
	public ArrayList getRecurringPaymentsTransactionsList(String sendGroupId,ArrayList fileInfo);
	
	public ArrayList getScheduleTxnReminderDetail(String sendGroupId, String sendUserId, String sendLoginId, String sendRoleId);
	
	public int addSchedulePayments(ArrayList payments);

	public int updateSchedulePaymentSender(String senderGroupId,String senderUserID,String senderloginID,String strId);
	
	public int updateRecurringPaymentDetails(ArrayList recurringDetails);
	
*  Method Description:	

*  List of JSPs associated with this class:	 transfer/secure/recurringPayments.jsp

*  Version:				1.00, 13-July-2012

*  Author:				Shankar
*/

public class RecurringPayments implements Serializable{
	
	/**
	 * This represents a referance of DataAccessLayer class.
	 */

	SQLRepository repository;
	
	/**
	 *	Default no parameter constructor
	 */

	public RecurringPayments(){

		repository = new SQLRepository();
	}
	
	public ArrayList getRecurringPaymentsList(String sendGroupId, String sendUserId, String sendLoginId, String sendRoleId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append(" SELECT				        ");  
		query.append("		rpId,			        "); // 0 
		query.append("		recvNickName,	        "); // 1 
		query.append("		amount,					"); // 2 
		query.append("		noOfTransactions,       "); // 3 
		query.append("		CONVERT(VARCHAR, nextDueDate, 106),	        "); // 4 
		query.append("		CONVERT(VARCHAR, startDate, 106),			"); // 5 
		query.append("		frequency,				"); // 6 
		query.append("		status,					"); // 7 
		query.append("		rpBookingDate,	        "); // 8 
		query.append("		sendCurrencyCode	    "); // 9 
		query.append("  FROM						"); 
		query.append("		RecurringPaymentsDetail ");  
		query.append("  WHERE						");  
		query.append("		status  IN ('A','I','C')");  
		query.append("	AND	sendGroupId = ?	        ");  
		query.append("  AND	sendUserId  = ?		    ");  
		query.append("  AND	sendLoginId = ?			");  
		query.append("  AND	sendRoleId  = ?			"); 

		params.add(sendGroupId);
		paramTypes.add(0);
		params.add(sendUserId);
		paramTypes.add(0);
		params.add(sendLoginId);
		paramTypes.add(0);
		params.add(sendRoleId);
		paramTypes.add(0);

		try
		{
			//Logger.log("getRecurringPaymentsList"+query + " \n  params : " + params, "RGAccount.java", "Account", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,sendGroupId);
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
	
	public int addRecurringPayments(ArrayList payments) {

		ArrayList<Object> params 		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes 	= new ArrayList<Integer>();
		StringBuffer insQry 			= new StringBuffer();
		int insertResult 				= -1;

		try {
			
			insQry.append("INSERT INTO RecurringPaymentsDetail( ");
			insQry.append("	sendGroupId,       					");// 0
			insQry.append("	sendUserId ,       					");// 1
			insQry.append("	sendLoginId,       					");// 2
			insQry.append("	sendRoleId ,       					");// 3
			insQry.append("	sendCountryCode,   					");// 4
			insQry.append("	sendCurrencyCode,  					");// 5
			insQry.append("	recvCountryCode,   					");// 6
			insQry.append("	recvCurrencyCode,  					");// 7
			insQry.append("	sendModeCode,      					");// 8
			insQry.append("	programCode,       					");// 9
			insQry.append("	recvGroupId,       					");// 10 recvGroupId
			insQry.append("	recvUserId,        					");// 11 recvUserId
			insQry.append("	recvLoginId ,      					");// 12 recvLoginId
			insQry.append("	recvRoleId,        					");// 13 recvRoleId
			insQry.append("	recvNickName,      					");// 14 recvNickName
			insQry.append("	amount,           		 			");// 15 amount
			insQry.append("	achAccId,          					");// 16 acchid
			insQry.append("	routingNumber,     					");// 17
			insQry.append("	accountNo,         					");// 18
			insQry.append("	accountType,       					");// 19
			insQry.append("	bankName,          					");// 20
			insQry.append("	accountHolder,     					");// 21
			insQry.append("	noOfTransactions,  					");// 22
			insQry.append("	nextDueDate,       					"); // 23
			insQry.append("	startDate,         					");// 24
			insQry.append("	frequency,         					");// 25
			insQry.append("	purpose,          	 				");// 26
			insQry.append("	personalMsg,       					");// 27
			insQry.append("	status,            					");// 28
			insQry.append("	rpBookingDate,     					");// 29
			insQry.append("	updatedBy,         					");// 30
			insQry.append("	updatedDate )            			");// 31
			insQry.append(" values(				     			");
			insQry.append("	?,?,?,?,?,?,?,?,?,?,	 			");// 10 ? per line
			insQry.append("	?,?,?,?,?,?,?,?,?,?,	 			");
			insQry.append("	?,?,?,DATEADD(day,?, ?),?,?,?,?,?,GETDATE(),?,GETDATE())	"); // DATEADD(day,// 30,// GETDATE())
			
			
			params.add((String) payments.get(0));// sendGroupId
			paramTypes.add(0);
			params.add((String) payments.get(1));// sendUserId
			paramTypes.add(0);
			params.add((String) payments.get(2));// loginId
			paramTypes.add(0);
			params.add((String) payments.get(3));// roleId
			paramTypes.add(0);
			params.add((String) payments.get(4));// sendCountryCode
			paramTypes.add(0);
			params.add((String) payments.get(5));// sendCurrencyCode
			paramTypes.add(0);
			params.add((String) payments.get(6));// recvCountryCode
			paramTypes.add(0);
			params.add((String) payments.get(7));// recvCurrencyCode
			paramTypes.add(0);
			params.add((String) payments.get(8));// sendModeCode
			paramTypes.add(0);
			params.add((String) payments.get(9));// programCode
			paramTypes.add(0);
			params.add((String) payments.get(10));// recvGroupId
			paramTypes.add(0);
			params.add((String) payments.get(11));// recvUserId
			paramTypes.add(0);
			params.add((String) payments.get(12));// recvLoginId
			paramTypes.add(0);
			params.add((String) payments.get(13));// recvRoleId
			paramTypes.add(0);
			params.add((String) payments.get(14));// recvNickName
			paramTypes.add(0);
			params.add((String) payments.get(15));// amount
			paramTypes.add(0);
			params.add((String) payments.get(16));// acchid
			paramTypes.add(0);
			params.add((String) payments.get(17));// routingNumber
			paramTypes.add(0);
			params.add((String) payments.get(18));// accountNo
			paramTypes.add(0);
			params.add((String) payments.get(19));// accountType
			paramTypes.add(0);
			params.add((String) payments.get(20));// bankName
			paramTypes.add(0);
			params.add((String) payments.get(21));// accountHolder
			paramTypes.add(0);
			params.add((String) payments.get(22));// noOfTransaction
			paramTypes.add(0);
			params.add((String) payments.get(23));// freequency added in // nextDate 										
			paramTypes.add(1);
			params.add((String) payments.get(24));// startDate added in // nextdueDate
			paramTypes.add(0);
			params.add((String) payments.get(25));// startDate
			paramTypes.add(0);
			params.add((String) payments.get(26));// frequency
			paramTypes.add(0);
			params.add((String) payments.get(27));// purpose
			paramTypes.add(0);
			params.add((String) payments.get(28));// message
			paramTypes.add(0);
			params.add((String) payments.get(29));// status
			paramTypes.add(0);
			params.add((String) payments.get(30));// updatedBy
			paramTypes.add(0);

			try {
				
				insertResult = repository.executeQuery(insQry, params,paramTypes,(String) payments.get(0));
				//Logger.log("recurringPaymentsAddAction : " + insertResult,"recurringPaymentsAddAction.jsp","recurringPaymentsAddActionError", null, Logger.INFO);
			}

			catch (Throwable t) 
			{
				
				Logger.log("Error in query outer try" + t,"recurringPaymentsAddAction.jsp","recurringPaymentsAddActionError", null, Logger.INFO);
				
			}
		} 
		catch (Throwable t)
		{
			
			Logger.log("recurringPaymentsAddAction outer catch : "+ insertResult + " " + t, "recurringPaymentsAddAction.jsp","recurringPaymentsAddActionError", null, Logger.INFO);
		}
		finally
		{
			insQry 		= null;
			params 		= null;
			paramTypes 	= null;
		}
		return insertResult;
	}
	
	public ArrayList getRecurringPaymentsTransactionsList(String sendGroupId,ArrayList fileInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	
		
			query.append(" SELECT	                     ");               
			query.append("      a.rpTxnId,			     ");  
			query.append("      a.rpId,			         ");  
			query.append("      a.serialId,			     ");  
			query.append("      a.amount,			     ");  
			query.append("      CONVERT(VARCHAR, a.bookingDate, 106), ");  
			query.append("      a.status,			     ");  
			query.append("      a.remark,			     ");  
			query.append("      a.rgtn,				     ");  
			query.append("      b.sendLoginId,			 ");  
			query.append("      b.sendCountryCode,		 ");  
			query.append("		b.sendCurrencyCode,		 ");  
			query.append("		b.recvCountryCode,		 ");  
			query.append("		b.recvCurrencyCode,		 ");  
			query.append("		b.sendModeCode,			 ");  
			query.append("		b.programCode,			 ");  
			query.append("		b.recvNickName,			 ");  
			query.append("		b.noOfTransactions,		 ");  
			query.append("		CONVERT(VARCHAR(10), b.nextDueDate, 120), ");  
			query.append("		CONVERT(VARCHAR(10), b.startDate, 120),	");  
			query.append("		b.frequency,			 ");  
			query.append("		b.status			     ");  
			query.append(" FROM 				         ");  			
			query.append("  RPTransactions a,			 ");  
			query.append("  RecurringPaymentsDetail b	 ");  
			query.append(" WHERE 				         ");  		
			query.append(" 	 a.rpId    = b.rpId			 ");  		
			query.append(" AND  b.sendGroupId = ? 		 ");    
		    
		     params.add((String)fileInfo.get(0));
		     paramTypes.add(0);
			

		 if(!((String)fileInfo.get(1)).equals(""))
		 {
			query.append(" AND	b.sendLoginId	= ?				");

			params.add(((String)fileInfo.get(1)).toUpperCase());
			paramTypes.add(0);
		  }

		  if(!((String)fileInfo.get(2)).equals(""))
		 {
			query.append(" AND	a.status	= ?				");

			params.add(((String)fileInfo.get(2)).toUpperCase());
			paramTypes.add(0);
		  }

	     if(!((String)fileInfo.get(3)).equals("")  && !(((String)fileInfo.get(4)).equals("")))
		 {			
			query.append(" AND a.bookingDate	between CONVERT(datetime, ? + ' 00:00',104) and CONVERT(datetime, ? + ' 23:59',104)	 ");	
			
			params.add((String)fileInfo.get(3));
			paramTypes.add(0);
			params.add((String)fileInfo.get(4));
			paramTypes.add(0);
		 }

		  query.append(" ORDER BY	a.bookingDate DESC		");

		try
		{
			//Logger.log("shankar query : "+query + " \n params : " +result , "shankar.java", "shankar", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)fileInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRecurringPaymentsTransactionsList", "Registration.java", "Registration", t, Logger.CRITICAL);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;     
		}

		return result;
	}
	
	public ArrayList getScheduleTxnReminderDetail(String sendGroupId, String sendUserId, String sendLoginId, String sendRoleId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		query.append(" SELECT				            		");  
		query.append("		strId,			            		"); // 0 
		query.append("		recvNickName,	                    "); // 1 
		query.append("		amount,								"); // 2 
		query.append("		noOfTransactions,                   "); // 3 
		query.append("		CONVERT(VARCHAR, nextDueDate, 106),	"); // 4 
		query.append("		CONVERT(VARCHAR, startDate, 106),	"); // 5 
		query.append("		frequency,							"); // 6 
		query.append("		status,								"); // 7 
		query.append("		srBookingDate,	                    "); // 8 
		query.append("		sendCurrencyCode	            	"); // 9 
		query.append(" FROM										"); 
		query.append("		ScheduleTxnReminderDetail          	");  
		query.append(" WHERE									");  
		query.append("		status  IN ('A','I','C')           	");  
		query.append(" AND	sendGroupId = ?	                    ");  
		query.append(" AND	sendUserId  = ?		            	");  
		query.append(" AND	sendLoginId = ?			    		");  
		query.append(" AND	sendRoleId  = ?	                    ");
		query.append(" ORDER BY	updatedDate desc	            ");  	
					                                              
		params.add(sendGroupId);
		paramTypes.add(0);
		params.add(sendUserId);
		paramTypes.add(0);
		params.add(sendLoginId);
		paramTypes.add(0);
		params.add(sendRoleId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,sendGroupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getScheduleTxnReminderDetail", "getScheduleTxnReminderDetail.java", "getScheduleTxnReminderDetail", t, Logger.CRITICAL);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public int addSchedulePayments(ArrayList payments)
	{
		
	ArrayList<Object> params		= new ArrayList<Object>();
	ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
	StringBuffer insQry				= new StringBuffer();
	int insertResult				= -1;	
	
	try
	{
		insQry.append("	INSERT INTO  ScheduleTxnReminderDetail(	 ");	
		insQry.append("	 sendGroupId,							 "); 
		insQry.append("	 sendUserId,							 "); 
		insQry.append("	 sendLoginId,							 "); 
		insQry.append("	 sendRoleId,							 "); 
		insQry.append("	 sendCountryCode,						 "); 
		insQry.append("	 sendCurrencyCode,						 "); 
		insQry.append("	 recvCountryCode,						 "); 
		insQry.append("	 recvCurrencyCode,						 "); 
		insQry.append("	 sendModeCode,							 "); 
		insQry.append("	 programCode,							 "); 
		insQry.append("	 recvGroupId,							 "); 
		insQry.append("	 recvUserId,							 "); 
		insQry.append("	 recvLoginId,							 "); 
		insQry.append("	 recvRoleId,							 "); 
		insQry.append("	 recvNickName,							 "); 
		insQry.append("	 amount,								 "); 
		insQry.append("	 bankName,								 "); 
		insQry.append("	 accountNo,								 "); 
		insQry.append("	 noOfTransactions,						 "); 
		insQry.append("	 nextDueDate,							 "); 
		insQry.append("	 startDate,								 "); 
		insQry.append("	 frequency,								 "); 
		insQry.append("	 purpose,								 "); 
		insQry.append("	 personalMsg,							 "); 
		insQry.append("	 status,								 "); 
		insQry.append("	 srBookingDate,							 "); 
		insQry.append("	 updatedBy,								 ");	
		insQry.append("	 updatedDate)							 ");	
		insQry.append("	 values(								 "); 
		insQry.append("	?,										 ");//0 sendGroupId                  
		insQry.append(" ?,										 ");//1 UserId                       
		insQry.append(" ?,										 ");//2 loginId                      
		insQry.append(" ?,										 ");//3 roleId                       
		insQry.append(" ?,										 ");//4 sendcountrycode               
		insQry.append(" ?,										 ");//5 sendcurrencycode				
		insQry.append(" ?,										 ");//6 reccountrycode				
		insQry.append(" ?,										 ");//7 recurrecycode	                
		insQry.append(" ?,										 ");//8 sendmode 	                    
		insQry.append(" ?,										 ");//9 programcode		            
		insQry.append(" ?,										 ");//10 recvgroupid				    
		insQry.append(" ?,										 ");//11 recuserid				    
		insQry.append(" ?,										 ");//12 redvLogin				    
		insQry.append("	?,										 ");//13 recRoleId				    
		insQry.append(" ?,										 ");//14 recvNickName				    
		insQry.append(" ?,										 ");//15 amount					    
		insQry.append(" ?,										 ");//16 bankName					    
		insQry.append(" ?,										 ");//17 accountNo					
		insQry.append(" ?,										 ");//18 no of trannsation			 
		insQry.append(" DATEADD(day,?, ?),						 ");//19 frequency added in nextDate
		insQry.append(" ?,										 ");//20 startDate added in nextdueDate
		insQry.append(" ?,										 ");//21 frequency	 
		insQry.append(" ?,										 ");//22 purpose	
		insQry.append(" ?,										 ");//23 message
		insQry.append(" ?,										 ");//24 status
		insQry.append(" GETDATE(),								 ");//25
		insQry.append(" ?,										 ");//26 updatedBY
		insQry.append(" GETDATE())								 ");//27

		params.add((String)payments.get(0));//sendGroupId					
		paramTypes.add(0);	
		params.add((String)payments.get(1));//sendUserId					
		paramTypes.add(0);	        
		params.add((String)payments.get(2));//loginId						
		paramTypes.add(0);													
		params.add((String)payments.get(3));//roleId						
		paramTypes.add(0);													
		params.add((String)payments.get(4));//sendCountryCode				
		paramTypes.add(0);                  								
		params.add((String)payments.get(5));//sendCurrencyCode				
		paramTypes.add(0);                  								
		params.add((String)payments.get(6));//recvCountryCode 				
		paramTypes.add(0);                  								
		params.add((String)payments.get(7));//recvCurrencyCode				
		paramTypes.add(0);                  								
		params.add((String)payments.get(8));//sendModeCode 					
		paramTypes.add(0); 													
		params.add((String)payments.get(9));//programCode					
		paramTypes.add(0); 													
		params.add((String)payments.get(10));//recvGroupId					
		paramTypes.add(0); 													
		params.add((String)payments.get(11));//recvUserId					
		paramTypes.add(0); 													
		params.add((String)payments.get(12));//recvLoginId					
		paramTypes.add(0); 													
		params.add((String)payments.get(13));//recvRoleId					
		paramTypes.add(0); 
		params.add((String)payments.get(14));//recvNickName					
		paramTypes.add(0); 
		params.add((String)payments.get(15));//amount						
		paramTypes.add(0); 
		params.add((String)payments.get(16));//bankName
		paramTypes.add(0);														
		params.add((String)payments.get(17));//accountNo						
		paramTypes.add(0); 														
		params.add((String)payments.get(18));// noOfTransaction	
		paramTypes.add(0);	
		params.add((String)payments.get(19));// freequency added in nextDate						
		paramTypes.add(1);
		params.add((String)payments.get(20));// startDate added in nextdueDate			
		paramTypes.add(0);
		params.add((String)payments.get(21));// startDate				
		paramTypes.add(0);		
		params.add((String)payments.get(22));// frequency						
		paramTypes.add(0);														
		params.add((String)payments.get(23));//purpose							
		paramTypes.add(0);														
		params.add((String)payments.get(24));//message							
		paramTypes.add(0);														
		params.add((String)payments.get(25));// status  	
		paramTypes.add(0);
		params.add((String)payments.get(26));// updatedBy	
		paramTypes.add(0);

		try 
		{
			insertResult = repository.executeQuery(insQry,params,paramTypes,(String)payments.get(0));
			//Logger.log("recurringPaymentsAddAction : "+insertResult, "recurringPaymentsAddAction.jsp","schedulePaymentsAddActionError", null, Logger.INFO);
		}
		catch (Throwable t) 
		{
			Logger.log("Error in query outer try"+t, "recurringPaymentsAddAction.jsp","schedulePaymentsAddActionError", null, Logger.INFO);
		}
			//insertResult = -1;
	}
	catch(Throwable t)
	{
		Logger.log("recurringPaymentsAddAction outer catch : "+insertResult+" "+t, "recurringPaymentsAddAction.jsp","schedulePaymentsAddActionError", null, Logger.INFO);
	}
	finally
	{
		insQry 	   = null;
		params 	   = null;
		paramTypes = null;
	}
	return insertResult;
	}
	
	public int updateSchedulePaymentSender(String senderGroupId,String senderUserID,String senderloginID,String strId)
	{
		StringBuffer updateQry			= new StringBuffer();
		int result						= -1;	
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		try
		{
			updateQry.append(" UPDATE ScheduleTxnReminderDetail	");  
			updateQry.append(" SET  status		 = 'I'			");  
			updateQry.append(" WHERE sendGroupId =?				");  
			updateQry.append(" AND  sendUserId	 =?				");  
			updateQry.append(" AND  sendLoginId  =?				");  
			updateQry.append(" AND  strId		 =?				");  
									
			params.add(senderGroupId);//senderGroupId					
			paramTypes.add(0);	
			params.add(senderUserID);//sendUserID					
			paramTypes.add(0);	        
			params.add(senderloginID);//sendloginID						
			paramTypes.add(0);		
			params.add(strId);	
			paramTypes.add(0);

			try 
			{
				result = repository.executeQuery(updateQry,params,paramTypes,senderGroupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in query outer try"+t, "scheduleDelete.jsp","scheduleDelete", null, Logger.INFO);
			}
				//result = -1;
		}
		catch(Throwable t)
		{
			Logger.log("updateSchedulePaymentSender outer catch : "+result+" "+t, "scheduleDelete.jsp","scheduleDeleteActionError", null, Logger.INFO);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			updateQry  = null;

		}
		return result;
	}
	
	public int updateRecurringPaymentDetails(ArrayList recurringDetails)
	{
		StringBuffer updateQry			= new StringBuffer();
		int result						= -1;
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		try
		{
			updateQry.append(" UPDATE RecurringPaymentsDetail	");
			updateQry.append("		SET  status			= ?		");
			updateQry.append(" WHERE sendGroupId		= ?		");
			updateQry.append("		AND  sendUserId		= ?		");
			updateQry.append("		AND  sendLoginId	= ?		");
			updateQry.append("		AND  rpId			= ?		");

			params.add((String)recurringDetails.get(0));//status
			paramTypes.add(0);
			params.add((String)recurringDetails.get(1));//senderGroupId
			paramTypes.add(0);
			params.add((String)recurringDetails.get(2));//sendUserID
			paramTypes.add(0);
			params.add((String)recurringDetails.get(3));//sendloginID
			paramTypes.add(0);
			params.add((String)recurringDetails.get(4));//rpId
			paramTypes.add(0);

			try
			{
				result = repository.executeQuery(updateQry,params,paramTypes,(String)recurringDetails.get(1));
			}
			catch (Throwable t)
			{
				Logger.log("Error in updateRecurringPaymentDetails","RecurringPayments.java","RecurringPayments", t, Logger.CRITICAL);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateRecurringPaymentDetails outer catch","RecurringPayments.java","RecurringPayments", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			updateQry  = null;
		}
		return result;
	}
}
