/*
 * @(#)GroupCurrencyRate.java	24-April-2012
 *
 * Copyright 2012 Avenues. All Rights Reserved.
 * 
 * This software is the proprietary information of Avenues.
 * Use is subject to license terms.
 * 
 */
package com.api.remitGuru.component.domain;

import java.io.Serializable;
import java.math.BigDecimal;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;

import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGSequence;
import com.api.remitGuru.component.util.TransactionDataObj;
import com.api.remitGuru.component.util.dao.SQLRepository;

/**
*  Class Name:			GroupCurrencyRate

*  Class Description:	This class use to manage GroupCurrencyRate details.

*  Methods List:         
 
    public int addGroupCurrencyRate(ArrayList groupCurrencyRateInfo);
	
	public ArrayList getCheckerGroupCurrencyRate(ArrayList currencyData);
	
	public int modifyCurrencyRateChecker(ArrayList grpCtryCurrencyInfo);
	
	public ArrayList getGroupCurrencyRate(ArrayList currencyData);
	
	public int modifyGroupCurrencyRateMaker(ArrayList grpCtryCurrencyInfo);
	
	public TransactionDataObj computeCurrencyRate(TransactionDataObj txnObj);
	
	public TransactionDataObj getGroupConversionRate(TransactionDataObj txnObj);
	
	public ArrayList getGroupConversionRate(String sendGroupId, String sendCountryCode, String sendCurrencyCode, String recvCountryCode, String recvCurrencyCode, String sendModeCode, String sendAmount, String sendRoleId);
	
	public ArrayList getBulkCurrencyRate(String groupId);
	
	public int groupCurrencyBulkModifyMaker(ArrayList bulkData);

	public ArrayList getExchangeRateData(String groupId,String userId,String loginId,String roleId);

	public int exchangeRateStatusUpdate(String groupId,String userId,String loginId,ArrayList ExchangeRateInfo);

	public ArrayList getExchangeRateDataForReport(ArrayList exchangeRateInfoList);

	public ArrayList<String []> getExchangeRate(String groupId,String sendModeCode,String programCode)

	public ArrayList getExchangeRate(String sendGroupId, String sendCountryCode, String sendCurrencyCode, String recvCountryCode, String recvCurrencyCode, String sendModeCode, String programCode, String minMax, String sendRoleId);
	
	public ArrayList getCurrencyRateSlabDetails(ArrayList inputData);
	
	public ArrayList getGroupActiveSlabDetails(String groupId);

	public int addExchangeRate(ArrayList exRateList);

	public ArrayList getLatestExRateList(ArrayList exRateList);

*  Method Description:	

*  List of JSPs associated with this class:	 secure/admin/addGroupCurrencyRateAction.jsp

*  Version:				1.00, 24-April-2012

*  Author:				Avenues
*/


public class GroupCurrencyRate implements Serializable{
	
	// CRERR1001 = "Currency Rate Not Define."
	private String currRateErrCode = "";  //Currency Rate Error Code starts from 1001 eg : CRERR1001
	private String currRateErrMsg = "";
	private HashMap currRateErrParam = new HashMap();

	/**
	 * Stores amount user wishes to transact
	 */
	double netTransactionAmt			= 0.0;
	double netConversionRate			= 0.0;
	double destinationAmt				= 0.0;

	double conversionRate				= 0.0;		
	double groupTxnSpread				= 0.0;
	String isGroupSpreadApplicable		= null;
	double rgTxnSpread					= 0.0;
	String isRGSpreadApplicable			= null;	
	double totalSpread					= 0.0;
	String flatPercFlag					= null;
	double groupConvSpread				= 0.0;	
	String isGroupConvSpreadApplicable	= null;
	double rgConvSpread					= 0.0;
	String isRGConvSpreadApplicable		= null;
	double totalConvSpread				= 0.0;

	double merchTxnSpread				= 0.0;	
	String isMearchSpreadApplicable		= "N";

	String outwardFlag					= "N";
	
	String lowerLimt = "",  compoundType = "", defaultFeeTaxFlat = "", feeTax = "", feeTaxFlatPercFlag =  "",  eduCessTax  = "",  eduCessFlatPercFlag  = "",
			highEduCessTax   = "", highEduCessFlatPercFlag =  "",  maxFeeTaxAllowed = "", maxFeeTaxAllowedApplicable = "";
	
	double feeTaxD = 0.0d, eduCessD = 0.0d, higherEduCessD = 0.0d,  defaultFeeTaxFlatD = 0.0d, payAmtMinusLowerLimitD = 0.0d, maxfeeTaxAllowedD = 0.0d, lowerLimtD = 0.0d;
	double feeTaxAmtD = 0.0d, eduCessAmtD = 0.0d, higherEduCessAmtD = 0.0d, payAmountBeforeTaxD = 0.0d, payAmountD = 0.0d, payAmount= 0.0d;
	
	double maxFeeTaxAllowedD = 0.0d, computedFeeTaxD = 0.0d;
	String feeTaxAmt   = "", eduCessTaxAmt =  "", highEduCessTaxAmt = "", totalEduCess = "", strFeeTax = "";
	
	/**
	 * This represents a referance of DataAccessLayer class.
	 */

	SQLRepository repository;
	
	/**
	 *	Default no parameter constructor
	 */

	public GroupCurrencyRate(){

		repository = new SQLRepository();
	}
	
	public int addGroupCurrencyRate(ArrayList groupCurrencyRateInfo)
	{  
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;
		
		try
		{
			RGSequence rgSeq = new RGSequence();
			String currRateId = rgSeq.getNextCurrRateId((String)groupCurrencyRateInfo.get(1));
			rgSeq = null;

			insQry.append(" INSERT INTO GroupCurrencyRate (				            ");
			insQry.append("		currRateId,									        ");	   
			insQry.append("		groupId,								            ");	    
			insQry.append("		recordStatus,									    ");	    
			insQry.append("		sendCountryCode,								    ");	    
			insQry.append("		sendCurrencyCode,							        ");	    
			insQry.append("		recvCountryCode,							        ");	    
			insQry.append("		recvCurrencyCode,							        ");	    
			insQry.append("		sendModeCode,									    ");	    
			insQry.append("		programCode,									    ");	    
			insQry.append("		roleId,									            ");	    
			insQry.append("		rangeFrom,					                        ");     
			insQry.append("		rangeTo,						                    ");	   
			insQry.append("		conversionRate,				                        ");	   
			insQry.append("		groupTxnSpread,										");	   
			insQry.append("		isGroupSpreadApplicable,							");	   
			insQry.append("		rgTxnSpread,										");	   
			insQry.append("		isRGSpreadApplicable,								");	   
			insQry.append("		totalspread,										");	  
			insQry.append("		flatPercFlag,										");	   
			insQry.append("		groupConvSpread,									");	   
			insQry.append("		isGroupConvSpreadApplicable,						");	   
			insQry.append("		rgConvSpread,										");	   
			insQry.append("		isRGConvSpreadApplicable,							");	   
			insQry.append("		totalConvSpread,									");	   
			insQry.append("		isActive,											");	
			insQry.append("		updatedBy,											");	        
			insQry.append("		updatedDate,										");
			insQry.append("		outwardFlag)										");
			insQry.append("	     VALUES ( ?, ?, 'U' , ?, ?,	?, ?, ?, ?,	?,			");
			insQry.append("		?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, GETDATE(),?)");
									

			params.add(currRateId);
			paramTypes.add(0);
			params.add((String)groupCurrencyRateInfo.get(1));
			paramTypes.add(0);
			params.add((String)groupCurrencyRateInfo.get(2));
			paramTypes.add(0);
			params.add((String)groupCurrencyRateInfo.get(3));
			paramTypes.add(0);
			params.add((String)groupCurrencyRateInfo.get(6));
			paramTypes.add(0);
			params.add((String)groupCurrencyRateInfo.get(7));
			paramTypes.add(0);
			params.add((String)groupCurrencyRateInfo.get(4));
			paramTypes.add(0);
			params.add((String)groupCurrencyRateInfo.get(5));
			paramTypes.add(0);
			params.add((String)groupCurrencyRateInfo.get(9));
			paramTypes.add(0);
			params.add((String)groupCurrencyRateInfo.get(11));
			paramTypes.add(0);
			params.add((String)groupCurrencyRateInfo.get(12));
			paramTypes.add(0);
			params.add((String)groupCurrencyRateInfo.get(13));
			paramTypes.add(0);
			params.add((String)groupCurrencyRateInfo.get(14));
			paramTypes.add(0);
			params.add((String)groupCurrencyRateInfo.get(15));
			paramTypes.add(0);
			params.add((String)groupCurrencyRateInfo.get(16));
			paramTypes.add(0);
			params.add((String)groupCurrencyRateInfo.get(17));
			paramTypes.add(0);
			params.add((String)groupCurrencyRateInfo.get(18));
			paramTypes.add(0);
			params.add((String)groupCurrencyRateInfo.get(19));
			paramTypes.add(0);
			params.add((String)groupCurrencyRateInfo.get(20));
			paramTypes.add(0);
			params.add((String)groupCurrencyRateInfo.get(21));
			paramTypes.add(0);
			params.add((String)groupCurrencyRateInfo.get(22));
			paramTypes.add(0);
			params.add((String)groupCurrencyRateInfo.get(23));
			paramTypes.add(0);
			params.add((String)groupCurrencyRateInfo.get(24));
			paramTypes.add(0);
			params.add("Y");
			paramTypes.add(0);
			params.add((String)groupCurrencyRateInfo.get(0));
			paramTypes.add(0);
			params.add((String)groupCurrencyRateInfo.get(25));
			paramTypes.add(0);

			
			//Logger.log("addGroupCurrencyRate()   insQry : " + insQry + "  \n params :"  + params, "GroupCurrencyRate.java", "CurrencyRate", null, Logger.CRITICAL);

			try 
			{				
				insertResult = repository.executeQuery(insQry, params, paramTypes, (String)groupCurrencyRateInfo.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in addGroupCurrencyRate()", "GroupCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL);
				insertResult = -1;
			}		
		}
		catch(Throwable t)
		{
			Logger.log("Error in addGroupCurrencyRate()", "GroupCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL);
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
	
	
	
	public ArrayList getCheckerGroupCurrencyRate(ArrayList currencyData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		

		query.append(" SELECT									");
		query.append(" 		 a.currRateId,						");
		query.append("       a.groupId,							");
		query.append("       a.recordStatus,					");
		query.append("       a.sendCountryCode,					");
		query.append("       a.sendCurrencyCode,				");
		query.append("       a.recvCountryCode,					");
		query.append("       a.recvCurrencyCode,				");
		query.append("       a.sendModeCode,					");
		query.append("       a.programCode,					    ");
		query.append("       a.roleId,							");
		query.append("       a.rangeFrom,						");
		query.append("       a.rangeTo,							");
		query.append("       a.conversionRate,					");
		query.append("       a.groupTxnSpread,					");
		query.append("       a.isGroupSpreadApplicable,			");
		query.append("       a.rgTxnSpread,						");
		query.append("       a.isRGSpreadApplicable,			");
		query.append("       a.totalspread,						");
		query.append("       a.flatPercFlag,					");
		query.append("       a.groupConvSpread,					");
		query.append("       a.isGroupConvSpreadApplicable,		");
		query.append("       a.rgConvSpread,					");
		query.append("       a.isRGConvSpreadApplicable,		");
		query.append("       a.totalConvSpread,					");	
		query.append("       a.updatedBy,						");
		query.append("       a.updatedDate,						");
		query.append("       a.authorizedBy,					");
		query.append("       a.authorizedDate,					");
		query.append("       b.roleName,						");
		query.append("       b.roleType, 						");
		query.append("       a.isActive	,						");
		query.append("       a.outwardFlag						");
		query.append(" FROM 									");
		query.append(" 		GroupCurrencyRate a,				");
		query.append(" 		role_mst b							");
		query.append(" WHERE 									");
		query.append(" 		a.roleId = b.roleId 				");
		//query.append(" AND	a.recordStatus		= 'U'		");
		query.append(" AND	a.groupId			= ?				");
		query.append(" AND	a.sendCountryCode	= ?				");
		query.append(" AND	a.sendCurrencyCode	= ?				");
		query.append(" AND	a.sendModeCode		= ?				");
		query.append(" AND	a.programCode		= ?				");
		query.append(" AND	a.recvCountryCode	= ?				");
		query.append(" AND	a.recvCurrencyCode	= ?				");
		
		params.add(currencyData.get(0));
		paramTypes.add(0);
		params.add(currencyData.get(1));
		paramTypes.add(0);
		params.add(currencyData.get(2));
		paramTypes.add(0);
		params.add(currencyData.get(3));
		paramTypes.add(0);
		params.add(currencyData.get(4));
		paramTypes.add(0);
		params.add(currencyData.get(5));
		paramTypes.add(0);
		params.add(currencyData.get(6));
		paramTypes.add(0);

		try
		{
			//Logger.log("getGroupDetails"+query + " \n params : " +params , "RGGroupFee.java", "GroupFee", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)currencyData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupCountryCurrencyList", "RGGroupFee.java", "GroupFee", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public int modifyCurrencyRateChecker(ArrayList grpCtryCurrencyInfo)
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		StringBuffer updQry		                     = new StringBuffer();
		StringBuffer delQry		                     = new StringBuffer();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		int insertResult		                     = -1;		

		try
		{
			for(int x=1; x < grpCtryCurrencyInfo.size(); x = x+3)
			{
				//Logger.log("X : "+ x + " -     " + (String)grpCtryCurrencyInfo.get(x+1), "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO);

				if(((String)grpCtryCurrencyInfo.get(x+2)).equals("N"))
				{
					delQry		= new StringBuffer();

					delQry.append(" DELETE FROM  GroupCurrencyRate 		");
					delQry.append("	WHERE 								");
					delQry.append("		currRateId				= ?		");

					quries.add(delQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
			
					params.add((String)grpCtryCurrencyInfo.get(x+1));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					Logger.log("Delete : "+ delQry.toString() +  "  \n  params : "  + params , "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO);
				}
				else
				{
					delQry		= new StringBuffer();

					delQry.append(" DELETE FROM  GroupCurrencyRate 		");
					delQry.append("	WHERE 								");
					delQry.append("		currRateId			= (SELECT currRateId FROM GroupCurrencyRate WHERE currRateId = ? AND recordStatus = 'U') ");
					delQry.append("	AND	recordStatus		= 'A'		");

					quries.add(delQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
			
					params.add((String)grpCtryCurrencyInfo.get(x+1));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					//Logger.log("Delete Unauthorised : "+ delQry.toString() +  "  \n  params : "  + params , "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO);

					updQry		= new StringBuffer();

					updQry.append(" UPDATE  GroupCurrencyRate SET		");
					updQry.append("		recordStatus		= 'A',		");
					updQry.append("		updatedBy			= ? ,		");
					updQry.append("		updatedDate			= GETDATE(),");
					updQry.append("		authorizedBy		= ? ,		");
					updQry.append("		authorizedDate		= GETDATE()	");
					updQry.append("	WHERE 								");
					updQry.append("		currRateId				= ?		");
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

					//Logger.log("update to A : "+ updQry.toString() +  "  \n  params : "  + params , "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO);
				}				
			}	

			try 
			{
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)grpCtryCurrencyInfo.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in modifyCurrencyRate", "GroupCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL);
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyCurrencyRate", "RGgCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL);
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
	
	public ArrayList getGroupCurrencyRate(ArrayList currencyData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();		

		query.append(" SELECT									");
		query.append(" 		 a.currRateId,						");
		query.append("       a.groupId,							");
		query.append("       a.recordStatus,					");
		query.append("       a.sendCountryCode,					");
		query.append("       a.sendCurrencyCode,				");
		query.append("       a.recvCountryCode,					");
		query.append("       a.recvCurrencyCode,				");
		query.append("       a.sendModeCode,					");
		query.append("       a.programCode,					    ");
		query.append("       a.roleId,							");
		query.append("       a.rangeFrom,						");
		query.append("       a.rangeTo,							");
		query.append("       a.conversionRate,					");
		query.append("       a.groupTxnSpread,					");
		query.append("       a.isGroupSpreadApplicable,			");
		query.append("       a.rgTxnSpread,						");
		query.append("       a.isRGSpreadApplicable,			");
		query.append("       a.totalSpread,						");
		query.append("       a.flatPercFlag,					");
		query.append("       a.groupConvSpread,					");
		query.append("       a.isGroupConvSpreadApplicable,		");
		query.append("       a.rgConvSpread,					");
		query.append("       a.isRGConvSpreadApplicable,		");
		query.append("       a.totalConvSpread,					");
		query.append("       a.updatedBy,						");
		query.append("       a.updatedDate,						");
		query.append("       a.authorizedBy,					");
		query.append("       a.authorizedDate,					");
		query.append("       b.roleName,						");
		query.append("       b.roleType, 						");
		query.append("       a.isActive,						");
		query.append("       a.outwardFlag 						");
		query.append(" FROM 									");
		query.append(" 		GroupCurrencyRate a,				");
		query.append(" 		role_mst b							");
		query.append(" WHERE 									");
		query.append(" 		a.roleId = b.roleId 				");
		query.append(" AND	a.isActive			= 'Y'			");
		query.append(" AND	a.groupId			= ?				");
		query.append(" AND	a.sendCountryCode	= ?				");
		query.append(" AND	a.sendCurrencyCode	= ?				");
		query.append(" AND	a.sendModeCode		= ?				");
		query.append(" AND	a.programCode		= ?				");
		query.append(" AND	a.recvCountryCode	= ?				");
		query.append(" AND	a.recvCurrencyCode	= ?				");
		query.append(" ORDER BY a.currRateId, a.recordStatus	");

		params.add(currencyData.get(0));
		paramTypes.add(0);
		params.add(currencyData.get(1));
		paramTypes.add(0);
		params.add(currencyData.get(2));
		paramTypes.add(0);
		params.add(currencyData.get(3));
		paramTypes.add(0);
		params.add(currencyData.get(4));
		paramTypes.add(0);
		params.add(currencyData.get(5));
		paramTypes.add(0);
		params.add(currencyData.get(6));
		paramTypes.add(0);

		try
		{
			//Logger.log("getGroupDetails"+query + " \n params : " +params , "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)currencyData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupCountryCurrencyList", "GroupCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}

	public int modifyGroupCurrencyRateMaker(ArrayList grpCtryCurrencyInfo)
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();		
		StringBuffer updQry		        			 = new StringBuffer();
		StringBuffer insQry		        			 = new StringBuffer();
		ArrayList<Object> params					 = null;
		ArrayList<Integer> paramTypes				 = null;
		int insertResult		        			 = -1;		

		try
		{
			for(int x=1; x < grpCtryCurrencyInfo.size(); x = x+19)
			{
				if(((String)grpCtryCurrencyInfo.get(x+2)).equals("A"))
				{
					insQry		= new StringBuffer();

					insQry.append(" INSERT INTO  GroupCurrencyRate 			");
					insQry.append("			  (currRateId, 					");
					insQry.append("		      groupId,						");
					insQry.append("		      recordStatus,					");
					insQry.append("		      sendCountryCode,				");
					insQry.append("		      sendCurrencyCode,				");
					insQry.append("		      recvCountryCode,				");
					insQry.append("		      recvCurrencyCode,				");
					insQry.append("		      sendModeCode,					");
					insQry.append("		      programCode,					");
					insQry.append("		      roleId,						");
					insQry.append("		      rangeFrom,					");
					insQry.append("		      rangeTo,						");
					insQry.append("		      conversionRate,				");
					insQry.append("		      groupTxnSpread,				");
					insQry.append("		      isGroupSpreadApplicable,		");
					insQry.append("		      rgTxnSpread,					");
					insQry.append("		      isRGSpreadApplicable,			");
					insQry.append("		      totalspread,					");
					insQry.append("		      flatPercFlag,					");
					insQry.append("		      groupConvSpread,				");
					insQry.append("		      isGroupConvSpreadApplicable,	");
					insQry.append("		      rgConvSpread,					");
					insQry.append("		      isRGConvSpreadApplicable,		");
					insQry.append("		      totalConvSpread,				");
					insQry.append("		      isActive,						");
					insQry.append("		      updatedBy,					");
					insQry.append("		      updatedDate,					");
					insQry.append("		      authorizedBy,					");
					insQry.append("		      authorizedDate,				");
					insQry.append("		      outwardFlag)					");
					insQry.append("		      (								");
					insQry.append("		SELECT 								");
					insQry.append("			  currRateId, 					");
					insQry.append("		      groupId,						");
					insQry.append("		      'U',							");
					insQry.append("		      sendCountryCode,				");
					insQry.append("		      sendCurrencyCode,				");
					insQry.append("		      recvCountryCode,				");
					insQry.append("		      recvCurrencyCode,				");
					insQry.append("		      sendModeCode,					");
					insQry.append("		      programCode,					");
					insQry.append("		      roleId,						");
					insQry.append("		      ?,							");
					insQry.append("		      ?,							");
					insQry.append("		      ?,							");
					insQry.append("		      ?,							");
					insQry.append("		      ?,							");
					insQry.append("		      ?,							");
					insQry.append("		      ?,							");
					insQry.append("		      ?,							");
					insQry.append("		      ?,							");
					insQry.append("		      ?,							");
					insQry.append("		      ?,							");
					insQry.append("		      ?,							");
					insQry.append("		      ?,							");
					insQry.append("		      ?,							");
					insQry.append("		      ?,							");
					insQry.append("		      ?,							");
					insQry.append("		      GETDATE(),					");
					insQry.append("		      authorizedBy,					");
					insQry.append("		      authorizedDate,				");
					insQry.append("		      ?								");
					insQry.append("		FROM								");
					insQry.append("			  GroupCurrencyRate				");
					insQry.append("		WHERE								");		
			        insQry.append("		currRateId				= ?	)		");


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
					params.add((String)grpCtryCurrencyInfo.get(x+18));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+1));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					//Logger.log("modifyGroupCurrency : "+ insQry.toString() +  "  \n  params : "  + params , "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO);
				}
				else
				{
					updQry		= new StringBuffer();

					updQry.append(" UPDATE  GroupCurrencyRate SET					");
					updQry.append("		rangeFrom				= ? ,				");
					updQry.append("		rangeTo					= ? ,				");
					updQry.append("		conversionRate			= ? ,				");
					updQry.append("		groupTxnSpread			= ? ,				");
					updQry.append("		isGroupSpreadApplicable	= ? ,				");
					updQry.append("		rgTxnSpread				= ? ,				");
					updQry.append("		isRGSpreadApplicable	= ? ,				");
					updQry.append("		totalspread				= ? ,				");
					updQry.append("		flatPercFlag			= ? ,				");
					updQry.append("		groupConvSpread			= ? ,				");
					updQry.append("		isGroupConvSpreadApplicable	= ? ,			");
					updQry.append("		rgConvSpread			= ? ,				");
					updQry.append("		isRGConvSpreadApplicable= ? ,				");
					updQry.append("		totalConvSpread			= ? ,				");
					updQry.append("		isActive				= ? ,				");
					updQry.append("		outwardFlag				= ?	,				");	
					updQry.append("		updatedBy				= ? ,				");
					updQry.append("		updatedDate				= GETDATE()			");	
					updQry.append("	WHERE 											");
					updQry.append("		currRateId				= ?					");
					updQry.append("	AND	recordStatus			= 'U'				");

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
					params.add((String)grpCtryCurrencyInfo.get(x+18));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(0));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+1));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					//Logger.log("modifyGroupCurrency : "+ updQry.toString() +  "  \n  params : "  + params , "GroupCurrencyRate.java", "CurrencyRate", null, Logger.INFO);
				}
			}	

			try 
			{
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)grpCtryCurrencyInfo.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in modifyGroupCurrency", "GroupCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL);
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyGroupCurrency", "GroupCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL);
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
	
	public Double calculateMargin(DecimalFormat dfExRate,String mrginType,Double margin,Double conversionRate,String reason)
	{
		BigDecimal validMargin=new BigDecimal(margin);
		int valid = validMargin.compareTo(new BigDecimal(0));
		if(valid > 0)
		{
			if(mrginType.equalsIgnoreCase("F"))
			{
				conversionRate = conversionRate +margin;
			}
			else
			{
				conversionRate = conversionRate + ((conversionRate * margin) / 100);
			}
		}
		Logger.log(reason + " : " + conversionRate , "FxMargin.jsp", "FxMargin", null, Logger.INFO);
		return conversionRate;
		
	}
	
	public ArrayList getFxMarginRate(String recvCountryCode, String recvCurrencyCode, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append("	SELECT			*					");
		query.append("	FROM	FixMargin					");
		query.append("	WHERE								");
		query.append("		countryCode 	= ?		AND		");
		query.append("		countryCurrency 	= ?			");
		
		params.add(recvCountryCode);
		paramTypes.add(0);
		params.add(recvCurrencyCode);
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			Logger.log("getFixMargin Query: "+query + " \n  params : " + params + "\n result : " + result, "FxMargin.jsp", "FxMargin", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getOutwardFlag", "FxMargin.jsp", "FxMargin", t, Logger.CRITICAL);
		}
		finally
		{
			query		= null;
			params		= null;
			paramTypes	= null;
		}

		return result;
	}
	
	public ArrayList getHolidayList(String sendCountryCode, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append("	SELECT			*										");
		query.append("	FROM	holiday											");
		query.append("	WHERE													");
		query.append("		countrycode 	= ?									");
		query.append("	AND														");
		query.append("		holidayDate 	= CONVERT(date, GETDATE() ,105)		");
		
		params.add(sendCountryCode);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			Logger.log("getHoliday List Query : "+query + " \n  params : " + params + "\n Result : " + result, "FxMargin.jsp", "FxMargin", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getOutwardFlag", "FxMargin.jsp", "FxMargin", t, Logger.CRITICAL);
		}
		finally
		{
			query		= null;
			params		= null;
			paramTypes	= null;
		}

		return result;
	}
	
    public TransactionDataObj computeCurrencyRate(TransactionDataObj txnObj) {
		
		txnObj = getGroupConversionRate(txnObj);
		
		if(txnObj.isCurrencyRateDefine())
		{
			netTransactionAmt = Double.parseDouble(txnObj.getTransactionNetAmount());			
			//Logger.log("netTransactionAmt(get) : "+netTransactionAmt, "GroupCurrencyRate.jsp", "CONVERSIONRATELOG", null, Logger.INFO);
			if(isGroupSpreadApplicable.equalsIgnoreCase("Y")) {

				totalSpread += groupTxnSpread;
				txnObj.setGroupTxnSpread(""+groupTxnSpread);
			}
			else
			{
				txnObj.setGroupTxnSpread("0");
			}

			// If RG spread is to be applied then add it to totalSpread
			if(isRGSpreadApplicable.equalsIgnoreCase("Y")) {

				totalSpread += rgTxnSpread;
				txnObj.setRgTxnSpread(""+rgTxnSpread);
			}
			else
			{
				txnObj.setRgTxnSpread("0");
			}

			if(isMearchSpreadApplicable.equalsIgnoreCase("Y")) {

				totalSpread += merchTxnSpread;
				txnObj.setMerchTxnSpread(""+merchTxnSpread);
			}
			else
			{
				txnObj.setMerchTxnSpread("0");
			}
			
			DecimalFormat dfExRate = new DecimalFormat("0.00####");
			//DecimalFormat dfExRate 			= new DecimalFormat("#.00#############"); // added by Rohan Lad to match client requirement of no rounding off given on email 12/Dec/2024

			if(flatPercFlag.equals("F"))
			{
				if(outwardFlag.equals("Y"))
				{
					try
					{
						Calendar calendar = Calendar.getInstance();
						Date date = calendar.getTime();
						String currentDay =new SimpleDateFormat("EEEE", Locale.ENGLISH).format(date.getTime());
						ArrayList rateData = new ArrayList();
						rateData = getFxMarginRate(txnObj.getRecvCountryCode(),txnObj.getRecvCurrencyCode(),txnObj.getSendGroupId());
						Logger.log("Rate Data Size : "+rateData.size(), "FxMargin.jsp", "FxMargin", null, Logger.INFO);
						if(rateData.size()>0)
						{
						if(currentDay.equalsIgnoreCase("Saturday") && currentDay.equalsIgnoreCase("Sunday"))
						{
							
							String[] temp =(String[])rateData.get(0);
							Double margin		= Double.parseDouble(temp[4]);
							String mrginType	= temp[5];
							String startTime	= temp[6];
							String endTime		= temp[7];
							Logger.log("margin : "+margin + " : " + mrginType, "GroupCurrencyRate.jsp", "CONVERSIONRATELOG", null, Logger.INFO);
							conversionRate = calculateMargin(dfExRate,mrginType,margin,conversionRate,"Weekend");
							netConversionRate = conversionRate * (1 + totalSpread);
						}
						else
						{
							ArrayList checkHoliday = new ArrayList();
							checkHoliday = getHolidayList(txnObj.getSendCountryCode(),txnObj.getSendGroupId());
							
							if(checkHoliday.size() > 0)
							{
								String[] temp =(String[])rateData.get(0);
								Double margin		= Double.parseDouble(temp[4]);
								String mrginType	= temp[5];
								String startTime	= temp[6];
								String endTime		= temp[7];
								
								conversionRate = calculateMargin(dfExRate,mrginType,margin,conversionRate,"Holiday");
								netConversionRate = conversionRate * (1 + totalSpread);
							}
							else
							{
								String[] temp 		= (String[])rateData.get(0);
								Double margin		= Double.parseDouble(temp[4]);
								String mrginType	= temp[5];
								String startTime	= temp[6];
								String endTime		= temp[7];
								
								Date dateConversion = java.util.Calendar.getInstance().getTime();
								String strDateFormat = "hh:mm a";
								DateFormat dateFormat = new SimpleDateFormat(strDateFormat);
								String formattedDate= dateFormat.format(dateConversion);
								
								String string1 = startTime;
								Date time1 = new SimpleDateFormat("hh:mm a").parse(string1);
								Calendar calendar1 = Calendar.getInstance();
								calendar1.setTime(time1);
								calendar1.add(Calendar.DATE, 1);
								
								String string2 = endTime;
								Date time2 = new SimpleDateFormat("hh:mm a").parse(string2);
								Calendar calendar2 = Calendar.getInstance();
								calendar2.setTime(time2);
								calendar2.add(Calendar.DATE, 1);
						
								Date d = new SimpleDateFormat("hh:mm a").parse(formattedDate);
								Calendar calendar5 = Calendar.getInstance();
								calendar5.setTime(d);
								calendar5.add(Calendar.DATE, 1);
						
								Date x = calendar5.getTime();
					
								if (x.after(calendar1.getTime()) && x.before(calendar2.getTime())) 
								{
									netConversionRate = conversionRate * (1 + totalSpread);
								}
								else
								{
									conversionRate = calculateMargin(dfExRate,mrginType,margin,conversionRate,"Non Treasure Hours");
									netConversionRate = conversionRate * (1 + totalSpread);
								}
							}
						}
						}
						else
						{
							netConversionRate	= conversionRate * (1 + totalSpread);
						}
					}
					catch (Exception e) {
						e.printStackTrace();
					}
				}
				else
				{
					netConversionRate	= Double.parseDouble("" + dfExRate.format(conversionRate - totalSpread));
				}
			}
			else
			{
				if(outwardFlag.equals("Y"))
				{
					netConversionRate	= conversionRate * (1 + totalSpread);
				}
				else
				{
					netConversionRate	= conversionRate * (1 - totalSpread);
				}
			}
			
			
			//String tempNetConversionRate = netConversionRate + "";
			String tempNetConversionRate = dfExRate.format(netConversionRate);
			
			netConversionRate = Double.parseDouble(tempNetConversionRate);			
			
			if(txnObj.getPromoCode() != null && !txnObj.getPromoCode().equals(""))
			{
				//promo EP
				if(txnObj.getPromoType() != null && txnObj.getPromoType().equals("EP"))
				{
					if(outwardFlag.equals("Y"))
					{
						netConversionRate = netConversionRate - Double.parseDouble(txnObj.getPromoValue());
					}
					else
					{
						netConversionRate = netConversionRate + Double.parseDouble(txnObj.getPromoValue());
					}
				}
			}
			
			//Final Destination Amount = (Transaction Amount - Fee Charged) * (Conversion Rate * (1 -  Total Spread)) - fircFee
			
			
			if(outwardFlag.equals("Y"))
			{
				destinationAmt		= (netTransactionAmt / netConversionRate);
			}
			else
			{
				destinationAmt		= (netTransactionAmt * netConversionRate);
			}

			
			BigDecimal bigDestinationAmt = new BigDecimal("" + destinationAmt);
			
			bigDestinationAmt = bigDestinationAmt.setScale(2,BigDecimal.ROUND_HALF_UP);		
			

			txnObj.setConversionRate(""+conversionRate);
			txnObj.setTotalSpread(""+totalSpread);
			txnObj.setCurrRateFlatPercFlag(""+flatPercFlag);
			txnObj.setTransactionDestinationAmount(""+bigDestinationAmt);
			txnObj.setNetConversionRate(""+netConversionRate);
			txnObj.setOutwardTransactionFlag(outwardFlag);
			
			txnObj.setCurrencyRateDefine(true);		
			
			//------------ Compute Fee Tax  ----------------
			//
			//txnObj = getGroupFeeTaxBreakUp(txnObj);
			//------------ Compute Fee Tax  ----------------
		}
		else
		{
			currRateErrCode = "CRERR1001";
			currRateErrMsg = "Currency Rate Not Define.";
			Logger.log("Currency Rate not define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + "]", "RGCurrencyRate.java", "CurrencyRate", null, Logger.WARNING);
			
			txnObj.setTxnErrCode(currRateErrCode);
			txnObj.setTxnErrMsg(currRateErrMsg);
			txnObj.setTxnErrParam(currRateErrParam);
		}		

		Logger.log(" Currency Rate Result for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getSendRoleType() + "]" + "\n"
			+ "Transaction Amount : " + txnObj.getSendCurrencyCode() + " " + txnObj.getTransactionAmount() + "\n"
			+ "Group Txn Spread : " + txnObj.getGroupTxnSpread() + "\n"
			+ "RG Txn Spread : " + txnObj.getRgTxnSpread() + "\n"
			+ "Merchant Txn Spread : " + txnObj.getMerchTxnSpread() + "\n"
			+ "Conversion Rate : " + txnObj.getConversionRate() + "\n"
			+ "Net Conversion Rate : " + txnObj.getNetConversionRate() + "\n"
			+ "Flat Perc Flag : " + txnObj.getCurrRateFlatPercFlag() + "\n"
			+ "Total Spread : " + txnObj.getTotalSpread() + "\n"
			+ "Is Currency Rate Define : " + txnObj.isCurrencyRateDefine() + "\n"
			+ "Txn Dest Amt : " + txnObj.getTransactionDestinationAmount() + "\n"			
			+ "Outward Flag : " + txnObj.getOutwardTransactionFlag() + "\n"			
			+ "Fee Error Code : " + txnObj.getTxnErrCode() + "\n"
			+ "Fee Error Message : " + txnObj.getTxnErrMsg() + "\n"
			+ "Fee Error Param : " + txnObj.getTxnErrParam() + "\n"			
			, "RGCurrencyRate.java", "CurrencyRate", null, Logger.WARNING);

		return txnObj;
	}

	public TransactionDataObj getGroupConversionRate(TransactionDataObj txnObj) {
		
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();	

		txnObj.setCurrencyRateDefine(false);
		
		double amount		= Double.parseDouble(txnObj.getTransactionAmount());
		double roundAmount	= Math.ceil(amount);	
		
		if(txnObj.isFixConversionRateDefine())
		{
			Logger.log("Fixed Currency Rate define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + "]", "RGCurrencyRate.java", "CurrencyRate", null, Logger.WARNING);
			
			txnObj.setCurrencyRateDefine(true);

			conversionRate				= Double.parseDouble(txnObj.getFixConversionRate());				
			groupTxnSpread				= Double.parseDouble(txnObj.getFixGroupTxnSpread());		
			isGroupSpreadApplicable		= txnObj.getFixIsGroupSpreadApplicable();	
			rgTxnSpread					= Double.parseDouble(txnObj.getFixRgTxnSpread());		
			isRGSpreadApplicable		= txnObj.getFixIsRGSpreadApplicable();
			flatPercFlag				= txnObj.getFixCurrRateFlatPercFlag();	
			
			groupConvSpread				= Double.parseDouble(txnObj.getFixGroupTxnSpread());			
			isGroupConvSpreadApplicable	= txnObj.getFixIsGroupSpreadApplicable();
			rgConvSpread				= Double.parseDouble(txnObj.getFixRgTxnSpread());						
			isRGConvSpreadApplicable	= txnObj.getFixIsRGSpreadApplicable();
			outwardFlag					= txnObj.getFixOutwardFlag();
			
			merchTxnSpread				= Double.parseDouble(txnObj.getFixMerchTxnSpread());		
			isMearchSpreadApplicable	= txnObj.getFixIsMerchSpreadApplicable();				
		}
		else
		{
			query.append(" SELECT								");  		
			query.append("		conversionRate,					"); //0
			query.append("		groupTxnSpread,					"); 
			query.append("		isGroupSpreadApplicable,		"); 
			query.append("		rgTxnSpread,					"); 
			query.append("		isRGSpreadApplicable,			"); 
			query.append("		totalSpread,					"); //5
			query.append("		flatPercFlag,					"); 
			query.append("		groupConvSpread,				"); 
			query.append("		isGroupConvSpreadApplicable,	");  
			query.append("		rgConvSpread,					"); 
			query.append("		isRGConvSpreadApplicable,		"); //10
			query.append("		totalConvSpread,				"); 
			query.append("		outwardFlag						"); //12
			query.append(" FROM 								"); 
			query.append(" 		GroupCurrencyRate				"); 
			query.append(" WHERE 							"); 
			query.append("			?						");
			query.append(" BETWEEN rangeFrom AND rangeTo	");
			query.append(" AND	groupId				= ?		"); 
			query.append(" AND	recordStatus		= 'A'	");
			query.append(" AND	sendCountryCode		= ?		");
			query.append(" AND	sendCurrencyCode	= ?		");
			query.append(" AND	recvCountryCode		= ?		");
			query.append(" AND	recvCurrencyCode	= ?		");
			query.append(" AND	sendModeCode		= ?		");
			query.append(" AND	programCode			= ?		");
			query.append(" AND	roleId				= ?		");
			query.append(" AND	isActive			= 'Y'	");
			
			params.add(roundAmount);
			paramTypes.add(4);	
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
				Logger.log("getGroupConversionRate GroupCurrencyRate query : " + query +  "  \n params:  " + params, "RGCurrencyRate.java", "CurrencyRate", null, Logger.INFO);
				result = repository.getRepositoryItems(query, params, paramTypes,txnObj.getSendGroupId());
			}
			catch(Throwable t)
			{
				Logger.log("Error in getGroupConversionRate GroupCurrencyRate", "RGCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL);
			}
			finally
			{
				params     = null;
				paramTypes = null;
				query = null;
			}
	
			if(result != null && result.size() > 0)
			{
				Logger.log("Currency Rate define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + "]", "RGCurrencyRate.java", "CurrencyRate", null, Logger.WARNING);
				
				String [] temp	= (String [])result.get(0);
				txnObj.setCurrencyRateDefine(true);
	
				conversionRate				= Double.parseDouble(temp[0]);				
				groupTxnSpread				= Double.parseDouble(temp[1]);		
				isGroupSpreadApplicable		= temp[2];	
				rgTxnSpread					= Double.parseDouble(temp[3]);		
				isRGSpreadApplicable		= temp[4];
				//totalSpread					= Double.parseDouble(temp[5]);			
				flatPercFlag				= temp[6];	
				groupConvSpread				= Double.parseDouble(temp[7]);			
				isGroupConvSpreadApplicable	= temp[8];
				rgConvSpread				= Double.parseDouble(temp[9]);						
				isRGConvSpreadApplicable	= temp[10];
				//totalConvSpread				= Double.parseDouble(temp[11]);	
				outwardFlag					= temp[12];
				
				Logger.log("Currency Rate define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getRecvRoleType() + "]", "RGCurrencyRate.java", "CurrencyRate", null, Logger.WARNING);
	
				if(txnObj.getRecvRoleType() != null && txnObj.getRecvRoleType().equals("MERCH"))
				{
					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					query = new StringBuffer();
					result = new ArrayList();
					
					query.append(" SELECT								");  		
					query.append("		merchTxnSpread,					"); 
					query.append("		isMerchSpreadApplicable			"); 
					query.append(" FROM 								"); 
					query.append(" 		GroupMerchantChargesBreakUp		"); 
					query.append(" WHERE 							"); 
					query.append("			?						");
					query.append(" BETWEEN rangeFrom AND rangeTo	");
					query.append(" AND	groupId				= ?		"); 
					query.append(" AND	recordStatus		= 'A'	");
					query.append(" AND	sendCountryCode		= ?		");
					query.append(" AND	sendCurrencyCode	= ?		");
					query.append(" AND	recvCountryCode		= ?		");
					query.append(" AND	recvCurrencyCode	= ?		");
					query.append(" AND	sendModeCode		= ?		");
					query.append(" AND	programCode			= ?		");
					query.append(" AND	roleId				= ?		");
					query.append(" AND	userId				= ?		");
					query.append(" AND	loginId				= ?		");
					query.append(" AND	isActive			= 'Y'	");
					
					params.add(roundAmount);
					paramTypes.add(4);	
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
					params.add(txnObj.getRecvUserId());
					paramTypes.add(0);
					params.add(txnObj.getRecvLoginId());
					paramTypes.add(0);
	
					try
					{			
						Logger.log("getGroupConversionRate Merchant GroupCurrencyRate query : " + query +  "  \n params:  " + params, "RGCurrencyRate.java", "CurrencyRate", null, Logger.INFO);
						result = repository.getRepositoryItems(query, params, paramTypes,txnObj.getSendGroupId());
					}
					catch(Throwable t)
					{
						Logger.log("Error in getGroupConversionRate Merchant GroupCurrencyRate", "RGCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL);
					}
					finally
					{
						params     = null;
						paramTypes = null;
						query = null;
					}
	
					if(result != null && result.size() > 0)
					{
						temp	= (String [])result.get(0);
	
						merchTxnSpread				= Double.parseDouble(temp[0]);		
						isMearchSpreadApplicable	= temp[1];	
					}
				}
			}
		}

		return txnObj;
	}
	
	public TransactionDataObj computeFixDestAmtCurrencyRate(TransactionDataObj txnObj) {
		
		txnObj = getHighestGroupConversionRate(txnObj);
		
		if(txnObj.isCurrencyRateDefine())
		{
			destinationAmt = Double.parseDouble(txnObj.getTransactionDestinationAmount());
			//Logger.log("destinationAmt(get) : "+destinationAmt, "GroupCurrencyRate.jsp", "CONVERSIONRATELOG", null, Logger.INFO);
			if(isGroupSpreadApplicable.equalsIgnoreCase("Y")) {

				totalSpread += groupTxnSpread;
				txnObj.setGroupTxnSpread(""+groupTxnSpread);
			}
			else
			{
				txnObj.setGroupTxnSpread("0");
			}

			// If RG spread is to be applied then add it to totalSpread
			if(isRGSpreadApplicable.equalsIgnoreCase("Y")) {

				totalSpread += rgTxnSpread;
				txnObj.setRgTxnSpread(""+rgTxnSpread);
			}
			else
			{
				txnObj.setRgTxnSpread("0");
			}

			if(isMearchSpreadApplicable.equalsIgnoreCase("Y")) {

				totalSpread += merchTxnSpread;
				txnObj.setMerchTxnSpread(""+merchTxnSpread);
			}
			else
			{
				txnObj.setMerchTxnSpread("0");
			}
			
			DecimalFormat dfExRate = new DecimalFormat("0.00####");
			DecimalFormat df1 = new DecimalFormat("0.00");
			
			//DecimalFormat dfExRate 			= new DecimalFormat("#.00#############"); // added by Rohan Lad to match client requirement of no rounding off given on email 12/Dec/2024
			//DecimalFormat df1 			= new DecimalFormat("#.00#############"); // added by Rohan Lad to match client requirement of no rounding off given on email 12/Dec/2024

			if(flatPercFlag.equals("F"))
			{
				if(outwardFlag.equals("Y"))
				{
					try
					{
						Calendar calendar = Calendar.getInstance();
						Date date = calendar.getTime();
						String currentDay =new SimpleDateFormat("EEEE", Locale.ENGLISH).format(date.getTime());
						ArrayList rateData = new ArrayList();
						rateData = getFxMarginRate(txnObj.getRecvCountryCode(),txnObj.getRecvCurrencyCode(),txnObj.getSendGroupId());
						Logger.log("Rate Data Size : "+rateData.size(), "FxMargin.jsp", "FxMargin", null, Logger.INFO);
						if(rateData.size()>0)
						{
						if(currentDay.equalsIgnoreCase("Saturday") && currentDay.equalsIgnoreCase("Sunday"))
						{
							
							String[] temp =(String[])rateData.get(0);
							Double margin		= Double.parseDouble(temp[4]);
							String mrginType	= temp[5];
							String startTime	= temp[6];
							String endTime		= temp[7];
							Logger.log("margin : "+margin + " : " + mrginType, "GroupCurrencyRate.jsp", "CONVERSIONRATELOG", null, Logger.INFO);
							conversionRate = calculateMargin(dfExRate,mrginType,margin,conversionRate,"Weekend");
							netConversionRate = conversionRate * (1 + totalSpread);
						}
						else
						{
							ArrayList checkHoliday = new ArrayList();
							checkHoliday = getHolidayList(txnObj.getSendCountryCode(),txnObj.getSendGroupId());
							
							if(checkHoliday.size() > 0)
							{
								String[] temp =(String[])rateData.get(0);
								Double margin		= Double.parseDouble(temp[4]);
								String mrginType	= temp[5];
								String startTime	= temp[6];
								String endTime		= temp[7];
								
								conversionRate = calculateMargin(dfExRate,mrginType,margin,conversionRate,"Holiday");
								netConversionRate = conversionRate * (1 + totalSpread);
							}
							else
							{
								String[] temp 		= (String[])rateData.get(0);
								Double margin		= Double.parseDouble(temp[4]);
								String mrginType	= temp[5];
								String startTime	= temp[6];
								String endTime		= temp[7];
								
								Date dateConversion = java.util.Calendar.getInstance().getTime();
								String strDateFormat = "hh:mm a";
								DateFormat dateFormat = new SimpleDateFormat(strDateFormat);
								String formattedDate= dateFormat.format(dateConversion);
								
								String string1 = startTime;
								Date time1 = new SimpleDateFormat("hh:mm a").parse(string1);
								Calendar calendar1 = Calendar.getInstance();
								calendar1.setTime(time1);
								calendar1.add(Calendar.DATE, 1);
								
								String string2 = endTime;
								Date time2 = new SimpleDateFormat("hh:mm a").parse(string2);
								Calendar calendar2 = Calendar.getInstance();
								calendar2.setTime(time2);
								calendar2.add(Calendar.DATE, 1);
						
								Date d = new SimpleDateFormat("hh:mm a").parse(formattedDate);
								Calendar calendar5 = Calendar.getInstance();
								calendar5.setTime(d);
								calendar5.add(Calendar.DATE, 1);
						
								Date x = calendar5.getTime();
					
								if (x.after(calendar1.getTime()) && x.before(calendar2.getTime())) 
								{
									netConversionRate = conversionRate * (1 + totalSpread);
								}
								else
								{
									conversionRate = calculateMargin(dfExRate,mrginType,margin,conversionRate,"Non Treasure Hours");
									netConversionRate = conversionRate * (1 + totalSpread);
								}
							}
						}
						}
						else
						{
							netConversionRate	= conversionRate * (1 + totalSpread);
						}
					}
					catch (Exception e) {
						e.printStackTrace();
					}
				}
				else
				{
					netConversionRate	= Double.parseDouble("" + dfExRate.format(conversionRate - totalSpread));
				}
			}
			else
			{
				if(outwardFlag.equals("Y"))
				{
					netConversionRate	= conversionRate * (1 + totalSpread);
				}
				else
				{
					netConversionRate	= conversionRate * (1 - totalSpread);
				}
			}
			
			String tempNetConversionRate = dfExRate.format(netConversionRate);
			
			
			netConversionRate = Double.parseDouble(tempNetConversionRate);
			
			if(txnObj.getPromoCode() != null && !txnObj.getPromoCode().equals(""))
			{
				//EP promo
				if(txnObj.getPromoType() != null && txnObj.getPromoType().equals("EP"))
				{
					if(outwardFlag.equals("Y"))
					{
						netConversionRate = netConversionRate - Double.parseDouble(txnObj.getPromoValue());
					}
					else
					{
						netConversionRate = netConversionRate + Double.parseDouble(txnObj.getPromoValue());
					}
				}
			}
			
			if(outwardFlag.equals("Y"))
			{
				netTransactionAmt		= (destinationAmt * netConversionRate);
			}
			else
			{				
				netTransactionAmt		= (destinationAmt / netConversionRate);
			}
			
			BigDecimal bigNetTransactionAmt = new BigDecimal("" + netTransactionAmt);
			Logger.log("bigNetTransactionAmt(ROUND) : "+bigNetTransactionAmt, "GroupCurrencyRate.jsp", "CONVERSIONRATELOG", null, Logger.INFO);

			txnObj.setConversionRate(""+conversionRate);
			txnObj.setTotalSpread(""+totalSpread);
			txnObj.setCurrRateFlatPercFlag(""+flatPercFlag);
			txnObj.setTransactionNetAmount(""+df1.format(bigNetTransactionAmt));
			txnObj.setNetConversionRate(""+netConversionRate);
			txnObj.setOutwardTransactionFlag(outwardFlag);
			
			txnObj.setCurrencyRateDefine(true);		
		}
		else
		{
			currRateErrCode = "CRERR1001";
			currRateErrMsg = "Currency Rate Not Define.";
			Logger.log("Currency Rate not define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + "]", "RGCurrencyRate.java", "CurrencyRate", null, Logger.WARNING);
			
			txnObj.setTxnErrCode(currRateErrCode);
			txnObj.setTxnErrMsg(currRateErrMsg);
			txnObj.setTxnErrParam(currRateErrParam);
		}				

		Logger.log(" Currency Rate Result for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getSendRoleType() + "]" + "\n"
			+ "Transaction Amount : " + txnObj.getSendCurrencyCode() + " " + txnObj.getTransactionNetAmount() + "\n"
			+ "Group Txn Spread : " + txnObj.getGroupTxnSpread() + "\n"
			+ "RG Txn Spread : " + txnObj.getRgTxnSpread() + "\n"
			+ "Merchant Txn Spread : " + txnObj.getMerchTxnSpread() + "\n"
			+ "Conversion Rate : " + txnObj.getConversionRate() + "\n"
			+ "Net Conversion Rate : " + txnObj.getNetConversionRate() + "\n"
			+ "Flat Perc Flag : " + txnObj.getCurrRateFlatPercFlag() + "\n"
			+ "Total Spread : " + txnObj.getTotalSpread() + "\n"
			+ "Is Currency Rate Define : " + txnObj.isCurrencyRateDefine() + "\n"
			+ "Txn Dest Amt : " + txnObj.getTransactionDestinationAmount() + "\n"	
			+ "Outward Flag : " + txnObj.getOutwardTransactionFlag() + "\n"	
			+ "CurrencyRate Error Code : " + txnObj.getTxnErrCode() + "\n"
			+ "CurrencyRate Error Message : " + txnObj.getTxnErrMsg() + "\n"
			+ "CurrencyRate Error Param : " + txnObj.getTxnErrParam() + "\n"			
			, "RGCurrencyRate.java", "CurrencyRate", null, Logger.WARNING);

		return txnObj;
	}

	public TransactionDataObj getHighestGroupConversionRate(TransactionDataObj txnObj) {
		
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	

		txnObj.setCurrencyRateDefine(false);
		
		if(txnObj.isFixConversionRateDefine())
		{
			Logger.log("Fixed Highest Currency Rate define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + "]", "RGCurrencyRate.java", "CurrencyRate", null, Logger.WARNING);
			
			txnObj.setCurrencyRateDefine(true);

			conversionRate				= Double.parseDouble(txnObj.getFixConversionRate());				
			groupTxnSpread				= Double.parseDouble(txnObj.getFixGroupTxnSpread());		
			isGroupSpreadApplicable		= txnObj.getFixIsGroupSpreadApplicable();	
			rgTxnSpread					= Double.parseDouble(txnObj.getFixRgTxnSpread());		
			isRGSpreadApplicable		= txnObj.getFixIsRGSpreadApplicable();
			flatPercFlag				= txnObj.getFixCurrRateFlatPercFlag();	
			
			groupConvSpread				= Double.parseDouble(txnObj.getFixGroupTxnSpread());			
			isGroupConvSpreadApplicable	= txnObj.getFixIsGroupSpreadApplicable();
			rgConvSpread				= Double.parseDouble(txnObj.getFixRgTxnSpread());						
			isRGConvSpreadApplicable	= txnObj.getFixIsRGSpreadApplicable();
			outwardFlag					= txnObj.getFixOutwardFlag();
			
			merchTxnSpread				= Double.parseDouble(txnObj.getFixMerchTxnSpread());		
			isMearchSpreadApplicable	= txnObj.getFixIsMerchSpreadApplicable();				
		}
		else
		{
			query.append(" SELECT								");  		
			query.append("		conversionRate,					"); 
			query.append("		groupTxnSpread,					"); 
			query.append("		isGroupSpreadApplicable,		"); 
			query.append("		rgTxnSpread,					"); 
			query.append("		isRGSpreadApplicable,			"); 
			query.append("		totalSpread,					"); 
			query.append("		flatPercFlag,					"); 
			query.append("		groupConvSpread,				"); 
			query.append("		isGroupConvSpreadApplicable,	");  
			query.append("		rgConvSpread,					"); 
			query.append("		isRGConvSpreadApplicable,		"); 
			query.append("		totalConvSpread,				"); 
			query.append("		outwardFlag						"); //12
			query.append(" FROM 								"); 
			query.append(" 		GroupCurrencyRate				"); 
			query.append(" WHERE 								"); 
			query.append("		groupId				= ?			"); 
			query.append(" AND	recordStatus		= 'A'		");
			query.append(" AND	sendCountryCode		= ?			");
			query.append(" AND	sendCurrencyCode	= ?			");
			query.append(" AND	recvCountryCode		= ?			");
			query.append(" AND	recvCurrencyCode	= ?			");
			query.append(" AND	sendModeCode		= ?			");
			query.append(" AND	programCode			= ?			");
			query.append(" AND	roleId				= ?			");
			query.append(" AND	isActive			= 'Y'		");
			query.append(" AND	totalSpread			= (			");
			query.append("		SELECT MAX(totalSpread)			");
			query.append("		FROM 							"); 
			query.append(" 			GroupCurrencyRate			"); 
			query.append("		WHERE 							"); 
			query.append("			groupId				= ?		"); 
			query.append("		AND	recordStatus		= 'A'	");
			query.append("		AND	sendCountryCode		= ?		");
			query.append("		AND	sendCurrencyCode	= ?		");
			query.append("		AND	recvCountryCode		= ?		");
			query.append("		AND	recvCurrencyCode	= ?		");
			query.append("		AND	sendModeCode		= ?		");
			query.append("		AND	programCode			= ?		");
			query.append("		AND	roleId				= ?		");
			query.append("		AND	isActive			= 'Y')	");
			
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
				Logger.log("getHighestGroupConversionRate GroupCurrencyRate query : " + query +  "  \n params:  " + params, "RGCurrencyRate.java", "CurrencyRate", null, Logger.INFO);
				result = repository.getRepositoryItems(query, params, paramTypes,txnObj.getSendGroupId());
			}
			catch(Throwable t)
			{
				Logger.log("Error in getHighestGroupConversionRate GroupCurrencyRate", "RGCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL);
			}
			finally
			{
				params    	 = null;
				paramTypes 	= null;
				query 		= null;
			}
	
			if(result != null && result.size() > 0)
			{
				Logger.log("Currency Rate define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + "]", "RGCurrencyRate.java", "CurrencyRate", null, Logger.WARNING);
				
				String [] temp	= (String [])result.get(0);
				txnObj.setCurrencyRateDefine(true);
	
				conversionRate				= Double.parseDouble(temp[0]);				
				groupTxnSpread				= Double.parseDouble(temp[1]);		
				isGroupSpreadApplicable		= temp[2];	
				rgTxnSpread					= Double.parseDouble(temp[3]);		
				isRGSpreadApplicable		= temp[4];
				//totalSpread					= Double.parseDouble(temp[5]);			
				flatPercFlag				= temp[6];	
				groupConvSpread				= Double.parseDouble(temp[7]);			
				isGroupConvSpreadApplicable	= temp[8];
				rgConvSpread				= Double.parseDouble(temp[9]);						
				isRGConvSpreadApplicable	= temp[10];
				//totalConvSpread				= Double.parseDouble(temp[11]);
				outwardFlag					= temp[12];
				
				Logger.log("Currency Rate define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getRecvRoleType() + "]", "RGCurrencyRate.java", "CurrencyRate", null, Logger.WARNING);
	
				if(txnObj.getRecvRoleType() != null && txnObj.getRecvRoleType().equals("MERCH"))
				{
					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					query = new StringBuffer();
					result = new ArrayList();
					
					query.append(" SELECT								");  		
					query.append("		merchTxnSpread,					"); 
					query.append("		isMerchSpreadApplicable			"); 
					query.append(" FROM 								"); 
					query.append(" 		GroupMerchantChargesBreakUp		"); 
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
					query.append(" AND	userId				= ?		");
					query.append(" AND	loginId				= ?		");
					query.append(" AND	isActive			= 'Y'	");
					query.append(" AND	merchTxnSpread		= (			");
					query.append("		SELECT MAX(merchTxnSpread)		");
					query.append("		FROM 							"); 
					query.append(" 			GroupMerchantChargesBreakUp	"); 
					query.append("		WHERE 							"); 
					query.append("		groupId				= ?		"); 
					query.append(" AND	recordStatus		= 'A'	");
					query.append(" AND	sendCountryCode		= ?		");
					query.append(" AND	sendCurrencyCode	= ?		");
					query.append(" AND	recvCountryCode		= ?		");
					query.append(" AND	recvCurrencyCode	= ?		");
					query.append(" AND	sendModeCode		= ?		");
					query.append(" AND	programCode			= ?		");
					query.append(" AND	roleId				= ?		");
					query.append(" AND	userId				= ?		");
					query.append(" AND	loginId				= ?		");
					query.append(" AND	isMerchSpreadApplicable	= 'Y'	");
					query.append(" AND	isActive			= 'Y'	)	");
					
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
					params.add(txnObj.getRecvUserId());
					paramTypes.add(0);
					params.add(txnObj.getRecvLoginId());
					paramTypes.add(0);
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
					params.add(txnObj.getRecvUserId());
					paramTypes.add(0);
					params.add(txnObj.getRecvLoginId());
					paramTypes.add(0);
	
					try
					{			
						Logger.log("getHighestGroupConversionRate Merchant GroupCurrencyRate query : " + query +  "  \n params:  " + params, "RGCurrencyRate.java", "CurrencyRate", null, Logger.INFO);
						result = repository.getRepositoryItems(query, params, paramTypes,txnObj.getSendGroupId());
					}
					catch(Throwable t)
					{
						Logger.log("Error in getHighestGroupConversionRate Merchant GroupCurrencyRate", "RGCurrencyRate.java", "CurrencyRate", t, Logger.CRITICAL);
					}
					finally
					{
						params     	= null;
						paramTypes 	= null;
						query 		= null;
					}
	
					if(result != null && result.size() > 0)
					{
						temp	= (String [])result.get(0);
	
						merchTxnSpread				= Double.parseDouble(temp[0]);		
						isMearchSpreadApplicable	= temp[1];	
					}
				}
			}
		}

		return txnObj;
	}
	
	public ArrayList getGroupConversionRate(String sendGroupId, String sendCountryCode, String sendCurrencyCode, String recvCountryCode, String recvCurrencyCode, String sendModeCode,String programCode, String sendAmount, String sendRoleId) {	
		
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	

		double amount		= Double.parseDouble("" + sendAmount);
		double roundAmount	= Math.ceil(amount);	
		
		query.append(" SELECT								");  		
		query.append("		conversionRate,					"); 
		query.append("		groupTxnSpread,					"); 
		query.append("		isGroupSpreadApplicable,		"); 
		query.append("		rgTxnSpread,					"); 
		query.append("		isRGSpreadApplicable,			"); 
		query.append("		totalSpread,					"); 
		query.append("		flatPercFlag,					"); 
		query.append("		groupConvSpread,				"); 
		query.append("		isGroupConvSpreadApplicable,	");  
		query.append("		rgConvSpread,					"); 
		query.append("		isRGConvSpreadApplicable,		"); 
		query.append("		totalConvSpread					"); 
		query.append(" FROM 								"); 
		query.append(" 		GroupCurrencyRate				"); 
		query.append(" WHERE 							"); 
		query.append("			?						");
		query.append(" BETWEEN rangeFrom AND rangeTo	");
		query.append(" AND	groupId				= ?		"); 
		query.append(" AND	recordStatus		= 'A'	");
		query.append(" AND	sendCountryCode		= ?		");
		query.append(" AND	sendCurrencyCode	= ?		");
		query.append(" AND	recvCountryCode		= ?		");
		query.append(" AND	recvCurrencyCode	= ?		");
		query.append(" AND	sendModeCode		= ?		");
		query.append(" AND	programCode			= ?		");
		query.append(" AND	roleId				= ?		");
		
		params.add(roundAmount);
		paramTypes.add(4);	
		params.add(sendGroupId);
		paramTypes.add(0);
		params.add(sendCountryCode);
		paramTypes.add(0);
		params.add(sendCurrencyCode);
		paramTypes.add(0);
		params.add(recvCountryCode);
		paramTypes.add(0);
		params.add(recvCurrencyCode);
		paramTypes.add(0);
		params.add(sendModeCode);
		paramTypes.add(0);
		params.add(programCode);
		paramTypes.add(0);
		params.add(sendRoleId);
		paramTypes.add(0);

		try
		{			
			//Logger.log("getGroupConversionRate GroupExchangeRate query : " + query +  "  \n params:  " + params, "RGExchangeRate.java", "ExchangeRate", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,sendGroupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupConversionRate GroupExchangeRate", "RGExchangeRate.java", "ExchangeRate", t, Logger.CRITICAL);
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}

		return result;
	}
	
	public ArrayList getUserExchangeRateDetails(ArrayList grpCtryCurrencyInfo)
	{
		ArrayList exchangeRateResult				 = new ArrayList();
		ArrayList<Object> params		             = new ArrayList();
		ArrayList<Integer> paramTypes	             = new ArrayList();
		StringBuffer selectQry						 = new StringBuffer();

		
		selectQry.append("	SELECT													"); 				
		selectQry.append("		a.groupId,											"); //0
		selectQry.append("		a.loginId,											"); 
		selectQry.append("		a.userExRateId,										"); 
		selectQry.append("		a.sendRoleId,										"); 
		selectQry.append("		a.sendCountryCode,									"); 
		selectQry.append("		a.sendCurrencyCode,									"); //5
		selectQry.append("		a.recvCountryCode,									"); 
		selectQry.append("		a.recvCurrencyCode,									"); 
		selectQry.append("		a.sendModeCode,										"); 
		selectQry.append("		a.programCode,										"); 
		selectQry.append("		a.recvRoleId,										"); //10
		selectQry.append("		a.exchangeRate,										"); //11
		selectQry.append("		a.expiryDate,										"); 
		selectQry.append("		a.createdDate,										"); 
		selectQry.append("		a.createdBy,										"); 
		selectQry.append("		a.updatedBy,										");		
		selectQry.append("		b.conversionRate,									"); //16
		selectQry.append("		b.totalspread										"); //17
		selectQry.append("	FROM													"); 
		selectQry.append("		UserExchangeRate a,(								"); 
		selectQry.append("		SELECT TOP 1 conversionRate,totalspread				"); 
		selectQry.append("		FROM GroupCurrencyRate								"); 
		selectQry.append("	WHERE groupId = ?										"); 
		selectQry.append("		AND sendCountryCode =?								"); 
		selectQry.append("		AND sendCurrencyCode =?								"); 
		selectQry.append("		AND recvCountryCode =?								"); 
		selectQry.append("		AND recvCurrencyCode =?								");		 
		selectQry.append("		AND sendModeCode =?									");
		selectQry.append("		AND programCode =?									");	
		selectQry.append("		AND isActive = 'Y'									");	
		selectQry.append("		AND recordStatus = 'A'								"); 
		selectQry.append("		ORDER BY conversionRate desc , totalspread asc) b	"); 
		selectQry.append("	WHERE													"); 
		selectQry.append("			a.isActive='Y'									"); 
		selectQry.append("		AND a.groupId =?									"); 
		selectQry.append("		AND a.sendCountryCode =?							"); 
		selectQry.append("		AND a.sendCurrencyCode =?							"); 
		selectQry.append("		AND a.recvCountryCode =?							"); 
		selectQry.append("		AND a.recvCurrencyCode =?							");		 
		selectQry.append("		AND a.sendModeCode =?								");
		selectQry.append("		AND a.programCode =?								");		
		selectQry.append("		AND a.expiryDate >= CONVERT(VARCHAR,GETDATE(),102)	");		
		selectQry.append("		AND a.exchangeRate <= b.conversionRate				");		
		
		params.add((String)grpCtryCurrencyInfo.get(1));
		paramTypes.add(0);
		params.add((String)grpCtryCurrencyInfo.get(2));
		paramTypes.add(0);
		params.add((String)grpCtryCurrencyInfo.get(3));
		paramTypes.add(0);
		params.add((String)grpCtryCurrencyInfo.get(4));
		paramTypes.add(0);
		params.add((String)grpCtryCurrencyInfo.get(5));
		paramTypes.add(0);
		params.add((String)grpCtryCurrencyInfo.get(6));
		paramTypes.add(0);
		params.add((String)grpCtryCurrencyInfo.get(7));
		paramTypes.add(0);	

		params.add((String)grpCtryCurrencyInfo.get(1));
		paramTypes.add(0);
		params.add((String)grpCtryCurrencyInfo.get(2));
		paramTypes.add(0);
		params.add((String)grpCtryCurrencyInfo.get(3));
		paramTypes.add(0);
		params.add((String)grpCtryCurrencyInfo.get(4));
		paramTypes.add(0);
		params.add((String)grpCtryCurrencyInfo.get(5));
		paramTypes.add(0);
		params.add((String)grpCtryCurrencyInfo.get(6));
		paramTypes.add(0);
		params.add((String)grpCtryCurrencyInfo.get(7));
		paramTypes.add(0);		
		
		try 
		{
			exchangeRateResult = repository.getRepositoryItems(selectQry, params, paramTypes,(String)grpCtryCurrencyInfo.get(1));
		}
		catch (Throwable t) 
		{
			Logger.log("Error in getUserExchangeRateDetails", "GroupCurrencyRate.java", "GroupCurrencyRate", t, Logger.CRITICAL);
		}
		finally
		{
			selectQry	= null;
			params		= null;
			paramTypes	= null;

		}
		return exchangeRateResult;
	}
	
public TransactionDataObj getGroupFeeTaxBreakUp(TransactionDataObj txnObj) {
		
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
		
		double feeamount		= Double.parseDouble(txnObj.getTotalFee());
		double netConvRate      = Double.parseDouble(txnObj.getNetConversionRate());
		feeamount = feeamount * netConvRate;
		double roundFeeAmount	= Math.ceil(feeamount);	
				
		query.append(" SELECT							");		
		query.append("		roleId,						"); //0   
		query.append("		rangeFrom,					");       
		query.append("		rangeTo,					");       
		query.append("		compoundType,				");       
		query.append("		defaultFeeTaxFlat,			");       
		query.append("		feeTax,						"); //5   
		query.append("		feeTaxFlatPercFlag,			");       
		query.append("		eduCessTax,					");       
		query.append("		eduCessFlatPercFlag,		");       
		query.append("		highEduCessTax,				");       
		query.append("		highEduCessFlatPercFlag,	"); //10  
		query.append("		maxFeeTaxAllowed,			"); //11  
		query.append("		maxfeeTaxAllowedApplicable	");       
		query.append(" FROM 							"); 
		query.append(" 		GroupFeeTaxBreakUp			"); 
		query.append(" WHERE 							"); 
		query.append("			?						");
		query.append(" BETWEEN rangeFrom AND rangeTo	");
		query.append(" AND	groupId				= ?		"); 
		query.append(" AND	recordStatus		= 'A'	");
		query.append(" AND	sendCountryCode		= ?		");
		query.append(" AND	sendCurrencyCode	= ?		");
		query.append(" AND	recvCountryCode		= ?		");
		query.append(" AND	recvCurrencyCode	= ?		");
		/*query.append(" AND	sendModeCode		= ?		");
		query.append(" AND	programCode			= ?		");*/
		query.append(" AND	roleId				= ?		");
		//query.append(" AND	receiveModeCode		= ?		");
		query.append(" AND	isActive			= 'Y'	");	
		
		params.add(roundFeeAmount);
		paramTypes.add(4);	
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
		/*params.add(txnObj.getSendModeCode());
		paramTypes.add(0);
		params.add(txnObj.getProgramCode());
		paramTypes.add(0);*/
		params.add(txnObj.getSendRoleId());
		paramTypes.add(0);
		//params.add(txnObj.getReceiveModeCode());
		//paramTypes.add(0);

		try
		{			
			Logger.log("getGroupFeeBreakUp GroupFeeBreakUp query : " + query +  "  \n params:  " + params, "RGFeeBreakUp.java", "FeeBreakUp", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,txnObj.getSendGroupId());
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupFeeBreakUp GroupFeeBreakUp", "RGFeeBreakUp.java", "FeeBreakUp", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		if(result != null && result.size() > 0)
		{
			Logger.log("Fee TAX define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getReceiveModeCode() + "]", "RGFeeBreakUp.java", "FeeBreakUp", null, Logger.WARNING);
			
			String [] temp	= (String [])result.get(0);
			//txnObj.setFeeDefine(true);
			
			lowerLimt				= temp[1] == null ? "" :	temp[1];
			compoundType			= temp[3] == null ? "" :	temp[3];
			defaultFeeTaxFlat		= temp[4] == null ? "" :	temp[4];
			feeTax					= temp[5] == null ? "" :	temp[5];
			feeTaxFlatPercFlag		= temp[6] == null ? "" :	temp[6];
			eduCessTax				= temp[7] == null ? "" :	temp[7];
			eduCessFlatPercFlag		= temp[8] == null ? "" :	temp[8];
			highEduCessTax			= temp[9] == null ? "" :	temp[9];
			highEduCessFlatPercFlag	= temp[10] == null ? "" :	temp[10];
			maxFeeTaxAllowed		= temp[11] == null ? "" :	temp[11];
			maxFeeTaxAllowedApplicable = temp[12] == null ? "" : temp[12];
			
			defaultFeeTaxFlatD	= Double.parseDouble(defaultFeeTaxFlat);
			feeTaxD				= Double.parseDouble(feeTax);
			eduCessD			= Double.parseDouble(eduCessTax);
			higherEduCessD		= Double.parseDouble(highEduCessTax);			
			lowerLimtD			= Double.parseDouble(lowerLimt);			
			
			if(maxFeeTaxAllowedApplicable.equals("Y"))
				maxFeeTaxAllowedD = Double.parseDouble(maxFeeTaxAllowed);//6000

			if(feeTaxFlatPercFlag.equals("P") && compoundType.equals("OR"))
			{
				payAmtMinusLowerLimitD	= feeamount;
				computedFeeTaxD		= feeTaxD * payAmtMinusLowerLimitD;
				feeTaxAmtD				= defaultFeeTaxFlatD > computedFeeTaxD ? defaultFeeTaxFlatD : computedFeeTaxD;
			}
			else if(feeTaxFlatPercFlag.equals("P") && compoundType.equals("AND"))
			{
				payAmtMinusLowerLimitD	= feeamount - (lowerLimtD - 1);
				computedFeeTaxD		= feeTaxD * payAmtMinusLowerLimitD;
				feeTaxAmtD				= defaultFeeTaxFlatD + computedFeeTaxD;
			}
			else if(feeTaxFlatPercFlag.equals("F") && compoundType.equals("OR"))
			{
				//payAmtMinusLowerLimitD	= payAmountBeforeTaxD;
				computedFeeTaxD		= feeTaxD;
				feeTaxAmtD				= defaultFeeTaxFlatD > computedFeeTaxD ? defaultFeeTaxFlatD : computedFeeTaxD;
			}
			else if(feeTaxFlatPercFlag.equals("F") && compoundType.equals("AND"))
			{
				//payAmtMinusLowerLimitD	= payAmountBeforeTaxD - (lowerLimtD - 1);
				computedFeeTaxD		= feeTaxD;
				feeTaxAmtD				= defaultFeeTaxFlatD + computedFeeTaxD;
			}
			
			DecimalFormat df = new DecimalFormat("0.00");
			//DecimalFormat df			= new DecimalFormat("#.00#############"); // added by Rohan Lad to match client requirement of no rounding off given on email 12/Dec/2024

			if(maxFeeTaxAllowedApplicable.equals("Y"))
				feeTaxAmtD = feeTaxAmtD > maxFeeTaxAllowedD ? maxFeeTaxAllowedD : feeTaxAmtD;

			feeTaxAmt	= df.format(feeTaxAmtD);
			feeTaxAmtD	= Double.parseDouble(feeTaxAmt);

			if(eduCessFlatPercFlag.equals("P"))
				eduCessAmtD = eduCessD * feeTaxAmtD;
			else if(eduCessFlatPercFlag.equals("F"))
				eduCessAmtD = eduCessD;

			eduCessTaxAmt = df.format(eduCessAmtD);
			eduCessAmtD = Double.parseDouble(eduCessTaxAmt);

			if(highEduCessFlatPercFlag.equals("P"))
				higherEduCessAmtD = higherEduCessD * feeTaxAmtD;
			else if(highEduCessFlatPercFlag.equals("F"))
				higherEduCessAmtD = higherEduCessD;

			highEduCessTaxAmt = df.format(higherEduCessAmtD);
			higherEduCessAmtD = Double.parseDouble(highEduCessTaxAmt);

			totalEduCess = "" + Math.round(eduCessAmtD + higherEduCessAmtD);
			
			//strFeeiceTax = Double.toString((Double.parseDouble("" + Math.round(feeTaxAmtD)) + Double.parseDouble("" + totalEduCess)));
			
			strFeeTax = Double.toString((Double.parseDouble("" + feeTaxAmtD) + Double.parseDouble("" + totalEduCess)));
			
			txnObj.setFeeTax(strFeeTax);
			txnObj.setTotalFee(""+feeamount);
			
			
			Logger.log("Fee TAX define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getReceiveModeCode() + "] txnObj.getFeeTax() : " + txnObj.getFeeTax(), "RGFeeBreakUp.java", "FeeBreakUp", null, Logger.WARNING);			
		}else {
			txnObj.setFeeTax("0");
		}		

		return txnObj;
	}
	
	public ArrayList getBulkCurrencyRate(String groupId)
	{     
		ArrayList result			= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();

		try
		{
			insQry.append(" SELECT 										");
			insQry.append("		a.groupId,								");//0
			insQry.append("		a.sendCountryCode,						");//1
			insQry.append("		a.sendCurrencyCode,						");//2
			insQry.append("		a.recvCountryCode,  					");//3
			insQry.append("		a.recvCurrencyCode,						");//4
			insQry.append("		a.conversionRate,						");//5
			insQry.append("		a.sendModeCode,							");//6
			insQry.append("		a.recordStatus,							");//7
			insQry.append("		b.country as SendCountry,				");//8
			insQry.append("		c.country as RecvCountry				");//9
			insQry.append("	FROM										");
			insQry.append("		(SELECT GroupCurrencyRate.*,			");
			insQry.append("		ROW_NUMBER()							");
			insQry.append("	OVER(										");
			insQry.append("	PARTITION BY								");
			insQry.append("		sendCountryCode,						");
			insQry.append("		sendCurrencyCode,						");
			insQry.append("		recvCountryCode,						");
			insQry.append("		recvCurrencyCode						");
			insQry.append("	ORDER BY									");
			insQry.append("		sendModeCode)							");
			insQry.append("	AS											");
			insQry.append("		RN FROM GroupCurrencyRate)				");
			insQry.append("		as a,Country b,Country c				");
			insQry.append("	WHERE										");
			insQry.append("		RN = 1									");
			insQry.append("		AND groupId = ?							");
			insQry.append("		AND roleId = 2							");
			insQry.append("		AND recordStatus = 'A'					");
			insQry.append("		AND a.isActive  = 'Y'					");
			insQry.append("		AND a.sendCountryCode = b.countryCode	");
			insQry.append("		AND a.recvCountryCode = c.countryCode	");
			insQry.append("	ORDER BY									");
			insQry.append("		sendModeCode							");

			params.add(groupId);//groupId
			paramTypes.add(0);

			try 
			{
				result = repository.getRepositoryItems(insQry, params, paramTypes,groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getBulkCurrencyRate", "GroupCurrencyRate.java", "GroupCurrencyRate", t, Logger.CRITICAL);
			}
			
		}
		catch(Throwable t)
		{
			Logger.log("Error in getBulkCurrencyRate", "GroupCurrencyRate.java", "GroupCurrencyRate", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			insQry     = null;
		}
		return result;
	}		
	
	public int groupCurrencyBulkModifyMaker(ArrayList bulkData)
	{    
		ArrayList quries								= new ArrayList();
		ArrayList<ArrayList<Object>> paramsList			= new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList	= new ArrayList<ArrayList<Integer>>();		
		ArrayList<Object> params						= new ArrayList<Object>();
		ArrayList<Integer> paramTypes					= new ArrayList<Integer>();
		StringBuffer insQry								= new StringBuffer();
		StringBuffer updQry 							= new StringBuffer();
		int insertResult    							= -1;

		try
		{
			for(int x=0; x < bulkData.size(); x = x+7)
			{
				updQry		= new StringBuffer();
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				updQry.append(" UPDATE GroupCurrencyRate		");
				updQry.append("	SET	conversionRate = ?,			");
				updQry.append("		updatedBy = ?,				");
				updQry.append("		updatedDate = GETDATE()		");
				updQry.append(" WHERE							");
				updQry.append("		groupId = ?					");
				updQry.append("		and sendCountryCode = ?		");
				updQry.append("		and sendCurrencyCode = ?	");
				updQry.append("		and recvCountryCode = ?		");
				updQry.append("		and recvCurrencyCode = ?	");
				updQry.append("		and	recordStatus = 'U'		");
				
				params.add((String)bulkData.get(x+0));//newConvRate
				paramTypes.add(0);
				params.add((String)bulkData.get(x+1));//loginId
				paramTypes.add(0);
				params.add((String)bulkData.get(x+2));//grpId
				paramTypes.add(0);
				params.add((String)bulkData.get(x+3));//sndCountryCode
				paramTypes.add(0);
				params.add((String)bulkData.get(x+4));//recCountryCode
				paramTypes.add(0);
				params.add((String)bulkData.get(x+5));//sndCurrCode
				paramTypes.add(0);
				params.add((String)bulkData.get(x+6));//recCurrCode
				paramTypes.add(0);

				quries.add(updQry.toString());
				paramsList.add(params);
				paramTypesList.add(paramTypes);

				insQry		= new StringBuffer();
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				insQry.append(" INSERT INTO  GroupCurrencyRate 			");
				insQry.append("		      (currRateId,					");//1
				insQry.append("		      groupId,						");//2
				insQry.append("		      recordStatus,					");//3
				insQry.append("		      sendCountryCode,				");//4
				insQry.append("		      sendCurrencyCode,				");//5
				insQry.append("		      recvCountryCode,				");//6
				insQry.append("		      recvCurrencyCode,				");//7
				insQry.append("		      sendModeCode,					");//8
				insQry.append("		      programCode,					");//9
				insQry.append("		      roleId,						");//10
				insQry.append("		      rangeFrom,					");//11
				insQry.append("		      rangeTo,						");//12
				insQry.append("		      conversionRate,				");//13
				insQry.append("		      groupTxnSpread,				");//14
				insQry.append("		      isGroupSpreadApplicable,		");//15
				insQry.append("		      rgTxnSpread,					");//16
				insQry.append("		      isRGSpreadApplicable,			");//17
				insQry.append("		      totalspread,					");//18
				insQry.append("		      flatPercFlag,					");//19
				insQry.append("		      groupConvSpread,				");//20
				insQry.append("		      isGroupConvSpreadApplicable,	");//21
				insQry.append("		      rgConvSpread,					");//22
				insQry.append("		      isRGConvSpreadApplicable,		");//23
				insQry.append("		      totalConvSpread,				");//24
				insQry.append("		      isActive,						");//25
				insQry.append("		      updatedBy,					");//26
				insQry.append("		      updatedDate,					");//27
				insQry.append("		      outwardFlag)					");//30
				insQry.append("		      (								");
				insQry.append("	SELECT 									");
				insQry.append("		      currRateId,					");//1
				insQry.append("		      groupId,						");//2
				insQry.append("		      'U',							");//3
				insQry.append("		      sendCountryCode,				");//4
				insQry.append("		      sendcurrencyCode,				");//5
				insQry.append("		      recvcountrycode,				");//6
				insQry.append("		      recvCurrencyCode,				");//7
				insQry.append("		      sendModeCode,					");//8
				insQry.append("		      programCode,					");//9
				insQry.append("		      roleid,						");//10
				insQry.append("		      rangefrom,					");//11
				insQry.append("		      rangeTo,						");//12
				insQry.append("		      ?,							");//13
				insQry.append("		      groupTxnSpread,				");//14
				insQry.append("		      isGroupSpreadApplicable,		");//15
				insQry.append("		      rgTxnSpread,					");//16
				insQry.append("		      isRGSpreadApplicable,			");//17
				insQry.append("		      totalspread,					");//18
				insQry.append("		      flatPercFlag,					");//19
				insQry.append("		      groupConvSpread,				");//20
				insQry.append("		      isGroupConvSpreadApplicable,	");//21
				insQry.append("		      rgConvSpread,					");//22
				insQry.append("		      isRGConvSpreadApplicable,		");//23
				insQry.append("		      totalConvSpread,				");//24
				insQry.append("		      isActive,						");//25
				insQry.append("		      ?,							");//26
				insQry.append("		      GETDATE(),					");//27
				insQry.append("		      outwardFlag					");//30
				insQry.append("	FROM									");
				insQry.append("			  GroupCurrencyRate				");
				insQry.append("	WHERE									");
				insQry.append("		      sendCountryCode = ?			");
				insQry.append("		 and  sendcurrencyCode = ?			");
				insQry.append("		 and  recvcountrycode = ?			");
				insQry.append("		 and  recvCurrencyCode = ?			");
				insQry.append("		 and  groupId = ?					");
				insQry.append("		 and  isActive = 'Y'				");
				insQry.append("		 and  currRateId not in (			");
				insQry.append("	SELECT 									");
				insQry.append("		      currRateId					");
				insQry.append("	FROM	  								");
				insQry.append("		      GroupCurrencyRate				");
				insQry.append("	WHERE									");
				insQry.append("		      recordStatus ='U'))			");
	
				params.add((String)bulkData.get(x+0));//newConvRate
				paramTypes.add(0);
				params.add((String)bulkData.get(x+1));//loginId
				paramTypes.add(0);
				params.add((String)bulkData.get(x+3));//sndCountryCode
				paramTypes.add(0);
				params.add((String)bulkData.get(x+4));//sendCurrCode
				paramTypes.add(0);
				params.add((String)bulkData.get(x+5));//recCountryCode
				paramTypes.add(0);
				params.add((String)bulkData.get(x+6));//recCurrCode
				paramTypes.add(0);
				params.add((String)bulkData.get(x+2));//grpId
				paramTypes.add(0);
				
				quries.add(insQry.toString());
				paramsList.add(params);
				paramTypesList.add(paramTypes);
							
			}
			try 
			{
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)bulkData.get(2));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in groupCurrencyBulkModifyMaker", "GroupCurrencyRate.java", "GroupCurrencyRate", t, Logger.CRITICAL);
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in groupCurrencyBulkModifyMaker", "GroupCurrencyRate.java", "GroupCurrencyRate", t, Logger.CRITICAL);
			insertResult = -1;
		}
		finally
		{
			paramsList      = null;
			paramTypesList  = null;
			quries      = null;
			params      = null;
			paramTypes  = null;
			updQry      = null;
			insQry      = null;
		}

		return insertResult;
	}		

	public ArrayList getUserExchangeRateData(String groupId,String userId,String loginId,String roleId)
	{

		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result=new ArrayList();

		StringBuffer query 				= new StringBuffer();		

		query.append(" SELECT									 ");
		query.append("      a.userExRateId,						 ");//1
		query.append("		a.sendCountryCode,					 ");//2
		query.append("		a.sendCurrencyCode,					 ");//3
		query.append("		a.exchangeRate,						 ");//4
		query.append("		CONVERT(VARCHAR(10),a.expiryDate,120) expiryDate, ");//5
		query.append("		a.programCode,						 ");//6
		query.append("		c.sendModeDesc,						 ");//7
		query.append("		b.country,							 ");//8
		query.append("		e.currency,							 ");//9
		query.append("		a.isActive,							 ");//10
		query.append("		a.sendModeCode						 ");//11
		query.append(" FROM										 ");
		query.append("		UserExchangeRate a,					 ");
		query.append("		Country b,							 ");
		query.append("		SendMode c,							 ");
		query.append("		Program d,							 ");
		query.append("		Currency e 							 ");
		query.append(" WHERE		 							 ");
		query.append("		a.sendCountryCode = b.countryCode    ");
		query.append("AND   a.sendCurrencyCode =e.currencyCode   ");
		query.append("AND   a.sendModeCode =c.sendModeCode       ");
		query.append("AND   a.programCode =d.programCode         ");
		query.append("AND	groupId=?			                 ");
		query.append("AND	userId=?			                 ");
		query.append("AND   loginId=?			                 ");
		query.append("AND   sendRoleId=?		                 ");

		params.add(groupId);
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);
		params.add(loginId);
		paramTypes.add(0);
		params.add(roleId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in myExchangeRate", "GroupCurrencyRate.java", "GroupCurrencyRate", t, Logger.CRITICAL);
		}
		finally
		{	
			query	   = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}

	public int addUserExchangeRate(ArrayList exchangeRateDetailsList )
	{
		
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;	
		int result                      = 1;
		try
		{
			insQry.append("	INSERT INTO  UserExchangeRate(	     ");	
			insQry.append("	 groupId,							 "); //1
			insQry.append("	 userId,							 "); //2
			insQry.append("	 loginId,							 "); //3
			insQry.append("	 sendRoleId,						 ");//4 
			insQry.append("	 sendCountryCode,					 "); //5
			insQry.append("	 sendCurrencyCode,					 "); //6
			insQry.append("	 recvCountryCode,					 "); //7
			insQry.append("	 recvCurrencyCode,					 "); //8
			insQry.append("	 sendModeCode,						 "); //9
			insQry.append("	 programCode,						 "); //10
			insQry.append("	 recvRoleId,						 "); //11
			insQry.append("	 exchangeRate,						 "); //12
			insQry.append("	 expiryDate,						 "); //13
			insQry.append("	  createdDate,						 "); //14
			insQry.append("	 createdBy,							 "); //15
			insQry.append("	 updatedDate,						 "); //16
			insQry.append("	 updatedBy,							 "); //17
			insQry.append("	 isActive							 )"); //18		
			insQry.append("	 VALUES(							 "); //values
			insQry.append("	 ?,							         "); //1
			insQry.append("	 ?,							         "); //2
			insQry.append("	 ?,							         "); //3
			insQry.append("	 ?,							         "); //4
			insQry.append("	 ?,							         "); //5
			insQry.append("	 ?,							         "); //6
			insQry.append("	 ?,							         "); //7
			insQry.append("	 ?,							         "); //8
			insQry.append("	 ?,							         "); //9
			insQry.append("	 ?,							         "); //10
			insQry.append("	 ?,							         "); //11
			insQry.append("	 ?,							         "); //12
			insQry.append("	 ?,							         "); //13
			insQry.append("	 GETDATE(),							 "); //14
			insQry.append("	 ?,							         "); //15
			insQry.append("	 ?,							         "); //16
			insQry.append("	 ?,							         "); //17
			insQry.append("	 ?							        )"); //18


			params.add(((String)exchangeRateDetailsList.get(0)));
			paramTypes.add(0);
			params.add((String)exchangeRateDetailsList.get(1));
			paramTypes.add(0);
			params.add(((String)exchangeRateDetailsList.get(2)));
			paramTypes.add(0);
			params.add((String)exchangeRateDetailsList.get(3));
			paramTypes.add(0);
			params.add((String)exchangeRateDetailsList.get(4));
			paramTypes.add(0);
			params.add(((String)exchangeRateDetailsList.get(5)));
			paramTypes.add(0);
			params.add((String)exchangeRateDetailsList.get(6));
			paramTypes.add(0);
			params.add(((String)exchangeRateDetailsList.get(7)));
			paramTypes.add(0);
			params.add((String)exchangeRateDetailsList.get(8));
			paramTypes.add(0);
			params.add((String)exchangeRateDetailsList.get(9));
			paramTypes.add(0);


			params.add(((String)exchangeRateDetailsList.get(10)));
			paramTypes.add(0);
			params.add((String)exchangeRateDetailsList.get(11));
			paramTypes.add(0);
			params.add(((String)exchangeRateDetailsList.get(12)));
			paramTypes.add(0);
			params.add((String)exchangeRateDetailsList.get(13));
			paramTypes.add(0);
			params.add((String)exchangeRateDetailsList.get(14));
			paramTypes.add(0);

			params.add((String)exchangeRateDetailsList.get(15));
			paramTypes.add(0);
			params.add((String)exchangeRateDetailsList.get(16));
			paramTypes.add(0);
			
			try 
			{
				insertResult = repository.executeQuery(insQry, params, paramTypes,((String)exchangeRateDetailsList.get(0)));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in addExchangeRateDetailsAction", "GroupCurrencyRate.java", "GroupCurrencyRate", t, Logger.CRITICAL);
				insertResult = -1;
			}		
		}
		catch(Throwable t)
		{
			Logger.log("Error in addExchangeRateDetailsAction", "GroupCurrencyRate.java", "GroupCurrencyRate",t, Logger.CRITICAL);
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

	public int userExchangeRateisActiveStatusUpdate(String groupId,String userId,String loginId,ArrayList ExchangeRateInfo)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry		        = new StringBuffer();
	    int updateResult		        = -1;
	    int result                      = 1;
		try
		{
			if (result != -9)
			{
				updQry.append(" UPDATE UserExchangeRate SET		");
				updQry.append("			isActive='N'			");
				updQry.append(" WHERE	userExRateId = ?		");
				updQry.append(" AND 	groupId = ?		        ");
				updQry.append(" AND 	userId = ?		        ");
				updQry.append(" AND 	loginId = ?		        ");

				params.add(((String)ExchangeRateInfo.get(0)));
				paramTypes.add(0);
				params.add(((String)groupId));
				paramTypes.add(0);
				params.add(((String)userId));
				paramTypes.add(0);
				params.add(((String)loginId));
				paramTypes.add(0);
		
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,((String)groupId));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in exchangeRateStatusUpdate", "GroupCurrencyRate.java", "GroupCurrencyRate", t, Logger.CRITICAL);
					updateResult = -1;
				}
			}
			else
			{
				updateResult = result;
			}	
		}
		catch(Throwable t)
		{
			Logger.log("Error in exchangeRateStatusUpdate", "GroupCurrencyRate.java", "GroupCurrencyRate", t, Logger.CRITICAL);
			updateResult = -1;
		}
		finally
		{
			params     = null;
			paramTypes = null;
			updQry     = null;
		}		
		return updateResult;
	}

	public ArrayList getUserExchangeRateDataForReport(ArrayList exchangeRateInfoList)
		{

		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result=new ArrayList();

		StringBuffer query 				= new StringBuffer();		
		
		query.append(" SELECT									 ");
		query.append("      userExRateId,						 ");//1
		query.append("		groupId,							 ");//2
		query.append("		userId,								 ");//3
		query.append("		loginId,							 ");//4
		query.append("		sendRoleId,						     ");//5
		query.append("		sendCountryCode,					 ");//6
		query.append("		sendCurrencyCode,					 ");//7
		query.append("		recvCountryCode,					 ");//8
		query.append("		recvCountryCode,					 ");//9
		query.append("		sendModeCode,						 ");//10
		query.append("		programCode,						 ");//10
		query.append("		recvRoleId,						     ");//10
		query.append("		exchangeRate,					     ");//11
		query.append("		CONVERT(VARCHAR(10),expiryDate,120) expiryDate,");//12
		query.append("		createdDate,						 ");//13
		query.append("		createdBy,						     ");//14
		query.append("		updatedDate,					     ");//15
		query.append("		updatedBy,						     ");//16
		query.append("		isActive						     ");//17

		query.append(" FROM										 ");
		query.append("		UserExchangeRate 					 ");
		query.append(" WHERE		 							 ");
		query.append("		groupId=?							 ");
		query.append("AND	sendCountryCode=?					 ");
		query.append("AND   sendCurrencyCode=?					 ");
		query.append("AND   sendModeCode=?						 ");
		query.append("AND   recvCountryCode=?					 ");
		query.append("AND	recvCurrencyCode=?			         ");
		
		if(!((String)exchangeRateInfoList.get(6)).equals(""))
		{
		query.append("AND	exchangeRate> ?						 ");		
		}

		if(!((String)exchangeRateInfoList.get(7)).equals(""))
		{
			query.append("AND   isActive=?						");		
		}

		query.append("AND   expiryDate							");
		query.append("BETWEEN									");
		query.append("CONVERT(VARCHAR,?,105)		            ");
		query.append("AND										");
		query.append("CONVERT(VARCHAR,?,105)		            ");		

		params.add(exchangeRateInfoList.get(0));
		paramTypes.add(0);
		params.add(exchangeRateInfoList.get(1));
		paramTypes.add(0);
		params.add(exchangeRateInfoList.get(2));
		paramTypes.add(0);
		params.add(exchangeRateInfoList.get(3));
		paramTypes.add(0);
		params.add(exchangeRateInfoList.get(4));
		paramTypes.add(0);
		params.add(exchangeRateInfoList.get(5));
		paramTypes.add(0);

		if(!((String)exchangeRateInfoList.get(6)).equals(""))
		{		
		params.add(exchangeRateInfoList.get(6));
		paramTypes.add(0);
		}

		if(!((String)exchangeRateInfoList.get(7)).equals(""))
		{		
		params.add(exchangeRateInfoList.get(7));
		paramTypes.add(0);
		}

		params.add(exchangeRateInfoList.get(8));
		paramTypes.add(0);
		params.add(exchangeRateInfoList.get(9));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)exchangeRateInfoList.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getExchangeRateDataForReport", "GroupCurrencyRate.jsp", "GroupCurrencyRate", t, Logger.CRITICAL);
		}
		finally
		{	
			query	   = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	public ArrayList<String []> getExchangeRate(String groupId,String sendModeCode,String programCode)
	{
		StringBuffer query				= new  StringBuffer();
		ArrayList<String []> result		= new  ArrayList<String []>();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT                      	  							 ");
		query.append("     	sendCountryCode,      								 ");
		query.append("     	sendCurrencyCode,     								 ");
		query.append("     	recvCountryCode,      								 ");
		query.append("     	recvCurrencyCode,     								 ");
		query.append("     	conversionRate,       								 ");
		query.append("     	totalspread,           								 ");
		query.append("     	CONVERT(VARCHAR(20), updatedDate, 113) ,programCode  ");
		query.append(" FROM                    		  							 ");
		query.append("		(SELECT                       						 ");
		query.append("			a.*,											 ");
		query.append("          ROW_NUMBER()   		  							 ");
		query.append("				OVER (PARTITION BY                       	 ");
		query.append("					sendCountryCode, sendCurrencyCode, recvCountryCode, recvCurrencyCode			 ");
		query.append("					ORDER BY CAST(ROUND(conversionRate-(conversionrate * totalspread),2,1) AS DECIMAL(10,5)) DESC ");
		query.append("		) As RN												 ");
		query.append("		FROM                      					 		 ");
		query.append("			GroupCurrencyRate a,Country b     				 ");
		query.append("		WHERE							  					 ");
		query.append("			a.sendCountryCode = b.countryCode				 ");
		query.append("		AND groupId = ?                  					 ");
		
		if(!sendModeCode.equals(""))
			query.append("		AND sendModeCode = ?								 ");
		
		query.append("		AND programCode = ?									 ");
		query.append("		AND a.isActive ='Y' 								 ");
		query.append("		AND b.isActive ='Y' 								 ");
		query.append("		AND recordStatus = 'A'      						 ");
		query.append("		) As currRate						 		 		 ");
		query.append(" WHERE							  						 ");
		query.append("		RN=1							  					 ");
		query.append("		ORDER BY sendModeCode							  	 ");

		params.add(groupId);
		paramTypes.add(0);
		if(!sendModeCode.equals(""))
		{
			params.add(sendModeCode);
			paramTypes.add(0);
		}
		
		params.add(programCode);
		paramTypes.add(0);

		try	
		{
			result=repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("ERROR IN getExchangeRate", "GroupCurrencyRate.java", "GroupCurrencyRate", t, Logger.CRITICAL);
		}

		return result;
	}
	
	public ArrayList getExchangeRate(String sendGroupId, String sendCountryCode, String sendCurrencyCode, String recvCountryCode, String recvCurrencyCode, String sendModeCode, String programCode, String minMax, String sendRoleId)
	{	
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
		
		query.append(" SELECT TOP 1							");  		
		query.append("		conversionRate,					"); 
		query.append("		groupTxnSpread,					"); 
		query.append("		isGroupSpreadApplicable,		"); 
		query.append("		rgTxnSpread,					"); 
		query.append("		isRGSpreadApplicable,			"); 
		query.append("		totalSpread,					"); 
		query.append("		flatPercFlag,					"); 
		query.append("		groupConvSpread,				"); 
		query.append("		isGroupConvSpreadApplicable,	");  
		query.append("		rgConvSpread,					"); 
		query.append("		isRGConvSpreadApplicable,		"); 
		query.append("		totalConvSpread					"); 
		query.append(" FROM 								"); 
		query.append(" 		GroupCurrencyRate				"); 
		query.append(" WHERE 							"); 
		query.append(" 		groupId				= ?		"); 
		query.append(" AND	sendCountryCode		= ?		");
		query.append(" AND	sendCurrencyCode	= ?		");
		query.append(" AND	recvCountryCode		= ?		");
		query.append(" AND	recvCurrencyCode	= ?		");
		query.append(" AND	sendModeCode		= ?		");
		query.append(" AND	programCode			= ?		");
		query.append(" AND	roleId				= ?		");
		query.append(" AND	recordStatus		= 'A'	");
		query.append(" ORDER BY							");
		query.append(" 		CASE WHEN UPPER(?) = 'MIN' THEN CAST(ROUND(conversionRate-(conversionrate * totalspread),2,1) AS DECIMAL(10,5)) END ASC,	");
		query.append(" 		CASE WHEN UPPER(?) = 'MAX' THEN CAST(ROUND(conversionRate-(conversionrate * totalspread),2,1) AS DECIMAL(10,5)) END DESC	");

		params.add(sendGroupId);
		paramTypes.add(0);
		params.add(sendCountryCode);
		paramTypes.add(0);
		params.add(sendCurrencyCode);
		paramTypes.add(0);
		params.add(recvCountryCode);
		paramTypes.add(0);
		params.add(recvCurrencyCode);
		paramTypes.add(0);
		params.add(sendModeCode);
		paramTypes.add(0);
		params.add(programCode);
		paramTypes.add(0);
		params.add(sendRoleId);
		paramTypes.add(0);
		params.add(minMax);
		paramTypes.add(0);
		params.add(minMax);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,sendGroupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getExchangeRate GroupExchangeRate", "RGExchangeRate.java", "ExchangeRate", t, Logger.CRITICAL);
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}

		return result;
	}
	
	public ArrayList getCurrencyRateSlabDetails(ArrayList inputData)
	{
		StringBuffer query 	= new StringBuffer();
		ArrayList result 	= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT							");
		query.append("		rangeFrom,					");
		query.append("		rangeTo,					");
		query.append("		conversionRate,				");
		query.append("		groupTxnSpread,				");
		query.append("		isGroupSpreadApplicable,	");
		query.append("		rgTxnSpread,				");
		query.append("		isRGSpreadApplicable,		");
		query.append("		totalSpread,				");
		query.append("		flatPercFlag,				");
		query.append("		groupConvSpread,			");
		query.append("		isGroupConvSpreadApplicable,");
		query.append("		rgConvSpread,				");
		query.append("		isRGConvSpreadApplicable,	");
		query.append("		totalConvSpread				");
		query.append(" FROM								");
		query.append("		GroupCurrencyRate			");
		query.append(" WHERE							");
		query.append("		groupId = ?					");
		query.append(" AND	sendCountryCode = ?			");
		query.append(" AND	sendCurrencyCode = ?		");
		query.append(" AND	recvCountryCode = ?			");
		query.append(" AND	recvCurrencyCode = ?		");
		query.append(" AND	sendModeCode = ?			");
		query.append(" AND	programCode = ?				");
		query.append(" AND	isActive = 'Y'				");
		query.append(" AND	roleId = 2					");
		query.append(" ORDER BY rangeFrom, rangeTo asc	");

		params.add((String)inputData.get(0));
		paramTypes.add(0);
		params.add((String)inputData.get(1));
		paramTypes.add(0);
		params.add((String)inputData.get(2));
		paramTypes.add(0);
		params.add((String)inputData.get(3));
		paramTypes.add(0);
		params.add((String)inputData.get(4));
		paramTypes.add(0);
		params.add((String)inputData.get(5));
		paramTypes.add(0);
		params.add((String)inputData.get(6));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)inputData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCurrencyRateSlabDetails", "GroupCurrencyRate.java", "GroupCurrencyRate", t, Logger.CRITICAL);
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getGroupActiveSlabDetails(String groupId)
	{
		StringBuffer query 	= new StringBuffer();
		ArrayList result 	= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT							");
		query.append("		a.currRateId,				");
		query.append("		a.groupId,					");
		query.append("		a.sendCountryCode,			");
		query.append("		a.sendCurrencyCode,			");
		query.append("		a.recvCountryCode,			");
		query.append("		a.recvCurrencyCode,			");
		query.append("		a.sendModeCode,				");
		query.append("		a.programCode,				");
		query.append("		a.roleId,					");
		query.append("		a.rangeFrom,				");
		query.append("		a.rangeTo,					");
		query.append("		a.conversionRate,			");
		query.append("		a.groupTxnSpread,			");
		query.append("		a.isGroupSpreadApplicable,	");
		query.append("		a.rgTxnSpread,				");
		query.append("		a.isRGSpreadApplicable,		");
		query.append("		a.totalSpread,				");
		query.append("		a.flatPercFlag,				");
		query.append("		b.roleName,					");
		query.append("		b.roleType,					");
		query.append("		a.outwardFlag,				");
		query.append("		d.country					");
		query.append(" FROM								");
		query.append("		GroupCurrencyRate a,		");
		query.append("		role_mst b,					");
		query.append("		GroupCountryCurrency c,		");
		query.append("		Country d					");
		query.append(" WHERE							");
		query.append("		a.roleId = b.roleId			");
		query.append(" AND	a.sendCountryCode = c.countryCode	");
		query.append(" AND	a.sendCountryCode = d.countryCode	");
		query.append(" AND	a.groupId = c.groupId 		");
		query.append(" AND  c.isActive = 'Y'			");
		query.append(" AND	a.isActive = 'Y'			");
		query.append(" AND	d.isActive = 'Y'			");
		query.append(" AND	a.groupId  = ?				");
		query.append(" AND	a.recordStatus = 'A'		");
		query.append(" ORDER BY d.displayOrder, a.sendCountryCode, a.sendCurrencyCode, a.sendModeCode, a.programCode, a.roleId, a.rangeFrom	  ");

		params.add(groupId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupActiveSlabDetails", "GroupCurrencyRate.java", "GroupCurrencyRate", t, Logger.CRITICAL);
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;
		}

		return result;
	}

	public int addExchangeRate(ArrayList exRateList)
	{   
		ArrayList quries								= new ArrayList();
		ArrayList<ArrayList<Object>> paramsList 		= new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList 	= new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;		

		try
		{
		
			for(int i=1;i<exRateList.size();i=i+4)
			{
				insQry		= new StringBuffer();		

				insQry.append(" INSERT INTO ExRateTracker 	");
				insQry.append("		(						");
				insQry.append("		comptCode,				");
				insQry.append("		comptName,				");
				insQry.append("		countryCode,			");
				insQry.append("		exchangeRate,			");
				insQry.append("		createdDate				");
				insQry.append("		)						");
				insQry.append("		VALUES (				");
				insQry.append("     ? ,						");
				insQry.append("     ? ,						");
				insQry.append("     ? ,						");
				insQry.append("     ? ,						");
				insQry.append("     GETDATE() 				");
				insQry.append("				)				");

				quries.add(insQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
					

				params.add((String)exRateList.get(i+0));
				paramTypes.add(0);
				params.add((String)exRateList.get(i+1));
				paramTypes.add(0);
				params.add((String)exRateList.get(i+2));
				paramTypes.add(0);
				params.add((String)exRateList.get(i+3));
				paramTypes.add(0);
		
				paramsList.add(params);
				paramTypesList.add(paramTypes);

			}		
			try 
			{
				//Logger.log("addExchangeRate : "+insQry.toString(), "Activity.java", "Activity", null, Logger.INFO);
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)exRateList.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in addExchangeRate", "GroupCurrencyRate.java", "GroupCurrencyRate", t, Logger.CRITICAL);

			}	
		}
		catch(Throwable t)
		{
			Logger.log("Error in addExchangeRate", "GroupCurrencyRate.java", "GroupCurrencyRate", t, Logger.CRITICAL);

		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			insQry 		= null;			
		}

		return insertResult;
	}
	
	public ArrayList getLatestExRateList(ArrayList exRateList)
	{
		StringBuffer query 	= new StringBuffer();
		ArrayList result 	= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT											");
		query.append("		a.extId,									");
		query.append("		a.comptCode,								");
		query.append("		a.comptName,								");
		query.append("		a.countryCode,								");
		query.append("		a.exchangeRate,								");
		query.append("		a.createdDate								");
		query.append(" FROM												");
		query.append("		 ExRateTracker a						");
		query.append(" INNER JOIN										");
		query.append("		(											");
		query.append("			SELECT comptCode,						");
		query.append("				   MAX(createdDate)	 AS MaxDateTime ");
		query.append("			FROM   ExRateTracker					");
		query.append("			where countryCode = ?					");
		query.append("			GROUP BY comptCode						");
		query.append("		) b											");
		query.append("	ON  a.comptCode = b.comptCode					");
		query.append("	AND a.createdDate = b.MaxDateTime				");
		query.append("	WHERE a.countryCode = ?							");

		params.add((String)exRateList.get(0));
		paramTypes.add(0);
		params.add((String)exRateList.get(0));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query,params,paramTypes, (String)exRateList.get(1));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getLatestExRateList", "GroupCurrencyRate.java", "GroupCurrencyRate", t, Logger.CRITICAL);
		}
		finally
		{
			query = null;
		}

		return result;
	}
}
