/*
 * @(#)EODDaemon.java	13-July-2012
 *
 * Copyright 2012 Avenues. All Rights Reserved.
 * 
 * This software is the proprietary information of Avenues.
 * Use is subject to license terms.
 * 
 */
package com.api.remitGuru.component.domain;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

import com.api.remitGuru.component.environment.Constants;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.EventHandler;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.component.domain.GroupCountryCurrency;
import com.api.remitGuru.component.domain.RGUser;

/**
*  Class Name:			EODDaemon

*  Class Description:	This class use to manage EODDaemon details.

*  Methods List:   
*   
       public int deactivateGroup();
       
       public int resetCustomerRiskLimits();
       
       public int setForceChangePassword();
       
       public int deadTansactionBox();
       
       public int sendRPReminderMail();
       
       public int sendScheduleTxnReminderMail();
       
       public int deletePageFlowData();
       
       public static void main(String[] args);
      
	 						
*  Method Description:	

*  Version:				1.00, 13-July-2012

*  Author:				Manasi
*/

public final class EODDaemon{
	
	/**
	 * This represents a referance of DataAccessLayer class.
	 */

	SQLRepository repository;
	StringBuffer logger = new StringBuffer("");
	
	/**
	 *	Default no parameter constructor
	 */

	public EODDaemon(){

		repository = new SQLRepository();
	}
	
	public int deactivateGroup(String groupId)
	{
		int updateResult	= -1;					
		long startTime		= System.currentTimeMillis();
		StringBuffer updQry = new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		boolean flag = false;

		Logger.log("**********************************START OF DEACTIVATE GROUP********************************** ","EODDaemon.java", "EODDaemon", null, Logger.INFO);
		
		updQry.append(" UPDATE  GroupMaster SET											");
		updQry.append("		isActive = 'N'												");
		updQry.append("	WHERE 															");
		updQry.append("		validTo  <=	CONVERT(VARCHAR(10),GETDATE(),121)				");		
		updQry.append("	AND	isActive = 'Y'												");
		updQry.append("	AND	groupId = ?													");
		
		params.add(groupId);
		paramTypes.add(0);
		
		try 
		{
			updateResult = repository.executeQuery(updQry, params, paramTypes,groupId);
			flag = true;
		}
		catch (Throwable t) 
		{
			Logger.log("Error in deactivateGroup updQry : " + updQry, "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL);
			updateResult = -1;
		}		
		finally
		{
			updQry         = null;								
		}

		Logger.log("Number of records updated	:: " + updateResult,"EODDaemon.java", "EODDaemon", null, Logger.INFO);

		Logger.log("Time taken by deactivateGroup	::"+ (System.currentTimeMillis() - startTime)+" ms","EODDaemon.java", "EODDaemon", null, Logger.INFO);

		Logger.log("**********************************END  OF DEACTIVATE GROUP********************************** ","EODDaemon.java", "EODDaemon", null, Logger.INFO);

		logger.append("\n\nDaemon : DEACTIVATE GROUP\t" + (flag ? "Success" : "Fail"));
		logger.append("\nNumber of records updated	:: " + updateResult + "\n\n");

		return updateResult;
	}
	
	public int resetCustomerRiskLimits(String groupId)
	{
		int updateResult	= -1;			
		long startTime		= System.currentTimeMillis();
		StringBuffer updQry = new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		boolean flag = false;

		Logger.log("**********************************START OF RESET CUSTOMER RISK LIMITS********************************** ","EODDaemon.java", "EODDaemon", null, Logger.INFO);
		
		updQry.append(" UPDATE SenderTransactionDetails SET										");
		updQry.append("		dailyTxnNoLimit = 0,												");
		updQry.append("		txnAmtDailyLimit = 0,												");	
		updQry.append("		weeklyTxnNoLimit =													");
		updQry.append("(CASE																	"); 
		updQry.append("		WHEN																");  
		updQry.append("			(DATEPART(WEEKDAY,GETDATE()) = 2)								");  
		updQry.append("		THEN																");   
		updQry.append("			0																");   
		updQry.append("		ELSE																");   
		updQry.append("			weeklyTxnNoLimit												");   
		updQry.append("		END),																");
		updQry.append("		txnAmtWeeklyLimit =													");
		updQry.append("(CASE																	"); 
		updQry.append("		WHEN																");  
		updQry.append("			(DATEPART(WEEKDAY,GETDATE()) = 2)								");  
		updQry.append("		THEN																");   
		updQry.append("			0																");   
		updQry.append("		ELSE																");   
		updQry.append("			txnAmtWeeklyLimit												");   
		updQry.append("		END),																");	
		updQry.append("		monthlyTxnNoLimit =													");
		updQry.append("(CASE																	");  
		updQry.append("		WHEN																");  
		updQry.append("			(DATEPART(DAY,GETDATE()) = 1)									"); 
		updQry.append("		THEN																");  
		updQry.append("			0																");  
		updQry.append("		ELSE																");  
		updQry.append("			monthlyTxnNoLimit												");  
		updQry.append("		END),																");
		updQry.append("		txnAmtMonthlyLimit =												");
		updQry.append("(CASE																	");  
		updQry.append("		WHEN																");  
		updQry.append("			(DATEPART(DAY,GETDATE()) = 1)									"); 
		updQry.append("		THEN																");  
		updQry.append("			0																");  
		updQry.append("		ELSE																");  
		updQry.append("			txnAmtMonthlyLimit												");  
		updQry.append("		END),																");
		updQry.append("		quarterlyTxnNoLimit =												");
		updQry.append("(CASE																	"); 
		updQry.append("		WHEN(																"); 
		updQry.append("			(REPLACE(CONVERT(VARCHAR(5), GETDATE(), 3), '/', '') = 0104) 	"); 
		updQry.append("			OR (REPLACE(CONVERT(VARCHAR(5), GETDATE(), 3), '/', '') = 0107)	"); 
		updQry.append("			OR (REPLACE(CONVERT(VARCHAR(5), GETDATE(), 3), '/', '') = 0110)	");	
		updQry.append("			OR (REPLACE(CONVERT(VARCHAR(5), GETDATE(), 3), '/', '') = 0101))");
		updQry.append("		THEN																"); 
		updQry.append("			0																"); 
		updQry.append("		ELSE																"); 
		updQry.append("			quarterlyTxnNoLimit												"); 
		updQry.append("		END),																");
		updQry.append("		txnAmtQuarterlyLimit =												");
		updQry.append("(CASE																	"); 
		updQry.append("		WHEN(																"); 
		updQry.append("			(REPLACE(CONVERT(VARCHAR(5), GETDATE(), 3), '/', '') = 0104) 	"); 
		updQry.append("			OR (REPLACE(CONVERT(VARCHAR(5), GETDATE(), 3), '/', '') = 0107)	"); 
		updQry.append("			OR (REPLACE(CONVERT(VARCHAR(5), GETDATE(), 3), '/', '') = 0110)	");	
		updQry.append("			OR (REPLACE(CONVERT(VARCHAR(5), GETDATE(), 3), '/', '') = 0101))");
		updQry.append("		THEN																"); 
		updQry.append("			0																"); 
		updQry.append("		ELSE																"); 
		updQry.append("			txnAmtQuarterlyLimit											"); 
		updQry.append("		END),																");
		updQry.append("		halfyearlyTxnNoLimit =												");
		updQry.append("(CASE																	"); 
		updQry.append("		WHEN																"); 
		updQry.append("			((REPLACE(CONVERT(VARCHAR(5), GETDATE(), 3), '/', '') = 0107)	"); 
		updQry.append("			OR (REPLACE(CONVERT(VARCHAR(5), GETDATE(), 3), '/', '') = 0101))"); 
		updQry.append("		THEN																"); 
		updQry.append("			0																"); 
		updQry.append("		ELSE																"); 
		updQry.append("			halfyearlyTxnNoLimit											"); 
		updQry.append("		END),																");
		updQry.append("		txnAmtHalfyearlyLimit =												");
		updQry.append("(CASE																	"); 
		updQry.append("		WHEN																"); 
		updQry.append("			((REPLACE(CONVERT(VARCHAR(5), GETDATE(), 3), '/', '') = 0107)	"); 
		updQry.append("			OR (REPLACE(CONVERT(VARCHAR(5), GETDATE(), 3), '/', '') = 0101))"); 
		updQry.append("		THEN																"); 
		updQry.append("			0																"); 
		updQry.append("		ELSE																"); 
		updQry.append("			txnAmtHalfyearlyLimit											"); 
		updQry.append("		END),																");
		updQry.append("		annualTxnNoLimit =													");
		updQry.append("(CASE																	"); 
		updQry.append("		WHEN																"); 
		updQry.append("			(DATEPART(DAYOFYEAR,GETDATE()) = 1)								");
		updQry.append("		THEN																"); 
		updQry.append("			0																"); 
		updQry.append("		ELSE																"); 
		updQry.append("			annualTxnNoLimit												"); 
		updQry.append("		END),																");

		updQry.append("		txnAmtAnnualLimit =													");
		updQry.append("(CASE																	"); 
		updQry.append("		WHEN																"); 
		updQry.append("			(DATEPART(DAYOFYEAR,GETDATE()) = 1)								");
		updQry.append("		THEN																"); 
		updQry.append("			0																"); 
		updQry.append("		ELSE																"); 
		updQry.append("			txnAmtAnnualLimit												"); 
		updQry.append("		END)																");

		updQry.append("	WHERE																	");
		updQry.append("		groupId = ?															");
		//updQry.append("		groupId IN(															");		
		//updQry.append("		SELECT groupId FROM Groupmaster WHERE isActive = 'Y')				");
		
		params.add(groupId);
		paramTypes.add(0);
		
		try		
		{
			updateResult = repository.executeQuery(updQry, params, paramTypes,groupId);	
			flag = true;
		}
		catch (Throwable t) 
		{
			Logger.log("Error in resetCustomerRiskLimits", "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL);
			updateResult = -1;
		}		
		finally
		{
			updQry         = null;								
		}

		Logger.log("Number of records updated	:: " + updateResult, "EODDaemon.java", "EODDaemon", null, Logger.INFO);

		Logger.log("Time taken by resetCustomerRiskLimits	::"+ (System.currentTimeMillis() - startTime)+" ms","EODDaemon.java", "EODDaemon", null, Logger.INFO);

		Logger.log("**********************************END OF RESET CUSTOMER RISK LIMITS********************************** ","EODDaemon.java", "EODDaemon", null, Logger.INFO);

		logger.append("\n\nDaemon : RESET CUSTOMER RISK LIMITS\t" + (flag ? "Success" : "Fail"));
		logger.append("\nNumber of records updated	:: " + updateResult + "\n\n");

		return updateResult;

	}
		
	public int setForceChangePassword(String groupId)
	{
		int updateResult	= -1;				
		long startTime		= System.currentTimeMillis();
		StringBuffer updQry	= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		boolean flag = false;

		Logger.log("**********************************START OF SET FORCE CHANGE PASSWORD********************************** ","EODDaemon.java", "EODDaemon", null, Logger.INFO);
		
		updQry.append(" UPDATE  UserMaster SET											");
		updQry.append("		forceChangePassword	= 'Y',									");
		updQry.append("		updatedBy			= 'SYSTEM',								");
		updQry.append("		updatedDate			= GETDATE()								");
		updQry.append("	WHERE 															");
		updQry.append("		forceChangePassword = 'N' 									");		
		updQry.append("	AND	nextPasswordChangeDate <= CONVERT(VARCHAR(10),GETDATE(),121)");
		updQry.append("	AND	groupId = ?													");
		//updQry.append("	AND	groupId IN(													");		
		//updQry.append("		SELECT groupId FROM Groupmaster WHERE isActive = 'Y')		");
		
		params.add(groupId);
		paramTypes.add(0);
		
		try 
		{
			updateResult = repository.executeQuery(updQry, params, paramTypes,groupId);	
			flag = true;			
		}
		catch (Throwable t) 
		{
			Logger.log("Error in setForceChangePassword", "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL);
			updateResult = -1;
		}		
		finally
		{
			updQry         = null;								
		}

		Logger.log("Number of records updated	::" + updateResult,"EODDaemon.java", "EODDaemon", null, Logger.INFO);

		Logger.log("Time taken by setForceChangePassword	::" + (System.currentTimeMillis() - startTime)+" ms","EODDaemon.java", "EODDaemon", null, Logger.INFO);
		
		Logger.log("**********************************END OF SET FORCE CHANGE PASSWORD********************************* ","EODDaemon.java", "EODDaemon", null, Logger.INFO);
	
		logger.append("\n\nDaemon : SET FORCE CHANGE PASSWORD\t" + (flag ? "Success" : "Fail"));
		logger.append("\nNumber of records updated	:: " + updateResult + "\n\n");
		
		return updateResult;

	}
	
	//public int deadTansactionBox()
	public int deadTansactionBox(String groupId)
	{
		int updateResult	= -1;			
		long startTime		= System.currentTimeMillis();
		StringBuffer updQry				= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		boolean flag = false;
		
		Logger.log("**********************************START OF DEAD TRANSACTION BOX********************************** for GroupId : "+groupId,"EODDaemon.java", "EODDaemon", null, Logger.INFO);
		
		updQry.append(" UPDATE TransactionStatusDetails SET								");
		updQry.append("		statusCode		= '304',									");
		updQry.append("		updatedBy		= 'SYSTEM',									");
		updQry.append("		updatedDate		= GETDATE()									");
		updQry.append("	WHERE 															");
		updQry.append("		statusCode IN (101,102)		 								");		
		updQry.append(" AND	rgtn IN														");
		updQry.append(" (																");
		updQry.append("		SELECT rgtn FROM Transactions								");
		updQry.append("		WHERE (GETDATE() - CONVERT(VARCHAR(10),bookingDate,121)) > ? ");
		updQry.append("		AND	sendGroupId = ?											");	
		//updQry.append("		AND	sendGroupId IN(											");		
		//updQry.append("		SELECT groupId FROM Groupmaster WHERE isActive = 'Y')		");
		updQry.append(" )																");

		//params.add(Integer.parseInt(EnvProperties.getValue("TXN_TIMED_OUT_DAYS")));
		params.add(Integer.parseInt(EnvProperties.getValue("TXN_TIMED_OUT_DAYS", groupId)));
		paramTypes.add(1);	
		params.add(groupId);
		paramTypes.add(0);
		
		try 
		{
			updateResult = repository.executeQuery(updQry, params, paramTypes,groupId);	
			flag = true;
		}
		catch (Throwable t) 
		{
			Logger.log("Error in deadTansactionBox :" + updQry, "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL);
			updateResult = -1;
		}		
		finally
		{
			updQry         = null;
			params         = null;
			paramTypes     = null;	
		}
		
		Logger.log("Number of records updated	:: " + updateResult,"EODDaemon.java", "EODDaemon", null, Logger.INFO);

		Logger.log("Time taken by deadTansactionBox	::"+ (System.currentTimeMillis() - startTime)+" ms"+"\n\n**********************************END********************************** ","EODDaemon.java", "EODDaemon", null, Logger.INFO);

		Logger.log("**********************************END OF DEAD TRANSACTION BOX********************************* ","EODDaemon.java", "EODDaemon", null, Logger.INFO);

		logger.append("\n\nDaemon : DEAD TRANSACTION BOX\t" + (flag ? "Success" : "Fail"));
		logger.append("\nNumber of records updated	:: " + updateResult + "\n\n");

		return updateResult;
	}

	public int sendRPReminderMail(String groupId)
	{
		ArrayList result	=	new ArrayList();
		ArrayList<Object> params		             	= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	             	= new ArrayList<Integer>();	
		long startTime		=	System.currentTimeMillis();
		StringBuffer query	=	new StringBuffer();
		int mailsSent		=	0;
		EventHandler eh		=	new EventHandler();

		Logger.log("**********************************START OF SEND RP REMINDER MAIL********************************** ","EODDaemon.java", "EODDaemon", null, Logger.INFO);
						
		query.append(" SELECT															");
		query.append("		a.rpId,														");
		query.append("		a.sendGroupId,												");
		query.append("		a.sendLoginId,												");
		query.append("		a.sendUserId												");
		query.append("	FROM															");
		query.append("		RecurringPaymentsDetail	a,									");
		query.append("		UserMaster	b												");
		query.append("	WHERE															");
		query.append("		a.nextDueDate	=											");		
		query.append("			(CONVERT(VARCHAR(10),GETDATE() + ? ,121))				");
		query.append("		AND	a.sendGroupId = ?										");
		//query.append("		AND	a.sendGroupId IN(										");		
		//query.append("		SELECT groupId FROM Groupmaster WHERE isActive = 'Y')		");
		query.append(" AND	a.status = 'A'												");
		query.append(" AND	a.sendUserId=b.userId										");
		query.append(" AND	a.sendGroupId=b.groupId										");
		query.append(" AND	a.sendLoginId=b.loginId										");
		query.append(" AND	b.isActive='Y'												");
		
		params.add(Integer.parseInt(EnvProperties.getValue("RP_REMINDER_MAIL_DAYS",groupId)));
		paramTypes.add(1);
		params.add(groupId);
		paramTypes.add(0);

		try 
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);		
		}
		catch (Throwable t) 
		{
			Logger.log("Error in sendRPReminderMail." , "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL);			
		}		
		finally
		{
			query         = null;								
		}

		if(result != null && result.size() > 0)
		{
			for (int i=0;i<result.size();i++)
			{
				String[] temp = (String[]) result.get(i);
				eh = new EventHandler();
				eh.setGroupId(temp[1]);
				eh.setLoginId(temp[2]);
				eh.setRpId(temp[0]);
				eh.setEventName(Constants.SCH_TXN_MAIL);
				eh.raiseEvent();
				
				eh.setEventName(Constants.RPREMINDER_SMS);
				eh.raiseEvent();
				mailsSent++;
			}
		}		
		
		Logger.log("Number of mails sent selected	::" + mailsSent,"EODDaemon.java", "EODDaemon", null, Logger.INFO);

		Logger.log("Time taken by sendRPReminderMail	::" + (System.currentTimeMillis() - startTime)+" ms","EODDaemon.java", "EODDaemon", null, Logger.INFO);

		Logger.log("**********************************END OF SEND RP REMINDER MAIL*********************************  ","EODDaemon.java", "EODDaemon", null, Logger.INFO);
	
		logger.append("\n\nDaemon : SEND RP REMINDER MAIL\t" + ((result!=null ? result.size() : 0)==mailsSent ? "Success" : "Fail"));
		logger.append("\nNo of Mails :: " + (result!=null ? result.size() : 0));
		logger.append("\nMails sent	:: " + mailsSent + "\n\n");
		
		return mailsSent;
	}
	
	public int sendScheduleTxnReminderMail(String groupId)
	{
		ArrayList result	=	new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();	
		long startTime		=	System.currentTimeMillis();
		StringBuffer query	=	new StringBuffer();
		int mailsSent		=	0;
		EventHandler eh		=	new EventHandler();

		Logger.log("**********************************START OF SEND Schedule Txn REMINDER MAIL********************************** ","EODDaemon.java", "EODDaemon", null, Logger.INFO);
						
		query.append(" SELECT															");
		query.append("		a.strId,													");
		query.append("		a.sendGroupId,												");
		query.append("		a.sendUserId,												");
		query.append("		a.sendLoginId												");
		query.append("	FROM															");
		query.append("		ScheduleTxnReminderDetail	a,								");
		query.append("		UserMaster	b												");
		query.append("	WHERE															");
		query.append("		a.nextDueDate	=											");		
		query.append("			(CONVERT(VARCHAR(10),GETDATE() + ? ,121))				");
		query.append("		AND	a.sendGroupId = ?										");
		//query.append("		AND	a.sendGroupId IN(										");		
		//query.append("		SELECT groupId FROM Groupmaster WHERE isActive = 'Y')		");
		query.append(" AND	a.status = 'A'												");
		query.append(" AND	a.sendUserId=b.userId										");
		query.append(" AND	a.sendGroupId=b.groupId										");
		query.append(" AND	a.sendLoginId=b.loginId										");
		query.append(" AND	b.isActive='Y'												");
		
		params.add(Integer.parseInt(EnvProperties.getValue("SCHEDULE_TXN_REMINDER_MAIL_DAYS",groupId)));
		paramTypes.add(1);
		params.add(groupId);
		paramTypes.add(0);
		
		try 
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);		
		}
		catch (Throwable t) 
		{
			Logger.log("Error in sendScheduleTxnReminderMail." , "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL);			
		}		
		finally
		{
			query         = null;								
		}

		if(result != null && result.size() > 0)
		{
			for (int i=0;i<result.size();i++)
			{
				String[] temp = (String[]) result.get(i);
				eh = new EventHandler();
				
				eh.setGroupId(temp[1]);
				eh.setLoginId(temp[3]);
				eh.setStrId(temp[0]);
				eh.setEventName(Constants.SCH_REMINDER_MAIL);
				eh.raiseEvent();				

				eh.setEventName(Constants.SCH_TXN_REMINDER_SMS);								
				eh.raiseEvent();				
				mailsSent++;
			}
		}		
		
		Logger.log("Number of mails sent selected	::" + mailsSent,"EODDaemon.java", "EODDaemon", null, Logger.INFO);

		Logger.log("Time taken by sendScheduleTxnReminderMail	::" + (System.currentTimeMillis() - startTime)+" ms","EODDaemon.java", "EODDaemon", null, Logger.INFO);

		Logger.log("**********************************END OF SEND Schedule Txn REMINDER MAIL*********************************  ","EODDaemon.java", "EODDaemon", null, Logger.INFO);

		logger.append("\n\nDaemon : SEND SCHEDULE TXN REMINDER MAIL\t" + ((result!=null ? result.size() : 0)==mailsSent ? "Success" : "Fail"));
		logger.append("\nNo of Mails :: " + (result!=null ? result.size() : 0));
		logger.append("\nMails sent	:: " + mailsSent + "\n\n");

		return mailsSent;
	}
	
	public int scheduleReminderStatusUpdate(String groupId)
	{
		int updateResult	= -1;				
		long startTime		= System.currentTimeMillis();
		StringBuffer updQry	= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		boolean flag = false;

		Logger.log("**********************************START OF scheduleReminderStatusUpdate ********************************** ","EODDaemon.java", "EODDaemon", null, Logger.INFO);
		
		updQry.append("	UPDATE ScheduleTxnReminderDetail SET												");
		updQry.append("	     nextDueDate =                                                               	");
		updQry.append("	(CASE                                                                            	");
		updQry.append("	     WHEN                                                                        	");
		updQry.append("		(frequency < 30)                                                         	 	");
		updQry.append("	    THEN                                                                         	");
		updQry.append("		DATEADD(day,frequency,nextDueDate)                                       		");
		updQry.append("	    ELSE                                                                         	");
		updQry.append("		DATEADD(month,(frequency/30),nextDueDate)                                		");
		updQry.append("	END),                                                                            	");
		updQry.append("	    status =                                                                     	");
		updQry.append("	(CASE                                                                            	");
		updQry.append("	     WHEN                                                                        	");
		updQry.append("		((CASE                                                                   		");
		updQry.append("		      WHEN                                                               		");
		updQry.append("			 (frequency < 30)                                                			");
		updQry.append("		      THEN                                                               		");
		updQry.append("			  DATEADD(day,(frequency*noOfTransactions),startDate)            			");
		updQry.append("		      ELSE                                                               		");
		updQry.append("			  DATEADD(month,((frequency/30)*noOfTransactions),startDate)     			");
		updQry.append("		 END) <= CONVERT(VARCHAR(10),GETDATE(),121))                             		");
		updQry.append("	    THEN                                                                         	");
		updQry.append("		'C'                                                                      		");
		updQry.append("	    ELSE                                                                         	");
		updQry.append("		'A'                                                                      		");
		updQry.append("	END)                                                                             	");
		updQry.append("	WHERE 										 										");
		updQry.append("		nextDueDate <= CONVERT(VARCHAR(10),GETDATE(),121)			 					");
		updQry.append("	AND	sendGroupId = ?				 													");
		//updQry.append("	AND	sendGroupId IN(SELECT groupId FROM Groupmaster WHERE isActive = 'Y')	 		");
		updQry.append("	AND	status = 'A'	                                                         		");
		
		params.add(groupId);
		paramTypes.add(0);
		
		try 
		{
			updateResult = repository.executeQuery(updQry, params, paramTypes,groupId);	
			flag = true;
		}
		catch (Throwable t) 
		{
			Logger.log("Error in scheduleReminderStatusUpdate", "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL);
			updateResult = -1;
		}		
		finally
		{
			updQry         = null;								
		}

		Logger.log("Number of records updated	::" + updateResult,"EODDaemon.java", "EODDaemon", null, Logger.INFO);

		Logger.log("scheduleReminderStatusUpdate	::" + (System.currentTimeMillis() - startTime)+" ms","EODDaemon.java", "EODDaemon", null, Logger.INFO);
		
		Logger.log("**********************************END OF scheduleReminderStatusUpdate********************************* ","EODDaemon.java", "EODDaemon", null, Logger.INFO);
		
		logger.append("\n\nDaemon : SCHEDULE REMINDER STATUS UPDATE\t" + (flag ? "Success" : "Fail"));
		logger.append("\nNumber of records updated	:: " + updateResult + "\n\n");
		
		return updateResult;
	}	

	
	public int rpStatusUpdate(String groupId)
	{
		int updateResult	= -1;				
		long startTime		= System.currentTimeMillis();
		StringBuffer updQry	= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		boolean flag = false;

		Logger.log("**********************************START OF rpStatusUpdate ********************************** ","EODDaemon.java", "EODDaemon", null, Logger.INFO);
		
		updQry.append("	UPDATE RecurringPaymentsDetail SET													");
		updQry.append("	     nextDueDate =                                                               	");
		updQry.append("	(CASE                                                                            	");
		updQry.append("	     WHEN                                                                        	");
		updQry.append("		(frequency < 30)                                                         	 	");
		updQry.append("	    THEN                                                                         	");
		updQry.append("		DATEADD(day,frequency,nextDueDate)                                       		");
		updQry.append("	    ELSE                                                                         	");
		updQry.append("		DATEADD(month,(frequency/30),nextDueDate)                                		");
		updQry.append("	END),                                                                            	");
		updQry.append("	    status =                                                                     	");
		updQry.append("	(CASE                                                                            	");
		updQry.append("	     WHEN                                                                        	");
		updQry.append("		((CASE                                                                   		");
		updQry.append("		      WHEN                                                               		");
		updQry.append("			 (frequency < 30)                                                			");
		updQry.append("		      THEN                                                               		");
		updQry.append("			  DATEADD(day,(frequency*noOfTransactions),startDate)            			");
		updQry.append("		      ELSE                                                               		");
		updQry.append("			  DATEADD(month,((frequency/30)*noOfTransactions),startDate)     			");
		updQry.append("		 END) <= CONVERT(VARCHAR(10),GETDATE(),121))                             		");
		updQry.append("	    THEN                                                                         	");
		updQry.append("		'C'                                                                      		");
		updQry.append("	    ELSE                                                                         	");
		updQry.append("		'A'                                                                      		");
		updQry.append("	END)                                                                             	");
		updQry.append("	WHERE 										 										");
		updQry.append("		nextDueDate <= CONVERT(VARCHAR(10),GETDATE(),121)			 					");
		updQry.append("	AND	sendGroupId = ?					 												");
		//updQry.append("	AND	sendGroupId IN(SELECT groupId FROM Groupmaster WHERE isActive = 'Y')	 		");
		updQry.append("	AND	status = 'A'	                                                         		");
		
		params.add(groupId);
		paramTypes.add(0);
		
		try 
		{
			updateResult = repository.executeQuery(updQry, params, paramTypes,groupId);	
			flag = true;
		}
		catch (Throwable t) 
		{
			Logger.log("Error in rpStatusUpdate", "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL);
			updateResult = -1;
		}		
		finally
		{
			updQry         = null;								
		}

		Logger.log("Number of records updated	::" + updateResult,"EODDaemon.java", "EODDaemon", null, Logger.INFO);

		Logger.log("rpStatusUpdate	::" + (System.currentTimeMillis() - startTime)+" ms","EODDaemon.java", "EODDaemon", null, Logger.INFO);
		
		Logger.log("**********************************END OF rpStatusUpdate********************************* ","EODDaemon.java", "EODDaemon", null, Logger.INFO);
		
		logger.append("\n\nDaemon : RP STATUS UPDATE\t" + (flag ? "Success" : "Fail"));
		logger.append("\nNumber of records updated	:: " + updateResult + "\n\n");

		return updateResult;
	}	
	
	
	public int groupCustomerRiskLimitRulesStatusUpdate(String groupId)
	{
		int updateResult	= -1;				
		long startTime		= System.currentTimeMillis();
		StringBuffer updQry	= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();	
		boolean flag = false;
		
		Logger.log("**********************************START OF groupCustomerRiskLimitRulesStatusUpdate ********************************** ","EODDaemon.java", "EODDaemon", null, Logger.INFO);
		
		updQry.append("	UPDATE GroupCustomerRiskLimitRules SET  		");
		updQry.append("		isActive = 'N',                 			");
		updQry.append("		authorizedBy = 'SYSTEM',        			");
		updQry.append("		authorizedDate = GETDATE()      			");
		updQry.append("	WHERE	groupId = ?								");
		updQry.append("	AND	updatedDate < (GETDATE()- ? )				");
		//updQry.append("	WHERE	updatedDate < (GETDATE()- ? )		");
		updQry.append("	AND	isActive = 'Y'								");
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(Integer.parseInt(EnvProperties.getValue("CUSTOMER_RISK_LIMIT_VALID_DAYS",groupId)));
		paramTypes.add(1);
		

		try 
		{
			updateResult = repository.executeQuery(updQry, params, paramTypes,groupId);	
			flag = true;
		}
		catch (Throwable t) 
		{
			Logger.log("Error in groupCustomerRiskLimitRulesStatusUpdate", "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL);
			updateResult = -1;
		}		
		finally
		{
			updQry         = null;
			params         = null;
			paramTypes     = null;				
		}
		
		Logger.log("Number of records updated	::" + updateResult,"EODDaemon.java", "EODDaemon", null, Logger.INFO);
		
		Logger.log("groupCustomerRiskLimitRulesStatusUpdate	::" + (System.currentTimeMillis() - startTime)+" ms","EODDaemon.java", "EODDaemon", null, Logger.INFO);
		
		Logger.log("**********************************END OF groupCustomerRiskLimitRulesStatusUpdate********************************* ","EODDaemon.java", "EODDaemon", null, Logger.INFO);
				
		logger.append("\n\nDaemon : GROUP CUSTOMER RISK LIMIT RULES STATUS UPDATE\t" + (flag ? "Success" : "Fail"));
		logger.append("\nNumber of records updated	:: " + updateResult + "\n\n");

		return updateResult;
	}
	

	public int sendRFReminderMail(String groupId)
	{
		ArrayList result	=	new ArrayList();
		ArrayList<Object> params		             	= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	             	= new ArrayList<Integer>();	
		long startTime		=	System.currentTimeMillis();
		StringBuffer query	=	new StringBuffer();
		int mailsSent		=	0;
		EventHandler eh		=	new EventHandler();

		Logger.log("**********************************START OF Refer Friend REMINDER MAIL********************************** ","EODDaemon.java", "EODDaemon", null, Logger.INFO);
						
		query.append(" SELECT															");
		query.append("		a.referralId,												");
		query.append("		a.referrerGroupId,											");
		query.append("		a.referralEmailId,											");
		query.append("		a.referrerLoginId											");		
		query.append("	FROM															");
		query.append("		ReferralDetails	a,											");
		query.append("		UserMaster b												");
		query.append("	WHERE															");
		query.append("		(CONVERT(VARCHAR(10) , a.updatedDate ,121))	=				");		
		query.append("			(CONVERT(VARCHAR(10),GETDATE() - 30 ,121))				");
		query.append("		AND	a.referrerGroupId = ?									");
		//query.append("		AND	a.referrerGroupId IN	(								");		
		//query.append("		SELECT groupId FROM Groupmaster WHERE isActive = 'Y')		");
		query.append(" AND	a.status = 'R'												");
		query.append(" AND	a.referrerUserId=b.userId									");
		query.append(" AND	a.referrerGroupId=b.groupId									");
		query.append(" AND	a.referrerLoginId=b.loginId									");
		query.append(" AND	b.isActive='Y'												");
		
		params.add(groupId);
		paramTypes.add(0);

		try 
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);		
		}
		catch (Throwable t) 
		{
			Logger.log("Error in sendRFReminderMail." , "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL);			
		}		
		finally
		{
			query         = null;								
		}

		if(result != null && result.size() > 0)
		{
			for (int i=0;i<result.size();i++)
			{
				String[] temp = (String[]) result.get(i);
				eh = new EventHandler();
				
				eh.setGroupId(temp[1]);
				eh.setLoginId(temp[3]);
				eh.setReferralId(temp[0]);
				eh.setEventName(Constants.RF_REFERRER_REMINDER_MAIL);		// send mail to referrer
				eh.raiseEvent();
				
				eh.setLoginId(temp[2]);
				eh.setEventName(Constants.REFERRAL_REMINDER_MAIL);		// send mail to referral	
				eh.raiseEvent();
							
				mailsSent = mailsSent + 2;
			}
		}		
		
		Logger.log("Number of mails sent selected	::" + mailsSent,"EODDaemon.java", "EODDaemon", null, Logger.INFO);

		Logger.log("Time taken by sendRFReminderMail	::" + (System.currentTimeMillis() - startTime)+" ms","EODDaemon.java", "EODDaemon", null, Logger.INFO);

		Logger.log("**********************************END OF Refer Friend REMINDER MAIL*********************************  ","EODDaemon.java", "EODDaemon", null, Logger.INFO);
		
		logger.append("\n\nDaemon : REFER FRIEND REMINDER MAIL\t" + ((result!=null ? result.size() : 0)==mailsSent ? "Success" : "Fail"));
		logger.append("\nNo of Mails :: " + (result!=null ? result.size() : 0));
		logger.append("\nMails Sent(Referral and Referrer both)	:: " + mailsSent + "\n\n");

		return mailsSent;
	}

	public int FERProgramStatusUpdate(String groupId)
	{
		int updateResult	= -1;
		ArrayList quries	=  new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer updQry	= new StringBuffer();
		long startTime		= System.currentTimeMillis();
		boolean flag = false;
		StringBuffer delQry		        			 = new StringBuffer();
		StringBuffer selQry							 = new StringBuffer();
		ArrayList result 							 = new ArrayList();
		
		RGUtil rgutil = new RGUtil();
		RGUser rgUser = new RGUser();
		ArrayList holidayListIN = new ArrayList();
		String processingDate = "", todaysDate = "";

		GroupCountryCurrency grpConCurr = new GroupCountryCurrency();
		ArrayList holidayCountry = new ArrayList();
		try
		{
			holidayCountry = grpConCurr.getActiveGroupCountryCurrencyForProgramCode(groupId,"FER");
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling getActiveGroupCountryCurrencyForProgramCode()", "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL);
		}
		try
		{
			holidayListIN = rgUser.getHolidays("IN",groupId);
		}
		catch (Throwable e)
		{
			Logger.log("Error in calling getHolidays()", "EODDaemon.java", "EODDaemon", e, Logger.CRITICAL);
		}
		
		if(holidayCountry!=null && holidayCountry.size() > 0)
		{
			for(int x = 0; x < holidayCountry.size(); x++)
			{
				String [] temp1=(String[])holidayCountry.get(x);
				ArrayList holidayList = new ArrayList();
				try
				{
					holidayList = rgUser.getHolidays(temp1[2],groupId);
					Logger.log("processingDate for FER Close Country ::" + temp1[2],"EODDaemon.java", "EODDaemon", null, Logger.INFO);
				}
				catch (Throwable e)
				{
					Logger.log("Error in calling getHolidays()", "EODDaemon.java", "EODDaemon", e, Logger.CRITICAL);
				}
				
				holidayList.addAll(holidayListIN); //FER Country + IN
		
				try 
				{
					SimpleDateFormat sdf2 = new SimpleDateFormat("yyyy-MM-dd");

					Date d = sdf2.parse(sdf2.format(new Date()));
					todaysDate = sdf2.format(d);

					processingDate = rgutil.calculateProcessingDate(todaysDate,(Integer.parseInt(EnvProperties.getValue("FER_EXPIRY_DAYS", groupId) == null ? "3" : EnvProperties.getValue("FER_EXPIRY_DAYS", groupId)) * -1),false,false,holidayList);

					Date d2 = sdf2.parse(processingDate);
					processingDate = sdf2.format(d2);
				}
				catch (Throwable t)
				{
					Logger.log("Error in calculating ProcessingDate", "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL);
					processingDate = "2012-01-01";
				}
		
				Logger.log("processingDate for FER Close	::" + processingDate,"EODDaemon.java", "EODDaemon", null, Logger.INFO);

				Logger.log("**********************************START OF FERProgramStatusUpdate********************************** ","EODDaemon.java", "EODDaemon", null, Logger.INFO);

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
				selQry		= new StringBuffer();

				selQry.append("	SELECT a.rgtn, b.statusCode from Transactions a,TransactionStatusDetails b		");
				selQry.append("	WHERE  a.rgtn = b.rgtn															");
				selQry.append("	AND a.programCode='FER'															");
				selQry.append("	AND a.bookingDate <= ?															");
				selQry.append("	AND a.sendGroupId = ? 															");
				selQry.append("	AND b.statuscode < 152 															");
				selQry.append("	AND recordStatus = 'A'															");
				selQry.append("	AND a.sendCountryCode = ?														");
		
				params.add(processingDate);
				paramTypes.add(0);
				params.add(groupId);
				paramTypes.add(0);
				params.add(temp1[2]);
				paramTypes.add(0);
				
				try
				{
					result = repository.getRepositoryItems(selQry, params, paramTypes, groupId);
				}
				catch(Throwable t)
				{
					Logger.log("Error in getGroupCountryCurrencyList", "RGGroupFee.java", "GroupFee", t, Logger.CRITICAL);
				}
				finally
				{
					selQry = null;
					params = null;
					paramTypes = null;
				}
				
				if(result != null && result.size() > 0)
				{
					Logger.log("Number of records selected	::" + result.size(),"EODDaemon.java", "EODDaemon", null, Logger.INFO);
					quries	=  new ArrayList(); 
					updQry	= new StringBuffer();
					
					updQry.append("	UPDATE TransactionStatusDetails													");
					updQry.append("	SET statusCode = '301', subStatusCode = '122', updatedBy = 'SYSTEM', updatedDate = GETDATE()	");
					updQry.append("	WHERE rgtn IN (																	");
					updQry.append("	SELECT a.rgtn from Transactions a,TransactionStatusDetails b					");
					updQry.append("	WHERE  a.rgtn = b.rgtn															");
					updQry.append("	AND a.programCode='FER'															");
					updQry.append("	AND a.bookingDate <= ?															");
					updQry.append("	AND a.sendGroupId = ? 															");
					updQry.append("	AND a.sendCountryCode = ? 														");
					updQry.append("	AND b.statuscode < 152 															");
					updQry.append("	) AND recordStatus = 'A'														");
					
			
					quries.add(updQry.toString());
	
					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
			
					params.add(processingDate);
					paramTypes.add(0);
					params.add(groupId);
					paramTypes.add(0);
					params.add(temp1[2]);
					paramTypes.add(0);
			
					paramsList.add(params);
					paramTypesList.add(paramTypes);
			
					delQry		= new StringBuffer();
	
					delQry.append(" DELETE FROM  TransactionStatusDetails 											");
					delQry.append("	WHERE rgtn IN (																	");
					delQry.append("	SELECT a.rgtn from Transactions a,TransactionStatusDetails b					");
					delQry.append("	WHERE  a.rgtn = b.rgtn															");
					delQry.append("	AND a.programCode='FER'															");
					delQry.append("	AND a.bookingDate <= ?															");
					delQry.append("	AND a.sendGroupId = ? 															");
					delQry.append("	AND a.sendCountryCode = ?														");
					delQry.append("	AND b.statuscode < 152 															");
					delQry.append("	AND b.recordStatus = 'U')  AND recordStatus = 'U'								");
			
			
					quries.add(delQry.toString());
			
					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
			
					params.add(processingDate);
					paramTypes.add(0);
					params.add(groupId);
					paramTypes.add(0);
					params.add(temp1[2]);
					paramTypes.add(0);
			
					paramsList.add(params);
					paramTypesList.add(paramTypes);	
	
					try 
					{
						updateResult = repository.executeBatch(quries, paramsList, paramTypesList,groupId);	
						flag = true;
					}
					catch (Throwable t) 
					{
						Logger.log("Error in FERProgramStatusUpdate", "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL);
						updateResult = -1;
					}		
					finally
					{
						updQry			= null;	
						delQry			= null;
						quries			= null;
					}
					if(updateResult != -1)
					{
						if(result != null && result.size() > 0)
						{
							StringBuffer mailContent = new StringBuffer();
					
							mailContent.append("List of transactions closed in FER Daemon, as follows:");
					
							for(int i=0; i<result.size(); i++)
							{
								String[] temp = (String[]) result.get(i);
	
								mailContent.append("\n"+temp[0]+" - "+temp[1]);
							}
	
							Logger.log("mailContent for FER Close	::" + mailContent,"EODDaemon.java", "EODDaemon", null, Logger.INFO);
	
							EventHandler eh = new EventHandler();
							eh.setGroupId(groupId);
							eh.setEventName(Constants.FER_DAEMON_CLOSED_MAIL);					
							eh.setMailBody(mailContent.toString());
							eh.raiseEvent();
							
							Logger.log("Number of records updated	::" + result.size(),"EODDaemon.java", "EODDaemon", null, Logger.INFO);
						}
					}
				}
		
				Logger.log("FERProgramStatusUpdate	::" + (System.currentTimeMillis() - startTime)+" ms","EODDaemon.java", "EODDaemon", null, Logger.INFO);
		
				Logger.log("**********************************END OF FERProgramStatusUpdate********************************* ","EODDaemon.java", "EODDaemon", null, Logger.INFO);

				logger.append("\n\nDaemon : FER PROGRAM STATUS UPDATE\t" + (flag ? "Success" : "Fail"));
				logger.append("\nNumber of records updated	:: " + ((updateResult != -1 && result != null && result.size() > 0) ? result.size() : updateResult) + "\n\n");
			}
		}
		return updateResult;
	}
	
	public int FERProgramCodeUpdate(String groupId) 
	{
		int updateResult	= -1;
		ArrayList quries	=  new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer updQry	= new StringBuffer();
		long startTime		= System.currentTimeMillis();
		boolean flag = false;
		StringBuffer delQry		        			 = new StringBuffer();
		StringBuffer selQry							 = new StringBuffer();
		StringBuffer insQry							 = new StringBuffer();
		ArrayList result 							 = new ArrayList();
		
		RGUser rgUser = new RGUser();
		ArrayList holidayListIN = new ArrayList();
		String processingDate = "", todaysDate = "";

		GroupCountryCurrency grpConCurr = new GroupCountryCurrency();
		ArrayList holidayCountry = new ArrayList();
		try
		{
			holidayCountry = grpConCurr.getActiveGroupCountryCurrencyForProgramCode(groupId,"FER");
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling getActiveGroupCountryCurrencyForProgramCode()", "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL);
		}
		try
		{
			holidayListIN = rgUser.getHolidays("IN", groupId);
		}
		catch (Throwable e)
		{
			Logger.log("Error in calling getHolidays()", "EODDaemon.java", "EODDaemon", e, Logger.CRITICAL);
		}
		
		if(holidayCountry!=null && holidayCountry.size() > 0)
		{
			for(int x = 0; x < holidayCountry.size(); x++)
			{
				String [] temp1=(String[])holidayCountry.get(x);
				Logger.log("processing started for YR for holidayCountry : " + holidayCountry.size(),"EODDaemon.java", "EODDaemon", null, Logger.INFO);
				ArrayList holidayList = new ArrayList();
				try
				{
					holidayList = rgUser.getHolidays(temp1[2], groupId);
					Logger.log("processingDate for FER Close Country ::" + temp1[2] + " holidayList : " + holidayList.size(),"EODDaemon.java", "EODDaemon", null, Logger.INFO);
				}
				catch (Throwable e)
				{
					Logger.log("Error in calling getHolidays()", "EODDaemon.java", "EODDaemon", e, Logger.CRITICAL);
				}
				
				holidayList.addAll(holidayListIN); //FER Country + IN
			
				try 
				{
					SimpleDateFormat sdf2 = new SimpleDateFormat("yyyy-MM-dd");

					Date d = sdf2.parse(sdf2.format(new Date()));
					todaysDate = sdf2.format(d);

					RGUtil rgutil = new RGUtil();
					
					String fer_expiry_days = "3";

					if(EnvProperties.getValue("FER_EXPIRY_DAYS_" + temp1[2].trim(), groupId) == null)
					{
						if(EnvProperties.getValue("FER_EXPIRY_DAYS", groupId) == null)
						{
							fer_expiry_days = "3";
						}
						else
							fer_expiry_days = EnvProperties.getValue("FER_EXPIRY_DAYS", groupId);
					}
					else
						fer_expiry_days = EnvProperties.getValue("FER_EXPIRY_DAYS_" + temp1[2].trim(), groupId);
					
					
					Logger.log("processingDate for FER convert Country ::" + temp1[2] + " fer_expiry_days : " + fer_expiry_days,"EODDaemon.java", "EODDaemon", null, Logger.INFO);

					processingDate = rgutil.calculateProcessingDate(todaysDate,(Integer.parseInt(fer_expiry_days) * -1),false,false,holidayList);
					
					/*if(temp1[2].trim().equalsIgnoreCase("AU"))
					{
						processingDate = rgutil.calculateProcessingDate(todaysDate,(Integer.parseInt(EnvProperties.getValue("FER_EXPIRY_DAYS_AU", groupId) == null ? "4" : EnvProperties.getValue("FER_EXPIRY_DAYS_AU", groupId)) * -1),false,false,holidayList);
						//processingDate = rgutil.calculateProcessingDate(todaysDate,(3 * -1),false,false,holidayList);
					}
					else
					{
						processingDate = rgutil.calculateProcessingDate(todaysDate,(Integer.parseInt(EnvProperties.getValue("FER_EXPIRY_DAYS", groupId) == null ? "3" : EnvProperties.getValue("FER_EXPIRY_DAYS", groupId)) * -1),false,false,holidayList);
						//processingDate = rgutil.calculateProcessingDate(todaysDate,(2 * -1),false,false,holidayList);
					}*/

					Date d2 = sdf2.parse(processingDate);
					processingDate = sdf2.format(d2);
				}
				catch (Throwable t)
				{
					Logger.log("Error in calculating ProcessingDate", "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL);
					processingDate = "2012-01-01";
				}
		
				Logger.log("FER Close Country : " + temp1[2] + " processingDate : "+ processingDate,"EODDaemon.java", "EODDaemon", null, Logger.INFO);

				Logger.log("**********************************START OF FERProgramCodeUpdate********************************** ","EODDaemon.java", "EODDaemon", null, Logger.INFO);

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
				selQry		= new StringBuffer();
				quries		= new ArrayList(); 
				paramsList  = new ArrayList<ArrayList<Object>>();
				paramTypesList = new ArrayList<ArrayList<Integer>>();
				
				selQry.append("	SELECT a.bookingDate, a.rgtn, b.statusCode, c.firstName, c.lastName, c.emailId, a.txnRefNo, a.sendCountryCode, a.programCode, a.sendLoginId	");
				selQry.append("	FROM Transactions a LEFT JOIN sender c on a.sendGroupId = c.groupId and a.sendUserId = c.userId and a.sendRoleId = c.roleId, TransactionStatusDetails b ");
				selQry.append("	WHERE  a.rgtn = b.rgtn															");
				selQry.append("	AND a.programCode='FER'															");
				selQry.append("	AND a.bookingDate <= ?															");
				selQry.append("	AND a.sendGroupId = ? 															");
				selQry.append("	AND b.statuscode < 152 															");
				selQry.append("	AND recordStatus = 'A'															");
				selQry.append("	AND a.sendCountryCode = ?														");
				selQry.append(" AND a.sendGroupId = c.groupId													");
		
				params.add(processingDate);
				paramTypes.add(0);
				params.add(groupId);
				paramTypes.add(0);
				params.add(temp1[2]);
				paramTypes.add(0);
				
				try
				{
					result = repository.getRepositoryItems(selQry, params, paramTypes, groupId);
					Logger.log("Select Query Executed.............. : "+ selQry + " \nparams : "+params,"EODDaemon.java", "EODDaemon", null, Logger.INFO);
				}
				catch(Throwable t)
				{
					Logger.log("Error in getGroupCountryCurrencyList", "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL);
				}
				finally
				{
					selQry = null;
					params = null;
					paramTypes = null;
				}
				
				if(result != null && result.size() > 0)
				{
					Logger.log("Number of records selected	:" + result.size(),"EODDaemon.java", "EODDaemon", null, Logger.INFO);

					for(int i=0; i<result.size(); i++)
					{
						String[] temp = (String[]) result.get(i);
						int insResult = 0;
						
						insQry	= new StringBuffer();
					
						insQry.append("	INSERT INTO TxnFERModeChangeDetails (			");
						insQry.append("		groupId,									");
						insQry.append("		rgtn,										");
						insQry.append("		programCode,								");
						insQry.append("		bookingDate,								");
						insQry.append("		sendCountryCode,							");
						insQry.append("		statusCode,									");
						insQry.append("		createdBy,									");
						insQry.append("		createdDate,								");
						insQry.append("		updatedBy,									");
						insQry.append("		updatedDate) VALUES (						");
						insQry.append("	   	?, ?, ?, ?, ?, ?, ?,GETDATE(), ?, GETDATE())");
						
						quries.add(insQry.toString());
		
						params		= new ArrayList<Object>();
						paramTypes	= new ArrayList<Integer>();
				
						params.add(groupId);
						paramTypes.add(0);
						params.add(temp[1]);
						paramTypes.add(0);
						params.add(temp[8]);
						paramTypes.add(0);
						params.add(temp[0]);
						paramTypes.add(0);
						params.add(temp[7]);
						paramTypes.add(0);
						params.add(temp[2]);
						paramTypes.add(0);
						params.add("SYSTEM");
						paramTypes.add(0);
						params.add("SYSTEM");
						paramTypes.add(0);
				
						paramsList.add(params);
						paramTypesList.add(paramTypes);
					}
					
					updQry	= new StringBuffer();
					
					updQry.append("	UPDATE Transactions																");
					updQry.append("	SET programCode = 'NORMAL'														");
					updQry.append("	WHERE rgtn IN (																	");
					updQry.append("	SELECT a.rgtn from Transactions a,TransactionStatusDetails b					");
					updQry.append("	WHERE  a.rgtn = b.rgtn															");
					updQry.append("	AND a.programCode='FER'															");
					updQry.append("	AND a.bookingDate <= ?															");
					updQry.append("	AND a.sendGroupId = ? 															");
					updQry.append("	AND a.sendCountryCode = ? 														");
					updQry.append("	AND b.statuscode < 152 AND b.recordStatus = 'A' 								");
					updQry.append("	) 																				");
					
					quries.add(updQry.toString());
	
					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
			
					params.add(processingDate);
					paramTypes.add(0);
					params.add(groupId);
					paramTypes.add(0);
					params.add(temp1[2]);
					paramTypes.add(0);
			
					paramsList.add(params);
					paramTypesList.add(paramTypes);
			
					delQry		= new StringBuffer();
	
					delQry.append(" DELETE FROM  TransactionStatusDetails 											");
					delQry.append("	WHERE rgtn IN (																	");
					delQry.append("	SELECT a.rgtn from Transactions a,TransactionStatusDetails b					");
					delQry.append("	WHERE  a.rgtn = b.rgtn															");
					delQry.append("	AND a.programCode='FER'															");
					delQry.append("	AND a.bookingDate <= ?															");
					delQry.append("	AND a.sendGroupId = ? 															");
					delQry.append("	AND a.sendCountryCode = ?														");
					delQry.append("	AND b.statuscode < 152 															");
					delQry.append("	AND b.recordStatus = 'U')  AND recordStatus = 'U'								");
					
					quries.add(delQry.toString());
			
					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
			
					params.add(processingDate);
					paramTypes.add(0);
					params.add(groupId);
					paramTypes.add(0);
					params.add(temp1[2]);
					paramTypes.add(0);
			
					paramsList.add(params);
					paramTypesList.add(paramTypes);	
	
					try 
					{
						Logger.log("Queries Executed.............. : "+ quries +" \nparamsList : "+paramsList,"EODDaemon.java", "EODDaemon", null, Logger.INFO);
	
						updateResult = repository.executeBatch(quries, paramsList, paramTypesList, groupId);	
						flag = true;
					}
					catch (Throwable t) 
					{
						Logger.log("Error in FERProgramCodeUpdate", "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL);
						updateResult = -1;
					}		
					finally
					{	
						insQry			= null;
						updQry			= null;	
						delQry			= null;
						quries			= null;
					}
					if(updateResult != -1)
					{
						if(result != null && result.size() > 0)
						{
							String firstName = "", lastName = "", transactionNumber = "", emailId = "", countryCode = "";
							String validityDate = "", bookingDate = "", loginId = "", rgtn = "";
							String mailStatus = "false";
							
							for(int i=0; i<result.size(); i++)
							{
								StringBuffer mailContent = new StringBuffer();
								String[] temp = (String[]) result.get(i);
								rgtn = temp[1] == null ? "" : temp[1];
								firstName = temp[3] == null ? "" : temp[3];
								lastName = temp[4] == null ? "" : temp[4];
								emailId = temp[5] == null ? "" : temp[5];
								transactionNumber = temp[6] == null ? "" : temp[6];
								countryCode = temp[7] == null ? "" : temp[7];
								bookingDate = temp[0] == null ? "" : temp[0];
								loginId = temp[9] == null ? "" : temp[9];
								
								try
								{
									validityDate = getValidityDate(countryCode, bookingDate, groupId);	
									Logger.log("records updated for firstName : " + firstName + " lastName : " + lastName + " emailId : " + emailId + " transactionNumber : " + transactionNumber + " bookingDate : "+ bookingDate +" countryCode : " + countryCode,"EODDaemon.java", "EODDaemon", null, Logger.INFO);
								}
								catch (Throwable t) 
								{
									Logger.log("Error in getValidityDate method ", "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL);
								}
 								
								mailContent.append(validityDate);
								
								EventHandler eh = new EventHandler();
								eh.setGroupId(groupId);
								eh.setLoginId(loginId);
								eh.setRgtn(rgtn);
								eh.setEventName("FER_DAEMON_NORMAL_MAIL");					
								eh.setMailBody(mailContent.toString());
								eh.raiseEvent();
								
								Logger.log("mailContent for FER Close	::" + mailContent,"EODDaemon.java", "EODDaemon", null, Logger.INFO);	
							}

							Logger.log("Number of records updated :" + result.size(),"EODDaemon.java", "EODDaemon", null, Logger.INFO);
						}
					}
				}
		
				Logger.log("FERProgramCodeUpdate	::" + (System.currentTimeMillis() - startTime)+" ms","EODDaemon.java", "EODDaemon", null, Logger.INFO);
		
				Logger.log("**********************************END OF FERProgramCodeUpdate********************************* ","EODDaemon.java", "EODDaemon", null, Logger.INFO);
	
				//StringBuffer logger = new StringBuffer("");
				logger.append("\n\nDaemon : FER PROGRAM STATUS UPDATE YR\t" + (flag ? "Success" : "Fail"));
				logger.append("\nNumber of records updated by FER Daemon for YR:: " + ((updateResult != -1 && result != null && result.size() > 0) ? result.size() : updateResult) + "\n\n");
			}
		}
		return updateResult;
	}
	
	public String getValidityDate(String txnCountryCode, String bookingDate, String groupId)
	{
		RGUtil rgutil = new RGUtil();
		ArrayList holidayList = new ArrayList();
		ArrayList holidayListIN = new ArrayList();
		String strBookingDate = "";
		try
		{
			RGUser rgUserCntrl1 = new RGUser();
			holidayList = rgUserCntrl1.getHolidays(txnCountryCode, groupId);
			holidayListIN = rgUserCntrl1.getHolidays("IN", groupId);
		}			
		catch(Throwable t)
		{
			Logger.log("Error in calling getHolidays", "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL);
		}
		holidayList.addAll(holidayListIN);
		
		try 
		{
			if(txnCountryCode.equals("AU"))
			{
				strBookingDate = rgutil.calculateProcessingDate(bookingDate,3,false,false,holidayList);
			}
			else
			{
				strBookingDate = rgutil.calculateProcessingDate(bookingDate,1,false,false,holidayList);
			}
			SimpleDateFormat sdf1 = new SimpleDateFormat("yyyy-MM-dd");
	
			Date d2 = sdf1.parse(strBookingDate);		
			sdf1.applyPattern("dd MMM yyyy");	
			strBookingDate = sdf1.format(d2);
		}
		catch (Throwable t)
		{
			Logger.log("Error in calculating strBookingDate", "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL);
			
		}
		return strBookingDate;
	}
	
	public int deactivateUserExchangeRateAlert(String groupId)
	{
		int updateResult	= -1;					
		long startTime		= System.currentTimeMillis();
		StringBuffer updQry = new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		boolean flag = false;

		Logger.log("**********************************START OF DEACTIVATE User Exchange Rate Alert********************************** ","EODDaemon.java", "EODDaemon", null, Logger.INFO);
		
		updQry.append(" UPDATE  UserExchangeRate SET									");
		updQry.append("		isActive = 'N',												");
		updQry.append("		updatedBy = 'SYSTEM',										");
		updQry.append("		updatedDate = GETDATE()										");
		updQry.append("	WHERE 															");
		updQry.append("		groupId = ?													");
		updQry.append("	AND	expiryDate  <=	CONVERT(VARCHAR(10),GETDATE(),121)			");		
		updQry.append("	AND	isActive = 'Y'												");
		
		params.add(groupId);
		paramTypes.add(0);
		
		try 
		{
			updateResult = repository.executeQuery(updQry, params, paramTypes,groupId);
			flag = true;
		}
		catch (Throwable t) 
		{
			Logger.log("Error in deactivateUserExchangeRateAlert updQry : " + updQry, "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL);
			updateResult = -1;
		}		
		finally
		{
			updQry         = null;								
		}

		Logger.log("Number of records updated	:: " + (updateResult== -1 ? 0 : updateResult),"EODDaemon.java", "EODDaemon", null, Logger.INFO);

		Logger.log("Time taken by deactivateUserExchangeRateAlert	::"+ (System.currentTimeMillis() - startTime)+" ms","EODDaemon.java", "EODDaemon", null, Logger.INFO);

		Logger.log("**********************************END  OF DEACTIVATE User Exchange Rate Alert********************************** ","EODDaemon.java", "EODDaemon", null, Logger.INFO);

		logger.append("\n\nDaemon : DEACTIVATE USER EXCHANGE RATE ALERT\t" + (flag ? "Success" : "Fail"));
		logger.append("\nNumber of records updated	:: " + updateResult + "\n\n");

		return updateResult;
	}

	public int sendRORReminderMail(String groupId)
	{
		ArrayList result	=	new ArrayList();
		ArrayList<Object> params		             	= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	             	= new ArrayList<Integer>();	
		long startTime		=	System.currentTimeMillis();
		StringBuffer query	=	new StringBuffer();
		int mailsSent		=	0;
		EventHandler eh		=	new EventHandler();

		Logger.log("*********** START OF SEND ROR days REMINDER MAIL ********** ","EODDaemon.java", "EODDaemon", null, Logger.INFO);
						
		query.append(" SELECT													");
		query.append("		referralId,											");
		query.append("		referrerGroupId,									");
		query.append("		referralEmailId										");
		query.append("	FROM													");
		query.append("		ReferralDetails										");
		query.append("	WHERE													");
		query.append(" 		referrerGroupId = ?									");	
		query.append(" AND	convert(varchar, DATEADD(day,?,referralDate),111)	");	
		query.append("		 = convert(varchar, GETDATE(),111)					");	
		query.append(" AND	status = 'P'										");		
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(Integer.parseInt(EnvProperties.getValue("ROR_REMINDER_MAIL_DAYS",groupId)));
		paramTypes.add(1);		
		
		try 
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);		
		}
		catch (Throwable t) 
		{
			Logger.log("Error in sendRORReminderMail." , "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL);			
		}		
		finally
		{
			query = null;								
		}

		if(result != null && result.size() > 0)
		{
			for (int i=0;i<result.size();i++)
			{
				String[] temp = (String[]) result.get(i);
				eh = new EventHandler();
				
				eh.setReferralId(temp[0]);
				eh.setGroupId(temp[1]);
				//eh.setLoginId(temp[2]);
				eh.setEventName(Constants.ROR_DAYS_MAIL_REMINDER);							
				eh.raiseEvent();				

				mailsSent++;
			}
		}		
		
		Logger.log("Number of mails sent selected	::" + mailsSent,"EODDaemon.java", "EODDaemon", null, Logger.INFO);

		Logger.log("Time taken by sendRORReminderMail	::" + (System.currentTimeMillis() - startTime)+" ms","EODDaemon.java", "EODDaemon", null, Logger.INFO);

		Logger.log("*********** END OF SEND ROR days REMINDER MAIL *********** ","EODDaemon.java", "EODDaemon", null, Logger.INFO);

		logger.append("\n\nDaemon : SEND ROR DAYS REMINDER MAIL \t" + (result.size()==mailsSent ? "Success" : "Fail"));
		logger.append("\nNo of Mails :: " + (result!=null ? result.size() : 0));
		logger.append("\nMails Sent	:: " + mailsSent + "\n\n");

		return mailsSent;
	}
	
	public int checkDuplicatetxnRefNo(String groupId)
	{
		ArrayList result	=	new ArrayList();
		ArrayList<Object> params		             	= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	             	= new ArrayList<Integer>();	
		long startTime		=	System.currentTimeMillis();
		StringBuffer query	=	new StringBuffer();
		StringBuffer refNoList	=	new StringBuffer();	
		EventHandler eh		=	new EventHandler();
		boolean flag = false;

		Logger.log("**********************************START OF CHECK DUPLICATE TXN REF NO********************************** ","EODDaemon.java", "EODDaemon", null, Logger.INFO);
						
		query.append(" SELECT															");
		query.append("		sendGroupId,												");
		query.append("		txnRefNo,													");
		query.append("		COUNT(txnRefNo) AS dup_count								");
		query.append("	FROM															");
		query.append("		Transactions												");
		query.append("	WHERE sendGroupId = ?											");
		query.append("	GROUP BY sendGroupId,txnRefNo									");
		query.append("	HAVING (COUNT(txnRefNo) > 1)									");
		
		params.add(groupId);
		paramTypes.add(0);


		try 
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			flag = true;
		}
		catch (Throwable t) 
		{
			Logger.log("Error in checkDuplicatetxnRefNo." , "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL);			
		}		
		finally
		{
			query         	= null;	
			params			= null;
			paramTypes		= null;
		}

		if(result != null && result.size() > 0)
		{
			for (int i=0;i<result.size();i++)
			{
				String[] temp = (String[]) result.get(i);
				refNoList.append(temp[1] + "~"  + temp[2] + " | ");				
			}
			
			Logger.log("Number of duplicate txn Ref No	::" + result.size() + "\n" + refNoList,"EODDaemon.java", "EODDaemon", null, Logger.INFO);
			eh = new EventHandler();
			
			eh.setGroupId(groupId);
			eh.setEventName(Constants.DUPLICATE_TXN_REF_NO_MAIL);								
			eh.setSubject("Duplicate Txn Ref No");
			eh.setMailBody("Duplicate Txn refno found in system.Please check.\nValue~Count : "+refNoList);
			eh.raiseEvent();		
		}	
		else
		{
			Logger.log("NO duplicate values for txn Ref No.","EODDaemon.java", "EODDaemon", null, Logger.INFO);
		}		

		
		Logger.log("Time taken by checkDuplicatetxnRefNo	::" + (System.currentTimeMillis() - startTime)+" ms","EODDaemon.java", "EODDaemon", null, Logger.INFO);

		Logger.log("**********************************END OF CHECK DUPLICATE TXN REF NO*********************************  ","EODDaemon.java", "EODDaemon", null, Logger.INFO);

		logger.append("\n\nDaemon : CHECK DUPLICATE TXN REF NO\t" + (flag ? "Success" : "Fail"));		

		return 1;
	}
	
	public int deletePageFlowSecureData(String groupId)
	{
		StringBuffer delQry		= new StringBuffer();
		int deleteResult		= -1;
		try
		{
			delQry.append(" DELETE FROM pageFlowTrackerSecure ");	
			delQry.append(" WHERE CONVERT(VARCHAR(10), createdDate, 121) < CONVERT(VARCHAR(10), GETDATE()-2, 121) "); 

			try 
			{
				deleteResult = repository.executeQuery(delQry,groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in deletePageFlowSecureData", "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL);
				deleteResult = -1;
			}
			finally
			{
				delQry 		= null;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in deletePageFlowSecureData main catch", "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL);
			deleteResult = -1;
		}
		finally
		{
			delQry 		= null;
		}

		return deleteResult;
	}


	public int sendREMExpiryWarningReminderMail(String groupId)
	{
		ArrayList result	=	new ArrayList();
		ArrayList<Object> params		             	= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	             	= new ArrayList<Integer>();	
		long startTime		=	System.currentTimeMillis();
		StringBuffer query	=	new StringBuffer();
		int mailsSent		=	0;
		EventHandler eh		=	new EventHandler();
		DateFormat df1 = new SimpleDateFormat("MMMMM dd yyyy");
		DateFormat df2 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

		Logger.log("*********** START OF SEND REM expiry warning days REMINDER MAIL ********** ","EODDaemon.java", "EODDaemon", null, Logger.INFO);
						
		query.append(" SELECT														");
		query.append("		b.emailId,												");
		query.append("		a.dateFrom,												");
		query.append("		a.dateTo,												");
		query.append("		b.firstName,											");
		query.append("		b.lastName												");
		query.append("	FROM														");
		query.append("		PromoBeneficiary a,Sender b								");
		query.append("	WHERE														");
		query.append("		a.groupId=b.groupId										");	
		query.append("		AND a.userId = b.userId									");	
		query.append("		AND promoId IN ( SELECT promoId FROM PromoMaster WHERE promoName LIKE 'LP~%IN~INR' )		");	
		query.append("		AND CONVERT(varchar, DATEADD(day,- ?, a.dateTo),111) =	");	
		query.append("		CONVERT(varchar, GETDATE(),111)							");	
		query.append("		AND a.groupId = ?										");		
		
		params.add(EnvProperties.getValue("REM_EXPIRY_WARNING_REMINDER_MAIL_DAYS")!=null && !EnvProperties.getValue("REM_EXPIRY_WARNING_REMINDER_MAIL_DAYS").equals("") ? Integer.parseInt(EnvProperties.getValue("REM_EXPIRY_WARNING_REMINDER_MAIL_DAYS")): 15);
		paramTypes.add(1);
		params.add(groupId);
		paramTypes.add(0);

		try 
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);		
		}
		catch (Throwable t) 
		{
			Logger.log("Error in sendREMExpiryWarningReminderMail." , "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL);			
		}		
		finally
		{
			query = null;								
		}

		if(result != null && result.size() > 0)
		{
			for (int i=0;i<result.size();i++)
			{
				StringBuffer mailContent = new StringBuffer();
				String endDate = "";
				String[] temp = (String[]) result.get(i);
				eh = new EventHandler();
				
				try
				{
					endDate = df1.format(df2.parse(temp[2]));
				}
				catch(Exception e)
				{
					Logger.log("Error in sendREMExpiryWarningReminderMail." , "EODDaemon.java", "EODDaemon", e, Logger.CRITICAL);	
				}

				mailContent.append("Dear " + temp[3] + " " + temp[4] + ",");
				mailContent.append("\n\t\tRemitGuru would like to inform you that your RemitGuru Earn Money (REM) account is going to expire after "  + ((EnvProperties.getValue("REM_EXPIRY_WARNING_REMINDER_MAIL_DAYS")!=null  && !EnvProperties.getValue("REM_EXPIRY_WARNING_REMINDER_MAIL_DAYS").equals("")) ?  Integer.parseInt(EnvProperties.getValue("REM_EXPIRY_WARNING_REMINDER_MAIL_DAYS")) :  "15" ) + " days on " + endDate + ".");
				mailContent.append("\n\nRemitGuru recommends that you please redeem whatever points you have leftover.");
				mailContent.append("\n\nIn the absence of that, those points will lapse after the expiry of your REM membership.");
				mailContent.append("\n\nIf you need any further clarifications, you can log on to www.RemitGuru.com or e-mail us at support@remitguru.com.");
				mailContent.append("\n\nRegards,");
				mailContent.append("\nRemitGuru.com");
								
				eh.setGroupId(groupId);
				eh.setLoginId(temp[0]);
				eh.setEventName("LP_EARN_MONEY_SCHEME_EXPIRY_WARNING");							
				eh.setSubject("Warning. Your Remitguru Earn Money scheme membership is going to expire soon.");		
				eh.setMailBody(mailContent.toString());
				eh.raiseEvent();				

				mailsSent++;
			}
		}		
		
		Logger.log("Number of mails sent selected	::" + mailsSent,"EODDaemon.java", "EODDaemon", null, Logger.INFO);

		Logger.log("Time taken by sendREMExpiryWarningReminderMail	::" + (System.currentTimeMillis() - startTime)+" ms","EODDaemon.java", "EODDaemon", null, Logger.INFO);

		Logger.log("*********** END OF SEND REM expiry warning days REMINDER MAIL *********** ","EODDaemon.java", "EODDaemon", null, Logger.INFO);

		logger.append("\n\nDaemon : SEND REM expiry warning days REMINDER MAIL \t" + (result.size()==mailsSent ? "Success" : "Fail"));
		logger.append("\nNo of Mails :: " + (result!=null ? result.size() : 0));
		logger.append("\nMails Sent	:: " + mailsSent + "\n\n");

		return mailsSent;
	}


	public int sendREMExpiryMail(String groupId)
	{
		ArrayList result	=	new ArrayList();
		int updateResult	= -1;
		ArrayList<Object> params		             	= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	             	= new ArrayList<Integer>();	
		long startTime		=	System.currentTimeMillis();
		StringBuffer query	=	new StringBuffer();		
		int mailsSent		=	0;
		EventHandler eh		=	new EventHandler();

		Logger.log("*********** START OF SEND REM expiry REMINDER MAIL ********** ","EODDaemon.java", "EODDaemon", null, Logger.INFO);
		
		//UPDATE query to lapse all the points		
		
		query.append("	UPDATE LoyaltyPointStatement SET  canRedeem = 'E',				");
		query.append("	updatedBy = 'SYSTEM',											");
		query.append("	updatedDate = GETDATE()											");
		query.append("	WHERE statementId IN											");
		query.append("	(SELECT statementId FROM LoyaltyPointStatement a, Transactions b");
		query.append("	WHERE a.eventNo = b.rgtn										");
		query.append("	AND convert(varchar,userId) + sendCountryCode IN 				");
		query.append("	(SELECT	distinct convert(varchar,a.userId) + b.sendCountryCode	");
		query.append("	FROM PromoBeneficiary a,PromoMaster b							");
		query.append("	WHERE a.promoId=b.promoId										");
		query.append("	AND a.promoId IN												");
		query.append("	(SELECT promoId FROM PromoMaster WHERE promoName LIKE 'LP~%IN~INR')");
		query.append("	AND CONVERT(varchar,a.dateTo,111) = CONVERT(varchar, GETDATE(),111)");		
		query.append("	AND a.groupId = ? )												");		
		query.append("	AND claimType='C' 												");
		query.append("	and canRedeem = 'Y' )											");
				
		params.add(groupId);
		paramTypes.add(0);			

		try 
		{
			updateResult = repository.executeQuery(query, params, paramTypes,groupId);			
		}
		catch (Throwable t) 
		{
			Logger.log("Error in groupCustomerRiskLimitRulesStatusUpdate", "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL);
			updateResult = -1;
		}		
		finally
		{
			query         = null;
			params         = null;
			paramTypes     = null;				
		}
		
		Logger.log("Points lapsed for :: " + updateResult + " users.","EODDaemon.java", "EODDaemon", null, Logger.INFO);
					
		params		             	= new ArrayList<Object>();
		paramTypes	             	= new ArrayList<Integer>();	
		query						=	new StringBuffer();	
		
		query.append(" SELECT														");
		query.append("		b.emailId,												");
		query.append("		a.dateFrom,												");
		query.append("		a.dateTo												");
		query.append("	FROM														");
		query.append("		PromoBeneficiary a,Sender b								");
		query.append("	WHERE														");
		query.append("		a.groupId=b.groupId										");	
		query.append("		AND a.userId = b.userId									");	
		query.append("		AND promoId IN ( SELECT promoId FROM PromoMaster WHERE promoName LIKE 'LP~%IN~INR' )		");	
		query.append("		AND CONVERT(varchar,a.dateTo,111) =						");	
		query.append("		CONVERT(varchar, GETDATE(),111)							");	
		query.append("		AND a.groupId = ?										");		
				
		params.add(groupId);
		paramTypes.add(0);

		try 
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);		
		}
		catch (Throwable t) 
		{
			Logger.log("Error in sendREMExpiryMail." , "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL);			
		}		
		finally
		{
			query = null;								
		}

		if(result != null && result.size() > 0)
		{
			for (int i=0;i<result.size();i++)
			{
				String[] temp = (String[]) result.get(i);
				eh = new EventHandler();
								
				eh.setGroupId(groupId);
				eh.setLoginId(temp[0]);
				eh.setEventName("LP_EARN_MONEY_SCHEME_EXPIRY");							
				eh.raiseEvent();				

				mailsSent++;
			}
		}		
		
		Logger.log("Number of mails sent selected	::" + mailsSent,"EODDaemon.java", "EODDaemon", null, Logger.INFO);

		Logger.log("Time taken by sendREMExpiryMail	::" + (System.currentTimeMillis() - startTime)+" ms","EODDaemon.java", "EODDaemon", null, Logger.INFO);

		Logger.log("*********** END OF SEND REM expiry MAIL *********** ","EODDaemon.java", "EODDaemon", null, Logger.INFO);

		logger.append("\n\nDaemon : SEND REM expiry MAIL \t" + (result.size()==mailsSent ? "Success" : "Fail"));
		logger.append("\nNo of Mails :: " + (result!=null ? result.size() : 0));
		logger.append("\nMails Sent	:: " + mailsSent + "\n\n");

		return mailsSent;
	}
	
	
	/**
	 * @param args
	 */
	public static void main(String[] args) 
	{
		String daemon = "0";
		
		SimpleDateFormat bartDateFormat = new SimpleDateFormat("EEEE-MMMM-dd-yyyy HH:mm:ss");
		java.util.Date currdt = new java.util.Date();
	
		String datetime = bartDateFormat.format(currdt);
		
		EODDaemon eodDaemon = new EODDaemon();
		
		eodDaemon.logger.append("\nSummary --> Start time : " + datetime);
		
		//Group group = new Group();
		//ArrayList groupList = group.getActiveGroupList(args[0]);
		//if(groupList != null && groupList.size() > 0)
		//{
			//for(int i=0; i<groupList.size(); i++)
			//{
				//String[] grpArr = (String[])groupList.get(i);

		String activeGroupIds = EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST") == null ? "" : EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST");//",RG,ONECARD,YR,AR,RXM,";
		
		try
		{
			if(!activeGroupIds.equals(""))
			{
				String [] grpArr = activeGroupIds.split(",");
				for(int i=1 ; i < grpArr.length; i++)
				{			
					Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]), "EODDaemon.java", "EODDaemon", null, Logger.INFO);
					
					try
					{
						daemon = "1";
						
						eodDaemon.deactivateGroup((String)grpArr[i]);
						
						daemon = "2";
						
						eodDaemon.resetCustomerRiskLimits((String)grpArr[i]);
						
						daemon = "3";
						
						eodDaemon.deadTansactionBox((String)grpArr[i]);
						
						daemon = "4";
	
						eodDaemon.setForceChangePassword((String)grpArr[i]);
						
						daemon = "5";
	
						eodDaemon.sendRPReminderMail((String)grpArr[i]);
						
						daemon = "6";			
						
						RPTransactions rpt = new RPTransactions();
						rpt.checkRPTransactions((String)grpArr[i]);
						
						daemon = "7";
						
						eodDaemon.sendScheduleTxnReminderMail((String)grpArr[i]);
						
						daemon = "8";
						
						eodDaemon.scheduleReminderStatusUpdate((String)grpArr[i]);
						
						daemon = "9";	
						
						eodDaemon.rpStatusUpdate((String)grpArr[i]);	
						
						daemon = "10";
						
						eodDaemon.groupCustomerRiskLimitRulesStatusUpdate((String)grpArr[i]);
						
						daemon = "11";
	
						eodDaemon.sendRFReminderMail((String)grpArr[i]);
						
						daemon = "12";
						
						datetime = bartDateFormat.format(currdt);
						
						daemon = "13";
						
						eodDaemon.deactivateUserExchangeRateAlert((String)grpArr[i]);
						
						daemon = "14";
						
						try
						{
							String grpId = (String)grpArr[i];
							String codeUpdateList = EnvProperties.getPropertyValue("FER_PROGRAMCODE_CHANGE_GROUP_ID");
							if(codeUpdateList.contains("," + grpId + ","))
							{
								eodDaemon.FERProgramCodeUpdate((String)grpArr[i]);
							}
							else
							{
								eodDaemon.FERProgramStatusUpdate((String)grpArr[i]);
							}
						}
						catch (Throwable t)
						{
							Logger.log("Error in calling FERProgramStatusUpdate Daemon at Daemon : " + daemon, "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL);
						}	
						
						
						daemon = "15";
	
						eodDaemon.sendRORReminderMail((String)grpArr[i]);
						
						daemon = "16";
						
						eodDaemon.checkDuplicatetxnRefNo((String)grpArr[i]);
						
						daemon = "17";
						
						eodDaemon.deletePageFlowSecureData((String)grpArr[i]);
						
						daemon = "18";
						
						eodDaemon.sendREMExpiryWarningReminderMail((String)grpArr[i]);
						
						daemon = "19";
						
						eodDaemon.sendREMExpiryMail((String)grpArr[i]);
						
						daemon = "20";
					}
					catch(Throwable t)
					{
						Logger.log("Error in starting EODDaemon Daemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL);
					}
					eodDaemon.logger.append("\n\n\nEnd Time : " + datetime);
					
					Logger.log("GroupID : "+((String)grpArr[i])+"\n "+eodDaemon.logger.toString(), "EODDaemon.java", "EODDaemon", null, Logger.INFO);
					
					Logger.log("Daemon for groupId : "+((String)grpArr[i])+" stop at : " + datetime, "EODDaemon.java", "EODDaemon", null, Logger.INFO);
				}
			}
			else
			{
				Logger.log("No active groupId found", "EODDaemon.java", "EODDaemon", null, Logger.INFO);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon, "EODDaemon.java", "EODDaemon", t, Logger.CRITICAL);
		}
		
	}
	
}
