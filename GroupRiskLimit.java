/*
 * @(#)GroupRiskLimit.java	24-April-2012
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

import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGSequence;
import com.api.remitGuru.component.util.TransactionDataObj;
import com.api.remitGuru.component.util.dao.SQLRepository;

/**
*  Class Name:			GroupRiskLimit

*  Class Description:	This class use to manage GroupRiskLimit details.

*  Methods List:         
  
    public int addGroupRiskLimitRules(ArrayList groupcontactInfo);
	
	public int modifyGroupRiskChecker(ArrayList grpCtryCurrencyInfo);
	
	public ArrayList getGroupRiskLimitRules(ArrayList riskData);
	
	public int modifyGroupRiskLimitRules(ArrayList grpCtryCurrencyInfo);
	
	public TransactionDataObj computeRiskLimit(TransactionDataObj txnObj);
	
	public TransactionDataObj getRiskLimitRules(TransactionDataObj txnObj);
	
	public void getSenderLimitData(TransactionDataObj txnObj);
	
	private void checkSenderRiskLimits(TransactionDataObj txnObj);
	
	
*  Method Description:	

*  List of JSPs associated with this class:	 secure/admin/addGroupRiskLimitAction.jsp

*  Version:				1.00, 24-April-2012

*  Author:				Shankar
*/
public class GroupRiskLimit implements Serializable{
	
	private boolean isRiskLimitDefine = false;
	private boolean isAmountInRange = false;
	private boolean isSenderRiskLimitCompatible = false;
	private boolean isRiskLimitCompatible = false;


	// RLERR1001 = "Risk Limit Not Define."
	// RLERR1002 = Txn Amount range
	private String riskLimitErrCode = "";  //Rsik Limit Error Code starts from 1001 eg : RLERR1001
	private String riskLimitErrMsg = "";
	private HashMap riskLimitErrParam = new HashMap();

	/**
	 * Stores amount user wishes to transact
	 */
	double  transactionAmt	= 0.0;
	
	/**
	 * Stores transaction risk limit details
	 */
	double riskLmtMinTxnLimit			= 0.0;
	double riskLmtMaxTxnLimit			= 0.0;
										  
	double riskLmtTxnAmtDailyLimit	    = 0.0;
	float riskLmtDailyTxnNoLimit	    = 0.0f;
										  
	double riskLmtTxnAmtWeeklyLimit	    = 0.0;
	float riskLmtWeeklyTxnNoLimit	    = 0.0f;
										  
	double riskLmtTxnAmtMonthlyLimit	= 0.0;
	float riskLmtMonthlyTxnNoLimit	    = 0.0f;
										  
	double riskLmtTxnAmtQuarterlyLimit	= 0.0;
	float riskLmtQuarterlyTxnNoLimit	= 0.0f;
										  
	double riskLmtTxnAmtHalfyearlyLimit	= 0.0;
	float riskLmtHalfyearlyTxnNoLimit	= 0.0f;
										  
	double riskLmtTxnAmtAnnualLimit		= 0.0;
	float riskLmtAnnualTxnNoLimit		= 0.0f;
										  
	String isRiskLimitApplicable		= "";
	
	/**
	 * Stores sender limit details
	 */
	double sendTxnAmtDailyLimit			= 0.0;
	int sendDailyTxnNoLimit				= 0;

	double sendTxnAmtWeeklyLimit		= 0.0;
	int sendWeeklyTxnNoLimit			= 0;

	double sendTxnAmtMonthlyLimit		= 0.0;
	int sendMonthlyTxnNoLimit			= 0;

	double sendTxnAmtQuarterlyLimit		= 0.0;
	int sendQuarterlyTxnNoLimit			= 0;

	double sendTxnAmtHalfYearlyLimit	= 0.0;
	int sendHalfYearlyTxnNoLimit		= 0;

	double sendTxnAmtAnnualLimit		= 0.0;
	int sendAnnualTxnNoLimit			= 0;

	double sendPendingAmt				= 0.0;
	int sendPendingTxns					= 0;	
	
	//DecimalFormat formatter = new DecimalFormat("#0.00");
	DecimalFormat formatter 			= new DecimalFormat("#.00#############"); // added by Rohan Lad to match client requirement of no rounding off given on email 12/Dec/2024

	
	/**
	 * This represents a referance of DataAccessLayer class.
	 */

	SQLRepository repository;
	
	/**
	 *	Default no parameter constructor
	 */

	public GroupRiskLimit(){

		repository = new SQLRepository();		
	}
	
	public int addGroupRiskLimitRules(ArrayList groupcontactInfo)
	{  
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;
		
		try
		{
			RGSequence rgSeq        = new RGSequence();
			String groupRiskLimitId = rgSeq.getNextGroupRiskLimitId((String)groupcontactInfo.get(1));
			rgSeq = null;

			insQry.append(" INSERT INTO GroupRiskLimitRules (				        ");
			insQry.append("		groupRiskLimitId,								    ");
			insQry.append("		groupId,								            ");
			insQry.append("		recordStatus,									    ");
			insQry.append("		sendCountryCode,								    ");
			insQry.append("		sendCurrencyCode,							        ");
			insQry.append("		recvCountryCode,							        ");
			insQry.append("		recvCurrencyCode,							        ");
			insQry.append("		sendModeCode,									    ");
			insQry.append("		programCode,									    ");
			insQry.append("		roleId,									            ");
			insQry.append("		minTxnLimit,					                    ");
			insQry.append("		maxTxnLimit,						                ");
			insQry.append("		txnAmtDailyLimit,				                    ");
			insQry.append("		dailyTxnNoLimit,						            ");
			insQry.append("		txnAmtWeeklyLimit,								    ");
			insQry.append("		weeklyTxnNoLimit,							        ");
			insQry.append("		txnAmtMonthlyLimit,								    ");
			insQry.append("		MonthlyTxnNoLimit,								    ");
			insQry.append("		txnAmtQuarterlyLimit,								");
			insQry.append("		QuarterlyTxnNoLimit,								");
			insQry.append("		txnAmtHalfyearlyLimit,							    ");
			insQry.append("		halfyearlyTxnNoLimit,								");
			insQry.append("		txnAmtAnnualLimit,								    ");
			insQry.append("		annualTxnNoLimit,								    ");
			insQry.append("		isRiskLimitApplicable,								");
			insQry.append("		updatedBy,							                ");
			insQry.append("		updatedDate)						                ");
			insQry.append("	     VALUES ( ?, ?, 'U', ?, ?, ?, ?, ?, ?,?,			");
			insQry.append("		?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, GETDATE()) ");									

			params.add(groupRiskLimitId);
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(1));
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(2));//sendCountryCode
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(3));//sendCurrencyCode
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(6));//recvCountryCode
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(7));//sendModeCode
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(4));
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(5));
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(9));
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(11));
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(12));
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(13));
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(14));
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(15));
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(16));
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(17));
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(18));
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(19));
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(20));
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(21));
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(22));
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(23));
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(24));
			paramTypes.add(0);	
			params.add((String)groupcontactInfo.get(25));
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(0));
			paramTypes.add(0);
			
			//Logger.log("addGroupRiskLimitRules()   insQry : " + insQry + "  \n params :"  + params, "GroupRiskLimit.java", "RiskLimit", null, Logger.CRITICAL);

			try 
			{				
				insertResult = repository.executeQuery(insQry, params, paramTypes, (String)groupcontactInfo.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in addGroupRiskLimitRules()", "GroupRiskLimit.java", "RiskLimit", t, Logger.CRITICAL);
				insertResult = -1;
			}		
		}
		catch(Throwable t)
		{
			Logger.log("Error in addGroupRiskLimitRules()", "GroupRiskLimit.java", "RiskLimit", t, Logger.CRITICAL);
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
	
	public int modifyGroupRiskChecker(ArrayList grpCtryCurrencyInfo)
	{  
		ArrayList quries	                          = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList       = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList  = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		              = null;
		ArrayList<Integer> paramTypes	              = null;
		StringBuffer updQry		                      = new StringBuffer();
		StringBuffer delQry		                      = new StringBuffer();
		int insertResult		                      = -1;		

		try
		{
			for(int x=1; x < grpCtryCurrencyInfo.size(); x = x+3)
			{
				//Logger.log("X : "+ x + " -     " + (String)grpCtryCurrencyInfo.get(x+1), "GroupRiskLimit.java", "RiskLimit", null, Logger.INFO);

				if(((String)grpCtryCurrencyInfo.get(x+2)).equals("N"))
				{
					delQry		= new StringBuffer();

					delQry.append(" DELETE FROM  GroupRiskLimitRules 	");
					delQry.append("	WHERE 								");
					delQry.append("		groupRiskLimitId	= ?			");

					quries.add(delQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
			
					params.add((String)grpCtryCurrencyInfo.get(x+1));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					//Logger.log("Delete : "+ delQry.toString() +  "  \n  params : "  + params , "GroupRiskLimit.java", "RiskLimit", null, Logger.INFO);
				}
				else
				{
					delQry		= new StringBuffer();

					delQry.append(" DELETE FROM  GroupRiskLimitRules 	");
					delQry.append("	WHERE 								");
					delQry.append("		groupRiskLimitId	= (SELECT groupRiskLimitId FROM GroupRiskLimitRules WHERE groupRiskLimitId = ? AND recordStatus = 'U')			");
					delQry.append("	AND	recordStatus		= 'A'		");

					quries.add(delQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
			
					params.add((String)grpCtryCurrencyInfo.get(x+1));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					//Logger.log("Delete Unauthorised : "+ delQry.toString() +  "  \n  params : "  + params , "GroupRiskLimit.java", "RiskLimit", null, Logger.INFO);

					updQry		= new StringBuffer();

					updQry.append(" UPDATE  GroupRiskLimitRules SET		");
					updQry.append("		recordStatus		= 'A',		");
					updQry.append("		updatedBy			= ? ,		");
					updQry.append("		updatedDate			= GETDATE(),");
					updQry.append("		authorizedBy		= ? ,		");
					updQry.append("		authorizedDate		= GETDATE()	");
					updQry.append("	WHERE 								");
					updQry.append("		groupRiskLimitId	= ?			");
					updQry.append("	AND	recordStatus		= 'U'		");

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

					//Logger.log("update to A : "+ updQry.toString() +  "  \n  params : "  + params , "GroupRiskLimit.java", "RiskLimit", null, Logger.INFO);
				}				
			}	

			try 
			{
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)grpCtryCurrencyInfo.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in modifyGroupFee", "GroupRiskLimit.java", "RiskLimit", t, Logger.CRITICAL);
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyGroupFee", "GroupRiskLimit.java", "RiskLimit", t, Logger.CRITICAL);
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
	
	public ArrayList getGroupRiskLimitRules(ArrayList riskData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();		

		query.append(" SELECT									    ");
		query.append(" 		 a.groupRiskLimitId,				    ");
		query.append("       a.groupId,							    ");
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
		query.append("       a.updatedBy,						    ");
		query.append("       a.updatedDate,						    ");
		query.append("       a.authorizedBy,					    ");
		query.append("       a.authorizedDate,					    ");
		query.append("       b.roleName,						    ");
		query.append("       b.roleType 						    ");
		query.append(" FROM 									    ");
		query.append(" 		GroupRiskLimitRules a,					");
		query.append(" 		role_mst b							    ");
		query.append(" WHERE 									    ");
		query.append(" 		a.roleId = b.roleId 				    ");
	  //query.append(" AND	a.isActive			= 'Y'			    ");
		query.append(" AND	a.groupId			= ?				    ");
		query.append(" AND	a.sendCountryCode	= ?				    ");
		query.append(" AND	a.sendCurrencyCode	= ?				    ");
		query.append(" AND	a.sendModeCode		= ?				    ");
		query.append(" AND	a.programCode		= ?				    ");
		query.append(" AND	a.recvCountryCode	= ?					");
		query.append(" AND	a.recvCurrencyCode	= ?					");
		query.append(" ORDER BY a.groupRiskLimitId, a.recordStatus  ");

		params.add(riskData.get(0));
		paramTypes.add(0);
		params.add(riskData.get(1));
		paramTypes.add(0);
		params.add(riskData.get(2));
		paramTypes.add(0);
		params.add(riskData.get(3));
		paramTypes.add(0);
		params.add(riskData.get(4));
		paramTypes.add(0);
		params.add(riskData.get(5));
		paramTypes.add(0);
		params.add(riskData.get(6));
		paramTypes.add(0);

		try
		{
			Logger.log("getGroupDetails"+query + " \n params : " +params , "GroupRiskLimit.java", "RiskLimit", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)riskData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupCountryCurrencyList", "GroupRiskLimit.java", "RiskLimit", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public int modifyGroupRiskLimitRules(ArrayList grpCtryCurrencyInfo)
	{    
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer updQry		                     = new StringBuffer();
		StringBuffer insQry		                     = new StringBuffer();
		int insertResult		                     = -1;		

		try
		{
			for(int x=1; x < grpCtryCurrencyInfo.size(); x = x+18)
			{
				if(((String)grpCtryCurrencyInfo.get(x+2)).equals("A"))
				{
					insQry		= new StringBuffer();

					insQry.append(" INSERT INTO  GroupRiskLimitRules 	");
					insQry.append("			 (groupRiskLimitId, 		");
					insQry.append("		      groupId,					");
					insQry.append("		      recordStatus,				");
					insQry.append("		      sendCountryCode,			");
					insQry.append("		      sendCurrencyCode,			");
					insQry.append("		      recvCountryCode,			");
					insQry.append("		      recvCurrencyCode,			");
					insQry.append("		      sendModeCode,				");
					insQry.append("		      programCode,				");
					insQry.append("		      roleId,					");
					insQry.append("		      minTxnLimit,				");
					insQry.append("		      maxTxnLimit,				");
					insQry.append("		      txnAmtDailyLimit,			");
					insQry.append("		      dailyTxnNoLimit,			");
					insQry.append("		      txnAmtWeeklyLimit,		");
					insQry.append("		      weeklyTxnNoLimit,			");
					insQry.append("		      txnAmtMonthlyLimit,		");
					insQry.append("		      monthlyTxnNoLimit,		");
					insQry.append("		      txnAmtQuarterlyLimit,		");
					insQry.append("		      quarterlyTxnNoLimit,		");
					insQry.append("		      txnAmtHalfyearlyLimit,	");
					insQry.append("		      halfyearlyTxnNoLimit,		");
					insQry.append("		      txnAmtAnnualLimit,		");
					insQry.append("		      annualTxnNoLimit,			");
					insQry.append("		      isRiskLimitApplicable,	");
					insQry.append("		      updatedBy,				");
					insQry.append("		      updatedDate,				");
					insQry.append("		      authorizedBy,				");
					insQry.append("		      authorizedDate)			");
					insQry.append("		      (							");
					insQry.append("		SELECT 							");
					insQry.append("			  groupRiskLimitId, 		");
					insQry.append("		      groupId,					");
					insQry.append("		      'U',						");
					insQry.append("		      sendCountryCode,			");
					insQry.append("		      sendCurrencyCode,			");
					insQry.append("		      recvCountryCode,			");
					insQry.append("		      recvCurrencyCode,			");
					insQry.append("		      sendModeCode,				");
					insQry.append("		      programCode,				");
					insQry.append("		      roleId,					");
					insQry.append("		      ?,						");
					insQry.append("		      ?,						");
					insQry.append("		      ?,						");
					insQry.append("		      ?,						");
					insQry.append("		      ?,						");
					insQry.append("		      ?,						");
					insQry.append("		      ?,						");
					insQry.append("		      ?,						");
					insQry.append("		      ?,						");
					insQry.append("		      ?,						");
					insQry.append("		      ?,						");
					insQry.append("		      ?,						");
					insQry.append("		      ?,						");
					insQry.append("		      ?,						");
					insQry.append("		      ?,						");
					insQry.append("		      ?,						");
					insQry.append("		      GETDATE(),				");
					insQry.append("		      authorizedBy,				");
					insQry.append("		      authorizedDate			");
					insQry.append("		FROM							");
					insQry.append("			  GroupRiskLimitRules		");
					insQry.append("		WHERE							");		
			        insQry.append("		groupRiskLimitId	= ?	)		");

					quries.add(insQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					
					params.add((String)grpCtryCurrencyInfo.get(x+3));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+4));
					paramTypes.add(0);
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
					params.add((String)grpCtryCurrencyInfo.get(0));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+1));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					//Logger.log("modifyGroupRiskLimitRules : "+ insQry.toString() +  "  \n  params : "  + params , "RGGroupRisk.java", "GroupRisk", null, Logger.INFO);
				}
				else
				{
					updQry		= new StringBuffer();

					updQry.append(" UPDATE  GroupRiskLimitRules SET			");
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
					updQry.append("		updatedBy			     = ? ,		");
					updQry.append("		updatedDate			     = GETDATE() ");	
					updQry.append("	  WHERE 								");
					updQry.append("		groupRiskLimitId	     = ?		");
					updQry.append("	AND	recordStatus		     = 'U'		");

					quries.add(updQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					
					params.add((String)grpCtryCurrencyInfo.get(x+3));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+4));
					paramTypes.add(0);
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
					params.add((String)grpCtryCurrencyInfo.get(0));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+1));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					//Logger.log("modifyGroupRiskLimitRules : "+ updQry.toString() +  "  \n  params : "  + params , "RGGroupRisk.java", "GroupRisk", null, Logger.INFO);
				}
			}	

			try 
			{
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)grpCtryCurrencyInfo.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in modifyGroupRiskLimitRules", "GroupRiskLimit.java", "RiskLimit", t, Logger.CRITICAL);
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyGroupRiskLimitRules", "GroupRiskLimit.java", "RiskLimit", t, Logger.CRITICAL);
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
	
	public TransactionDataObj computeRiskLimit(TransactionDataObj txnObj) {
		
		txnObj = getRiskLimitRules(txnObj);
		
		if(isRiskLimitDefine)
		{
			transactionAmt = Double.parseDouble(txnObj.getTransactionAmount());
			
			//Logger.log("transactionAmt : "+transactionAmt, "GroupRiskLimit.java", "DoubleChangeLog", null, Logger.INFO);

			if(transactionAmt >= riskLmtMinTxnLimit && transactionAmt <= riskLmtMaxTxnLimit)
			{			
				isAmountInRange = true; //transaction amount is between min and max transaction limits defined by Risk Limit Rules
			}
			else 
			{
				isAmountInRange = false; //transaction amount is not between min and max transaction limits defined by Risk Limit Rules
				
				Logger.log("To Be deleted for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + "] isRiskLimitDefine : " + isRiskLimitDefine + "  transactionAmt : " + transactionAmt + " riskLmtMinTxnLimit : "  +riskLmtMinTxnLimit + "  riskLmtMaxTxnLimit :" + riskLmtMaxTxnLimit + " isAmountInRange : "+ isAmountInRange, "RGRiskLimitRules.java", "RiskLimitRules", null, Logger.WARNING);
				
				isRiskLimitCompatible = false;
				riskLimitErrCode = "RLERR1002";
				if(transactionAmt < riskLmtMinTxnLimit)
					riskLimitErrMsg = "Minimum amount to be transferred abroad should be "+ txnObj.getSendCurrencyCode() +" "+ formatter.format(Double.parseDouble(""+riskLmtMinTxnLimit));
				if(transactionAmt > riskLmtMaxTxnLimit)
					riskLimitErrMsg = "Maximum amount to be transferred abroad should be "+ txnObj.getSendCurrencyCode() + " " +  formatter.format(Double.parseDouble(""+riskLmtMaxTxnLimit));
				
				riskLimitErrParam.put("riskLmtMinTxnLimit", riskLmtMinTxnLimit);
				riskLimitErrParam.put("riskLmtMaxTxnLimit", riskLmtMaxTxnLimit);
			}

			if(isAmountInRange)
			{
				if(txnObj.getSendLoginId().equals("DUMMYLOGINID") && txnObj.getSendUserId().equals("DUMMYUSERID")) //For Quick transfer calculation
				{
					isSenderRiskLimitCompatible = true;			
				}
				else
				{
					getSenderLimitData(txnObj);

					checkSenderRiskLimits(txnObj);
				}

				if(isSenderRiskLimitCompatible)
				{
					isRiskLimitCompatible = true;					
				}

			}
		}
		else
		{
			isRiskLimitCompatible = false;
			riskLimitErrCode = "RLERR1001";
			riskLimitErrMsg = "Risk Limit Not Define.";
			Logger.log("Global / Customer Risk Limit not Define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + "]", "RGRiskLimitRules.java", "RiskLimitRules", null, Logger.WARNING);
		}
		
		txnObj.setRiskLimitCompatible(isRiskLimitCompatible);
	
		txnObj.setSenderRiskLimitCompatible(isSenderRiskLimitCompatible);
		txnObj.setAmountInRange(isAmountInRange);
		txnObj.setRiskLimitDefine(isRiskLimitDefine);

		if(!riskLimitErrCode.equals(""))
		{	
			txnObj.setTxnErrCode(riskLimitErrCode);
			txnObj.setTxnErrMsg(riskLimitErrMsg);
			txnObj.setTxnErrParam(riskLimitErrParam);
		}

		Logger.log((txnObj.isGlobalRiskLimitApplicable() ? "Global" : "Customer") + " Risk Limit Result for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getSendRoleType() + "]" + "\n"
			+ "Transaction Amount : " + txnObj.getSendCurrencyCode() + " " + txnObj.getTransactionAmount() + "\n"
			+ "Is Global Risk Limit Flag : " + txnObj.isGlobalRiskLimitApplicable() + "\n"
			+ "Is Risk Limit Applicable : " + isRiskLimitApplicable + "\n"
			+ "Is Risk Limit Compatible : " + txnObj.isRiskLimitCompatible() + "\n"
			+ "Is Sender Risk Limit Compatible : " + txnObj.isSenderRiskLimitCompatible() + "\n"
			+ "Is Txn amount in Range : " + txnObj.isAmountInRange() + "\n"
			+ "Is Risk Limit Define (Global / Customer) : " + txnObj.isRiskLimitDefine() + "\n"
			+ "Risk Limit Error Code : " + txnObj.getTxnErrCode() + "\n"
			+ "Risk Limit Error Message : " + txnObj.getTxnErrMsg() + "\n"
			+ "Risk Limit Error Param : " + txnObj.getTxnErrParam() + "\n"			
			, "RGRiskLimitRules.java", "RiskLimitRules", null, Logger.WARNING);

		return txnObj;
	}


	public TransactionDataObj getRiskLimitRules(TransactionDataObj txnObj) {
		
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
		isRiskLimitDefine 				= false;

		query.append(" SELECT							");  
		query.append("		groupCustRiskLimitId,		"); 
		query.append("		roleId,						"); 
		query.append("		minTxnLimit,				"); 
		query.append("		maxTxnLimit,				"); 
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
		query.append("		isRiskLimitApplicable,		"); 
		query.append("		allowResetFlag				"); 
		query.append(" FROM 							"); 
		query.append(" 		GroupCustomerRiskLimitRules	"); 
		query.append(" WHERE 							"); 
		query.append("		groupId				= ?		"); 
		query.append(" AND	loginId				= ?		");
		query.append(" AND	recordStatus		= 'A'	");
		query.append(" AND	sendCountryCode		= ?		");
		query.append(" AND	sendCurrencyCode	= ?		");
		query.append(" AND	recvCountryCode		= ?		");
		query.append(" AND	recvCurrencyCode	= ?		");
		query.append(" AND	sendModeCode		= ?		");
		query.append(" AND	programCode			= ?		");
		query.append(" AND	roleId				= ?		");
		query.append(" AND	isActive			= 'Y'	");
			
		params.add(txnObj.getSendGroupId());
		paramTypes.add(0);
		params.add(txnObj.getSendLoginId());
		paramTypes.add(0);
		params.add(txnObj.getSendCountryCode());
		paramTypes.add(0);
		params.add(txnObj.getSendCurrencyCode());
		paramTypes.add(0);
		params.add(txnObj.getRecvCountryCode());
		paramTypes.add(0);
		params.add(txnObj.getRecvCurrencyCode());
		paramTypes.add(0);
		params.add(txnObj.getSendModeCode());
		paramTypes.add(0);
		params.add(txnObj.getProgramCode());
		paramTypes.add(0);
		params.add(txnObj.getSendRoleId());
		paramTypes.add(0);

		try
		{			
			Logger.log("getRiskLimitRules GroupCustomerRiskLimitRules query : " + query +  "  \n params:  " + params, "RGRiskLimitRules.java", "RiskLimitRules", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,txnObj.getSendGroupId());
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRiskLimitRules GroupCustomerRiskLimitRules", "RGRiskLimitRules.java", "RiskLimitRules", t, Logger.CRITICAL);
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}

		if(result == null || result.size() == 0)
		{
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			query 		= new StringBuffer();
			result 		= new ArrayList();	

			query.append(" SELECT							");  
			query.append("		groupRiskLimitId,			"); 
			query.append("		roleId,						"); 
			query.append("		minTxnLimit,				"); 
			query.append("		maxTxnLimit,				"); 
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
			query.append("		isRiskLimitApplicable,		"); 
			query.append("		'Y'							"); 
			query.append(" FROM 							"); 
			query.append(" 		GroupRiskLimitRules			"); 
			query.append(" WHERE 							"); 
			query.append("		groupId				= ?		"); 
			query.append(" AND	recordStatus		= 'A'	");
			query.append(" AND	sendCountryCode		= ?		");
			query.append(" AND	sendCurrencyCode	= ?		");
			query.append(" AND	recvCountryCode		= ?		");
			query.append(" AND	recvCurrencyCode	= ?		");
			query.append(" AND	sendModeCode		= ?		");
			query.append(" AND	programCode			= ?		");
			query.append(" AND	roleId				= ?		");
				
			params.add(txnObj.getSendGroupId());
			paramTypes.add(0);
			params.add(txnObj.getSendCountryCode());
			paramTypes.add(0);
			params.add(txnObj.getSendCurrencyCode());
			paramTypes.add(0);
			params.add(txnObj.getRecvCountryCode());
			paramTypes.add(0);
			params.add(txnObj.getRecvCurrencyCode());
			paramTypes.add(0);
			params.add(txnObj.getSendModeCode());
			paramTypes.add(0);
			params.add(txnObj.getProgramCode());
			paramTypes.add(0);
			params.add(txnObj.getSendRoleId());
			paramTypes.add(0);

			try
			{
				Logger.log("getRiskLimitRules GroupRiskLimitRules query : " + query +  "  \n params:  " + params, "RGRiskLimitRules.java", "RiskLimitRules", null, Logger.INFO);
				result = repository.getRepositoryItems(query, params, paramTypes,txnObj.getSendGroupId());

				//Set Global Risk Limit Applicable
				txnObj.setGlobalRiskLimitApplicable(true);				
			}
			catch(Throwable t)
			{
				Logger.log("Error in getRiskLimitRules GroupRiskLimitRules", "RGRiskLimitRules.java", "RiskLimitRules", t, Logger.CRITICAL);
			}
			finally
			{
				params     	= null;
				paramTypes 	= null;
				query 		= null;
			}
		}
		else
		{
			txnObj.setGlobalRiskLimitApplicable(false);
			//Set Customer Risk Limit Applicable 
		}


		if(result != null && result.size() > 0)
		{
			Logger.log((txnObj.isGlobalRiskLimitApplicable() ? "Global" : "Customer") + " Risk Limit define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + "]", "RGRiskLimitRules.java", "RiskLimitRules", null, Logger.WARNING);
			
			String [] temp	= (String [])result.get(0);
			isRiskLimitDefine = true;			
			
			if((txnObj.getSendRoleType()).equals("SEND"))
			{
				riskLmtMinTxnLimit				= Double.parseDouble(temp[2]);
				riskLmtMaxTxnLimit				= Double.parseDouble(temp[3]);
				//Logger.log("riskLmtMinTxnLimit : "+riskLmtMinTxnLimit, "GroupRiskLimit.java", "DoubleChangeLog", null, Logger.INFO);
				//Logger.log("riskLmtMaxTxnLimit : "+riskLmtMaxTxnLimit, "GroupRiskLimit.java", "DoubleChangeLog", null, Logger.INFO);
				
				riskLmtTxnAmtDailyLimit			= Double.parseDouble(temp[4]);
				//Logger.log("riskLmtTxnAmtDailyLimit : "+riskLmtTxnAmtDailyLimit, "GroupRiskLimit.java", "DoubleChangeLog", null, Logger.INFO);
				riskLmtDailyTxnNoLimit			= Integer.parseInt(temp[5]);

				riskLmtTxnAmtWeeklyLimit		= Double.parseDouble(temp[6]);
				//Logger.log("riskLmtTxnAmtWeeklyLimit : "+riskLmtTxnAmtWeeklyLimit, "GroupRiskLimit.java", "DoubleChangeLog", null, Logger.INFO);
				riskLmtWeeklyTxnNoLimit			= Integer.parseInt(temp[7]);
				
				riskLmtTxnAmtMonthlyLimit		= Double.parseDouble(temp[8]);
				//Logger.log("riskLmtTxnAmtMonthlyLimit : "+riskLmtTxnAmtMonthlyLimit, "GroupRiskLimit.java", "DoubleChangeLog", null, Logger.INFO);
				riskLmtMonthlyTxnNoLimit		= Integer.parseInt(temp[9]);
				
				riskLmtTxnAmtQuarterlyLimit		= Double.parseDouble(temp[10]);
				//Logger.log("riskLmtTxnAmtQuarterlyLimit : "+riskLmtTxnAmtQuarterlyLimit, "GroupRiskLimit.java", "DoubleChangeLog", null, Logger.INFO);
				riskLmtQuarterlyTxnNoLimit		= Integer.parseInt(temp[11]);
				
				riskLmtTxnAmtHalfyearlyLimit	= Double.parseDouble(temp[12]);
				//Logger.log("riskLmtTxnAmtHalfyearlyLimit : "+riskLmtTxnAmtHalfyearlyLimit, "GroupRiskLimit.java", "DoubleChangeLog", null, Logger.INFO);
				riskLmtHalfyearlyTxnNoLimit		= Integer.parseInt(temp[13]);
				
				riskLmtTxnAmtAnnualLimit		= Double.parseDouble(temp[14]);
				//Logger.log("riskLmtTxnAmtAnnualLimit : "+riskLmtTxnAmtAnnualLimit, "GroupRiskLimit.java", "DoubleChangeLog", null, Logger.INFO);
				riskLmtAnnualTxnNoLimit			= Integer.parseInt(temp[15]);
				
				isRiskLimitApplicable			= temp[16];
				
				//txnObj.setAllowResetFlag(temp[17]);
			}
			else if((txnObj.getSendRoleType()).equals("RECV"))
			{
				//Set Receiver Side Compliance
			}
		}
		else
		{
			Logger.log("No Global / Customer Risk Limit define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + "]", "RGRiskLimitRules.java", "RiskLimitRules", null, Logger.WARNING);
		}

		return txnObj;
	}

	/**
	 * This method is used to get Sender Limit data, it queries SenderTransactionDetails
	 * If its a first time sender or if his records does not exist
	 * in database for a particular country, currency etc... parameters
	 * then it creates a new record for sender with default 0 values.
	 */
	public void getSenderLimitData(TransactionDataObj txnObj) {

		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	

		query.append(" SELECT							");  
		query.append("		roleId,						"); 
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
		query.append(" AND	roleId				= ?		");
			
		params.add(txnObj.getSendGroupId());
		paramTypes.add(0);
		params.add(txnObj.getSendLoginId());
		paramTypes.add(0);
		params.add(txnObj.getSendCountryCode());
		paramTypes.add(0);
		params.add(txnObj.getSendCurrencyCode());
		paramTypes.add(0);
		params.add(txnObj.getRecvCountryCode());
		paramTypes.add(0);
		params.add(txnObj.getRecvCurrencyCode());
		paramTypes.add(0);
		params.add(txnObj.getSendRoleId());
		paramTypes.add(0);

		try
		{			
			Logger.log("getSenderLimitData SenderTransactionDetails query : " + query +  "  \n params:  " + params, "RGRiskLimitRules.java", "RiskLimitRules", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,txnObj.getSendGroupId());
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRiskLimitRules GroupCustomerRiskLimitRules", "RGRiskLimitRules.java", "RiskLimitRules", t, Logger.CRITICAL);
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}

		if(result == null || result.size() == 0)
		{
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			query 		= new StringBuffer();
			int intResult = -1;	

			query.append(" INSERT INTO SenderTransactionDetails	");  
			query.append("		(groupId,					"); 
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
			query.append("		pendingTxns)				"); 
			query.append(" VALUES (							"); 
			query.append(" 		? ,	 "); 
			query.append(" 		? ,	 "); 
			query.append(" 		? ,	 "); 
			query.append(" 		? ,	 "); 
			query.append(" 		? ,	 "); 
			query.append(" 		? ,	 "); 
			query.append(" 		? ,	 "); 
			query.append(" 		? ,	 "); 
			query.append(" 		0 ,	 "); 
			query.append(" 		0 ,	 "); 
			query.append(" 		0 ,	 "); 
			query.append(" 		0 ,	 "); 
			query.append(" 		0 ,	 "); 
			query.append(" 		0 ,	 "); 
			query.append(" 		0 ,	 "); 
			query.append(" 		0 ,	 "); 
			query.append(" 		0 ,	 "); 
			query.append(" 		0 ,	 "); 
			query.append(" 		0 ,	 "); 
			query.append(" 		0 ,	 "); 
			query.append(" 		0 ,	 "); 
			query.append(" 		0 )	 "); 

			params.add(txnObj.getSendGroupId().toUpperCase());
			paramTypes.add(0);
			params.add(txnObj.getSendUserId());
			paramTypes.add(0);
			params.add(txnObj.getSendLoginId().toUpperCase());
			paramTypes.add(0);
			params.add(txnObj.getSendRoleId());
			paramTypes.add(0);
			params.add(txnObj.getSendCountryCode());
			paramTypes.add(0);
			params.add(txnObj.getSendCurrencyCode());
			paramTypes.add(0);
			params.add(txnObj.getRecvCountryCode());
			paramTypes.add(0);
			params.add(txnObj.getRecvCurrencyCode());
			paramTypes.add(0);			

			try
			{
				Logger.log("getSenderLimitData SenderTransactionDetails query : " + query +  "  \n params:  " + params, "RGRiskLimitRules.java", "RiskLimitRules", null, Logger.INFO);
				intResult = repository.executeQuery(query, params, paramTypes,txnObj.getSendGroupId().toUpperCase());
				
				sendTxnAmtDailyLimit		= 0.0;
				sendDailyTxnNoLimit			= 0;
				sendTxnAmtWeeklyLimit		= 0.0;
				sendWeeklyTxnNoLimit		= 0;
				sendTxnAmtMonthlyLimit		= 0.0;
				sendMonthlyTxnNoLimit		= 0;
				sendTxnAmtQuarterlyLimit	= 0.0;
				sendQuarterlyTxnNoLimit		= 0;
				sendTxnAmtHalfYearlyLimit	= 0.0;
				sendHalfYearlyTxnNoLimit	= 0;
				sendTxnAmtAnnualLimit		= 0.0;
				sendAnnualTxnNoLimit		= 0;
				sendPendingAmt				= 0.0;
				sendPendingTxns				= 0;				
			}
			catch(Throwable t)
			{
				Logger.log("Error in getRiskLimitRules GroupRiskLimitRules", "RGRiskLimitRules.java", "RiskLimitRules", t, Logger.CRITICAL);
			}
			finally
			{
				params     = null;
				paramTypes = null;
				query = null;
			}
		}
		else
		{
			String [] temp				= (String [])result.get(0);
			
			sendTxnAmtDailyLimit		= Double.parseDouble(temp[1]);
			//Logger.log("sendTxnAmtDailyLimit : "+sendTxnAmtDailyLimit, "GroupRiskLimit.java", "DoubleChangeLog", null, Logger.INFO);
			sendDailyTxnNoLimit			= Integer.parseInt(temp[2]);
			sendTxnAmtWeeklyLimit		= Double.parseDouble(temp[3]);
			//Logger.log("sendTxnAmtWeeklyLimit : "+sendTxnAmtWeeklyLimit, "GroupRiskLimit.java", "DoubleChangeLog", null, Logger.INFO);
			sendWeeklyTxnNoLimit		= Integer.parseInt(temp[4]);
			sendTxnAmtMonthlyLimit		= Double.parseDouble(temp[5]);
			//Logger.log("sendTxnAmtMonthlyLimit : "+sendTxnAmtMonthlyLimit, "GroupRiskLimit.java", "DoubleChangeLog", null, Logger.INFO);
			sendMonthlyTxnNoLimit		= Integer.parseInt(temp[6]);
			sendTxnAmtQuarterlyLimit	= Double.parseDouble(temp[7]);
			//Logger.log("sendTxnAmtQuarterlyLimit : "+sendTxnAmtQuarterlyLimit, "GroupRiskLimit.java", "DoubleChangeLog", null, Logger.INFO);
			sendQuarterlyTxnNoLimit		= Integer.parseInt(temp[8]);
			sendTxnAmtHalfYearlyLimit	= Double.parseDouble(temp[9]);
			//Logger.log("sendTxnAmtHalfYearlyLimit : "+sendTxnAmtHalfYearlyLimit, "GroupRiskLimit.java", "DoubleChangeLog", null, Logger.INFO);
			sendHalfYearlyTxnNoLimit	= Integer.parseInt(temp[10]);
			sendTxnAmtAnnualLimit		= Double.parseDouble(temp[11]);
			//Logger.log("sendTxnAmtAnnualLimit : "+sendTxnAmtAnnualLimit, "GroupRiskLimit.java", "DoubleChangeLog", null, Logger.INFO);
			sendAnnualTxnNoLimit		= Integer.parseInt(temp[12]);
			sendPendingAmt				= Double.parseDouble(temp[13]);
			//Logger.log("sendPendingAmt : "+sendPendingAmt, "GroupRiskLimit.java", "DoubleChangeLog", null, Logger.INFO);
			sendPendingTxns				= Integer.parseInt(temp[14]);			
		}
	}

	private void checkSenderRiskLimits(TransactionDataObj txnObj) {
		
		Double balance = 0.0;

		if (isRiskLimitApplicable.equals("Y")) 
		{ 
			//Daily Amount Risk Limit Check
			if (riskLmtTxnAmtDailyLimit < (sendTxnAmtDailyLimit + sendPendingAmt + transactionAmt)) 
			{
				balance = riskLmtTxnAmtDailyLimit - (sendTxnAmtDailyLimit + sendPendingAmt);
				//Logger.log("balance : "+balance, "GroupRiskLimit.java", "DoubleChangeLog", null, Logger.INFO);
				
				if(balance > 0.0)
				{
					isRiskLimitCompatible = false;
					riskLimitErrCode = "RLERR1101";
					riskLimitErrMsg = "Based on our risk limits,you can transact upto "+ txnObj.getSendCurrencyCode() +" "+ formatter.format(Double.parseDouble(""+balance)) +" today.";
					riskLimitErrParam.put("balance", balance);					
				}
				else
				{
					isRiskLimitCompatible = false;
					riskLimitErrCode = "RLERR1102";
					riskLimitErrMsg = "You have exceeded the transaction limit for the day.";					
				}

				isSenderRiskLimitCompatible = false;

			}
			//Weekly Amount Risk Limit Check
			else if(riskLmtTxnAmtWeeklyLimit < (sendTxnAmtWeeklyLimit + sendPendingAmt + transactionAmt))
			{
				balance = riskLmtTxnAmtWeeklyLimit - (sendTxnAmtWeeklyLimit + sendPendingAmt);
				//Logger.log("balance : "+balance, "GroupRiskLimit.java", "DoubleChangeLog", null, Logger.INFO);
				
				if(balance > 0.0)
				{
					isRiskLimitCompatible = false;
					riskLimitErrCode = "RLERR1103";
					riskLimitErrMsg = "Based on our risk limits,you can transact upto "+ txnObj.getSendCurrencyCode() +" "+ formatter.format(Double.parseDouble(""+balance)) +" this week.";
					riskLimitErrParam.put("balance", balance);					
				}
				else
				{
					isRiskLimitCompatible = false;
					riskLimitErrCode = "RLERR1104";
					riskLimitErrMsg = "You have exceeded the transaction limit for this week.";					
				}

				isSenderRiskLimitCompatible = false;
			}
			//Monthly Amount Risk Limit Check
			else if(riskLmtTxnAmtMonthlyLimit < (sendTxnAmtMonthlyLimit + sendPendingAmt + transactionAmt))
			{
				balance = riskLmtTxnAmtMonthlyLimit - (sendTxnAmtMonthlyLimit + sendPendingAmt);
				//Logger.log("balance : "+balance, "GroupRiskLimit.java", "DoubleChangeLog", null, Logger.INFO);
				
				if(balance > 0.0)
				{
					isRiskLimitCompatible = false;
					riskLimitErrCode = "RLERR1105";
					riskLimitErrMsg = "Based on our risk limits,you can transact upto "+ txnObj.getSendCurrencyCode() +" "+ formatter.format(Double.parseDouble(""+balance)) +" this month.";
					riskLimitErrParam.put("balance", balance);					
				}
				else
				{
					isRiskLimitCompatible = false;
					riskLimitErrCode = "RLERR1106";
					riskLimitErrMsg = "You have exceeded the transaction limit for this month.";					
				}

				isSenderRiskLimitCompatible = false;
			}
			//Quarterly Amount Risk Limit Check
			else if(riskLmtTxnAmtQuarterlyLimit < (sendTxnAmtQuarterlyLimit + sendPendingAmt + transactionAmt))
			{
				balance = riskLmtTxnAmtQuarterlyLimit - (sendTxnAmtQuarterlyLimit + sendPendingAmt);
				
				//Logger.log("balance : "+balance, "GroupRiskLimit.java", "DoubleChangeLog", null, Logger.INFO);
				if(balance > 0.0)
				{
					isRiskLimitCompatible = false;
					riskLimitErrCode = "RLERR1107";
					riskLimitErrMsg = "Based on our risk limits,you can transact upto "+ txnObj.getSendCurrencyCode() +" "+ formatter.format(Double.parseDouble(""+balance)) +" this quarter.";
					riskLimitErrParam.put("balance", balance);					
				}
				else
				{
					isRiskLimitCompatible = false;
					riskLimitErrCode = "RLERR1108";
					riskLimitErrMsg = "You have exceeded the transaction limit for this quarter.";					
				}

				isSenderRiskLimitCompatible = false;
			}
			//Half Yearly Amount Risk Limit Check
			else if(riskLmtTxnAmtHalfyearlyLimit < (sendTxnAmtHalfYearlyLimit + sendPendingAmt + transactionAmt))
			{
				balance = riskLmtTxnAmtHalfyearlyLimit - (sendTxnAmtHalfYearlyLimit + sendPendingAmt);
				//Logger.log("balance : "+balance, "GroupRiskLimit.java", "DoubleChangeLog", null, Logger.INFO);
				
				if(balance > 0.0)
				{
					isRiskLimitCompatible = false;
					riskLimitErrCode = "RLERR1109";
					riskLimitErrMsg = "Based on our risk limits,you can transact upto "+ txnObj.getSendCurrencyCode() +" "+ formatter.format(Double.parseDouble(""+balance)) +" this half of the year.";
					riskLimitErrParam.put("balance", balance);					
				}
				else
				{
					isRiskLimitCompatible = false;
					riskLimitErrCode = "RLERR1110";
					riskLimitErrMsg = "You have exceeded the transaction limit for this half of the year.";					
				}

				isSenderRiskLimitCompatible = false;
			}
			//Yearly Amount Risk Limit Check
			else if(riskLmtTxnAmtAnnualLimit < (sendTxnAmtAnnualLimit + sendPendingAmt + transactionAmt))
			{
				balance = riskLmtTxnAmtAnnualLimit - (sendTxnAmtAnnualLimit + sendPendingAmt);
				//Logger.log("balance : "+balance, "GroupRiskLimit.java", "DoubleChangeLog", null, Logger.INFO);
				
				if(balance > 0.0)
				{
					isRiskLimitCompatible = false;
					riskLimitErrCode = "RLERR1111";
					riskLimitErrMsg = "Based on our risk limits,you can transact upto "+ txnObj.getSendCurrencyCode() +" "+ formatter.format(Double.parseDouble(""+balance)) +" this year.";
					riskLimitErrParam.put("balance", balance);					
				}
				else
				{
					isRiskLimitCompatible = false;
					riskLimitErrCode = "RLERR1112";
					riskLimitErrMsg = "You have exceeded the transaction limit for this year.";					
				}

				isSenderRiskLimitCompatible = false;
			}		
			//No of Transaction Limit Check
			//Daily No of Transaction Limit Check
			else if (riskLmtDailyTxnNoLimit <= sendDailyTxnNoLimit + sendPendingTxns)
			{
				isRiskLimitCompatible = false;
				riskLimitErrCode = "RLERR1201";
				riskLimitErrMsg = "You have exceeded the limit on the number of transactions for the day.";
				isSenderRiskLimitCompatible = false;
			}
			//Weekly No of Transaction Limit Check
			else if (riskLmtWeeklyTxnNoLimit <= sendWeeklyTxnNoLimit + sendPendingTxns)
			{
				isRiskLimitCompatible = false;
				riskLimitErrCode = "RLERR1202";
				riskLimitErrMsg = "You have exceeded the limit on the number of transactions for the week.";
				isSenderRiskLimitCompatible = false;
			}
			//Monthly No of Transaction Limit Check
			else if (riskLmtMonthlyTxnNoLimit <= sendMonthlyTxnNoLimit + sendPendingTxns)
			{
				isRiskLimitCompatible = false;
				riskLimitErrCode = "RLERR1203";
				riskLimitErrMsg = "You have exceeded the limit on the number of transactions for this month.";
				isSenderRiskLimitCompatible = false;
			}
			//Quarterly No of Transaction Limit Check
			else if (riskLmtQuarterlyTxnNoLimit <= sendQuarterlyTxnNoLimit + sendPendingTxns)
			{
				isRiskLimitCompatible = false;
				riskLimitErrCode = "RLERR1204";
				riskLimitErrMsg = "You have exceeded the limit on the number of transactions for the quarter.";
				isSenderRiskLimitCompatible = false;
			}
			//Half Yearly No of Transaction Limit Check
			else if (riskLmtHalfyearlyTxnNoLimit <= sendHalfYearlyTxnNoLimit + sendPendingTxns) 
			{
				isRiskLimitCompatible = false;
				riskLimitErrCode = "RLERR1205";
				riskLimitErrMsg = "You have exceeded the limit on the number of transactions for this half of the year.";
				isSenderRiskLimitCompatible = false;
			}
			//Yearly No of Transaction Limit Check
			else if (riskLmtAnnualTxnNoLimit <= sendAnnualTxnNoLimit + sendPendingTxns)
			{
				isRiskLimitCompatible = false;
				riskLimitErrCode = "RLERR1206";
				riskLimitErrMsg = "You have exceeded the limit on the number of transactions for the year.";
				isSenderRiskLimitCompatible = false;
			}
			else
			{				
				isSenderRiskLimitCompatible = true;
				Logger.log((txnObj.isGlobalRiskLimitApplicable() ? "Global" : "Customer") + " Sender Risk Limit Compatible for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + "]", "RGRiskLimitRules.java", "RiskLimitRules", null, Logger.WARNING);
			}
		}
		else
		{
			isSenderRiskLimitCompatible = true;
			Logger.log((txnObj.isGlobalRiskLimitApplicable() ? "Global" : "Customer") + " Risk Limit not applicable for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + "]", "RGRiskLimitRules.java", "RiskLimitRules", null, Logger.WARNING);
		}		
	}

}
