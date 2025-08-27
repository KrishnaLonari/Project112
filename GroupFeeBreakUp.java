/*
 * @(#)GroupFeeBreakUp.java	 24-April-2012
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
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;

import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGSequence;
import com.api.remitGuru.component.util.TransactionDataObj;
import com.api.remitGuru.component.util.dao.SQLRepository;

/**
*  Class Name:			GroupFeeBreakUp

*  Class Description:	This class use to manage GroupFeeBreakUp details.

*  Methods List:       
*  

    public int addGroupFeeBreakUp(ArrayList groupcontactInfo);
	
	public int modifyGroupFeeChecker(ArrayList grpCtryCurrencyInfo);
	
	public ArrayList getGroupFeeBreakUpData(ArrayList feeData);
	
	public int modifyGroupFee(ArrayList grpCtryCurrencyInfo);
	
	public TransactionDataObj computeFee(TransactionDataObj txnObj);
	
	public TransactionDataObj getGroupFeeBreakUp(TransactionDataObj txnObj)
	

*  Method Description:	

*  List of JSPs associated with this class:	 secure/admin/addGroupFeeBreakUpAction.jsp

*  Version:				1.00,  24-April-2012

*  Author:				Shankar
*/

public class GroupFeeBreakUp implements Serializable{
	
	// FBERR1001 = "Fee Not Define."
	private String feeErrCode = "";  //Fee BreakUp Error Code starts from 1001 eg : FBERR1001
	private String feeErrMsg = "";
	private HashMap feeErrParam = new HashMap();

	/**
	 * Stores amount user wishes to transact
	 */
	double  transactionAmt	= 0.0;
	
	float	groupTxnFee   			= 0.0f;
	String	isGroupFeeApplicable	= null;
	float	custTxnFee   			= 0.0f;
	String	isCustFeeApplicable		= null;
	String	flatPercFlag			= null;
	String	feeType					= null;
	double	totalFee				= 0.0;
	DecimalFormat dfExRate 			= new DecimalFormat("#.00###");
	//DecimalFormat dfExRate 			= new DecimalFormat("#.00#############"); // added by Rohan Lad to match client requirement of no rounding off given on email 12/Dec/2024
	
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

	public GroupFeeBreakUp(){

		repository = new SQLRepository();
	}
	
	public int addGroupFeeBreakUp(ArrayList groupcontactInfo)
	{  
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;
		
		try
		{
			RGSequence rgSeq = new RGSequence();
			String feeId = rgSeq.getNextFeeId((String)groupcontactInfo.get(1));
			rgSeq = null;

			insQry.append(" INSERT INTO GroupFeeBreakUp (				            ");
			insQry.append("		feeId,									            ");
			insQry.append("		groupId,								            ");
			insQry.append("		recordStatus,									    ");
			insQry.append("		sendCountryCode,								    ");
			insQry.append("		sendCurrencyCode,							        ");
			insQry.append("		recvCountryCode,							        ");
			insQry.append("		recvCurrencyCode,							        ");
			insQry.append("		sendModeCode,									    ");
			insQry.append("		programCode,									    ");
			insQry.append("		receiveModeCode,								    ");
			insQry.append("		roleId,									            ");
			insQry.append("		rangeFrom,					                        "); 
			insQry.append("		rangeTo,						                    ");
			insQry.append("		groupTxnFee,				                        ");
			insQry.append("		isGroupFeeApplicable,						        ");
			insQry.append("		custTxnFee,								            ");
			insQry.append("		isCustFeeApplicable,							    ");
			insQry.append("		flatPercFlag,								        ");
			insQry.append("		feeType,								        	");
			insQry.append("		isActive,							                ");
			insQry.append("		updatedBy,							                ");
			insQry.append("		updatedDate)						                ");
			insQry.append("	     VALUES ( ?, ?, 'U' , ?, ?, ?, ?, ?, ?, ?, ?,		");
			insQry.append("		?, ?, ?, ?, ?, ?, ?, ?, 'Y', ?, GETDATE())		    ");
									

			params.add(feeId);
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(1));
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(2));
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(3));
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(6));
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(7));
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(4));
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(5));
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(8));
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
			params.add((String)groupcontactInfo.get(18)); //feeType
			paramTypes.add(0);
			params.add((String)groupcontactInfo.get(0));
			paramTypes.add(0);
			
			//Logger.log("addGroupFeeBreakUp()   insQry : " + insQry + "  \n params :"  + params, "GroupFeeBreakUp.java", "GroupFee", null, Logger.CRITICAL);

			try 
			{				
				insertResult = repository.executeQuery(insQry, params, paramTypes, (String)groupcontactInfo.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in addGroupFeeBreakUp()", "GroupFeeBreakUp.java", "GroupFee", t, Logger.CRITICAL);
				insertResult = -1;
			}		
		}
		catch(Throwable t)
		{
			Logger.log("Error in addGroupFeeBreakUp()", "GroupFeeBreakUp.java", "GroupFee", t, Logger.CRITICAL);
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
	
	public int modifyGroupFeeChecker(ArrayList grpCtryCurrencyInfo)
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		StringBuffer updQry		        			 = new StringBuffer();
		StringBuffer delQry		        			 = new StringBuffer();
		ArrayList<Object> params					 = null;
		ArrayList<Integer> paramTypes				 = null;
		int insertResult		        			 = -1;		

		try
		{
			for(int x=1; x < grpCtryCurrencyInfo.size(); x = x+3)
			{
				//Logger.log("X : "+ x + " -     " + (String)grpCtryCurrencyInfo.get(x+1), "GroupFeeBreakUp.java", "GroupFee", null, Logger.INFO);

				if(((String)grpCtryCurrencyInfo.get(x+2)).equals("N"))
				{
					delQry		= new StringBuffer();

					delQry.append(" DELETE FROM  GroupFeeBreakUp 		");
					delQry.append("	WHERE 								");
					delQry.append("		feeId				= ?			");

					quries.add(delQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
			
					params.add((String)grpCtryCurrencyInfo.get(x+1));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					//Logger.log("Delete : "+ delQry.toString() +  "  \n  params : "  + params , "GroupFeeBreakUp.java", "GroupFee", null, Logger.INFO);
				}
				else
				{
					delQry		= new StringBuffer();

					delQry.append(" DELETE FROM  GroupFeeBreakUp 		");
					delQry.append("	WHERE 								");
					delQry.append("		feeId				= (SELECT feeId FROM GroupFeeBreakUp WHERE feeId = ? AND recordStatus = 'U')	");
					delQry.append("	AND	recordStatus		= 'A'		");

					quries.add(delQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
			
					params.add((String)grpCtryCurrencyInfo.get(x+1));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					//Logger.log("Delete Unauthorised : "+ delQry.toString() +  "  \n  params : "  + params , "GroupFeeBreakUp.java", "GroupFee", null, Logger.INFO);

					updQry		= new StringBuffer();

					updQry.append(" UPDATE  GroupFeeBreakUp SET			");
					updQry.append("		recordStatus		= 'A',		");
					updQry.append("		updatedBy			= ? ,		");
					updQry.append("		updatedDate			= GETDATE(),");
					updQry.append("		authorizedBy		= ? ,		");
					updQry.append("		authorizedDate		= GETDATE()	");
					updQry.append("	WHERE 								");
					updQry.append("		feeId				= ?			");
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

					//Logger.log("update to A : "+ updQry.toString() +  "  \n  params : "  + params , "GroupFeeBreakUp.java", "GroupFee", null, Logger.INFO);
				}				
			}	

			try 
			{
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)grpCtryCurrencyInfo.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in modifyGroupFee", "GroupFeeBreakUp.java", "GroupFee", t, Logger.CRITICAL);
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyGroupFee", "GroupFeeBreakUp.java", "GroupFee", t, Logger.CRITICAL);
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
	
	public ArrayList getGroupFeeBreakUpData(ArrayList feeData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		

		query.append(" SELECT									");
		query.append(" 		 a.feeId,							");
		query.append("       a.groupId,							");
		query.append("       a.recordStatus,					");
		query.append("       a.sendCountryCode,					");
		query.append("       a.sendCurrencyCode,				");
		query.append("       a.recvCountryCode,					");
		query.append("       a.recvCurrencyCode,				");
		query.append("       a.sendModeCode,					");
		query.append("       a.programCode,					    ");
		query.append("       a.receiveModeCode,					");
		query.append("       a.roleId,							");
		query.append("       a.rangeFrom,						");
		query.append("       a.rangeTo,							");
		query.append("       a.groupTxnFee,						");
		query.append("       a.isGroupFeeApplicable,			");
		query.append("       a.custTxnFee,						");
		query.append("       a.isCustFeeApplicable,				");
		query.append("       a.flatPercFlag,					");
		query.append("       a.isActive,						");
		query.append("       a.updatedBy,						");
		query.append("       a.updatedDate,						");
		query.append("       a.authorizedBy,					");
		query.append("       a.authorizedDate,					");
		query.append("       b.roleName,						");
		query.append("       b.roleType, 						");
		query.append("       a.feeType	 						");
		query.append(" FROM 									");
		query.append(" 		GroupFeeBreakUp a,					");
		query.append(" 		role_mst b							");
		query.append(" WHERE 									");
		query.append(" 		a.roleId = b.roleId 				");
		//query.append(" AND	a.isActive			= 'Y'		");
		query.append(" AND	a.groupId			= ?				");
		query.append(" AND	a.sendCountryCode	= ?				");
		query.append(" AND	a.sendCurrencyCode	= ?				");
		query.append(" AND	a.sendModeCode		= ?				");
		query.append(" AND	a.programCode		= ?				");
		query.append(" AND	a.recvCountryCode	= ?				");
		query.append(" AND	a.recvCurrencyCode	= ?				");
		query.append(" AND	a.receiveModeCode	= ?				");
		query.append(" ORDER BY a.feeId, a.recordStatus			");

		params.add(feeData.get(0));
		paramTypes.add(0);
		params.add(feeData.get(1));
		paramTypes.add(0);
		params.add(feeData.get(2));
		paramTypes.add(0);
		params.add(feeData.get(3));
		paramTypes.add(0);
		params.add(feeData.get(4));
		paramTypes.add(0);
		params.add(feeData.get(5));
		paramTypes.add(0);
		params.add(feeData.get(6));
		paramTypes.add(0);
		params.add(feeData.get(7));
		paramTypes.add(0);

		try
		{
			//Logger.log("getGroupDetails"+query + " \n params : " +params , "GroupFeeBreakUp.java", "GroupFee", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)feeData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupCountryCurrencyList", "GroupFeeBreakUp.java", "GroupFee", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public int modifyGroupFee(ArrayList grpCtryCurrencyInfo)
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
			for(int x=1; x < grpCtryCurrencyInfo.size(); x = x+12)
			{
				if(((String)grpCtryCurrencyInfo.get(x+2)).equals("A"))
				{
					insQry		= new StringBuffer();

					insQry.append(" INSERT INTO  GroupFeeBreakUp 		");
					insQry.append("			  (feeId, 					");
					insQry.append("		      groupId,					");
					insQry.append("		      recordStatus,				");
					insQry.append("		      sendCountryCode,			");
					insQry.append("		      sendCurrencyCode,			");
					insQry.append("		      recvCountryCode,			");
					insQry.append("		      recvCurrencyCode,			");
					insQry.append("		      sendModeCode,				");
					insQry.append("		      programCode,				");
					insQry.append("		      receiveModeCode,			");
					insQry.append("		      roleId,					");
					insQry.append("		      rangeFrom,				");
					insQry.append("		      rangeTo,					");
					insQry.append("		      groupTxnFee,				");
					insQry.append("		      isGroupFeeApplicable,		");
					insQry.append("		      custTxnFee,				");
					insQry.append("		      isCustFeeApplicable,		");
					insQry.append("		      flatPercFlag,				");
					insQry.append("		      feeType,					");
					insQry.append("		      isActive,					");
					insQry.append("		      updatedBy,				");
					insQry.append("		      updatedDate,				");
					insQry.append("		      authorizedBy,				");
					insQry.append("		      authorizedDate)			");
					insQry.append("		      (							");
					insQry.append("		SELECT 							");
					insQry.append("			  feeId, 					");
					insQry.append("		      groupId,					");
					insQry.append("		      'U',						");
					insQry.append("		      sendCountryCode,			");
					insQry.append("		      sendCurrencyCode,			");
					insQry.append("		      recvCountryCode,			");
					insQry.append("		      recvCurrencyCode,			");
					insQry.append("		      sendModeCode,				");
					insQry.append("		      programCode,				");
					insQry.append("		      receiveModeCode,			");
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
					insQry.append("		      GETDATE(),				");
					insQry.append("		      authorizedBy,				");
					insQry.append("		      authorizedDate			");
					insQry.append("		FROM							");
					insQry.append("			  GroupFeeBreakUp			");
					insQry.append("		WHERE							");		
			        insQry.append("		feeId				= ?	)		");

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
					params.add((String)grpCtryCurrencyInfo.get(x+11)); //feeType
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(0));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+1));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					Logger.log("modifyGroupFee : "+ insQry.toString() +  "  \n  params : "  + params , "GroupFeeBreakUp.java", "GroupFee", null, Logger.INFO);
				}
				else
				{
					updQry		= new StringBuffer();

					updQry.append(" UPDATE  GroupFeeBreakUp SET			");
					updQry.append("		rangeFrom			= ? ,		");
					updQry.append("		rangeTo				= ? ,		");
					updQry.append("		groupTxnFee			= ? ,		");
					updQry.append("		isGroupFeeApplicable= ? ,		");
					updQry.append("		custTxnFee			= ? ,		");
					updQry.append("		isCustFeeApplicable	= ? ,		");
					updQry.append("		flatPercFlag		= ? ,		");
					updQry.append("		feeType				= ? ,		");
					updQry.append("		isActive			= ? ,		");
					updQry.append("		updatedBy			= ? ,		");
					updQry.append("		updatedDate			= GETDATE()	");	
					updQry.append("	WHERE 								");
					updQry.append("		feeId				= ?			");
					updQry.append("	AND	recordStatus		= 'U'		");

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
					params.add((String)grpCtryCurrencyInfo.get(x+11));// feeType
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(0));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+1));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					Logger.log("modifyGroupFee : "+ updQry.toString() +  "  \n  params : "  + params , "GroupFeeBreakUp.java", "GroupFee", null, Logger.INFO);
				}
			}	

			try 
			{
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)grpCtryCurrencyInfo.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in modifyGroupFee", "GroupFeeBreakUp.java", "GroupFee", t, Logger.CRITICAL);
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyGroupFee", "GroupFeeBreakUp.java", "GroupFee", t, Logger.CRITICAL);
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
	 
	public TransactionDataObj computeFee(TransactionDataObj txnObj) {
		
		Logger.log("** computeFee() Started!  \n getTotalFee : "+txnObj.getTotalFee(), "TransactionHandlerBean.java", "FeeBreakUp", null, Logger.INFO);

		txnObj = getGroupFeeBreakUp(txnObj);
		
		Logger.log("** after getGroupFeeBreakUp() \n getTotalFee : "+txnObj.getTotalFee(), "TransactionHandlerBean.java", "FeeBreakUp", null, Logger.INFO);

		if(txnObj.isFeeDefine())
		{
			transactionAmt = Double.parseDouble(txnObj.getTransactionAmount());

			// Fee amounts are on Flat basis
			if(flatPercFlag.equalsIgnoreCase("F")) 
			{
				if(isGroupFeeApplicable.equalsIgnoreCase("Y")) 
				{		
					totalFee	= Double.parseDouble("" + dfExRate.format(totalFee + groupTxnFee));
					//totalFee += groupTxnFee;
					txnObj.setGroupTxnFee(""+groupTxnFee);
				}
				else
				{
					txnObj.setGroupTxnFee("0");
				}
				
				if(isCustFeeApplicable.equalsIgnoreCase("Y")) 
				{
					totalFee	= Double.parseDouble("" + dfExRate.format(totalFee + custTxnFee));
					//totalFee += custTxnFee;
					txnObj.setCustTxnFee(""+custTxnFee);
				}
				else
				{
					txnObj.setCustTxnFee("0");
				}
				
				if(isCustFeeApplicable.equalsIgnoreCase("O") && txnObj.getIsOptionalFeeApplicable().equals("Y")) 
				{
					totalFee	= Double.parseDouble("" + dfExRate.format(totalFee + custTxnFee));
					//totalFee += custTxnFee;
					txnObj.setCustTxnFee(""+custTxnFee);
				}
			} 
			// Fee amounts are on Percentage basis
			else if(flatPercFlag.equalsIgnoreCase("P")) 
			{
				if(isGroupFeeApplicable.equalsIgnoreCase("Y")) 
				{
					totalFee += transactionAmt * groupTxnFee * 0.01;
					txnObj.setGroupTxnFee(""+groupTxnFee);
				}
				else
				{
					txnObj.setGroupTxnFee("0");
				}
				
				if(isCustFeeApplicable.equalsIgnoreCase("Y")) 
				{
					totalFee += transactionAmt * custTxnFee * 0.01;
					txnObj.setCustTxnFee(""+custTxnFee);
				}
				else
				{
					txnObj.setCustTxnFee("0");
				}
				
				if(isCustFeeApplicable.equalsIgnoreCase("O") && txnObj.getIsOptionalFeeApplicable().equals("Y")) 
				{
					totalFee += transactionAmt * custTxnFee * 0.01;
					txnObj.setCustTxnFee(""+custTxnFee);
				}
			}
			
			Logger.log("FD Logic Starts -- ","GroupFeeBreakUp.java", "FeeBreakUp", null, Logger.INFO);
			Logger.log("txnObj.getTotalFee() :  "+txnObj.getTotalFee(),"GroupFeeBreakUp.java", "FeeBreakUp", null, Logger.INFO);

			if(!txnObj.getTotalFee().isEmpty()) {
				
				double discountedFee = 0;
				
				String promoFeeStr=txnObj.getTotalFee()==null?"":txnObj.getTotalFee();
				if(promoFeeStr.contains("|")) {
					String feeStr=promoFeeStr.split("\\|")[0];
					Logger.log("feeStr:  "+feeStr,"GroupFeeBreakUp.java", "FeeBreakUp", null, Logger.INFO);

					Double promoFee = null==feeStr || feeStr.isEmpty() ? 0 : Double.parseDouble(feeStr);
					Logger.log("promoFee:  "+promoFee,"GroupFeeBreakUp.java", "FeeBreakUp", null, Logger.INFO);

					String percFlagStr=promoFeeStr.split("\\|")[1];
					Logger.log("percFlagStr:  "+percFlagStr,"GroupFeeBreakUp.java", "FeeBreakUp", null, Logger.INFO);

					percFlagStr = percFlagStr.equalsIgnoreCase("F") ? "F" : "P";
					Logger.log("percFlagStr:  "+percFlagStr,"GroupFeeBreakUp.java", "FeeBreakUp", null, Logger.INFO);

					if(percFlagStr.equalsIgnoreCase("P")) {
						discountedFee = totalFee - (totalFee * (promoFee/100));
						Logger.log("discountedFee:  "+discountedFee,"GroupFeeBreakUp.java", "FeeBreakUp", null, Logger.INFO);

					}
					else if(percFlagStr.equalsIgnoreCase("F")) {
						discountedFee = totalFee - promoFee;
						Logger.log("discountedFee:  "+discountedFee,"GroupFeeBreakUp.java", "FeeBreakUp", null, Logger.INFO);

					}
				}
				else {
					discountedFee = totalFee;
				}
				txnObj.setFeeBeforePromo(""+totalFee);
				txnObj.setTotalFee("" + discountedFee);
				totalFee=(double)discountedFee;
				//totalFee=totalFee - (double)discountedFee;

				Logger.log("FINAL -- txnObj.getFeeBeforePromo():  "+txnObj.getFeeBeforePromo()+", txnObj.getTotalFee() : "+txnObj.getTotalFee(),"GroupFeeBreakUp.java", "FeeBreakUp", null, Logger.INFO);

			}
			else {
				txnObj.setTotalFee("" + totalFee);
			}
			txnObj.setFeeFlatPercFlag(flatPercFlag);
			txnObj.setFeeType(feeType);
			
			//changes for fee zero for NRE and NRO
			if(txnObj.getParam("cust_type").equals("NRE") || txnObj.getParam("cust_type").equals("NRO")) 
			{
					txnObj.setGroupTxnFee("0");
					txnObj.setCustTxnFee("0");
					txnObj.setTotalFee("0");
				Logger.log("Fee zero for NRE and NRO: " + "[" + txnObj.getParam("cust_type") + ","+txnObj.getGroupTxnFee() + ", " + txnObj.getCustTxnFee() + ", " + txnObj.getTotalFee()+ "]", "RGFeeBreakUp.java", "FeeBreakUp", null, Logger.INFO);
			}
			Logger.log("Fee : " + "[" + txnObj.getParam("cust_type") + ","+txnObj.getGroupTxnFee() + ", " + txnObj.getCustTxnFee() + ", " + txnObj.getTotalFee()+ "]", "RGFeeBreakUp.java", "FeeBreakUp", null, Logger.INFO);
			
			if(feeType != null && feeType.equals("T"))
				txnObj.setTransactionNetAmount("" + (transactionAmt));
			else
				txnObj.setTransactionNetAmount("" + (transactionAmt - totalFee));
			
			txnObj.setFeeDefine(true);
		}
		else
		{
			feeErrCode = "FBERR1001";
			feeErrMsg = "Fee Not Define.";
			Logger.log("Fee not define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getReceiveModeCode() + "]", "RGFeeBreakUp.java", "FeeBreakUp", null, Logger.WARNING);
			
			txnObj.setTxnErrCode(feeErrCode);
			txnObj.setTxnErrMsg(feeErrMsg);
			txnObj.setTxnErrParam(feeErrParam);
		}		

		Logger.log(" Fee Result for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getSendRoleType() + ", " + txnObj.getReceiveModeCode() + "]" + "\n"
			+ "Transaction Amount : " + txnObj.getSendCurrencyCode() + " " + txnObj.getTransactionAmount() + "\n"
			+ "Cust Fee : " + txnObj.getCustTxnFee() + "\n"
			+ "Group Fee : " + txnObj.getGroupTxnFee() + "\n"
			+ "Flat Perc Flag : " + txnObj.getFeeFlatPercFlag() + "\n"
			+ "Fee Type : " + txnObj.getFeeType() + "\n"
			+ "Total Fee : " + txnObj.getTotalFee() + "\n"
			+ "Is Fee Define : " + txnObj.isFeeDefine() + "\n"
			+ "Is Optional Fee Define : " + txnObj.getIsOptionalFeeApplicable()  + "\n"
			+ "Fee Error Code : " + txnObj.getTxnErrCode() + "\n"
			+ "Fee Error Message : " + txnObj.getTxnErrMsg() + "\n"
			+ "Fee Error Param : " + txnObj.getTxnErrParam() + "\n"			
			, "RGFeeBreakUp.java", "FeeBreakUp", null, Logger.WARNING);

		return txnObj;
	}

	public TransactionDataObj getGroupFeeBreakUp(TransactionDataObj txnObj) {
		
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
		
		txnObj.setFeeDefine(false);
		
		double amount		= Double.parseDouble(txnObj.getTransactionAmount());
		double roundAmount	= Math.ceil(amount);	
		
		if(txnObj.isFixFeeDefine())
		{
			Logger.log("Fixed Fee define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getReceiveModeCode() + "]", "RGFeeBreakUp.java", "FeeBreakUp", null, Logger.WARNING);
			
			txnObj.setFeeDefine(true);

			groupTxnFee   			= Float.parseFloat(txnObj.getFixGroupTxnFee());
			isGroupFeeApplicable	= txnObj.getFixIsGroupFeeApplicable();
			custTxnFee				= Float.parseFloat(txnObj.getFixCustTxnFee());
			isCustFeeApplicable		= txnObj.getFixIsCustFeeApplicable();
			flatPercFlag			= txnObj.getFixFlatPercFlag();
			feeType					= txnObj.getFixFeeType();
		}
		else
		{
			query.append(" SELECT							");  
			query.append("		groupTxnFee,   				");
			query.append("		isGroupFeeApplicable,		");
			query.append("		custTxnFee,   				");
			query.append("		isCustFeeApplicable,		");
			query.append("		flatPercFlag,				");
			query.append("		feeType						");
			query.append(" FROM 							"); 
			query.append(" 		GroupFeeBreakUp				"); 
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
			//query.append(" AND	receiveModeCode		= ?		");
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
				Logger.log("Fee define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getReceiveModeCode() + "]", "RGFeeBreakUp.java", "FeeBreakUp", null, Logger.WARNING);
				
				String [] temp	= (String [])result.get(0);
				txnObj.setFeeDefine(true);
	
				groupTxnFee   			= Float.parseFloat(temp[0]);
				isGroupFeeApplicable	= temp[1];
				custTxnFee				= Float.parseFloat(temp[2]);
				isCustFeeApplicable		= temp[3];
				flatPercFlag			= temp[4];
				feeType					= temp[5];
			}
		}

		return txnObj;
	}
	
	public TransactionDataObj computeFixDestAmtFee(TransactionDataObj txnObj) {
		
		txnObj.setTransactionAmount(txnObj.getTransactionNetAmount());
		txnObj = getGroupFeeBreakUp(txnObj);
		
		if(txnObj.isFeeDefine())
		{
			transactionAmt = Double.parseDouble(txnObj.getTransactionNetAmount()); //Calculated Transaction amount without Fee

			// Fee amounts are on Flat basis
			if(flatPercFlag.equalsIgnoreCase("F")) 
			{
				if(isGroupFeeApplicable.equalsIgnoreCase("Y")) 
				{
					totalFee	= Double.parseDouble("" + dfExRate.format(totalFee + groupTxnFee));
					//totalFee += groupTxnFee;
					txnObj.setGroupTxnFee(""+groupTxnFee);					
				}
				if(isCustFeeApplicable.equalsIgnoreCase("Y")) 
				{
					totalFee	= Double.parseDouble("" + dfExRate.format(totalFee + custTxnFee));
					//totalFee += custTxnFee;
					txnObj.setCustTxnFee(""+custTxnFee);
				}
				
				if(isCustFeeApplicable.equalsIgnoreCase("O") && txnObj.getIsOptionalFeeApplicable().equals("Y"))
				{
					totalFee	= Double.parseDouble("" + dfExRate.format(totalFee + custTxnFee));
					//totalFee += custTxnFee;
					txnObj.setCustTxnFee(""+custTxnFee);
				}
			} 
			// Fee amounts are on Percentage basis
			else if(flatPercFlag.equalsIgnoreCase("P")) 
			{
				if(isGroupFeeApplicable.equalsIgnoreCase("Y")) 
				{
					totalFee += transactionAmt * groupTxnFee * 0.01;
					txnObj.setGroupTxnFee(""+groupTxnFee);					
				}
				if(isCustFeeApplicable.equalsIgnoreCase("Y")) 
				{
					totalFee += transactionAmt * custTxnFee * 0.01;
					txnObj.setCustTxnFee(""+custTxnFee);
				}
				
				if(isCustFeeApplicable.equalsIgnoreCase("O") && txnObj.getIsOptionalFeeApplicable().equals("Y")) 
				{
					totalFee += transactionAmt * custTxnFee * 0.01;
					txnObj.setCustTxnFee(""+custTxnFee);
				}
			}
			
			Logger.log("FD Logic Starts -- ","GroupFeeBreakUp.java", "FeeBreakUp", null, Logger.INFO);
			Logger.log("txnObj.getTotalFee() :  "+txnObj.getTotalFee(),"GroupFeeBreakUp.java", "FeeBreakUp", null, Logger.INFO);

			if(!txnObj.getTotalFee().isEmpty()) {
				
				double discountedFee = 0;
				
				String promoFeeStr=txnObj.getTotalFee()==null?"":txnObj.getTotalFee();
				if(promoFeeStr.contains("|")) {
					String feeStr=promoFeeStr.split("\\|")[0];
					Logger.log("feeStr:  "+feeStr,"GroupFeeBreakUp.java", "FeeBreakUp", null, Logger.INFO);

					Double promoFee = null==feeStr || feeStr.isEmpty() ? 0 : Double.parseDouble(feeStr);
					Logger.log("promoFee:  "+promoFee,"GroupFeeBreakUp.java", "FeeBreakUp", null, Logger.INFO);

					String percFlagStr=promoFeeStr.split("\\|")[1];
					Logger.log("percFlagStr:  "+percFlagStr,"GroupFeeBreakUp.java", "FeeBreakUp", null, Logger.INFO);

					percFlagStr = percFlagStr.equalsIgnoreCase("F") ? "F" : "P";
					Logger.log("percFlagStr:  "+percFlagStr,"GroupFeeBreakUp.java", "FeeBreakUp", null, Logger.INFO);

					if(percFlagStr.equalsIgnoreCase("P")) {
						discountedFee = totalFee - (totalFee * (promoFee/100));
						Logger.log("discountedFee:  "+discountedFee,"GroupFeeBreakUp.java", "FeeBreakUp", null, Logger.INFO);

					}
					else if(percFlagStr.equalsIgnoreCase("F")) {
						discountedFee = totalFee - promoFee;
						Logger.log("discountedFee:  "+discountedFee,"GroupFeeBreakUp.java", "FeeBreakUp", null, Logger.INFO);

					}
				}
				txnObj.setFeeBeforePromo(""+totalFee);
				txnObj.setTotalFee("" + discountedFee);
				totalFee=(double)discountedFee;
				//totalFee=totalFee - (double)discountedFee;

				Logger.log("FINAL -- txnObj.getFeeBeforePromo():  "+txnObj.getFeeBeforePromo()+", txnObj.getTotalFee() : "+txnObj.getTotalFee(),"GroupFeeBreakUp.java", "FeeBreakUp", null, Logger.INFO);

			}
			else {
				txnObj.setTotalFee("" + totalFee);
			}
			
			//txnObj.setTotalFee("" + totalFee);
			txnObj.setFeeFlatPercFlag(flatPercFlag);
			txnObj.setFeeType(feeType);
			
			//custtype change for nre and nro to fee zero
			if(txnObj.getParam("cust_type").equals("NRE") || txnObj.getParam("cust_type").equals("NRO")) 
			{
					txnObj.setGroupTxnFee("0");
					txnObj.setCustTxnFee("0");
					txnObj.setTotalFee("0");
				Logger.log("Fee zero for NRE and NRO: " + "[" + txnObj.getParam("cust_type") + ","+txnObj.getGroupTxnFee() + ", " + txnObj.getCustTxnFee() + ", " + txnObj.getTotalFee()+ "]", "RGFeeBreakUp.java", "FeeBreakUp", null, Logger.INFO);
			}
			Logger.log("Fee : " + "[" + txnObj.getParam("cust_type") + ","+txnObj.getGroupTxnFee() + ", " + txnObj.getCustTxnFee() + ", " + txnObj.getTotalFee()+ "]", "RGFeeBreakUp.java", "FeeBreakUp", null, Logger.INFO);
			java.text.DecimalFormat df = new java.text.DecimalFormat("0.00");
			
			if(feeType != null && feeType.equals("T"))
				txnObj.setTransactionAmount("" + df.format((transactionAmt)));
			else
				txnObj.setTransactionAmount("" + df.format((transactionAmt + totalFee)));


			//txnObj.setTransactionAmount("" + (transactionAmt + totalFee));

			//BigDecimal bigdeci = new BigDecimal(txnObj.getTransactionAmount());
			//bigdeci = bigdeci.setScale(0,BigDecimal.ROUND_UP);

			//txnObj.setTransactionAmount(""+bigdeci.doubleValue());
			
			txnObj.setFeeDefine(true);
			
			//------------ Compute Fee Tax  ----------------
			//Commented by RL 28Nov2024 KT
			//txnObj = getGroupFeeTaxBreakUp(txnObj);
			//------------ Compute Fee Tax  ----------------
		}
		else
		{
			feeErrCode = "FBERR1001";
			feeErrMsg = "Fee Not Define.";
			Logger.log("Fee not define for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getReceiveModeCode() + "]", "RGFeeBreakUp.java", "FeeBreakUp", null, Logger.WARNING);
			
			txnObj.setTxnErrCode(feeErrCode);
			txnObj.setTxnErrMsg(feeErrMsg);
			txnObj.setTxnErrParam(feeErrParam);
		}
		
		Logger.log(" Fee Result for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getSendRoleType() + ", " + txnObj.getReceiveModeCode() + "]" + "\n"
			+ "Transaction Amount : " + txnObj.getSendCurrencyCode() + " " + txnObj.getTransactionAmount() + "\n"
			+ "Cust Fee : " + txnObj.getCustTxnFee() + "\n"
			+ "Group Fee : " + txnObj.getGroupTxnFee() + "\n"
			+ "Flat Perc Flag : " + txnObj.getFeeFlatPercFlag() + "\n"
			+ "Fee Type : " + txnObj.getFeeType() + "\n"
			+ "Total Fee : " + txnObj.getTotalFee() + "\n"
			+ "Is Fee Define : " + txnObj.isFeeDefine() + "\n"
			+ "Is Optional Fee Define : " + txnObj.getIsOptionalFeeApplicable()  + "\n"
			+ "Fee Error Code : " + txnObj.getTxnErrCode() + "\n"
			+ "Fee Error Message : " + txnObj.getTxnErrMsg() + "\n"
			+ "Fee Error Param : " + txnObj.getTxnErrParam() + "\n"			
			, "RGFeeBreakUp.java", "FeeBreakUp", null, Logger.WARNING);

		return txnObj;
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
	
	public ArrayList getGroupFeeBreakUp(ArrayList txnData) {
		
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
		
		double amount		= Double.parseDouble("" +txnData.get(0));	//Transaction Amount
		double roundAmount	= Math.ceil(amount);	
		
		query.append(" SELECT							");  
		query.append("		groupTxnFee,   				");
		query.append("		isGroupFeeApplicable,		");
		query.append("		custTxnFee,   				");
		query.append("		isCustFeeApplicable,		");
		query.append("		flatPercFlag,				");
		query.append("		feeType						");
		query.append(" FROM 							"); 
		query.append(" 		GroupFeeBreakUp				"); 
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
		//query.append(" AND	receiveModeCode		= ?		");
		query.append(" AND	isActive			= 'Y'	");	
		
		params.add(roundAmount);
		paramTypes.add(4);	
		params.add(txnData.get(1));	//Send GroupId
		paramTypes.add(0);
		params.add(txnData.get(2));	//Send CountryCode
		paramTypes.add(0);
		params.add(txnData.get(3));	//Send CurrencyCode
		paramTypes.add(0);
		params.add(txnData.get(4));	//Recv CountryCode
		paramTypes.add(0);
		params.add(txnData.get(5));	//Recv CurrencyCode
		paramTypes.add(0);
		params.add(txnData.get(6));	//Send ModeCode
		paramTypes.add(0);
		params.add(txnData.get(7));	//ProgramCode
		paramTypes.add(0);
		params.add(txnData.get(8));	//SendRoleId
		paramTypes.add(0);
		//params.add(txnObj.getReceiveModeCode());
		//paramTypes.add(0);

		try
		{			
			Logger.log("getGroupFeeBreakUp GroupFeeBreakUp query : " + query +  "  \n params:  " + params, "RGFeeBreakUp.java", "FeeBreakUp", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)txnData.get(1));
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

		return result;
	}
	
}
