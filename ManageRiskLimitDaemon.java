package com.api.remitGuru.component.domain;

import java.text.SimpleDateFormat;
import java.util.ArrayList;

import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.EventHandler;
import com.api.remitGuru.component.util.dao.SQLRepository;

public final class ManageRiskLimitDaemon {
	
	/**
	 * This represents a referance of DataAccessLayer class.
	 */

	SQLRepository repository;
	StringBuffer logger = new StringBuffer("");
	
	/**
	 *	Default no parameter constructor
	 */

	public ManageRiskLimitDaemon(){

		repository = new SQLRepository();
	}


	public int resetCustomerRiskLimits(String groupId)
	{
		int updateResult	= -1;			
		long startTime		= System.currentTimeMillis();
		StringBuffer updQry = new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		boolean flag = false;

		Logger.log("**********************************START OF RESET CUSTOMER RISK LIMITS********************************** ","RiskLimitDaemon.java", "RiskLimitDaemon", null, Logger.INFO);
		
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
			Logger.log("Error in resetCustomerRiskLimits", "RiskLimitDaemon.java", "RiskLimitDaemon", t, Logger.CRITICAL);
			updateResult = -1;
		}		
		finally
		{
			updQry         = null;								
		}

		Logger.log("Number of records updated	:: " + updateResult, "RiskLimitDaemon.java", "RiskLimitDaemon", null, Logger.INFO);

		Logger.log("Time taken by resetCustomerRiskLimits	::"+ (System.currentTimeMillis() - startTime)+" ms","RiskLimitDaemon.java", "RiskLimitDaemon", null, Logger.INFO);

		Logger.log("**********************************END OF RESET CUSTOMER RISK LIMITS********************************** ","RiskLimitDaemon.java", "RiskLimitDaemon", null, Logger.INFO);

		logger.append("\n\nDaemon : RESET CUSTOMER RISK LIMITS\t" + (flag ? "Success" : "Fail"));
		logger.append("\nNumber of records updated	:: " + updateResult + "\n\n");

		return updateResult;

	}
	public String getExpiryDateAndTime()
	{   	
		StringBuffer selQry 			= new StringBuffer();
		ArrayList<Object> params1		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes1	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		String propertyValue="";
		try
		{
			selQry.append(" Select									");
			selQry.append("		propertyValue							");
			selQry.append(" FROM									");
			selQry.append(" 		PropertyMaster 		");
			selQry.append(" WHERE 									");
			selQry.append("		propertyName='TXNEXPIRYTIME'			");
			selQry.append("		and groupId='IDFCIN'			");

			result = repository.getRepositoryItems(selQry, params1, paramTypes1,"IDFCIN");
			Logger.log("result: "+result.size()+"\n params1: "+params1, "ManageRiskLimitDaemon.java", "ManageRiskLimitDaemon", null, Logger.INFO);
			if(result.size() > 0)
			{
				String[] temp = (String [])result.get(0);
				propertyValue= temp[0] == null ? "" : temp[0];
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getPropertyValue: " , "ManageRiskLimitDaemon.java", "ManageRiskLimitDaemon", t, Logger.CRITICAL);
			//return "2";
		}
		finally
		{
			params1     = null;
			paramTypes1 = null;
			selQry		= null;
		}

		return propertyValue;
	}
	public ArrayList getTxnForExpiry(String getExpiryDateAndTime)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer selectRecordQry 	= new StringBuffer();    
		
		try
		{
			selectRecordQry.append(" SELECT 						");
			selectRecordQry.append("		t.rgtn,					");
			selectRecordQry.append("		t.sendLoginId					");
			selectRecordQry.append(" FROM 							");
			selectRecordQry.append("		transactions t,TransactionStatusDetails ts				");		
			selectRecordQry.append(" WHERE							");
			selectRecordQry.append(" 		t.bookingDate < GETDATE() - "+getExpiryDateAndTime+"");		
			selectRecordQry.append(" AND	t.rgtn NOT IN(select rgtn from TxnAmtCollectionStatusDetails) ");		
			selectRecordQry.append(" AND	t.sendGroupId='IDFCIN'");		
			selectRecordQry.append(" AND	t.rgtn	=	ts.rgtn	");	
			selectRecordQry.append(" AND	ts.statusCode NOT IN ('301')	");			

		
			result = repository.getRepositoryItems(selectRecordQry, params, paramTypes,"IDFCIN");
			Logger.log("getTxnForExpry : " + selectRecordQry + " params : " + params + " result : " + result.size(), "ManageRiskLimitDaemon.java", "ManageRiskLimitDaemon", null, Logger.INFO);
		}
		catch(Throwable t)
		{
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
	public int updateExpiredTxn(String getExpiryDateAndTime)
	{
		ArrayList<Object> params					= new ArrayList<Object>();
		ArrayList<Integer> paramTypes				= new ArrayList<Integer>();
		int updateResult 							= -1;
		String rgtn="",loginId="";
		
		
			ArrayList getTxnForExpiry =getTxnForExpiry(getExpiryDateAndTime);
			if(getTxnForExpiry != null &&  getTxnForExpiry.size() > 0)
			{
				for(int i=0; i< getTxnForExpiry.size() ; i++)
				{
					StringBuffer updQry	 = new StringBuffer();	
					params					= new ArrayList<Object>();
					paramTypes				= new ArrayList<Integer>();
					
					String[] temp = (String [])getTxnForExpiry.get(i);
					rgtn= temp[0] == null ? "" : temp[0];
					loginId= temp[1] == null ? "" : temp[1];
					try
					{
						updQry.append("	UPDATE TransactionStatusDetails SET		");
						updQry.append("	 statusCode	= '301'   	   		");
						updQry.append("	WHERE 					");
						updQry.append("	rgtn =?	");
						updQry.append("	AND	statusCode NOT IN ('301','302')	");
						
						params.add(rgtn);
						paramTypes.add(0);
						
						updateResult = repository.executeQuery(updQry, params, paramTypes,"IDFCIN");
						Logger.log("updQry :"+updQry+ "\n params:"+params+"\n updateResult : "+updateResult, "ManageRiskLimitDaemon.java", "ManageRiskLimitDaemon", null, Logger.INFO);
						if(updateResult != -1)
						{
							EventHandler eh=new EventHandler();
							eh.setGroupId("IDFCIN");
							eh.setRgtn(rgtn);
							eh.setEventName("IDFC_TXN_STATUS_FAIL");
							eh.raiseEvent();
							eh.setEventName("IDFC_TXN_STATUS_FAIL_SMS");
							eh.raiseEvent();
							//IDFC_TXN_STATUS_FAIL IDFC_TXN_STATUS_FAIL_SMS
						}
						
					}
					catch(Throwable t)
					{
						Logger.log("Error in updateAdditionalField", "ManageRiskLimitDaemon.java", "ManageRiskLimitDaemon", t, Logger.CRITICAL);
						updateResult = -1;
					}
					finally
					{
						updQry	   = null;
						params     = null;
						paramTypes = null;
					}
				}
			}
		  		
		return updateResult;
	}
	public void executeManageRiskLimitDaemon() 
	{
		String daemon = "0";
		
		SimpleDateFormat bartDateFormat = new SimpleDateFormat("EEEE-MMMM-dd-yyyy HH:mm:ss");
		java.util.Date currdt = new java.util.Date();
	
		String datetime = bartDateFormat.format(currdt);
		
		ManageRiskLimitDaemon riskLimitDaemon = new ManageRiskLimitDaemon();
		
		riskLimitDaemon.logger.append("\nSummary --> Start time : " + datetime);
		
		String activeGroupIds = EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST") == null ? "" : EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST");//",RG,ONECARD,YR,AR,RXM,";
		String getExpiryDateAndTime=getExpiryDateAndTime();
		//int updateExpiredTxn=updateExpiredTxn(getExpiryDateAndTime);
		
		try
		{
			if(!activeGroupIds.equals(""))
			{
				String [] grpArr = activeGroupIds.split(",");
				for(int i=1 ; i < grpArr.length; i++)
				{			
					Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]), "RiskLimitDaemon.java", "RiskLimitDaemon", null, Logger.INFO);
					
					try
					{
						daemon = "1";
						
						//riskLimitDaemon.resetCustomerRiskLimits((String)grpArr[i]);
					}
					catch(Throwable t)
					{
						Logger.log("Error in starting RiskLimitDaemon Daemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "RiskLimitDaemon.java", "RiskLimitDaemon", t, Logger.CRITICAL);
					}
					riskLimitDaemon.logger.append("\n\n\nEnd Time : " + datetime);
				
					Logger.log("GroupID : "+((String)grpArr[i])+"\n "+riskLimitDaemon.logger.toString(), "RiskLimitDaemon.java", "RiskLimitDaemon", null, Logger.INFO);
				
					Logger.log("Daemon for groupId : "+((String)grpArr[i])+" stop at : " + datetime, "RiskLimitDaemon.java", "RiskLimitDaemon", null, Logger.INFO);
				}
			}
			else
			{
				Logger.log("No active groupId found", "RiskLimitDaemon.java", "RiskLimitDaemon", null, Logger.INFO);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon, "RiskLimitDaemon.java", "RiskLimitDaemon", t, Logger.CRITICAL);
		}
			
	}

}
