/*
 * @(#)TransactionReconciliation.java	12-June-2012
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
import java.util.Map;
import java.math.BigDecimal;

import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.EventHandler;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.dao.SQLRepository;

/**
*  Class Name:			TransactionReconciliation

*  Class Description:	This class use to manage TransactionReconciliation details.

*  Methods List:   
  
    public int updateTxnReconChecker(ArrayList txnData);
	
	public int getTxnFileGenerationQuery(ArrayList txnData);
	
	public ArrayList getTxnReconCheckerRecords(ArrayList txnInfo);
	
	public int updateTxnReconMaker(ArrayList txnData);
	
	private String [] calculateReceivingAmount(String loginId, String groupId, String rgtn, String statusCode, String amount, Map promoBenefitsMap);
	
	public ArrayList getTransactionDetails(String groupId, String rgtn);
	
	private String [] getConversionRateDetails(String groupId, String rgtn, String amount, String sendCountryCode, String sendCurrencyCode, String recvCountryCode, String recvCurrencyCode, String sendModeCode, String sendRoleId);
	
	public ArrayList getGroupServiceTaxBreakUpDetails(String groupId, String sendCountryCode, String sendCurrencyCode, String recvCountryCode, String recvCurrencyCode);
	
	private String [] getGroupServiceTaxBreakUp(String amtCalculated);
	
	public ArrayList getTxnReconMakerRecords(ArrayList txnInfo);
	
	public ArrayList getTransactionDetailsList(String groupId, String rgtn);

	public ArrayList getTxnReconMakerRecordsExcel(ArrayList txnInfo);

	public int updateRiskDecisionRecords(ArrayList txnData)

	public int updateTxnCloseMaker(ArrayList  txnData)
	
  						
*  Method Description:	

*  List of JSPs associated with this class:	 transfer/secure/.jsp

*  Version:				1.00, 12-June-2012

*  Author:				Shankar
*/


public class TransactionReconciliation implements Serializable{
	
	/**
	 * This represents a referance of DataAccessLayer class.
	 */

	SQLRepository repository;
	
	/**
	 *	Default no parameter constructor
	 */

	public TransactionReconciliation(){

		repository = new SQLRepository();
	}
	
	private boolean errFlag = false;
	
	public int updateTxnReconChecker(ArrayList txnData)
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		PromoCode promoCodeObj 						= new PromoCode();
		
		ArrayList<Object> params		= null;
		ArrayList<Integer> paramTypes	= null;
		StringBuffer updQry		        = new StringBuffer();
		StringBuffer delQry		        = new StringBuffer();
		StringBuffer insQry		        = new StringBuffer();
		StringBuffer rgtnList	       	= new StringBuffer();
		int insertResult		        = -1;		
		int dataArrayStart				= 8;
		int srNo						= -1;
		String status					= "";
		Map promoBenefitsMap 			= new HashMap();

		try
		{
			/* PROMO CODE GET DATA*/
			try
			{
				for(int x=dataArrayStart; x < txnData.size(); x = x+7)
				{
					rgtnList.append((String)txnData.get(x) + ",");
				}

				promoBenefitsMap = promoCodeObj.getPromoBenefitsData(rgtnList.substring(0,rgtnList.length()-1), (String)txnData.get(1));
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling getPromoBenefitsData.", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL);	
			}
			/* PROMO CODE GET DATA END*/


			for(int x=dataArrayStart; x < txnData.size(); x = x+7)
			{
				status		= (String)txnData.get(x+2);

				delQry		= new StringBuffer();

				delQry.append(" DELETE FROM  TransactionStatusDetails ");
				delQry.append("	WHERE 								");
				delQry.append("		rgtn				= (SELECT rgtn FROM TransactionStatusDetails WHERE rgtn = ? AND recordStatus = 'U') 			");
				delQry.append("	AND	recordStatus		= 'A'		");

				quries.add(delQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
		
				params.add((String)txnData.get(x));
				paramTypes.add(0);
				
				paramsList.add(params);
				paramTypesList.add(paramTypes);

				//Logger.log("Delete Unauthorised : "+ delQry.toString() +  "  \n  params : "  + params , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);

				updQry		= new StringBuffer();

				updQry.append(" UPDATE  TransactionStatusDetails SET	");
				updQry.append("		recordStatus		= 'A',		");
				//updQry.append("		updatedBy			= ? ,		");
				//updQry.append("		updatedDate			= GETDATE(),");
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

				Logger.log("update to A : "+ updQry.toString() +  "  \n  params : "  + params , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
				
				Logger.log("inside Status Code " +  (String)txnData.get(x+2) + "  for RGTN : " + (String)txnData.get(x), "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);	
				
				if(((String)txnData.get(x+2)).equals("122")) //Transaction File Generated
				{
					Logger.log("inside Status Code 122 for RGTN : " + (String)txnData.get(x), "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);				

					if(x == dataArrayStart)
					{	
						Logger.log("Creating file number", "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
						
						ArrayList dataAL = new ArrayList();
						dataAL.add((String)txnData.get(0));
						dataAL.add((String)txnData.get(1));
						dataAL.add((String)txnData.get(2));
						dataAL.add((String)txnData.get(3));
					
						srNo = getTxnFileGenerationQuery(dataAL);
						dataAL = null;

						Logger.log("File number Generated srNo : " + srNo, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
					}
					
					ArrayList txnFileGenerationDtlQuery = new ArrayList();

					txnFileGenerationDtlQuery = getTxnFileGenerationDetailQuery(srNo, (String)txnData.get(x), (String)txnData.get(x+3), (String)txnData.get(1));

					if(txnFileGenerationDtlQuery != null)
					{
						Logger.log("Transaction File Generated insert Query : "+ (String)txnFileGenerationDtlQuery.get(0) +  "  \n  params : "  + (ArrayList)txnFileGenerationDtlQuery.get(1) , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);

						quries.add((String)txnFileGenerationDtlQuery.get(0));
						paramsList.add((ArrayList)txnFileGenerationDtlQuery.get(1));
						paramTypesList.add((ArrayList)txnFileGenerationDtlQuery.get(2));
					}
					
					txnFileGenerationDtlQuery = null;
				}
				else if(((String)txnData.get(x+2)).equals("201")) //Amount Arrived
				{
					updQry		= new StringBuffer();

					updQry.append(" UPDATE SenderTransactionDetails SET		");
					updQry.append(" 	txnAmtDailyLimit		= txnAmtDailyLimit		+ "+ ((String)txnData.get(x+3)) +",	");
					updQry.append(" 	dailyTxnNoLimit			= dailyTxnNoLimit		+ 1,								");
					updQry.append(" 	txnAmtWeeklyLimit 		= txnAmtWeeklyLimit		+ "+ ((String)txnData.get(x+3)) +",	");
					updQry.append(" 	weeklyTxnNoLimit 		= weeklyTxnNoLimit		+ 1,								");
					updQry.append(" 	txnAmtMonthlyLimit 		= txnAmtMonthlyLimit	+ "+ ((String)txnData.get(x+3)) +",	");
					updQry.append(" 	monthlyTxnNoLimit 		= monthlyTxnNoLimit		+ 1,								");
					updQry.append(" 	txnAmtQuarterlyLimit 	= txnAmtQuarterlyLimit	+ "+ ((String)txnData.get(x+3)) +",	");
					updQry.append(" 	quarterlyTxnNoLimit 	= quarterlyTxnNoLimit	+ 1,								");
					updQry.append(" 	txnAmtHalfyearlyLimit 	= txnAmtHalfyearlyLimit + "+ ((String)txnData.get(x+3)) +",	");
					updQry.append(" 	halfyearlyTxnNoLimit 	= halfyearlyTxnNoLimit	+ 1,								");
					updQry.append(" 	txnAmtAnnualLimit 		= txnAmtAnnualLimit		+ "+ ((String)txnData.get(x+3)) +",	");
					updQry.append(" 	annualTxnNoLimit 		= annualTxnNoLimit		+ 1,								");
					updQry.append(" 	pendingAmt				= pendingAmt			- "+ ((String)txnData.get(x+3)) +",	");
					updQry.append(" 	pendingTxns				= pendingTxns			- 1									"); 	
					updQry.append(" WHERE							");
					updQry.append("		groupId				= ?		"); 
					updQry.append(" AND	userId				= ?		"); 
					updQry.append(" AND	loginId				= ?		"); 
					updQry.append(" AND	roleId				= ?		");
					updQry.append(" AND	sendCountryCode		= ?		");
					updQry.append(" AND	sendCurrencyCode	= ?		");
					updQry.append(" AND	recvCountryCode		= ?		");
					updQry.append(" AND	recvCurrencyCode	= ?		");
					
					quries.add(updQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					
					params.add((String)txnData.get(1)); //Group Id
					paramTypes.add(0);
					params.add((String)txnData.get(x+4));  //sendUserId
					paramTypes.add(0);
					params.add((String)txnData.get(x+5));  //sendLoginId
					paramTypes.add(0);
					params.add((String)txnData.get(x+6));  //sendRoleId
					paramTypes.add(0);
					params.add((String)txnData.get(2)); //sendCountryCode
					paramTypes.add(0);
					params.add((String)txnData.get(3));
					paramTypes.add(0);
					params.add((String)txnData.get(5)); //recvCountryCode
					paramTypes.add(0);
					params.add((String)txnData.get(6));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					/* Refer a Friend Check
					Step 1: check if txn of the logged in user is the first txn
					Step 2: if yes check if he is a referral
					Step 3: if yes then insert record in statement table
					*/			
					
					RGUtil rgutil = new RGUtil();
					String txnSrNo = rgutil.getSrNoFromRGTN((String)txnData.get(x),(String)txnData.get(2));

					if(txnSrNo.equals("0001"))
					{
						Logger.log("inside refer friend for RGTN : " + ((String)txnData.get(x)), "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
						insQry = new StringBuffer();
						String amount = "0.00";
						String redeemFlag = "N";
						boolean ispromoActive = false;
						Referral refer = new Referral();

						//Step 1  : Get if promo is defined or active for following form RAF~GB~GBP~IN~INR
						ArrayList promoDtls = promoCodeObj.getPromoMasterDetails("RAF~" + (String)txnData.get(2) + "~" +(String)txnData.get(3) + "~" + (String)txnData.get(5) + "~" +(String)txnData.get(6) ,(String)txnData.get(1));
						
						//Step 2 : If promo is defined then check if entry is made in PromoBenefits table, else make redeemable flag as Y and amount as defined.
						if(promoDtls != null && promoDtls.size() > 0)
						{
							Logger.log("inside 1 : " +((String[])promoDtls.get(0))[0]+ "\t"+((String)txnData.get(x)), "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
							
							ArrayList value = (ArrayList) promoBenefitsMap.get((String)txnData.get(x));
							if(value != null && value.size() > 0)
							{
								for(int j=0;j<value.size();j++)
								{
									String [] temp = (String [])value.get(j);
									Logger.log("in map:"+(String)txnData.get(x) + " = " + temp[1] + "\t" + ((String[])promoDtls.get(0))[0], "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
									if(temp[1].equals(((String[])promoDtls.get(0))[0]))
									{
										ispromoActive = true;
										break;
									}
								}
							}						  
							
							//Step 3 : If entry made in PromoBenefits table then make redeemable flag as Y and amount as defined, else set amount to  0 and redeemable flag as N
							if(ispromoActive)
							{
								Logger.log("inside 2 "  , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
								ArrayList referralData = new ArrayList();
								ArrayList referPointsDtls = new ArrayList();
								
								referralData.add((String)txnData.get(1));
								referralData.add("T");// For Transaction
								referralData.add((String)txnData.get(2));
								referralData.add((String)txnData.get(3));
								referralData.add((String)txnData.get(5));
								referralData.add((String)txnData.get(6));
								
								try{
									referPointsDtls  = refer.getCreditPoints(referralData);		
								}
								catch(Throwable t)
								{
									Logger.log("Error in getCreditPoints", "TransactionReconciliation.java", "TransactionReconciliation.java", t, Logger.CRITICAL);
								}
								
								if(referPointsDtls != null && referPointsDtls.size() > 0)
								{
									Logger.log("inside 3 : " + ((String[])referPointsDtls.get(0))[1], "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
									amount = ((String[])referPointsDtls.get(0))[1];
									redeemFlag = "Y";
								}
							}
							else
							{
								amount = "0.00";
								redeemFlag = "N";
							}
						}
						else
						{
							ArrayList referralData = new ArrayList();
							ArrayList referPointsDtls = new ArrayList();
							
							referralData.add((String)txnData.get(1));
							referralData.add("T");// For Transaction
							referralData.add((String)txnData.get(2));
							referralData.add((String)txnData.get(3));
							referralData.add((String)txnData.get(5));
							referralData.add((String)txnData.get(6));
							
							try{
								referPointsDtls  = refer.getCreditPoints(referralData);		
							}
							catch(Throwable t)
							{
								Logger.log("Error in getCreditPoints", "TransactionReconciliation.java", "TransactionReconciliation.java", t, Logger.CRITICAL);
							}
							
							if(referPointsDtls != null && referPointsDtls.size() > 0)
							{
								amount = ((String[])referPointsDtls.get(0))[1];
								redeemFlag = "Y";
							}
						}

						insQry.append(" INSERT INTO referrerstatement (					");
						insQry.append("		groupId,									");   
						insQry.append("		userId,										");   
						insQry.append("		loginId,									");  
						insQry.append("		referralId,									");   
						insQry.append("		eventDate,									"); 
						insQry.append("		eventType,									");  
						insQry.append("		eventNo,									");				         
						insQry.append("		particulars,								");  
						insQry.append("		claimType,									");
						insQry.append("		currencycode,								");				
						insQry.append("		amount,										");
						insQry.append("		canRedeem,									");
						insQry.append("     createdBy,									");                
						insQry.append("     createdDate,								");   
						insQry.append("     updatedBy,									");    
						insQry.append("     updatedDate)			                    "); 
						insQry.append("     SELECT 										");
						insQry.append("     	referrerGroupId, 						");
						insQry.append("     	referrerUserId, 						");
						insQry.append("     	referrerLoginId, 						");
						insQry.append("     	referralId, 							");
						insQry.append("     	GETDATE(), 								");
						insQry.append("     	'T', 									");
						insQry.append("     	?, 										");
						insQry.append("     	'', 									");
						insQry.append("     	'C',									");
						insQry.append("     	?,	 									");
						insQry.append("      	?,										");
						insQry.append("     	?,										");
						insQry.append("     	?,										");
						insQry.append("     	GETDATE(),								");
						insQry.append("     	?,										");
						insQry.append("     	GETDATE()  								");
						insQry.append("     FROM 										");
						insQry.append("     	ReferralDetails 						");
						insQry.append("     WHERE 										");
						insQry.append("     	referrerGroupid			= ? 			");
						insQry.append("     AND UPPER(referralEmailId)	= ? 			");
						insQry.append("     AND status					= 'R'			"); 	
						
						quries.add(insQry.toString());
						
						params		= new ArrayList<Object>();
						paramTypes	= new ArrayList<Integer>();

						params.add(((String)txnData.get(x))); //rgtn
						paramTypes.add(0);				
						params.add((String)txnData.get(6));//recv currency code
						paramTypes.add(0);
						
						params.add(amount);//amount
						paramTypes.add(0);
						params.add(redeemFlag);//redeemFlag
						paramTypes.add(0);
						
						params.add((String)txnData.get(x+5));// created by
						paramTypes.add(0);
						params.add((String)txnData.get(x+5));// updatedBy
						paramTypes.add(0);
						params.add((String)txnData.get(1));
						paramTypes.add(0);
						params.add((String)txnData.get(x+5));// login id
						paramTypes.add(0);
						
						Logger.log("generateTransactionQueries Refer a Friend : " + insQry.toString() + "\nparams : " + params, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);

						paramsList.add(params);
						paramTypesList.add(paramTypes);

						//Update status as transacted in referralDetails table
						updQry		= new StringBuffer();

						updQry.append(" UPDATE ReferralDetails SET					");
						updQry.append("		status			= 'T', 					");
						updQry.append("		updatedDate		= GETDATE()				");
						updQry.append("	WHERE 										");
						updQry.append("		referralId			IN					");
						updQry.append("		(SELECT referralId FROM ReferrerStatement");
						updQry.append("		WHERE									");
						updQry.append("			eventNo			= 	? )				");

						quries.add(updQry.toString());

						params		= new ArrayList<Object>();
						paramTypes	= new ArrayList<Integer>();

						params.add(((String)txnData.get(x))); //rgtn
						paramTypes.add(0);	

						paramsList.add(params);
						paramTypesList.add(paramTypes);

						//Update redeem flag for registration also
						updQry		= new StringBuffer();

						updQry.append(" UPDATE referrerstatement SET					");
						updQry.append("		canRedeem			= ?,					");
						updQry.append("		updatedDate		= GETDATE()					");
						updQry.append("	WHERE 											");
						updQry.append("		referralId			IN						");
						updQry.append("		(SELECT referralId FROM ReferrerStatement	");
						updQry.append("		WHERE										");
						updQry.append("			eventNo			= 	? )					");

						quries.add(updQry.toString());

						params		= new ArrayList<Object>();
						paramTypes	= new ArrayList<Integer>();

						params.add(redeemFlag);//redeemFlag
						paramTypes.add(0);
						params.add(((String)txnData.get(x))); //rgtn
						paramTypes.add(0);	

						paramsList.add(params);
						paramTypesList.add(paramTypes);
					}
					
					//Code to redeem the refer friend points
					
					ArrayList promoBenefitsAL = (ArrayList)promoBenefitsMap.get(((String)txnData.get(x))); 
					//Logger.log("promoBenefitsAL::" + promoBenefitsAL + "rgtn::"+ ((String)txnData.get(x)), "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);

					if(promoBenefitsAL != null && promoBenefitsAL.size() > 0)
					{
						for(int i=0; i < promoBenefitsAL.size(); i++)
						{	
							String [] temp	= (String [])promoBenefitsAL.get(i);	
							String lpPromoName = "LP~" + (String)txnData.get(2) + "~" + (String)txnData.get(3) + "~" + (String)txnData.get(5) + "~" + (String)txnData.get(6) ;

							if(temp[7].contains("RAF-"))//promo code
							{		
								Logger.log("in if>>>"+temp[7], "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);

								insQry = new StringBuffer();
								insQry.append(" INSERT INTO ReferrerStatement (					");
								insQry.append("		groupId,									");   
								insQry.append("		userId,										");   
								insQry.append("		loginId,									");  
								insQry.append("		referralId,									");   
								insQry.append("		eventDate,									"); 
								insQry.append("		eventType,									");  
								insQry.append("		eventNo,									");				    
								insQry.append("		particulars,								");  
								insQry.append("		claimType,									");
								insQry.append("		currencycode,								");				
								insQry.append("		amount,										");
								insQry.append("		canRedeem,									");
								insQry.append("     createdBy,									");                
								insQry.append("     createdDate,								");   
								insQry.append("     updatedBy,									");    
								insQry.append("     updatedDate)			                    "); 
								insQry.append("     SELECT TOP 1								");
								insQry.append("     	referrerGroupId, 						");
								insQry.append("     	referrerUserId, 						");
								insQry.append("     	referrerLoginId, 						");
								insQry.append("     	referralId, 							");
								insQry.append("     	GETDATE(), 								");
								insQry.append("     	'T', 									");
								insQry.append("     	?, 										");
								insQry.append("     	'', 									");
								insQry.append("     	'D',									");
								insQry.append("     	?,	 									");
								insQry.append("     	?,										");
								insQry.append("     	'Y',									");
								insQry.append("     	?,										");
								insQry.append("     	GETDATE(),								");
								insQry.append("     	?,										");
								insQry.append("     	GETDATE()  								");
								insQry.append("     FROM 										");
								insQry.append("     	ReferralDetails 						");
								insQry.append("     WHERE 										");
								insQry.append("     	referrerGroupid			= ? 			");
								insQry.append("     AND UPPER(referrerLoginId)	= ? 			");
								insQry.append("     AND status					= 'T'			"); 	
								
								quries.add(insQry.toString());
								
								params		= new ArrayList<Object>();
								paramTypes	= new ArrayList<Integer>();

								params.add(((String)txnData.get(x))); //rgtn
								paramTypes.add(0);				
								params.add((String)txnData.get(6));//recv currency code
								paramTypes.add(0);	
								params.add(temp[4]);//amount
								paramTypes.add(0);

								params.add((String)txnData.get(x+5));// created by
								paramTypes.add(0);
								params.add((String)txnData.get(x+5));// updatedBy
								paramTypes.add(0);
								
								params.add((String)txnData.get(1));//referrerGroupid
								paramTypes.add(0);
								params.add((String)txnData.get(x+5));// login id
								paramTypes.add(0);
								
								Logger.log("generateTransactionQueries Refer a Friend Q : " + insQry.toString() + "\nparams : " + params, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);

								paramsList.add(params);
								paramTypesList.add(paramTypes);	
							}
							else if(temp[7].contains("LP-"))
							{				
								int lpFactor = 1;
								double lpPoints = 0;// Take from property file
								if(Double.parseDouble(temp[4])== 2500)
										lpFactor = 1;
								else if(Double.parseDouble(temp[4])== 6000)
										lpFactor = 2;
								else if(Double.parseDouble(temp[4])== 10000)
									lpFactor = 3;								
									
								lpPoints = 2500 * lpFactor;

								insQry = new StringBuffer();

								insQry.append(" INSERT INTO LoyaltyPointStatement (				");
								insQry.append("		groupId,									");//0   
								insQry.append("		userId,										");//1
								insQry.append("		loginId,									");//2
								insQry.append("		eventDate,									");//3
								insQry.append("		eventType,									");//4
								insQry.append("		eventNo,									");//5
								insQry.append("		particulars,								");//6
								insQry.append("		claimType,									");//7
								insQry.append("		currencycode,								");//8
								insQry.append("		points,										");//9
								insQry.append("		amount,										");//10
								insQry.append("		canRedeem,									");//11
								insQry.append("     createdBy,									");//12
								insQry.append("     createdDate,								");//13
								insQry.append("     updatedBy,									");//14
								insQry.append("     updatedDate) VALUES (	                    ");//15
								insQry.append("     ?,?,?,GETDATE(),?,?,?,?,?,?,?,?,?,GETDATE(),?,GETDATE())  "); 	
								
								quries.add(insQry.toString());
								
								params		= new ArrayList<Object>();
								paramTypes	= new ArrayList<Integer>();

								params.add((String)txnData.get(1)); //Group Id
								paramTypes.add(0);
								params.add((String)txnData.get(x+4));  //sendUserId
								paramTypes.add(0);
								params.add((String)txnData.get(x+5));  //sendLoginId
								paramTypes.add(0);
								params.add("T");  //eventType
								paramTypes.add(0);
								params.add(((String)txnData.get(x))); //eventNo - rgtn
								paramTypes.add(0);	
								params.add(""); //particulars
								paramTypes.add(0);	
								params.add("D");  //claimType
								paramTypes.add(0);
								params.add((String)txnData.get(6));//currency code
								paramTypes.add(0);
								params.add(lpPoints);  //points
								paramTypes.add(4);
								params.add(temp[4]);//amount
								paramTypes.add(0);
								params.add("Y");  //canRedeem
								paramTypes.add(0);
								params.add((String)txnData.get(x+5));// created by
								paramTypes.add(0);
								params.add((String)txnData.get(x+5));// updatedBy
								paramTypes.add(0);
								
								Logger.log("generateTransactionQueries Loyalty Payment Q : " + insQry.toString() + "\nparams : " + params, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);

								paramsList.add(params);
								paramTypesList.add(paramTypes);
							}
							
							if(temp[8].equalsIgnoreCase(lpPromoName) && temp[3].equalsIgnoreCase("LP"))
							{
								insQry = new StringBuffer();

								insQry.append(" INSERT INTO LoyaltyPointStatement (				");
								insQry.append("		groupId,									");//0   
								insQry.append("		userId,										");//1
								insQry.append("		loginId,									");//2
								insQry.append("		eventDate,									");//3
								insQry.append("		eventType,									");//4
								insQry.append("		eventNo,									");//5
								insQry.append("		particulars,								");//6
								insQry.append("		claimType,									");//7
								insQry.append("		currencycode,								");//8
								insQry.append("		points,										");//9
								insQry.append("		amount,										");//10
								insQry.append("		canRedeem,									");//11
								insQry.append("     createdBy,									");//12
								insQry.append("     createdDate,								");//13
								insQry.append("     updatedBy,									");//14
								insQry.append("     updatedDate) VALUES (	                    ");//15
								insQry.append("     ?,?,?,GETDATE(),?,?,?,?,?,?,?,?,?,GETDATE(),?,GETDATE())  "); 	
								
								quries.add(insQry.toString());
								
								params		= new ArrayList<Object>();
								paramTypes	= new ArrayList<Integer>();

								params.add((String)txnData.get(1)); //Group Id
								paramTypes.add(0);
								params.add((String)txnData.get(x+4));  //sendUserId
								paramTypes.add(0);
								params.add((String)txnData.get(x+5));  //sendLoginId
								paramTypes.add(0);
								params.add("T");  //eventType
								paramTypes.add(0);
								params.add(((String)txnData.get(x))); //eventNo - rgtn
								paramTypes.add(0);	
								params.add(""); //particulars
								paramTypes.add(0);	
								params.add("C");  //claimType
								paramTypes.add(0);
								params.add((String)txnData.get(6));//currency code
								paramTypes.add(0);
								params.add(temp[4]);  //points
								paramTypes.add(0);
								params.add((String)txnData.get(x+3));//txn amount
								paramTypes.add(0);
								params.add("Y");  //canRedeem
								paramTypes.add(0);
								params.add((String)txnData.get(x+5));// created by
								paramTypes.add(0);
								params.add((String)txnData.get(x+5));// updatedBy
								paramTypes.add(0);
								
								Logger.log("generateTransactionQueries Loyalty Payment Q : " + insQry.toString() + "\nparams : " + params, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);

								paramsList.add(params);
								paramTypesList.add(paramTypes);
							}
						}
					}					

					//Update status to Processed in TxnAmtCollectionStatusDetails table
					updQry		= new StringBuffer();

					updQry.append(" UPDATE TxnAmtCollectionStatusDetails SET	");
					updQry.append("		status			= 'P',					");
					updQry.append("		processBy		= ?,					");
					updQry.append("		processDate		= GETDATE()				");
					updQry.append("	WHERE 										");
					updQry.append("		rgtn			= ?						");
					updQry.append("	AND	status			= 'A'					");

					quries.add(updQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();

					params.add((String)txnData.get(0)); //process By
					paramTypes.add(0);
					params.add(((String)txnData.get(x))); //rgtn
					paramTypes.add(0);	

					paramsList.add(params);
					paramTypesList.add(paramTypes);

					/* referenceNoQuery =	" UPDATE TxnAchDtls	 SET referenceNumber	= '"+refNo+"'  WHERE rgtn			= "+rgtn; */

					/* MAILER ON AMT ARRIVED*/
				}
				else if(((String)txnData.get(x+2)).equals("301")) //Transaction Closed
				{
					updQry		= new StringBuffer();

					updQry.append(" UPDATE SenderTransactionDetails SET		");
					updQry.append(" 	pendingAmt				= pendingAmt			- "+ ((String)txnData.get(x+3)) +",	");
					updQry.append(" 	pendingTxns				= pendingTxns			- 1									"); 	
					updQry.append(" WHERE							");
					updQry.append("		groupId				= ?		"); 
					updQry.append(" AND	userId				= ?		"); 
					updQry.append(" AND	loginId				= ?		"); 
					updQry.append(" AND	roleId				= ?		");
					updQry.append(" AND	sendCountryCode		= ?		");
					updQry.append(" AND	sendCurrencyCode	= ?		");
					updQry.append(" AND	recvCountryCode		= ?		");
					updQry.append(" AND	recvCurrencyCode	= ?		");
					
					quries.add(updQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					
					params.add((String)txnData.get(1)); //Group Id
					paramTypes.add(0);
					params.add((String)txnData.get(x+4));  //sendUserId
					paramTypes.add(0);
					params.add((String)txnData.get(x+5));  //sendLoginId
					paramTypes.add(0);
					params.add((String)txnData.get(x+6));  //sendRoleId
					paramTypes.add(0);
					params.add((String)txnData.get(2)); //sendCountryCode
					paramTypes.add(0);
					params.add((String)txnData.get(3));
					paramTypes.add(0);
					params.add((String)txnData.get(5)); //recvCountryCode
					paramTypes.add(0);
					params.add((String)txnData.get(6));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);
				}
				else if(((String)txnData.get(x+2)).equals("302")) //Transaction Bounced
				{
					updQry		= new StringBuffer();

					String txnBouncedCharges = EnvProperties.getValue("ACH_BOUNCE_CHARGES", (String)txnData.get(1)) == null ? "0.00" : EnvProperties.getValue("ACH_BOUNCE_CHARGES", (String)txnData.get(1));

					updQry.append(" UPDATE Sender SET		");
					updQry.append(" 	txnBounced			= txnBounced + 1,	");
					updQry.append(" 	txnBouncedCharges	= txnBouncedCharges + ?	");
					updQry.append(" WHERE							");
					updQry.append("		groupId				= ?		"); 
					updQry.append(" AND	userId				= ?		"); 
					updQry.append(" AND	loginId				= ?		"); 
					
					quries.add(updQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					
					params.add(txnBouncedCharges); //Txn Bounced Charges
					paramTypes.add(0);
					params.add((String)txnData.get(1)); //Group Id
					paramTypes.add(0);
					params.add((String)txnData.get(x+4));  //sendUserId
					paramTypes.add(0);
					params.add((String)txnData.get(x+5));  //sendLoginId
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);
				}

			}				

			try 
			{
				//Logger.log("TransactionReconciliation Checker errFlag : + " + errFlag + "\n Final Queries : "+ quries +  "  \n  paramsList : "  + paramsList , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
				
				if(!errFlag)
				{
					insertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)txnData.get(1));
					
					if(status.equals("122")) //Transaction File Generated
					{
						insertResult = srNo; 
					}
				}
			}
			catch (Throwable t) 
			{
				errFlag = true;
				Logger.log("Error in updateTxnReconChecker", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL);
				insertResult = -1;
			}

			if(insertResult == -1)
			{
				int revertResult = -1;
				
				quries			= new ArrayList();
				paramsList      = new ArrayList<ArrayList<Object>>();
				paramTypesList	= new ArrayList<ArrayList<Integer>>();

				if(status.equals("122")) //Transaction File Generated
				{						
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
					
					//Logger.log("Status Code 122 Exception Query : "+ delQry.toString() +  "  \n  params : "  + params , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);

					try 
					{
						//Logger.log("TransactionReconciliation Final Queries : "+ quries +  "  \n  paramsList : "  + paramsList , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);

						revertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)txnData.get(1));
					}
					catch (Throwable t) 
					{
						errFlag = true;
						Logger.log("Error in updateTxnReconChecker", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL);
						revertResult = -1;
					}
				}			

			}	
			else
			{
				for(int x=dataArrayStart; x < txnData.size(); x = x+7)
				{
					//Send Transaction Booked Mail and SMS
					EventHandler eh = new EventHandler();
					eh.setGroupId((String)txnData.get(1)); //Group Id
					eh.setUserId((String)txnData.get(x+4));
					eh.setLoginId((String)txnData.get(x+5));
					eh.setRgtn((String)txnData.get(x));

					Logger.log("(String)txnData.get(1) : "+ (String)txnData.get(1)+" (String)txnData.get(x+5) "+(String)txnData.get(x+5) , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
					

					eh.setEventName("MAIL_TXN_STATUS_"+(String)txnData.get(x+2));
					eh.raiseEvent();

					eh.setEventName("SMS_TXN_STATUS_"+(String)txnData.get(x+2));
					eh.raiseEvent();
					
					if(((String)txnData.get(x+2)).equals("201")) //Amount Arrived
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
			errFlag = true;
			Logger.log("Error in updateTxnReconChecker", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL);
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


	public int getTxnFileGenerationQuery(ArrayList txnData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();	
		int fileNumber = 1;

		query.append(" SELECT							");  
		query.append("		max(fileNumber)				"); 
		query.append(" FROM 							"); 
		query.append(" 		TransferFileGeneration		"); 
		query.append(" WHERE 							"); 
		query.append("		groupId				= ?		"); 
		query.append(" AND	countryCode			= ?		");
		query.append(" AND	currencyCode		= ?		");
		query.append(" AND	fileType			= 'T'	");
			
		params.add((String)txnData.get(1));
		paramTypes.add(0);
		params.add((String)txnData.get(2));
		paramTypes.add(0);
		params.add((String)txnData.get(3));
		paramTypes.add(0);

		try
		{			
			Logger.log("getTxnFileGenerationQuery query : " + query +  "  \n params:  " + params, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)txnData.get(1));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTxnFileGenerationQuery ", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query = null;
		}

		if(result != null && result.size() > 0)
		{
			String [] temp	= (String [])result.get(0);

			if(temp[0] != null)
				fileNumber = Integer.parseInt("" + temp[0]) + 1;
			else
				fileNumber = 1;
		}

		params		= new ArrayList<Object>();
		paramTypes	= new ArrayList<Integer>();
		query = new StringBuffer();
		int intResult = -1;	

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
		query.append(" 		'T', "); 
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
			//Logger.log("getTxnFileGenerationQuery query : " + query +  "  \n params:  " + params, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
			intResult = repository.retrieveIdentity(query, params, paramTypes,(String)txnData.get(1));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTxnFileGenerationQuery", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL);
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
			
			//Logger.log("getTxnFileGenerationDetailQuery query : " + query +  "  \n params:  " + params, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);

		}
		catch(Throwable t)
		{
			Logger.log("Error in getTxnFileGenerationDetailQuery", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL);
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}	

		return queries;
	}
	
	public ArrayList getTxnReconCheckerRecords(ArrayList txnInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		

		query.append(" SELECT									");
		query.append(" 		a.rgtn,								");
		query.append(" 		a.sendGroupId,						"); 
		query.append(" 		a.sendUserId,						"); 
		query.append(" 		a.sendLoginId,						"); 
		query.append(" 		a.sendRoleId,						"); 
		query.append("		d.firstName,						");
		query.append("		d.middleName,						");
		query.append("		d.lastName, 						");
		query.append(" 		a.sendCountryCode,					"); 
		query.append(" 		a.sendCurrencyCode,					"); 
		query.append(" 		a.sendAmount, 						");
		query.append(" 		CONVERT(VARCHAR, a.bookingDate, 106) + '@' + CONVERT(VARCHAR(5), a.bookingDate, 114), ");
		query.append(" 		a.recvNickName,						"); 
		query.append(" 		a.recvFirstName,					");
		query.append(" 		a.recvMiddleName,					");
		query.append(" 		a.recvLastName, 					");
		query.append(" 		a.recvCountryCode,					");  
		query.append(" 		a.recvCurrencyCode,					"); 
		query.append(" 		a.recvAmount,						"); 
		query.append(" 		a.receiveModeCode,					"); 
		query.append(" 		b.statusCode, 						");
		query.append(" 		e.description,	 					");		
		query.append(" 		b.recordStatus,	 					");		
		query.append(" 		b.amtArrived,	 					");	
		query.append(" 		CONVERT(VARCHAR, b.amtArrivedDate, 106) + '@' + CONVERT(VARCHAR(5), b.amtArrivedDate, 114), ");
		query.append(" 		b.payAmount,						");
		
		query.append(" 		b.amtCalculated,	 				"); //26
		query.append(" 		b.payAmount,	 					");
		query.append(" 		b.conversionRate,	 				");
		query.append(" 		b.groupTxnSpread,	 				");
		query.append(" 		b.rgTxnSpread,	 					"); //30
		query.append(" 		b.merchTxnSpread,	 				");
		query.append(" 		b.totalspread,	 					");
		query.append(" 		b.conversionRateApplied,	 		");
		query.append(" 		b.serviceTaxAmt,	 				");
		query.append(" 		b.eduCessTaxAmt,	 				"); //35
		query.append(" 		b.highEduCessTaxAmt, 				");
		
		if(((String)txnInfo.get(3)).equals("IBTR"))
		{
			query.append("	f.bankName,		");
			query.append("	f.accountNo,		");
		}
		else if(((String)txnInfo.get(3)).equals("CIP"))
		{
			query.append("	f.bankName,		");
			query.append("	f.accountNo,		");
		}
		else if(((String)txnInfo.get(3)).equals("WIRE"))
		{
			query.append("	f.bankName,		");
			query.append("	f.bankBranch,	");
		}	
		else
		{
			query.append("	'' bankName,	");
			query.append("	'' bankBranch,	");
		}
		
		query.append(" 		a.programCode,		 				");//39
		query.append(" 		g.subStatusCode, 					");
		query.append(" 		g.description,	 					");
		query.append(" 		a.txnRefNo		 					");//42
				
		query.append(" FROM 									");		
		query.append(" 		Transactions a, 					");
		query.append(" 		TransactionStatusDetails b LEFT JOIN SubStatus g ON b.subStatusCode = g.subStatusCode,		");
		query.append(" 		Sender d,							");
		query.append(" 		Status e							");
		if(((String)txnInfo.get(3)).equals("IBTR"))
		{
			query.append("	,TxnIbtrDtls f	");			
		}
		else if(((String)txnInfo.get(3)).equals("CIP"))
		{
			query.append("	,TxnCipDtls f	");			
		}
		else if(((String)txnInfo.get(3)).equals("WIRE"))
		{
			query.append("	,TxnWireDtls f	");
		}
		query.append(" WHERE 									");
		query.append(" 		a.rgtn = b.rgtn 					");
		if(((String)txnInfo.get(3)).equals("IBTR") || ((String)txnInfo.get(3)).equals("WIRE") || ((String)txnInfo.get(3)).equals("CIP"))
		{
			query.append("	AND a.rgtn = f.rgtn					");			
		}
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
		query.append(" AND	a.sendModeCode		= ?				"); 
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
		params.add((String)txnInfo.get(4));
		paramTypes.add(0);
		params.add((String)txnInfo.get(5));
		paramTypes.add(0);
		params.add((String)txnInfo.get(3));
		paramTypes.add(0);
	
		try
		{
			//Logger.log("getManualRecon"+query + " \n params : " +params , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)txnInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getManualRecon", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query 	   = null;
		}

		return result;
	}
	
	private ArrayList serviceTaxData = new ArrayList();

	public int updateTxnReconMaker(ArrayList txnData)
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer updQry		                     = new StringBuffer();
		StringBuffer insQry		                     = new StringBuffer();
		StringBuffer rgtnList		                 = new StringBuffer();
		String [] calRecvAmtData					 = null;
		int dataArrayStart							 = 8;
		int insertResult		                     = -1;
		Map promoBenefitsMap 						 = new HashMap();	
		PromoCode promoCodeObj 						 = new PromoCode();
	
		try
		{			
			/* PROMO CODE GET DATA*/
			try
			{
				for(int x=dataArrayStart; x < txnData.size(); x = x+7)
				{
					rgtnList.append((String)txnData.get(x) + ",");
				}
				
				promoBenefitsMap = promoCodeObj.getPromoBenefitsData(rgtnList.substring(0,rgtnList.length()-1), (String)txnData.get(1));//promoCodeObj #2
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling getPromoBenefitsData.", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL);	
			}
			/* PROMO CODE GET DATA END*/
			
			//Get the Service Tax Details
			try
			{
				serviceTaxData = getGroupServiceTaxBreakUpDetails((String)txnData.get(1), (String)txnData.get(2), (String)txnData.get(3), (String)txnData.get(5), (String)txnData.get(6)); //Group Id, Send Country Code, Send Currency Code, Recv Country Code, Recv Currency Code
			}
			catch (Throwable t) 
			{
				errFlag = true;
				Logger.log("Error in serviceTaxData :: Service Tax Group Id : " + (String)txnData.get(1) + "   Send Country Code : " + (String)txnData.get(2) + "  Send Currency Code : " +  (String)txnData.get(3) + "  Recv Country Code : " +  (String)txnData.get(5) + " Recv Currency Code : " + (String)txnData.get(6), "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL);
			}
			//End Get the Service Tax Details

			for(int x=dataArrayStart; x < txnData.size(); x = x+7)
			{
				//Logger.log("inside Status Code " +  (String)txnData.get(x+2) + "  for RGTN : " + (String)txnData.get(x), "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);	
				
				if(((String)txnData.get(x+2)).equals("201")) //Amount Arrived
				{
					//Logger.log("inside Status Code 201 for RGTN : " + (String)txnData.get(x), "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);				

					try
					{
						calRecvAmtData = calculateReceivingAmount((String)txnData.get(0), (String)txnData.get(1), (String)txnData.get(x), (String)txnData.get(x+2), (String)txnData.get(x+3), promoBenefitsMap); //Admin Login Id, Group Id, rgtn, Status Code, Amount, promoBenefitsMap
					}
					catch (Throwable t) 
					{
						errFlag = true;
						Logger.log("Error in updateTxnReconMaker :: calculateReceivingAmount : Status Code " +  (String)txnData.get(x+2) + "  for RGTN : " + (String)txnData.get(x), "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL);
					}
				}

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

					if(((String)txnData.get(x+2)).equals("201")) //Amount Arrived
					{
						insQry.append("	?,  "); //	      amtArrived,				
						insQry.append("	GETDATE(),  "); //	      amtArrivedDate,			
						insQry.append("	?,  "); //	      amtCalculated,			
						insQry.append("	?,  "); //	      payAmount,				
						insQry.append("	GETDATE(),  "); //	      payDate,					
						insQry.append("	?,  "); //	      conversionRate,			
						insQry.append("	?,  "); //	      groupTxnSpread,			
						insQry.append("	?,  "); //	      rgTxnSpread,				
						insQry.append("	?,  "); //	      merchTxnSpread,				
						insQry.append("	?,  "); //	      totalspread,				
						insQry.append("	?,  "); //	      spreadFlatPercFlag,	
						insQry.append("	?,  "); //	      conversionRateApplied,	
						insQry.append("	?,  "); //	      serviceTaxAmt,	
						insQry.append("	?,  "); //	      eduCessTaxAmt,	
						insQry.append("	?,  "); //	      highEduCessTaxAmt,	
					}
					else
					{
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
					}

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

					
					if(((String)txnData.get(x+2)).equals("201")) //Amount Arrived
					{
						params.add((String)txnData.get(x+3));
						paramTypes.add(0);
						params.add(calRecvAmtData[0]);
						paramTypes.add(0);
						params.add(calRecvAmtData[10]);
						paramTypes.add(0);
						params.add(calRecvAmtData[1]);
						paramTypes.add(0);
						params.add(calRecvAmtData[2]);
						paramTypes.add(0);
						params.add(calRecvAmtData[3]);
						paramTypes.add(0);
						params.add(calRecvAmtData[11]);
						paramTypes.add(0);
						params.add(calRecvAmtData[4]);
						paramTypes.add(0);						
						params.add(calRecvAmtData[5]);
						paramTypes.add(0);
						params.add(calRecvAmtData[6]);
						paramTypes.add(0);
						params.add(calRecvAmtData[7]);
						paramTypes.add(0);
						params.add(calRecvAmtData[8]);
						paramTypes.add(0);
						params.add(calRecvAmtData[9]);
						paramTypes.add(0);
					}

					params.add((String)txnData.get(0));
					paramTypes.add(0);
					params.add((String)txnData.get(x));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					//Logger.log("updateTxnReconMaker : "+ insQry.toString() +  "  \n  params : "  + params , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
				}
				else
				{
					updQry		= new StringBuffer();

					updQry.append(" UPDATE  TransactionStatusDetails SET	");
					updQry.append("		statusCode			= ? ,		");

					if(((String)txnData.get(x+2)).equals("201")) //Amount Arrived
					{
						updQry.append("	amtArrived			= ? ,  ");			//	      amtArrived,				
						updQry.append("	amtArrivedDate		= GETDATE() ,  ");	//	      amtArrivedDate,			
						updQry.append("	amtCalculated		= ? ,  ");			//	      amtCalculated,			
						updQry.append("	payAmount			= ? ,  ");			//	      payAmount,				
						updQry.append("	payDate				= GETDATE() ,  ");	//	      payDate,					
						updQry.append("	conversionRate		= ? ,  ");			//	      conversionRate,			
						updQry.append("	groupTxnSpread		= ? ,  ");			//	      groupTxnSpread,			
						updQry.append("	rgTxnSpread			= ? ,  ");			//	      rgTxnSpread,				
						updQry.append("	merchTxnSpread		= ? ,  ");			//	      merchTxnSpread,				
						updQry.append("	totalspread			= ? ,  ");			//	      totalspread,				
						updQry.append("	spreadFlatPercFlag	= ? ,  ");			//	      spreadFlatPercFlag,	
						updQry.append("	conversionRateApplied= ? , ");			 //	      conversionRateApplied,	
						updQry.append("	serviceTaxAmt		= ? ,  ");			//	      serviceTaxAmt,	
						updQry.append("	eduCessTaxAmt		= ? ,  ");			//	      eduCessTaxAmt,	
						updQry.append("	highEduCessTaxAmt	= ? ,  ");			//	      highEduCessTaxAmt,	
					}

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
					
					if(((String)txnData.get(x+2)).equals("201")) //Amount Arrived
					{
						params.add((String)txnData.get(x+3));
						paramTypes.add(0);
						params.add(calRecvAmtData[0]);
						paramTypes.add(0);
						params.add(calRecvAmtData[10]);
						paramTypes.add(0);
						params.add(calRecvAmtData[1]);
						paramTypes.add(0);
						params.add(calRecvAmtData[2]);
						paramTypes.add(0);
						params.add(calRecvAmtData[3]);
						paramTypes.add(0);
						params.add(calRecvAmtData[11]);
						paramTypes.add(0);
						params.add(calRecvAmtData[4]);
						paramTypes.add(0);
						params.add(calRecvAmtData[5]);
						paramTypes.add(0);
						params.add(calRecvAmtData[6]);
						paramTypes.add(0);
						params.add(calRecvAmtData[7]);
						paramTypes.add(0);
						params.add(calRecvAmtData[8]);
						paramTypes.add(0);
						params.add(calRecvAmtData[9]);
						paramTypes.add(0);
					}

					params.add((String)txnData.get(0));
					paramTypes.add(0);
					params.add((String)txnData.get(x));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					//Logger.log("updateTxnReconMaker : "+ updQry.toString() +  "  \n  params : "  + params , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
				}
			}	

			try 
			{
				//Logger.log("TransactionReconciliation Maker errFlag : " + errFlag + "\n Final Queries : "+ quries +  "  \n  paramsList : "  + paramsList , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
				
				if(!errFlag)
				{
					insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)txnData.get(1));
				}
			}
			catch (Throwable t) 
			{
				errFlag = true;
				Logger.log("Error in updateTxnReconMaker", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL);
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			errFlag = true;
			Logger.log("Error in updateTxnReconMaker", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL);
			insertResult = -1;
		}
		finally
		{
			calRecvAmtData = null;
			insQry         = null;
			updQry         = null;
			quries	       = null;
			params         = null;
			paramTypes     = null;
			paramsList     = null;
			paramTypesList = null;
			serviceTaxData = null;
		}

		return insertResult;
	}

	private String [] calculateReceivingAmount(String loginId, String groupId, String rgtn, String statusCode, String amount, Map promoBenefitsMap) throws Throwable
	{
		//Logger.log("TransactionReconciliation Maker inside calculateReceivingAmount  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
		
		String [] calRecvAmtData 		= new String [12];
		ArrayList txnData 				= new ArrayList();
		String [] conversionRateInfo 	= null;

		double totalSpread			= 0.0d;
		double totalFee				= 0.0d;
		double totalServiceCharge 	= 0.0d;
		double conversionRate 		= 0.0d;
		float epPromo 				= 0.0f;
		float erPromo 				= 0.0f;
		float fcPromo 				= 0.0f;
		float faPromo				= 0.0f;

		try
		{
			txnData = getTransactionDetails(groupId, rgtn);
		}
		catch (Throwable t) 
		{
			errFlag = true;
			Logger.log("Error in updateTxnReconMaker :: calculateReceivingAmount : getTransactionDetails for rgtn : " + rgtn, "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL);
			txnData = null;
		}

		try
		{
			if(txnData != null && txnData.size() > 0)
			{
				//Logger.log("TransactionReconciliation Maker inside calculateReceivingAmount  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);

				String [] txnInfo	= (String [])txnData.get(0);

				if(txnInfo[34].equals("FER") || txnInfo[34].equals("PAYMENTFER"))
				{
					conversionRateInfo =  new String [7];
					conversionRateInfo[0]	= txnInfo[13]; 	//conversionRate				
					conversionRateInfo[1]	= txnInfo[17]; 	//flatPercFlag
					conversionRateInfo[2]	= txnInfo[14]; 	//groupConvSpread			
					conversionRateInfo[3]	= "N"; 			//isGroupConvSpreadApplicable
					conversionRateInfo[4]	= txnInfo[15]; 	//rgConvSpread						
					conversionRateInfo[5]	= "Y"; 			//isRGConvSpreadApplicable					
					conversionRateInfo[6]	= txnInfo[16]; 	//totalspread			
				}
				else
				{
					try
					{
						conversionRateInfo = getConversionRateDetails(groupId, rgtn, amount, txnInfo[5], txnInfo[6], txnInfo[7], txnInfo[8], txnInfo[9], txnInfo[34], txnInfo[4]); //Amount, sendCountryCode, sendCurrencyCode, recvCountryCode, recvCurrencyCode, sendModeCode, sendRoleId
					}
					catch (Throwable t) 
					{
						errFlag = true;
						Logger.log("Error in updateTxnReconMaker :: calculateReceivingAmount : getConversionRateDetails for rgtn : " + rgtn, "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL);
					}						
				}			
				
				//Logger.log("TransactionReconciliation Maker inside calculateReceivingAmount  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + " programCode : " + txnInfo[34] + "  Merchant Spread : " + txnInfo[33], "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
				
				if(txnInfo[34].equals("FER") || txnInfo[34].equals("PAYMENTFER"))
				{
					totalSpread = Double.parseDouble(conversionRateInfo[6]);
					
					//Logger.log("totalSpread : "+totalSpread, "TransactionReconciliation.java", "DoubleChangeLog", null, Logger.INFO);
				}
				else
				{
					if(conversionRateInfo[3].equals("Y")) {
						totalSpread = totalSpread + Double.parseDouble(conversionRateInfo[2]);
						//Logger.log("totalSpread : "+totalSpread, "TransactionReconciliation.java", "DoubleChangeLog", null, Logger.INFO);
					}
	
					if(conversionRateInfo[5].equals("Y")) {
						totalSpread = totalSpread + Double.parseDouble(conversionRateInfo[4]);
						//Logger.log("totalSpread : "+totalSpread, "TransactionReconciliation.java", "DoubleChangeLog", null, Logger.INFO);
					}
				}
				
				totalSpread = totalSpread + Double.parseDouble(txnInfo[33]); //Merch Spread	
				//Logger.log("totalSpread : "+totalSpread, "TransactionReconciliation.java", "DoubleChangeLog", null, Logger.INFO);

				BigDecimal bigTotalSpread = new BigDecimal("" + totalSpread);
				//Logger.log("bigTotalSpread : "+bigTotalSpread, "TransactionReconciliation.java", "DoubleChangeLog", null, Logger.INFO);

				//Logger.log("TransactionReconciliation Maker inside calculateReceivingAmount  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  totalSpread : " + totalSpread, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);

				if(!(txnInfo[18].equals("0"))) {
					totalFee = totalFee + Double.parseDouble(txnInfo[18]);
				}

				if(!(txnInfo[19].equals("0"))) {
					totalFee = totalFee + Double.parseDouble(txnInfo[19]);
				}

				//Logger.log("TransactionReconciliation Maker inside calculateReceivingAmount  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  totalFee : " + totalFee, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
				
				if(!( txnInfo[21].equals("0"))) {
					totalServiceCharge = totalServiceCharge + Double.parseDouble(txnInfo[21]);
				}

				if(!(txnInfo[22].equals("0"))) {
					totalServiceCharge = totalServiceCharge + Double.parseDouble(txnInfo[22]);
				}			
				
				//Logger.log("TransactionReconciliation Maker inside calculateReceivingAmount  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  totalServiceCharge : " + totalServiceCharge, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);

				conversionRate = Double.parseDouble(conversionRateInfo[0]) - (Double.parseDouble(conversionRateInfo[0]) * totalSpread);

				Logger.log("TransactionReconciliation Maker inside calculateReceivingAmount  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  conversionRate = " + conversionRate  + " = " + conversionRateInfo[0] + " - ( " + conversionRateInfo[0] + " * " + totalSpread + " ) ", "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);

				String tempNetConversionRate = conversionRate + "";

				if(tempNetConversionRate.substring(tempNetConversionRate.indexOf('.')+1,tempNetConversionRate.length()).length() > 2){

					tempNetConversionRate = tempNetConversionRate.substring(0,tempNetConversionRate.indexOf('.')+3);
				}
				
				conversionRate = Double.parseDouble(tempNetConversionRate);

				//Logger.log("TransactionReconciliation Maker inside calculateReceivingAmount  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  conversionRate : " + conversionRate, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
			
				boolean isEPpromoActive = false, isERpromoActive = false, isFCpromoActive = false, isFApromoActive = false;
				ArrayList value = (ArrayList) promoBenefitsMap.get(rgtn);
				if(value != null && value.size() > 0)
				{
					epPromo = 0.0f; erPromo = 0.0f; fcPromo = 0.0f; faPromo = 0.0f;
					for(int j=0;j<value.size();j++)
					{
						String [] temp = (String [])value.get(j);
						Logger.log("in map:"+rgtn + " = " + temp[1] + "\t", "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
						if(temp[0].equals(rgtn))
						{
							if((temp[3]).equals("EP"))
							{
								isEPpromoActive = true;
								epPromo = epPromo + Float.parseFloat(temp[4]);
								Logger.log("in map EP :"+rgtn + " = " + temp[0] + " - "  +  temp[1] + " - " +  temp[2] + " - " +  temp[3]+ " - " +  temp[4] , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
							}
							
							if((temp[3]).equals("ER"))
							{
								isERpromoActive = true;
								erPromo = erPromo + Float.parseFloat(temp[4]);
								Logger.log("in map ER :"+rgtn + " = " + temp[0] + " - "  +  temp[1] + " - " +  temp[2] + " - " +  temp[3]+ " - " +  temp[4] , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
							}
							if((temp[3]).equals("FC"))
							{
								isFCpromoActive = true;
								fcPromo = fcPromo + Float.parseFloat(temp[4]);
								Logger.log("in map FC :"+rgtn + " = " + temp[0] + " - "  +  temp[1] + " - " +  temp[2] + " - " +  temp[3]+ " - " +  temp[4] , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
							}
							if((temp[3]).equals("FA"))
							{
								isFApromoActive = true;
								faPromo = faPromo + Float.parseFloat(temp[4]);
								Logger.log("in map FA:"+rgtn + " = " + temp[0] + " - "  +  temp[1] + " - " +  temp[2] + " - " +  temp[3]+ " - " +  temp[4] , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
							}
						}
					}
				}	

				if(isEPpromoActive)
				{
					conversionRate = conversionRate + epPromo;

					Logger.log("TransactionReconciliation Maker inside calculateReceivingAmount for epPromo  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  conversionRate : " + conversionRate + " epPromo : "+ epPromo, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
				}
				if(isFCpromoActive)
				{
					totalFee = fcPromo;

					Logger.log("TransactionReconciliation Maker inside calculateReceivingAmount for fcPromo  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  totalFee : " + totalFee + " fcPromo : "+ fcPromo, "TransactionReconciliation.java", "txnRecon", null, Logger.INFO);
				}
				if(isFApromoActive)
				{
					totalFee = totalFee + faPromo;

					Logger.log("TransactionReconciliation Maker inside calculateReceivingAmount for faPromo  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  totalFee : " + totalFee + " faPromo : "+ faPromo, "TransactionReconciliation.java", "txnRecon", null, Logger.INFO);
				}
				
				long amtCalculated = 0;

				amtCalculated = Math.round((Double.parseDouble(amount) - totalFee) * Double.parseDouble("" +conversionRate)); 
				
				//Logger.log("TransactionReconciliation Maker inside calculateReceivingAmount  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  amtCalculated = " + amtCalculated + " = (" + amount + " - " + totalFee + " - " + txnInfo[25] + " ) * " + conversionRate, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
				
				//Logger.log("TransactionReconciliation Maker inside calculateReceivingAmount  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  txnInfo[23] : " + txnInfo[23] + " totalServiceCharge : " + totalServiceCharge, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);

				if(txnInfo[23].equals("F")) {
					amtCalculated = Math.round(amtCalculated - totalServiceCharge);
				}
				else if(txnInfo[23].equals("P")) {
					amtCalculated = Math.round(amtCalculated - (amtCalculated * totalServiceCharge));
				}

				//Logger.log("TransactionReconciliation Maker inside calculateReceivingAmount  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  txnInfo[24] : " + txnInfo[24] + " FIRC : txnInfo[25] : " + txnInfo[25], "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
				
				if(txnInfo[24].equals("Y"))
				{
					double fircFee = 0.0d;
					fircFee = fircFee + Double.parseDouble(""+txnInfo[25]);
					amtCalculated =  Math.round(amtCalculated - fircFee); //txnInfo(25)-FIRC Fee
				}

				//Logger.log("TransactionReconciliation Maker inside calculateReceivingAmount  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  amtCalculated : " + amtCalculated, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
			
				//Compute Service Tax
				String servTaxAmt		 = "0";
				String eduCessTaxAmt	 = "0";
				String highEduCessTaxAmt = "0";
				
				long payAmount = 0;

				if(txnInfo[34].equals("PAYMENTFDA") || txnInfo[34].equals("FDA"))
				{
					payAmount = (long)(Double.parseDouble(""+txnInfo[12]));
				}
				else
				{
					payAmount = amtCalculated;
					
				/*	if(isERpromoActive)		// uncomment for ER promo
					{
						payAmount += (long) erPromo;

						Logger.log("TransactionReconciliation Maker inside calculateReceivingAmount for erPromo  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  conversionRate : " + conversionRate + " erPromo : "+ erPromo, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
					}  */
				}

				//Logger.log("TransactionReconciliation Maker inside calculateReceivingAmount  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  amtCalculated : " + amtCalculated + "  payAmount : " + payAmount + " programCode : " + txnInfo[34], "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);

				if(serviceTaxData != null && serviceTaxData.size() > 0)
				{
					Logger.log("inside serviceTaxData fro rgtn : " + rgtn, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);

					String [] serviceTaxInfo;
					
					//serviceTaxInfo = getGroupServiceTaxBreakUp(""+amtCalculated);
					serviceTaxInfo = getGroupServiceTaxBreakUp(""+payAmount);
					
					if(serviceTaxInfo != null)
					{
						String servTax = "", eduCess = "", higherEduCess = "", totalEduCess = "", computedServTax = "", defaultFlatServTax = "", payAmtMinusLowerLimit = "", maxServTaxAllowed = "", lowerLimt = "" ;
						double servTaxD = 0.0d, eduCessD = 0.0d, higherEduCessD = 0.0d, computedServTaxD = 0.0d, defaultFlatServTaxD = 0.0d, payAmtMinusLowerLimitD = 0.0d, maxServTaxAllowedD = 0.0d, lowerLimtD = 0.0d;
						double servTaxAmtD = 0.0d, eduCessAmtD = 0.0d, higherEduCessAmtD = 0.0d, payAmountBeforeTaxD = 0.0d, payAmountD = 0.0d;
						String destPayAmtStr = "", servTaxFlatPercFlag = "", eduCessFlatPercFlag = "", highEduCessFlatPercFlag = "", maxServTaxAllowedApplicable = "", compoundType = "";
						
						payAmountBeforeTaxD		= Double.parseDouble("" + payAmount);

						lowerLimt				= serviceTaxInfo[1] == null ? "" :	serviceTaxInfo[1];
						compoundType			= serviceTaxInfo[3] == null ? "" :	serviceTaxInfo[3];
						defaultFlatServTax		= serviceTaxInfo[4] == null ? "" :	serviceTaxInfo[4];
						servTax					= serviceTaxInfo[5] == null ? "" :	serviceTaxInfo[5];
						servTaxFlatPercFlag		= serviceTaxInfo[6] == null ? "" :	serviceTaxInfo[6];
						eduCess					= serviceTaxInfo[7] == null ? "" :	serviceTaxInfo[7];
						eduCessFlatPercFlag		= serviceTaxInfo[8] == null ? "" :	serviceTaxInfo[8];
						higherEduCess			= serviceTaxInfo[9] == null ? "" :	serviceTaxInfo[9];
						highEduCessFlatPercFlag	= serviceTaxInfo[10] == null ? "" :	serviceTaxInfo[10];
						maxServTaxAllowed		= serviceTaxInfo[11] == null ? "" :	serviceTaxInfo[11];
						maxServTaxAllowedApplicable = serviceTaxInfo[12] == null ? "" : serviceTaxInfo[12];

						//Logger.log("inside serviceTaxData fro rgtn : " + rgtn + "\nlowerLimt : "+lowerLimt + "\ncompoundType : "+compoundType + "\ndefaultFlatServTax : "+defaultFlatServTax + "\nservTax : "+servTax + "\nservTaxFlatPercFlag : "+servTaxFlatPercFlag + "\neduCess : "+eduCess + "\neduCessFlatPercFlag : "+eduCessFlatPercFlag + "\nhigherEduCess : "+higherEduCess + "\nhighEduCessFlatPercFlag : "+highEduCessFlatPercFlag + "\nmaxServTaxAllowed : "+maxServTaxAllowed + "\nmaxServTaxAllowedApplicable : "+maxServTaxAllowedApplicable, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);

						defaultFlatServTaxD	= Double.parseDouble(defaultFlatServTax);
						servTaxD			= Double.parseDouble(servTax);
						eduCessD			= Double.parseDouble(eduCess);
						higherEduCessD		= Double.parseDouble(higherEduCess);
						defaultFlatServTaxD	= Double.parseDouble(defaultFlatServTax);
						lowerLimtD			= Double.parseDouble(lowerLimt);

						if(maxServTaxAllowedApplicable.equals("Y"))
							maxServTaxAllowedD = Double.parseDouble(maxServTaxAllowed);

						if(servTaxFlatPercFlag.equals("P") && compoundType.equals("OR"))
						{
							payAmtMinusLowerLimitD	= payAmountBeforeTaxD;
							computedServTaxD		= servTaxD * payAmtMinusLowerLimitD;
							servTaxAmtD				= defaultFlatServTaxD > computedServTaxD ? defaultFlatServTaxD : computedServTaxD;
						}
						else if(servTaxFlatPercFlag.equals("P") && compoundType.equals("AND"))
						{
							payAmtMinusLowerLimitD	= payAmountBeforeTaxD - (lowerLimtD - 1);
							computedServTaxD		= servTaxD * payAmtMinusLowerLimitD;
							servTaxAmtD				= defaultFlatServTaxD + computedServTaxD;
						}
						else if(servTaxFlatPercFlag.equals("F") && compoundType.equals("OR"))
						{
							//payAmtMinusLowerLimitD	= payAmountBeforeTaxD;
							computedServTaxD		= servTaxD;
							servTaxAmtD				= defaultFlatServTaxD > computedServTaxD ? defaultFlatServTaxD : computedServTaxD;
						}
						else if(servTaxFlatPercFlag.equals("F") && compoundType.equals("AND"))
						{
							//payAmtMinusLowerLimitD	= payAmountBeforeTaxD - (lowerLimtD - 1);
							computedServTaxD		= servTaxD;
							servTaxAmtD				= defaultFlatServTaxD + computedServTaxD;
						}

						DecimalFormat df = new DecimalFormat("0.00");
//						DecimalFormat df 			= new DecimalFormat("#.00#############"); // added by Rohan Lad to match client requirement of no rounding off given on email 12/Dec/2024

						if(maxServTaxAllowedApplicable.equals("Y"))
							servTaxAmtD = servTaxAmtD > maxServTaxAllowedD ? maxServTaxAllowedD : servTaxAmtD;

						servTaxAmt	= df.format(servTaxAmtD);
						servTaxAmtD	= Double.parseDouble(servTaxAmt);

						if(eduCessFlatPercFlag.equals("P"))
							eduCessAmtD = eduCessD * servTaxAmtD;
						else if(eduCessFlatPercFlag.equals("F"))
							eduCessAmtD = eduCessD;

						eduCessTaxAmt = df.format(eduCessAmtD);
						eduCessAmtD = Double.parseDouble(eduCessTaxAmt);

						if(highEduCessFlatPercFlag.equals("P"))
							higherEduCessAmtD = higherEduCessD * servTaxAmtD;
						else if(highEduCessFlatPercFlag.equals("F"))
							higherEduCessAmtD = higherEduCessD;

						highEduCessTaxAmt = df.format(higherEduCessAmtD);
						higherEduCessAmtD = Double.parseDouble(highEduCessTaxAmt);
						
						totalEduCess = "" + Math.round(eduCessAmtD + higherEduCessAmtD);
						
						payAmountD = payAmountBeforeTaxD - (Double.parseDouble("" + Math.round(servTaxAmtD)) + Double.parseDouble("" + totalEduCess));
						payAmount = Math.round(payAmountD);	
						
						Logger.log("TransactionReconciliation Maker inside calculateReceivingAmount  loginId : "+ loginId +  " groupId : " + groupId + " rgtn : " + rgtn + " statusCode : " + statusCode + " amount : " + amount + "  amtCalculated : " + amtCalculated + " higherEduCessAmtD : " + higherEduCessAmtD + " eduCessAmtD : " + eduCessAmtD +  " totalEduCess : " + totalEduCess + " servTaxAmtD : " + servTaxAmtD + "  payAmount : " + payAmount + " programCode : " + txnInfo[34], "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);	
					}
					else
					{
						Logger.log("inside serviceTaxData Slab Range not found for rgtn : " + rgtn +  "  amtCalculated : " + amtCalculated, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
					}
				}
				else
				{
					Logger.log("serviceTaxData not defined for rgtn : " + rgtn, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
				}
				//End Compute Service Tax
				
				calRecvAmtData[0] = amtCalculated + "";
				calRecvAmtData[1] = conversionRateInfo[0];
				calRecvAmtData[2] = conversionRateInfo[2];
				calRecvAmtData[3] = conversionRateInfo[4];
				//calRecvAmtData[4] = (Double.parseDouble(""+ totalSpread)) + "";
				calRecvAmtData[4] = bigTotalSpread + "";
				calRecvAmtData[5] = conversionRateInfo[1];
				calRecvAmtData[6] = conversionRate + "";			
				calRecvAmtData[7] = servTaxAmt;			
				calRecvAmtData[8] = eduCessTaxAmt;			
				calRecvAmtData[9] = highEduCessTaxAmt;
				calRecvAmtData[10] = payAmount + "";	
				calRecvAmtData[11] = txnInfo[33]; //Merch Spread

				if(txnInfo[34].equals("PAYMENTFDA") || txnInfo[34].equals("FDA"))
				{
					calRecvAmtData[0]	= txnInfo[12];
					calRecvAmtData[10]	= txnInfo[12];
				}
				
				txnInfo = null;
			}
		}
		catch (Throwable t) 
		{
			errFlag = true;
			Logger.log("Error in updateTxnReconMaker :: calculateReceivingAmount : compute receiving amount for rgtn : " + rgtn, "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL);
		}
		finally
		{			
			conversionRateInfo 	= null;
			txnData 			= null;
		}

		return calRecvAmtData;
	}

	public ArrayList getTransactionDetails(String groupId, String rgtn)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();	

		query.append(" SELECT							");		
		query.append("		a.rgtn,						"); //0
		query.append("		a.sendGroupId,				");
		query.append("		a.sendUserId,				");	
		query.append("		a.sendLoginId,				");
		query.append("		a.sendRoleId,				");
		query.append("		a.sendCountryCode,			"); //5
		query.append("		a.sendCurrencyCode,			");
		query.append("		a.recvCountryCode,			");
		query.append("		a.recvCurrencyCode,			");
		query.append("		a.sendModeCode,				");
		query.append("		CONVERT(VARCHAR, a.bookingDate, 106),	"); //10
		query.append("		a.sendAmount,				"); 
		query.append("		a.recvAmount,				");
		query.append("		a.conversionRate,			");
		query.append("		a.groupTxnSpread,			");
		query.append("		a.rgTxnSpread,				"); //15
		query.append("		a.totalspread,				");
		query.append("		a.spreadflatPercFlag,		");
		query.append("		a.groupTxnFee,				");
		query.append("		a.custTxnFee,				");
		query.append("		a.feeFlatPercFlag,			"); //20
		query.append("		a.groupServiceCharge,		");
		query.append("		a.custServiceCharge,		");
		query.append("		a.serviceChargeFlatPercFlag,");
		query.append("		a.fircFlag,					");
		query.append("		a.fircFee,					"); //25
		query.append("		a.recvGroupId,				");
		query.append("		a.recvUserId,				");
		query.append("		a.recvLoginId,				");
		query.append("		a.recvRoleId,				");
		query.append("		a.recvNickName,				"); //30
		query.append("		a.recvCountry,				");
		query.append("		a.receiveModeCode,			"); //32
		query.append("		a.merchTxnSpread,			"); //33
		query.append("		a.programCode,				"); //34
		query.append("		a.txnRefNo					"); //35
		query.append(" FROM								");
		query.append("		Transactions a				");
		query.append(" WHERE							");
		query.append("		a.sendGroupId = ?			");
		query.append(" AND  a.rgtn = ?					");
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(rgtn);
		paramTypes.add(0);

		try
		{
			//Logger.log("getTransactionDetails"+query + " \n  params : " + params, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionDetails", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}

	private String [] getConversionRateDetails(String groupId, String rgtn, String amount, String sendCountryCode, String sendCurrencyCode, String recvCountryCode, String recvCurrencyCode, String sendModeCode, String programCode, String sendRoleId) {
		
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
		String [] conversionRateInfo 	= new String [6];

		double roundAmount	            = Math.ceil(Double.parseDouble(""+amount));	
		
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
		query.append("		totalConvSpread					"); //11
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
		params.add(groupId);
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
			//Logger.log("getConversionRateDetails GroupCurrencyRate query : " + query +  "  \n params:  " + params, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);

			if(result != null && result.size() > 0)
			{
				String [] temp	= (String [])result.get(0);				

				conversionRateInfo[0]	= temp[0]; //conversionRate				
				conversionRateInfo[1]	= temp[6]; //flatPercFlag
				conversionRateInfo[2]	= temp[7]; //groupConvSpread			
				conversionRateInfo[3]	= temp[8]; //isGroupConvSpreadApplicable
				conversionRateInfo[4]	= temp[9]; //rgConvSpread						
				conversionRateInfo[5]	= temp[10]; //isRGConvSpreadApplicable
				//totalConvSpread			= Float.parseFloat(temp[11]);			
				
				Logger.log("getConversionRateDetails conversionRateInfo : " + conversionRateInfo, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getConversionRateDetails GroupCurrencyRate", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL);
		}
		finally
		{
			params    	= null;
			paramTypes 	= null;
			query 		= null;
			result 		= null;
		}		

		return conversionRateInfo;
	}

	public ArrayList getGroupServiceTaxBreakUpDetails(String groupId, String sendCountryCode, String sendCurrencyCode, String recvCountryCode, String recvCurrencyCode) {
		
		ArrayList<Object> params			= new ArrayList<Object>();
		ArrayList<Integer> paramTypes		= new ArrayList<Integer>();
		StringBuffer query 					= new StringBuffer();
		ArrayList result 					= new ArrayList();	
		ArrayList<String []> serviceTaxInfo = new ArrayList<String []>();
		
		
		query.append(" SELECT								");  
		query.append("		roleId,							"); //0   
		query.append("		rangeFrom,						");       
		query.append("		rangeTo,						");       
		query.append("		compoundType,					");       
		query.append("		defaultServTaxFlat,				");       
		query.append("		servTax,						"); //5   
		query.append("		servTaxFlatPercFlag,			");       
		query.append("		eduCessTax,						");       
		query.append("		eduCessFlatPercFlag,			");       
		query.append("		highEduCessTax,					");       
		query.append("		highEduCessFlatPercFlag,		"); //10  
		query.append("		maxServTaxAllowed,				"); //11  
		query.append("		maxServTaxAllowedApplicable		");       
		query.append(" FROM 								"); 
		query.append(" 		GroupServiceTaxBreakUp			"); 
		query.append(" WHERE 							"); 
		query.append("		groupId				= ?		"); 
		query.append(" AND	recordStatus		= 'A'	");
		query.append(" AND	sendCountryCode		= ?		");
		query.append(" AND	sendCurrencyCode	= ?		");
		query.append(" AND	recvCountryCode		= ?		");
		query.append(" AND	recvCurrencyCode	= ?		");
		query.append(" AND	isActive			= 'Y'	");
		
		params.add(groupId);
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
			//Logger.log("getGroupServiceTaxBreakUpDetails query : " + query +  "  \n params:  " + params, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);

			if(result != null && result.size() > 0)
			{
				for(int x=0; x < result.size(); x++)
				{
					String [] temp	= (String [])result.get(x);
					Logger.log("getGroupServiceTaxBreakUpDetails temp : " + temp, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
					
					serviceTaxInfo.add(temp);
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupServiceTaxBreakUpDetails", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL);
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
			result 		= null;
		}		

		return serviceTaxInfo;
	}
	
	private String [] getGroupServiceTaxBreakUp(String amtCalculated) {
		
		double roundAmount	= Math.ceil(Double.parseDouble(""+amtCalculated));	
		String [] serviceTaxInfo = null;
		
		if(serviceTaxData != null && serviceTaxData.size() > 0)
		{
			for(int x=0; x < serviceTaxData.size(); x++)
			{
				String [] temp	= (String [])serviceTaxData.get(x);
				Logger.log("getGroupServiceTaxBreakUp roundAmount : " + roundAmount +  "rangeFrom : " + Double.parseDouble(""+temp[1]) + " range To : " + Double.parseDouble(""+temp[2]), "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
				
				if(roundAmount >= Double.parseDouble(""+temp[1]) && roundAmount <=Double.parseDouble(""+temp[2]))
				{
					serviceTaxInfo = new String [13];
					serviceTaxInfo = temp;
					break;
				}
			}
		}

		return serviceTaxInfo;
	}
	
	public ArrayList getTxnReconMakerRecords(ArrayList txnInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		
		String fileNumber 				= (String)txnInfo.get(7);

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

		if(((String)txnInfo.get(6)).equals("152"))
		{
			query.append(" 	CONVERT(VARCHAR, c.authorizedDate, 106) + '@' + CONVERT(VARCHAR(5), c.authorizedDate, 114), "); //24
			query.append(" 	c.amount,	 						");		//25
		}
		else
		{
			query.append(" 	CONVERT(VARCHAR, b.amtArrivedDate, 106) + '@' + CONVERT(VARCHAR(5), b.amtArrivedDate, 114), "); //24
			query.append(" 	'0' amount,		 					");		//25			
		}
		
		query.append(" 		b.amtCalculated,	 				"); //26
		query.append(" 		b.payAmount,	 					");
		query.append(" 		b.conversionRate,	 				");
		query.append(" 		b.groupTxnSpread,	 				");
		query.append(" 		b.rgTxnSpread,	 					"); //30
		query.append(" 		b.merchTxnSpread,	 				");
		query.append(" 		b.totalspread,	 					");
		query.append(" 		b.conversionRateApplied,	 		");
		query.append(" 		b.serviceTaxAmt,	 				");
		query.append(" 		b.eduCessTaxAmt,	 				"); //35
		query.append(" 		b.highEduCessTaxAmt, 				");		
		query.append(" 		a.programCode,		 				");	//37
		query.append(" 		a.txnRefNo		 					");	//38
	
		query.append(" FROM 									");
		query.append(" 		Transactions a	 					");

		if(((String)txnInfo.get(6)).equals("152"))
		{		
			query.append(" 	 LEFT JOIN (SELECT rgtn, amount, authorizedDate FROM TxnAmtCollectionStatusDetails WHERE status in ('A','P')) c ON a.rgtn = c.rgtn		");
		}

		query.append(" 		, TransactionStatusDetails b, 		");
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
		query.append("		 AND (b.statusCode  = 152 OR b.statusCode  = 201 OR b.statusCode  = 301 OR b.statusCode  = 401)) ) 		");

		query.append(" AND	a.sendGroupId		= ?				"); 
		query.append(" AND	a.sendCountryCode	= ?				"); 
		query.append(" AND	a.sendCurrencyCode	= ?				"); 
		query.append(" AND	a.recvCountryCode	= ?				");  
		query.append(" AND	a.recvCurrencyCode	= ?				"); 
		query.append(" AND	a.sendModeCode		= ?				"); 
		query.append(" AND	a.sendRoleId IN						");
		query.append("			(SELECT roleId FROM role_mst	");
		query.append("			WHERE roleType = 'SEND')		");
		
		query.append(" AND	a.bookingDate <= CONVERT(datetime,CONVERT(VARCHAR(11), GETDATE(), 106) + ' ' + ?,113) "); 

		if(!fileNumber.equals(""))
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

		query.append(" ORDER BY a.bookingDate DESC, a.rgtn, b.recordStatus");


		params.add((String)txnInfo.get(6));
		paramTypes.add(0);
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
		params.add((String)txnInfo.get(8));
		paramTypes.add(0);
		
		if(!fileNumber.equals(""))
		{
			params.add((String)txnInfo.get(0));
			paramTypes.add(0);
			params.add((String)txnInfo.get(1));
			paramTypes.add(0);
			params.add((String)txnInfo.get(2));
			paramTypes.add(0);
			params.add((String)txnInfo.get(7));
			paramTypes.add(0);
		}
	
		try
		{
			//Logger.log("getManualRecon"+query + " \n params : " +params , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)txnInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getManualRecon", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL);
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}

		return result;
	}
	
	public ArrayList getTransactionDetailsList(String groupId, String rgtn)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();	

		query.append(" SELECT						");		             
		query.append("		a.rgtn,					"); //0              
		query.append("		a.sendGroupId,			");                  
		query.append("		a.sendUserId,			");	                 
		query.append("		a.sendLoginId,			");                  
		query.append("		a.sendRoleId,			");                  
		query.append("		a.sendCountryCode,		"); //5              
		query.append("		a.sendCurrencyCode,		");                  
		query.append("		a.recvCountryCode,		");                  
		query.append("		a.recvCurrencyCode,		");                  
		query.append("		a.sendModeCode,			");                  
																	
		query.append("		CONVERT(VARCHAR, a.bookingDate, 106) + '@' + CONVERT(VARCHAR(5), a.bookingDate, 114),	"); //10
		query.append("		a.sendAmount,			");                  
		query.append("		a.recvAmount,			");                  
									                     
		query.append("		a.conversionRate,		");                  
		query.append("		a.groupTxnSpread,		");                  
		query.append("		a.rgTxnSpread,			"); //15             
		query.append("		a.totalspread,			");                  
		query.append("		a.spreadflatPercFlag,	");                  
									                     
		query.append("		a.groupTxnFee,			");                  
		query.append("		a.custTxnFee,			");                  
		query.append("		a.feeFlatPercFlag,		"); //20             
									                     
		query.append("		a.groupServiceCharge,	");                  
		query.append("		a.custServiceCharge,	");                  
		query.append("		a.serviceChargeFlatPercFlag,	");                  
		query.append("		a.fircFlag,				");                  
		query.append("		a.fircFee,				"); //25             
									                     
		query.append("		a.recvGroupId,			");                  
		query.append("		a.recvUserId,			");                  
		query.append("		a.recvLoginId,			");                  
		query.append("		a.recvRoleId,			");                  
		query.append("		a.recvNickName,	        "); //30             
									                     
		query.append("		a.receiveModeCode,		");                  

		query.append("		b.roleType,				");      	
		query.append("		b.roleName ,			");      
		query.append("		c.roleType,				");      
		query.append("		c.roleName,  			"); //35     
		query.append("		d.country,				"); 
		query.append("		e.country ,				");

		query.append("		a.recvFirstName,        ");      
		query.append("		a.recvMiddleName,       ");      
		query.append("		a.recvLastName,        	");  //40    
		query.append("		a.recvGender,           "); //41    
		query.append("		a.recvState,            "); 
		query.append("		a.recvCity,				");      	 
		query.append("		a.recvCountry,			");      
		query.append("		a.recvPinCode,          "); //45     
		query.append("		a.recvEmailId,          ");      
		query.append("		a.recvResPhone,         ");  
		query.append("		a.recvOffPhone,         "); 
		query.append("		a.recvMobileNo,         "); 
		query.append("		a.recvFax,              "); //50

		query.append("		a.recvAccHolderName,    "); 
		query.append("		a.recvAccNumber,        "); 
		query.append("		a.recvAccType, 	 		"); 
		query.append("		a.recvMicr, 			"); 
		query.append("		a.recvBankName, 	 	"); //55
		query.append("		a.recvBankBranch, 	 	"); 
		query.append("		a.recvBankCity, 	 	"); 
		query.append("		a.recvBankState, 	 	"); 
		query.append("		a.recvIsSameBank,		"); 
		query.append("		a.recvNearestLogisticCity,	"); //60

		query.append("		f.recordStatus,			");    		
		query.append("		f.statusCode,			"); 
		query.append("		g.description, 			"); 
		query.append("		g.userDescription,  	"); 	
		query.append("		f.subStatusCode,		"); //65
		query.append("		f.amtArrived,			"); 
		query.append("		CONVERT(VARCHAR, f.amtArrivedDate, 106) + '@' + CONVERT(VARCHAR(5), f.amtArrivedDate, 114),		"); 
		query.append("		f.amtCalculated,		"); 
		query.append("		f.payAmount,			"); 
		query.append("		CONVERT(VARCHAR, f.payDate, 106) + '@' + CONVERT(VARCHAR(5), f.payDate, 114),				"); //70 
		query.append("		f.conversionRate,		"); 
		query.append("		f.groupTxnSpread,		"); 
		query.append("		f.rgTxnSpread,			"); 
		query.append("		f.totalspread,			"); 
		query.append("		f.spreadFlatPercFlag,	"); //75
		query.append("		f.conversionRateApplied,");  
		query.append("		f.serviceTaxAmt,		"); 
		query.append("		f.eduCessTaxAmt,		"); 
		query.append("		f.highEduCessTaxAmt,	"); 
		query.append("		f.statusRemarks,		"); //80
		query.append("		f.updatedBy,			"); 
		query.append("		CONVERT(VARCHAR, f.updatedDate, 106) + '@' + CONVERT(VARCHAR(5), f.updatedDate, 114),			"); 
		query.append("		f.authorizedBy,			"); 
		query.append("		CONVERT(VARCHAR, f.authorizedDate, 106) + '@' + CONVERT(VARCHAR(5), f.authorizedDate, 114),		"); 
		query.append("		h.firstName,			"); //85
		query.append("		h.middleName,			"); 
		query.append("		h.lastName,				"); 
		query.append("		a.merchTxnSpread,		"); //88
		query.append("		f.merchTxnSpread,		"); //89		
		query.append("		a.groupTransactionId,	"); //90
		query.append("		a.programCode,			"); //91
		
		query.append("		i.webName,				");	//92	
		query.append("		i.txnType,				");		
		query.append("		i.ipAddress,			");
		query.append("		i.country_code,			");	//95
		query.append("		i.country_name,			");         
		query.append("		i.region,				"); //97          
		query.append("		i.city,					");        
		query.append("		i.latitude,				");      
		query.append("		i.longitude,			"); //100		
		query.append("		i.zipcode,				"); //101
		
		query.append("		i.time_zone,			"); //102
		query.append("		i.isp_name,				"); //103
		query.append("		i.domain_name,			"); //104
		query.append("		i.netspeed,				"); //105
		query.append("		i.idd_code,				"); //106
		query.append("		i.area_code,			"); //107
		
		query.append("		fu.recordStatus,		");
		query.append("		fu.statusCode,			");
		query.append("		fu.subStatusCode,		");//110
		query.append("		fu.payAmount,			");
		query.append("		fu.conversionRate,		");
		query.append("		fu.conversionRateApplied, ");//113
		query.append("		a.fircPurpose,			  ");//114
		query.append(" 		j.subStatusCode, 		");//115
		query.append(" 		j.description,	 		");//116
		query.append(" 		a.txnRefNo	 			");//117
		
		query.append("	FROM						"); 			
		query.append("		Transactions a			"); 
		query.append("					LEFT OUTER JOIN (SELECT rgtn, recordStatus, statusCode, subStatusCode, payAmount, conversionRate, conversionRateApplied ");
		query.append("									 FROM TransactionStatusDetails		");	
		query.append("									 WHERE								");
		query.append("										recordStatus	= 'U'			");
		query.append("									 AND	rgtn		= ?)  fu		");
		query.append("					ON a.rgtn = fu.rgtn, ");
		query.append("		role_mst b,				"); 
		query.append("		role_mst c,				"); 
		query.append("		Country d,				"); 
		query.append("		Country e,				"); 
		query.append("		TransactionStatusDetails f LEFT JOIN SubStatus j ON f.subStatusCode = j.subStatusCode,	");  
		query.append("		Status g,				"); 
		query.append("		Sender h,				"); 
		query.append("		TransactionTechnicalDetails i		"); 
		query.append("	WHERE									"); 
		query.append("		a.sendRoleId = b.roleId				"); 				
		query.append("	AND	a.recvRoleId = c.roleId 			"); 					
		query.append("	AND	a.sendCountryCode = d.countryCode	"); 	
		query.append("	AND	a.recvCountryCode = e.countryCode 	"); 
		query.append("	AND	a.rgtn			= f.rgtn 			"); 
		query.append("	AND	f.statusCode	= g.statusCode 		"); 
		query.append("	AND	a.sendGroupId	= h.groupId 		"); 
		query.append("	AND	a.sendUserId	= h.userId			"); 
		query.append("	AND	a.sendLoginId	= h.loginId 		"); 
		query.append("	AND	a.rgtn			= i.rgtn	 		"); 
		query.append("	AND	f.recordStatus	= 'A'				"); 
		query.append("	AND	a.sendGroupId	= ?					"); 
		query.append("	AND	a.rgtn			= ?					"); 
		
		params.add(rgtn);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);
		params.add(rgtn);
		paramTypes.add(0);

		try
		{
			//Logger.log("getTransactionDetailsList"+query + " \n  params : " + params, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionDetailsList", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}

	public ArrayList getTxnRiskDecisionReconMakerRecords(ArrayList txnInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		
		String criteria 				= (String)txnInfo.get(7);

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
		query.append(" 		c.comments,		 					");//25	
		query.append(" 		g.amount,		 					");//26	
		query.append(" 		b.subStatusCode,		 				");//27	
		query.append(" 		a.txnRefNo,		 						");//28	
		query.append(" 		a.sendModeCode,		 					");//29	
		query.append(" 		a.programCode		 					");//30	
		
		query.append(" FROM 									");
		query.append(" 		Transactions a	 					");		
		query.append(" 		LEFT JOIN TxnRiskScoreDetails f ON a.rgtn = f.rgtn	");		
		query.append(" 		LEFT JOIN (SELECT amount, rgtn FROM TxnAmtCollectionStatusDetails WHERE status in ('A','P')) g ON a.rgtn = g.rgtn,	");		
		query.append(" 		TransactionStatusDetails b 			");

		query.append(" 		LEFT JOIN (							");	
		query.append(" 				SELECT TOP 1000 rgtn, comments, recordStatus, statusCode	");
		query.append(" 				FROM														");
		query.append(" 					(SELECT TransactionRiskDecision.*,						");
		query.append(" 					ROW_NUMBER() OVER (PARTITION BY rgtn, statusCode, recordStatus ORDER BY treId DESC) AS RN	");
		query.append(" 					FROM TransactionRiskDecision WHERE updatedDate > GETDATE() - 20 ) AS t						");
		query.append(" 				WHERE RN = 1												");
		query.append(" 				ORDER BY treId DESC												");	
		query.append(" 		) c ON b.rgtn = c.rgtn and b.recordStatus = c.recordStatus and b.statusCode=c.statusCode,		");

		//SELECT rgtn, comments, recordStatus, statusCode FROM TransactionRiskDecision 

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
		//query.append("		 OR b.recordStatus  = 'U')			");

		query.append("		 OR (b.recordStatus  = 'U' 			");
		query.append("		 AND (b.statusCode  = 101 OR b.statusCode  = 151 OR b.statusCode  = 152 OR b.statusCode  = 154 OR b.statusCode  = 303 OR b.statusCode  = 304)) ) 		");

		query.append(" AND	a.sendGroupId		= ?				"); 
		query.append(" AND	a.sendCountryCode	= ?				"); 
		query.append(" AND	a.sendCurrencyCode	= ?				"); 
		query.append(" AND	a.recvCountryCode	= ?				");  
		query.append(" AND	a.recvCurrencyCode	= ?				"); 
		query.append(" AND	a.sendModeCode		= ?				"); 
		query.append(" AND	a.sendRoleId IN						");
		query.append("			(SELECT roleId FROM role_mst	");
		query.append("			WHERE roleType = 'SEND')		");

		if((!criteria.equals("NA")) || (!criteria.equals("")))
		{
			if(criteria.equals("NEW_RECV"))
			{
				query.append(" AND a.recvNickName + '~' + a.receiveModeCode+ '~' + a.recvAccNumber+ '~' + a.recvMicr  NOT IN (SELECT recvNickName + '~' + receiveModeCode + '~' + recvAccNumber+ '~' +recvMicr FROM Transactions g, TransactionStatusDetails h WHERE a.sendUserId = g.sendUserId AND a.sendGroupId = g.sendGroupId AND g.rgtn = h.rgtn AND h.statusCode  IN (152,122,201,202,203,403) AND h.recordStatus = 'A' GROUP BY recvNickName , g.receiveModeCode, g.recvAccNumber , g.recvMicr )");
			}
			else if(criteria.equals("OLD_RECV"))
			{
				query.append(" AND a.recvNickName + '~' + a.receiveModeCode+ '~' + a.recvAccNumber+ '~' + a.recvMicr   IN (SELECT recvNickName + '~' + receiveModeCode + '~' + recvAccNumber+ '~' +recvMicr FROM Transactions g, TransactionStatusDetails h WHERE a.sendUserId = g.sendUserId AND a.sendGroupId = g.sendGroupId AND g.rgtn = h.rgtn AND h.statusCode IN (152,122,201,202,203,403) AND h.recordStatus = 'A' GROUP BY recvNickName , g.receiveModeCode, g.recvAccNumber , g.recvMicr )");
			}
			else if(criteria.equals("HIGH_AMT"))
			{
				query.append(" AND a.sendAmount >=(SELECT amount FROM RiskTxnAmountLimit WHERE sendCountryCode=? AND sendCurrencyCode=? and recvCountryCode=? and recvCurrencyCode=? and sendModeCode=? and isActive='Y') ");
			}
			else if(criteria.equals("LOW_RISK_SCORE"))
			{
				query.append(" AND f.RiskScore < 50	 "); 
			}
			else if(criteria.equals("HIGH_RISK_SCORE"))
			{
				query.append(" AND f.RiskScore >= 50 "); 
			}
			else if(criteria.equals("NEG_IP"))
			{
				query.append(" AND f.RiskScoreDtls like '%\"IPHIGHRISK\":\"1\"%' ");
			}
			else if(criteria.equals("NEW_TXN"))
			{
				query.append(" AND f.RiskScoreDtls like '%\"NEWTXN\":\"1\"%' "); 
			}
			else if(criteria.equals("NEW_CORRIDOR"))
			{
				query.append(" AND a.sendCountryCode NOT IN (SELECT sendCountryCode FROM Transactions g ,TransactionStatusDetails h WHERE a.sendUserId = g.sendUserId AND a.sendGroupId = g.sendGroupId AND g.rgtn = h.rgtn AND h.statusCode IN (152,122,201,202,203,403) AND h.recordStatus = 'A' GROUP BY sendCountryCode)  ");
			}			
		}

		if(!((String)txnInfo.get(6)).equals("") && ((String)txnInfo.get(6)).equals("304"))
		{
			query.append(" AND a.bookingDate > DATEADD(DAY, -90, GETDATE()) ");
		}

		query.append(" ORDER BY a.bookingDate , a.rgtn, b.recordStatus");

		params.add((String)txnInfo.get(6));
		paramTypes.add(0);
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
		
		if(!criteria.equals(""))
		{
			if(criteria.equals("HIGH_AMT"))
			{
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
			}
		}

		try
		{
			Logger.log("getManualRecon"+query + " \n params : " +params , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)txnInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getManualRecon", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL);
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}

		return result;
	}

	public int updateTxnRiskDecisionReconMakerRecords(ArrayList txnData)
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
		boolean errFlag = false;


		try
		{	

			for(int x=dataArrayStart; x < txnData.size(); x = x+8)
			{
				Logger.log("inside Status Code " +  (String)txnData.get(x+2) + "  for RGTN : " + (String)txnData.get(x), "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
				
				if(((String)txnData.get(x+1)).equals("A"))
				{
					if(((String)txnData.get(x+2)).equals("151")) //Risk Evaluation in Progress
					{
						updQry		= new StringBuffer();

						updQry.append(" UPDATE  TransactionStatusDetails SET	");
						updQry.append("		statusCode			= ? ,			");
						updQry.append("		updatedBy			= ? ,			");
						updQry.append("		updatedDate			= GETDATE()		");	
						updQry.append("	WHERE 									");
						updQry.append("		rgtn				= ?				");
						updQry.append("	AND	recordStatus		= 'A'			");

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

					}
					else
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
					}

					
					insQry		= new StringBuffer();
					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();

					insQry.append(" INSERT INTO TransactionRiskDecision	"); 
					insQry.append("    (groupId,				"); 
					insQry.append("    userId,				"); 
					insQry.append("    loginId,				"); 
					insQry.append("    rgtn,				"); 
					insQry.append("    recordStatus,			"); 
					insQry.append("    statusCode,				"); 
					insQry.append("    comments,				"); 
					insQry.append("    updatedBy,				"); 
					insQry.append("    updatedDate)				"); 
					insQry.append(" VALUES					"); 
					insQry.append("    (					"); 
					insQry.append(" 	?,  				"); 
					insQry.append(" 	?,  				"); 
					insQry.append(" 	?,  				"); 
					insQry.append(" 	?,  				"); 
					
					if(((String)txnData.get(x+2)).equals("151")) //Risk Evaluation in Progress
						insQry.append(" 	'A',  				"); 
					else
						insQry.append(" 	'U',  				"); 

					insQry.append(" 	?,  				"); 
					insQry.append(" 	?,  				"); 
					insQry.append(" 	?,  				"); 
					insQry.append(" 	GETDATE()			"); 
					insQry.append("     )					"); 

					params.add((String)txnData.get(1));//groupId
					paramTypes.add(0);
					params.add((String)txnData.get(x+4));//userId
					paramTypes.add(0);
					params.add((String)txnData.get(x+5));//loginId
					paramTypes.add(0);
					params.add((String)txnData.get(x));//rgtn
					paramTypes.add(0);
					params.add((String)txnData.get(x+2));//statusCode
					paramTypes.add(0);
					params.add((String)txnData.get(x+7));//comments
					paramTypes.add(0);
					params.add((String)txnData.get(0));//updatedBy
					paramTypes.add(0);

					quries.add(insQry.toString());

					paramsList.add(params);
					paramTypesList.add(paramTypes);

					Logger.log("updateTxnRiskDecisionReconMakerRecords : "+ insQry.toString() +  "  \n  params : "  + params , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);

				}
				else
				{
					updQry		= new StringBuffer();

					updQry.append(" UPDATE  TransactionStatusDetails SET	");
					updQry.append("		statusCode			= ? ,			");
					updQry.append("		updatedBy			= ? ,			");
					updQry.append("		updatedDate			= GETDATE()		");	
					updQry.append("	WHERE 									");
					updQry.append("		rgtn				= ?				");
					updQry.append("	AND	recordStatus		= 'U'			");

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

					
					
					updQry		= new StringBuffer();
					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();

					updQry.append("	UPDATE TransactionRiskDecision SET	"); 
					updQry.append("		statusCode	= ?,				"); 
					updQry.append("		comments	= ?,				"); 
					updQry.append("		updatedBy	= ?,				"); 
					updQry.append("		updatedDate	= GETDATE()			"); 
					updQry.append("	WHERE 								");				
					updQry.append("		rgtn		= ?					"); 
					updQry.append("	AND	recordStatus	= 'U'			"); 

					params.add((String)txnData.get(x+2));//statusCode
					paramTypes.add(0);
					params.add((String)txnData.get(x+7));//comments
					paramTypes.add(0);
					params.add((String)txnData.get(0));//updatedBy
					paramTypes.add(0);
					params.add((String)txnData.get(x));//rgtn
					paramTypes.add(0);

					quries.add(updQry.toString());

					paramsList.add(params);
					paramTypesList.add(paramTypes);

					Logger.log("updateTxnRiskDecisionReconMakerRecords : "+ updQry.toString() +  "  \n  params : "  + params , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
				
				}

				
			}	

			try 
			{
				Logger.log("TransactionReconciliation Maker errFlag : " + errFlag + "\n Final Queries : "+ quries +  "  \n  paramsList : "  + paramsList , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
				
				if(!errFlag)
				{
					insertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)txnData.get(1));
				}
			}
			catch (Throwable t) 
			{
				errFlag = true;
				Logger.log("Error in updateTxnRiskDecisionReconMakerRecords", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL);
				insertResult = -1;
			}
			
			if (insertResult != -1)
			{
				for(int x=dataArrayStart; x < txnData.size(); x = x+8)
				{
					if(((String)txnData.get(x+1)).equals("A"))
					{
						if(((String)txnData.get(x+2)).equals("151")) //Risk Evaluation in Progress
						{
							//Send Mail
							EventHandler eh = new EventHandler();
							eh.setGroupId((String)txnData.get(1)); //groupId
							eh.setLoginId((String)txnData.get(x+5)); //loginId
							eh.setRgtn((String)txnData.get(x)); //rgtn
							eh.setEventName("MAIL_TXN_STATUS_151");
							eh.raiseEvent();
							
							//Send sms
							eh.setEventName("SMS_TXN_STATUS_151");
							eh.raiseEvent();
						}
					}
					
				}	
			}
			
			
		}
		catch(Throwable t)
		{
			errFlag = true;
			Logger.log("Error in updateTxnRiskDecisionReconMakerRecords", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL);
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
	
	public ArrayList getTxnRiskDecisionReconCheckerRecords(ArrayList txnInfo)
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
		query.append(" 		CONVERT(VARCHAR, b.amtArrivedDate, 106) + '@' + CONVERT(VARCHAR(5), b.amtArrivedDate, 114), ");//24
		query.append(" 		c.comments,		 					");//25	
		query.append(" 		a.txnRefNo,		 					");//26	
		query.append(" 		a.sendModeCode,		 				");//27	
		query.append(" 		a.programCode		 				");//28
		query.append(" FROM 									");
		query.append(" 		Transactions a, 					");
		query.append(" 		TransactionStatusDetails b 			");
		query.append(" 		LEFT JOIN (SELECT rgtn, comments, recordStatus, statusCode FROM TransactionRiskDecision) c ON b.rgtn = c.rgtn and b.recordStatus = c.recordStatus and b.statusCode=c.statusCode,		");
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
		query.append(" AND	a.sendModeCode		= ?				"); 
		query.append(" AND	a.sendRoleId IN						");
		query.append("			(SELECT roleId FROM role_mst	");
		query.append("			WHERE roleType = 'SEND')		");
		query.append(" ORDER BY a.bookingDate , a.rgtn, b.recordStatus");


		params.add((String)txnInfo.get(6));
		paramTypes.add(0);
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
	
		try
		{
			//Logger.log("getManualRecon"+query + " \n params : " +params , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)txnInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getManualRecon", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query 	   = null;
		}

		return result;
	}


	public int updateTxnRiskDecisionReconCheckerRecords(ArrayList txnData)
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		
		ArrayList<Object> params		= null;
		ArrayList<Integer> paramTypes	= null;
		StringBuffer updQry		        = new StringBuffer();
		StringBuffer delQry		        = new StringBuffer();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;		
		int dataArrayStart				= 8;		
		boolean errFlag = false;


		try
		{
			for(int x=dataArrayStart; x < txnData.size(); x = x+8)
			{
				delQry		= new StringBuffer();

				delQry.append(" DELETE FROM  TransactionStatusDetails ");
				delQry.append("	WHERE 								");
				delQry.append("		rgtn				= (SELECT rgtn FROM TransactionStatusDetails WHERE rgtn = ? AND recordStatus = 'U') ");
				delQry.append("	AND	recordStatus		= 'A'		");

				quries.add(delQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
		
				params.add((String)txnData.get(x));
				paramTypes.add(0);
				
				paramsList.add(params);
				paramTypesList.add(paramTypes);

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
		
				params.add((String)txnData.get(0));
				paramTypes.add(0);
				params.add((String)txnData.get(x));
				paramTypes.add(0);
				
				paramsList.add(params);
				paramTypesList.add(paramTypes);

				Logger.log("update to A : "+ updQry.toString() +  "  \n  params : "  + params , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
				
				Logger.log("inside Status Code " +  (String)txnData.get(x+2) + "  for RGTN : " + (String)txnData.get(x), "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);	
				
				if(((String)txnData.get(x+2)).equals("301")) //Transaction Closed
				{
					updQry		= new StringBuffer();

					updQry.append(" UPDATE SenderTransactionDetails SET		");
					updQry.append(" 	pendingAmt				= pendingAmt			- "+ ((String)txnData.get(x+3)) +",	");
					updQry.append(" 	pendingTxns				= pendingTxns			- 1									"); 	
					updQry.append(" WHERE							");
					updQry.append("		groupId				= ?		"); 
					updQry.append(" AND	userId				= ?		"); 
					updQry.append(" AND	loginId				= ?		"); 
					updQry.append(" AND	roleId				= ?		");
					updQry.append(" AND	sendCountryCode		= ?		");
					updQry.append(" AND	sendCurrencyCode	= ?		");
					updQry.append(" AND	recvCountryCode		= ?		");
					updQry.append(" AND	recvCurrencyCode	= ?		");
					
					quries.add(updQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					
					params.add((String)txnData.get(1)); //Group Id
					paramTypes.add(0);
					params.add((String)txnData.get(x+4));  //sendUserId
					paramTypes.add(0);
					params.add((String)txnData.get(x+5));  //sendLoginId
					paramTypes.add(0);
					params.add((String)txnData.get(x+6));  //sendRoleId
					paramTypes.add(0);
					params.add((String)txnData.get(2)); //sendCountryCode
					paramTypes.add(0);
					params.add((String)txnData.get(3));
					paramTypes.add(0);
					params.add((String)txnData.get(5)); //recvCountryCode
					paramTypes.add(0);
					params.add((String)txnData.get(6));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);
				}

				insQry		= new StringBuffer();
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
	
				insQry.append(" INSERT INTO TransactionRiskDecision	"); 
				insQry.append("    (groupId,				"); 
				insQry.append("    userId,				"); 
				insQry.append("    loginId,				"); 
				insQry.append("    rgtn,				"); 
				insQry.append("    recordStatus,			"); 
				insQry.append("    statusCode,				"); 
				insQry.append("    comments,				"); 
				insQry.append("    updatedBy,				"); 
				insQry.append("    updatedDate)				"); 
				insQry.append(" VALUES					"); 
				insQry.append("    (					"); 
				insQry.append(" 	?,  				"); 
				insQry.append(" 	?,  				"); 
				insQry.append(" 	?,  				"); 
				insQry.append(" 	?,  				"); 
				insQry.append(" 	'A',  				"); 
				insQry.append(" 	?,  				"); 
				insQry.append(" 	?,  				"); 
				insQry.append(" 	?,  				"); 
				insQry.append(" 	GETDATE()			"); 
				insQry.append("     )					"); 
	
				params.add((String)txnData.get(1));//groupId
				paramTypes.add(0);
				params.add((String)txnData.get(x+4));//userId
				paramTypes.add(0);
				params.add((String)txnData.get(x+5));//loginId
				paramTypes.add(0);
				params.add((String)txnData.get(x));//rgtn
				paramTypes.add(0);
				params.add((String)txnData.get(x+2));//statusCode
				paramTypes.add(0);
				params.add((String)txnData.get(x+7));//comments
				paramTypes.add(0);
				params.add((String)txnData.get(0));//updatedBy
				paramTypes.add(0);
	
				quries.add(insQry.toString());
	
				paramsList.add(params);
				paramTypesList.add(paramTypes);

			}				

			try 
			{
				Logger.log("TransactionReconciliation Checker errFlag : + " + errFlag + "\n Final Queries : "+ quries +  "  \n  paramsList : "  + paramsList , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
				
				if(!errFlag)
				{
					insertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)txnData.get(1));
				}
			}
			catch (Throwable t) 
			{
				errFlag = true;
				Logger.log("Error in updateTxnRiskDecisionReconCheckerRecords", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL);
				insertResult = -1;
			}

			if(insertResult != -1)
			{
				for(int x=dataArrayStart; x < txnData.size(); x = x+8)
				{
					//Send Transaction Booked Mail and SMS
					EventHandler eh = new EventHandler();
					eh.setGroupId((String)txnData.get(1)); //Group Id
					eh.setUserId((String)txnData.get(x+4));
					eh.setLoginId((String)txnData.get(x+5));
					eh.setRgtn((String)txnData.get(x));

					Logger.log("(String)txnData.get(1) : "+ (String)txnData.get(1)+" (String)txnData.get(x+5) "+(String)txnData.get(x+5) , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
					

					eh.setEventName("MAIL_TXN_STATUS_"+(String)txnData.get(x+2));
					eh.raiseEvent();

					eh.setEventName("SMS_TXN_STATUS_"+(String)txnData.get(x+2));
					eh.raiseEvent();	

				}
			}
		}
		catch(Throwable t)
		{
			errFlag = true;
			Logger.log("Error in updateTxnRiskDecisionReconCheckerRecords", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL);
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


	public ArrayList getTxnReconCheckerRecordsExcel(ArrayList txnInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		

		query.append(" SELECT									");
		query.append(" 		a.rgtn,								");
		query.append(" 		a.sendGroupId,						"); 
		query.append(" 		a.sendUserId,						"); 
		query.append(" 		a.sendLoginId,						"); 
		query.append(" 		a.sendRoleId,						"); 
		query.append("		d.firstName,						");
		query.append("		d.middleName,						");
		query.append("		d.lastName, 						");
		query.append(" 		a.sendCountryCode,					"); 
		query.append(" 		a.sendCurrencyCode,					"); 
		query.append(" 		a.sendAmount, 						");
		query.append(" 		CONVERT(VARCHAR, a.bookingDate, 106) + '@' + CONVERT(VARCHAR(5), a.bookingDate, 114), ");
		query.append(" 		a.recvNickName,						"); 
		query.append(" 		a.recvFirstName,					");
		query.append(" 		a.recvMiddleName,					");
		query.append(" 		a.recvLastName, 					");
		query.append(" 		a.recvCountryCode,					");  
		query.append(" 		a.recvCurrencyCode,					"); 
		query.append(" 		a.recvAmount,						"); 
		query.append(" 		a.receiveModeCode,					"); 
		query.append(" 		b.statusCode, 						");//20
		query.append(" 		e.description,	 					");//21	
		query.append(" 		b.recordStatus,	 					");		
		query.append(" 		b.amtArrived,	 					");	
		query.append(" 		CONVERT(VARCHAR, b.amtArrivedDate, 106) + '@' + CONVERT(VARCHAR(5), b.amtArrivedDate, 114), ");
		query.append(" 		b.payAmount,						");
		
		query.append(" 		b.amtCalculated,	 				"); //26
		query.append(" 		b.payAmount,	 					");
		query.append(" 		b.conversionRate,	 				");
		query.append(" 		b.groupTxnSpread,	 				");
		query.append(" 		b.rgTxnSpread,	 					"); //30
		query.append(" 		b.merchTxnSpread,	 				");
		query.append(" 		b.totalspread,	 					");
		query.append(" 		b.conversionRateApplied,	 		");
		query.append(" 		b.serviceTaxAmt,	 				");
		query.append(" 		b.eduCessTaxAmt,	 				"); //35
		query.append(" 		b.highEduCessTaxAmt, 				");
		
		if(((String)txnInfo.get(3)).equals("IBTR"))
		{
			query.append("	f.bankName,		");
			query.append("	f.accountNo,	");
		}
		else if(((String)txnInfo.get(3)).equals("CIP"))
		{
			query.append("	f.bankName,		");
			query.append("	f.accountNo,	");
		}
		else if(((String)txnInfo.get(3)).equals("WIRE"))
		{
			query.append("	f.bankName,		");
			query.append("	f.bankBranch,	");
		}	
		else
		{
			query.append("	'' bankName,	"); //37
			query.append("	'' bankBranch,	"); //38
		}
		
		query.append("	g.coverRate,	");	//39
		query.append("	g.ticketNo,		");	//40
		query.append("	a.programCode,		"); //41
		query.append("	a.txnRefNo,			"); //42
		query.append("	a.spreadflatPercFlag	"); //43
								
		query.append(" FROM 									");		
		query.append(" 		Transactions a 					");
		query.append(" 		LEFT OUTER JOIN TransactionDealRate g ON g.rgtn=a.rgtn	");
		query.append("		LEFT OUTER JOIN TransactionStatusDetails b ON a.rgtn =b.rgtn, ");
		query.append(" 		Sender d,							");
		query.append(" 		Status e							");
		if(((String)txnInfo.get(3)).equals("IBTR"))
		{
			query.append("	,TxnIbtrDtls f	");			
		}
		else if(((String)txnInfo.get(3)).equals("CIP"))
		{
			query.append("	,TxnCipDtls f	");			
		}
		else if(((String)txnInfo.get(3)).equals("WIRE"))
		{
			query.append("	,TxnWireDtls f	");
		}
		query.append(" WHERE 									");
		query.append(" 		a.rgtn = b.rgtn 					");
		if(((String)txnInfo.get(3)).equals("IBTR") || ((String)txnInfo.get(3)).equals("WIRE") || ((String)txnInfo.get(3)).equals("CIP"))
		{
			query.append("	AND a.rgtn = f.rgtn					");			
		}
		query.append(" AND	a.sendGroupId = d.groupId			");
		query.append(" AND	a.sendUserId = d.userId				");
		query.append(" AND	a.sendLoginId  = d.loginId			");
		query.append(" AND	b.statusCode = e.statusCode			");
		query.append(" AND	b.statusCode		= ? 			");
		query.append(" AND	b.recordStatus		= 'A'			");
		query.append(" AND	a.sendGroupId		= ?				"); 
		
		if(((String)txnInfo.get(1)).equals("Eurozone"))
		{
			String euroCountries = EnvProperties.getValue("EURO_COUNTRIES") == null ? "EU" : EnvProperties.getValue("EURO_COUNTRIES");
			query.append(" AND	a.sendCountryCode IN ('EU','DE','" + euroCountries.replaceAll("," ,"','") + "')	"); 
		}
		else
		{	
			query.append(" AND	a.sendCountryCode	= ?				");
		}
		
		query.append(" AND	a.sendCurrencyCode	= ?				"); 
		query.append(" AND	a.recvCountryCode	= ?				");  
		query.append(" AND	a.recvCurrencyCode	= ?				"); 
		query.append(" AND	a.sendModeCode		= ?				"); 
		query.append(" AND	a.sendRoleId IN						");
		query.append("			(SELECT roleId FROM role_mst	");
		query.append("			WHERE roleType = 'SEND')		");

		if(	!((String)txnInfo.get(9)).equals("") && !((String)txnInfo.get(10)).equals(""))
		{
			query.append(" AND b.amtArrivedDate BETWEEN CONVERT(datetime, ? + ' 00:00',104) AND CONVERT(datetime, ? + ' 23:59',104)");
		}
		
		query.append(" ORDER BY a.bookingDate DESC, a.rgtn, b.recordStatus");


		params.add((String)txnInfo.get(6));
		paramTypes.add(0);
		params.add((String)txnInfo.get(0));
		paramTypes.add(0);
		if(!(((String)txnInfo.get(1)).equals("Eurozone")))
		{	
			params.add((String)txnInfo.get(1));
			paramTypes.add(0);
		}
		params.add((String)txnInfo.get(2));
		paramTypes.add(0);
		params.add((String)txnInfo.get(4));
		paramTypes.add(0);
		params.add((String)txnInfo.get(5));
		paramTypes.add(0);
		params.add((String)txnInfo.get(3));
		paramTypes.add(0);

		if(	!((String)txnInfo.get(9)).equals("") && !((String)txnInfo.get(10)).equals(""))
		{
			params.add((String)txnInfo.get(9));
			paramTypes.add(0);
			params.add((String)txnInfo.get(10));
			paramTypes.add(0);
		}
		

		try
		{
			//Logger.log("getManualRecon"+query + " \n params : " +params , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)txnInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTxnReconCheckerRecordsExcel", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query 	   = null;
		}

		return result;
	}

	
	public ArrayList getTransactionMakerRecords(ArrayList txnInfo)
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
		query.append("		c.firstName,						");//5
		query.append("		c.middleName,						");
		query.append("		c.lastName, 						");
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
		query.append(" 		d.description,	 					");		
		query.append(" 		b.recordStatus,	 					");		
		query.append(" 		b.amtArrived,	 					");
		query.append(" 	CONVERT(VARCHAR, b.amtArrivedDate, 106) + '@' + CONVERT(VARCHAR(5), b.amtArrivedDate, 114), "); //24
		query.append(" 	'0' amount,			 					");		//25
		query.append(" 		g.subStatusCode, 					");//26
		query.append(" 		g.description,	 					");
		query.append(" 		a.txnRefNo	 						");//28
		query.append(" 	FROM				 					");		
		query.append(" 		Transactions a,	 					");
		query.append(" 		TransactionStatusDetails b LEFT JOIN SubStatus g ON b.subStatusCode = g.subStatusCode,");
		query.append(" 		Sender c,	 						");
		query.append(" 		Status d	 						");
		query.append(" 	WHERE				 					");		
		query.append(" 		a.rgtn = b.rgtn 					");
		query.append(" AND	a.sendGroupId = c.groupId			");
		query.append(" AND	a.sendUserId = c.userId				");
		query.append(" AND	a.sendLoginId  = c.loginId			");
		query.append(" AND	b.statusCode = d.statusCode			");
		query.append(" AND	a.rgtn IN							");
		query.append(" (SELECT a.rgtn 		 					");						
		query.append(" FROM 									");
		query.append(" 		Transactions a,	 					");
		query.append(" 		TransactionStatusDetails b	 		");
		query.append(" WHERE 									");
		query.append(" 		a.rgtn = b.rgtn 					");		
		query.append(" AND	b.statusCode = ?					");
		//query.append(" AND	b.recordStatus = 'A'				");		
		query.append(" AND	a.sendGroupId		= ?				"); 
		query.append(" AND	a.sendCountryCode	= ?				"); 
		query.append(" AND	a.sendCurrencyCode	= ?				"); 
		query.append(" AND	a.recvCountryCode	= ?				");  
		query.append(" AND	a.recvCurrencyCode	= ?				"); 
		query.append(" AND	a.sendModeCode		= ?				"); 
		query.append(" AND	a.sendRoleId IN						");
		query.append("			(SELECT roleId FROM role_mst	");
		query.append("			WHERE roleType = 'SEND')		");
		
		query.append(" AND	a.bookingDate <= CONVERT(datetime,CONVERT(VARCHAR(11), GETDATE(), 106) + ' ' + ?,113)"); 
		query.append(" )										");
		query.append(" ORDER BY a.bookingDate DESC, a.rgtn, b.recordStatus");

		params.add((String)txnInfo.get(6));
		paramTypes.add(0);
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
		params.add((String)txnInfo.get(8));
		paramTypes.add(0);
		
		try
		{
			//Logger.log("getManualRecon"+query + " \n params : " +params , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)txnInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionMakerRecords", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL);
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}

		return result;
	}
	
	public ArrayList getTxnReconMakerPullRecords(ArrayList txnInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		
		String fileNumber 				= (String)txnInfo.get(7);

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

		query.append(" 	CONVERT(VARCHAR, c.authorizedDate, 106) + '@' + CONVERT(VARCHAR(5), c.authorizedDate, 114), "); //24
		query.append(" 	c.amount,	 						");		//25
		query.append(" 		b.amtCalculated,	 				"); //26
		query.append(" 		b.payAmount,	 					");
		query.append(" 		b.conversionRate,	 				");
		query.append(" 		b.groupTxnSpread,	 				");
		query.append(" 		b.rgTxnSpread,	 					"); //30
		query.append(" 		b.merchTxnSpread,	 				");
		query.append(" 		b.totalspread,	 					");
		query.append(" 		b.conversionRateApplied,	 		");
		query.append(" 		b.serviceTaxAmt,	 				");
		query.append(" 		b.eduCessTaxAmt,	 				"); //35
		query.append(" 		b.highEduCessTaxAmt, 				");
		query.append(" 		c.status,							"); //37
				
		query.append(" 		a.programCode,		 				");	//38
		query.append(" 		a.txnRefNo		 					");	//39
	
		query.append(" FROM 									");
		query.append(" 		Transactions a	 					");
		query.append(" 	 LEFT JOIN (SELECT rgtn, amount, authorizedDate, status FROM TxnAmtCollectionStatusDetails WHERE status in ("+ (String)txnInfo.get(9) +")) c ON a.rgtn =c.rgtn   ");
		query.append(" 		, TransactionStatusDetails b, 		");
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
		query.append("		 AND (b.statusCode  = 201 OR b.statusCode  = 301 OR b.statusCode  = 302 OR b.statusCode  = 401)) ) 		");

		query.append(" AND	a.sendGroupId		= ?				"); 
		query.append(" AND	a.sendCountryCode	= ?				"); 
		query.append(" AND	a.sendCurrencyCode	= ?				"); 
		query.append(" AND	a.recvCountryCode	= ?				");  
		query.append(" AND	a.recvCurrencyCode	= ?				"); 
		query.append(" AND	a.sendModeCode		= ?				"); 
		query.append(" AND	a.sendRoleId IN						");
		query.append("			(SELECT roleId FROM role_mst	");
		query.append("			WHERE roleType = 'SEND')		");
		
		query.append(" AND	a.bookingDate <= CONVERT(datetime,CONVERT(VARCHAR(11), GETDATE(), 106) + ' ' + ?,113) "); 

		if(!fileNumber.equals(""))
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

		query.append(" ORDER BY a.bookingDate DESC, a.rgtn, b.recordStatus");


		params.add((String)txnInfo.get(6));
		paramTypes.add(0);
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
		params.add((String)txnInfo.get(8));
		paramTypes.add(0);
		
		if(!fileNumber.equals(""))
		{
			params.add((String)txnInfo.get(0));
			paramTypes.add(0);
			params.add((String)txnInfo.get(1));
			paramTypes.add(0);
			params.add((String)txnInfo.get(2));
			paramTypes.add(0);
			params.add((String)txnInfo.get(7));
			paramTypes.add(0);
		}
	
		try
		{
			//Logger.log("getManualRecon"+query + " \n params : " +params , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)txnInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getManualRecon", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL);
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}

		return result;
	}
	
	public ArrayList getTxnReconMakerRecordsExcel(ArrayList txnInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		
		String fileNumber 				= (String)txnInfo.get(7);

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

		if(((String)txnInfo.get(6)).equals("152"))
		{
			query.append(" 	CONVERT(VARCHAR, c.authorizedDate, 106) + '@' + CONVERT(VARCHAR(5), c.authorizedDate, 114), "); //24
			query.append(" 	c.amount,	 						");		//25
			query.append(" 		b.amtCalculated,	 				"); //26
			query.append(" 		b.payAmount,	 					");
			query.append(" 		a.conversionRate,	 				");
			query.append(" 		a.groupTxnSpread,	 				");
			query.append(" 		a.rgTxnSpread,	 					"); //30
			query.append(" 		a.merchTxnSpread,	 				");
			query.append(" 		a.totalspread,	 					");
			query.append(" 		b.conversionRateApplied,	 		");
			query.append(" 		b.serviceTaxAmt,	 				");
			query.append(" 		b.eduCessTaxAmt,	 				"); //35
			query.append(" 		b.highEduCessTaxAmt, 				");
		}
		else
		{
			query.append(" 	CONVERT(VARCHAR, b.amtArrivedDate, 106) + '@' + CONVERT(VARCHAR(5), b.amtArrivedDate, 114), "); //24
			query.append(" 	'0' amount,		 					");		//25
			query.append(" 		b.amtCalculated,	 				"); //26
			query.append(" 		b.payAmount,	 					");
			query.append(" 		b.conversionRate,	 				");
			query.append(" 		b.groupTxnSpread,	 				");
			query.append(" 		b.rgTxnSpread,	 					"); //30
			query.append(" 		b.merchTxnSpread,	 				");
			query.append(" 		b.totalspread,	 					");
			query.append(" 		b.conversionRateApplied,	 		");
			query.append(" 		b.serviceTaxAmt,	 				");
			query.append(" 		b.eduCessTaxAmt,	 				"); //35
			query.append(" 		b.highEduCessTaxAmt, 				");
		}
		
		query.append(" 		a.programCode,		 					");	//37
		query.append(" 		f.conversionRate,	 					");	//38
		query.append(" 		f.groupTxnSpread,	 					");	//39
		query.append(" 		f.rgTxnSpread,	 						");	//40
		query.append(" 		f.totalspread,	 						");	//41
		query.append(" 		a.txnRefNo,		 						");	//42
		query.append(" 		a.spreadflatPercFlag					");	//43
	
		query.append(" FROM 									");
		query.append(" 		Transactions a	 					");

		if(((String)txnInfo.get(6)).equals("152"))
		{		
			query.append(" 	 LEFT JOIN (SELECT rgtn, amount, authorizedDate FROM TxnAmtCollectionStatusDetails WHERE status in ('A','P')) c ON a.rgtn = c.rgtn		");
		}

		query.append(" 		, TransactionStatusDetails b, 		");
		query.append(" 		Sender d,							");
		query.append(" 		Status e,							");
		query.append(" 		GroupCurrencyRate f					");
		query.append(" WHERE 									");
		query.append(" 		a.rgtn = b.rgtn 					");
		query.append(" AND	a.sendGroupId = d.groupId			");
		query.append(" AND	a.sendUserId = d.userId				");
		query.append(" AND	a.sendLoginId  = d.loginId			");
		query.append(" AND	b.statusCode = e.statusCode			");
		query.append(" AND	((b.recordStatus  = 'A'				");
		query.append("			AND	b.statusCode  = ? )			");

		query.append("		 OR (b.recordStatus  = 'U' 			");
		query.append("		 AND (b.statusCode  = 152 OR b.statusCode  = 201 OR b.statusCode  = 301 OR b.statusCode  = 401)) ) 		");

		query.append(" AND	a.sendGroupId		= ?				");

		if(((String)txnInfo.get(1)).equals("Eurozone"))
		{
				String euroCountries = EnvProperties.getValue("EURO_COUNTRIES") == null ? "EU" : EnvProperties.getValue("EURO_COUNTRIES");
				query.append(" AND	a.sendCountryCode IN ('EU','DE','" + euroCountries.replaceAll("," ,"','") + "')	"); 
		}
		else
		{	
				query.append(" AND	a.sendCountryCode	= ?				");
		}
		
		query.append(" AND	a.sendCurrencyCode	= ?				"); 
		query.append(" AND	a.recvCountryCode	= ?				");  
		query.append(" AND	a.recvCurrencyCode	= ?				"); 
		query.append(" AND	a.sendModeCode		= ?				"); 
		query.append(" AND	a.sendRoleId IN						");
		query.append("			(SELECT roleId FROM role_mst	");
		query.append("			WHERE roleType = 'SEND')		");
		
		query.append(" AND	a.bookingDate <= CONVERT(datetime,CONVERT(VARCHAR(11), GETDATE(), 106) + ' ' + ?,113) "); 

		query.append(" AND	a.sendAmount 										");
		query.append("		BETWEEN rangeFrom AND rangeTo						");
		query.append(" AND	f.groupId				= a.sendGroupId				");
		query.append(" AND	f.recordStatus			= 'A'						");
		query.append(" AND	f.sendCountryCode		= a.sendCountryCode			");
		query.append(" AND	f.sendCurrencyCode		= a.sendCurrencyCode		");	
		query.append(" AND	f.recvCountryCode		= a.recvCountryCode			");
		query.append(" AND	f.recvCurrencyCode		= a.recvCurrencyCode		");
		query.append(" AND	f.sendModeCode			= a.sendModeCode			");
		query.append(" AND	f.programCode			= a.programCode 			");
		query.append(" AND	f.roleId				= a.sendRoleId 				");
		
		if(!fileNumber.equals(""))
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

		query.append(" ORDER BY a.bookingDate DESC, a.rgtn, b.recordStatus");


		params.add((String)txnInfo.get(6));
		paramTypes.add(0);
		params.add((String)txnInfo.get(0));
		paramTypes.add(0);

		if(!(((String)txnInfo.get(1)).equals("Eurozone")))
		{	
			params.add((String)txnInfo.get(1));
			paramTypes.add(0);
		}
		params.add((String)txnInfo.get(2));
		paramTypes.add(0);
		params.add((String)txnInfo.get(4));
		paramTypes.add(0);
		params.add((String)txnInfo.get(5));
		paramTypes.add(0);
		params.add((String)txnInfo.get(3));
		paramTypes.add(0);
		params.add((String)txnInfo.get(8));
		paramTypes.add(0);
		
		if(!fileNumber.equals(""))
		{
			params.add((String)txnInfo.get(0));
			paramTypes.add(0);
			params.add((String)txnInfo.get(1));
			paramTypes.add(0);
			params.add((String)txnInfo.get(2));
			paramTypes.add(0);
			params.add((String)txnInfo.get(7));
			paramTypes.add(0);
		}
	
		try
		{
			//Logger.log("getTxnReconMakerRecordsExcel"+query + " \n params : " +params , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)txnInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTxnReconMakerRecordsExcel", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL);
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}

		return result;
	}

	public int updateRiskDecisionRecords(ArrayList txnData)
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer updQry		                     = null;
		StringBuffer insQry		                     = null;		
		int insertResult		                     = -1;
		
		try
		{	
			for(int x= 3; x < txnData.size(); x = x+6)
			{
			//	if(((String)txnData.get(x+4)).equals("A"))
			//	{	
					insQry		= new StringBuffer();
					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();

					insQry.append(" INSERT INTO TransactionRiskDecision	"); 
					insQry.append("    (groupId,						"); 
					insQry.append("    userId,							"); 
					insQry.append("    loginId,							"); 
					insQry.append("    rgtn,							"); 
					insQry.append("    recordStatus,					"); 
					insQry.append("    statusCode,						"); 
					insQry.append("    comments,						"); 
					insQry.append("    updatedBy,						"); 
					insQry.append("    updatedDate,						"); 
					insQry.append("    subStatusCode)					"); 
					insQry.append(" VALUES								"); 
					insQry.append("    (								"); 
					insQry.append(" 	?,  							"); 
					insQry.append(" 	?,  							"); 
					insQry.append(" 	?,  							"); 
					insQry.append(" 	?,  							"); 
					insQry.append(" 	?,  							"); 
					insQry.append(" 	?,  							"); 
					insQry.append(" 	?,  							"); 
					insQry.append(" 	?,  							"); 
					insQry.append(" 	GETDATE(),						"); 
					insQry.append(" 	?								"); 
					insQry.append("    )								"); 

					params.add((String)txnData.get(1));//groupId
					paramTypes.add(0);
					params.add((String)txnData.get(x+1));//userId
					paramTypes.add(0);
					params.add((String)txnData.get(x+2));//loginId
					paramTypes.add(0);
					params.add((String)txnData.get(x));//rgtn
					paramTypes.add(0);
					params.add((String)txnData.get(x+4));//recordStatus
					paramTypes.add(0);
					params.add((String)txnData.get(2));//statusCode
					paramTypes.add(0);
					params.add((String)txnData.get(x+3));//comments
					paramTypes.add(0);
					params.add((String)txnData.get(0));//updatedBy
					paramTypes.add(0);
					params.add((String)txnData.get(x+5));//subStatus
					paramTypes.add(0);

					quries.add(insQry.toString());
					paramsList.add(params);
					paramTypesList.add(paramTypes);

			/*	}
				else
				{  */
					
					updQry		= new StringBuffer();
					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					
					updQry.append("	UPDATE TransactionStatusDetails SET	"); 
					updQry.append("		subStatusCode = ?,			"); 
					updQry.append("		updatedBy = ?,				"); 
					updQry.append("		updatedDate	= GETDATE()		"); 
					updQry.append("	WHERE 							");				
					updQry.append("		rgtn = ?					");			
					updQry.append("	AND	statusCode = 151			"); 
					updQry.append("	AND	recordStatus = 'A'			"); 

					params.add((String)txnData.get(x+5));//subStatus
					paramTypes.add(0);
					params.add((String)txnData.get(0));//updatedBy
					paramTypes.add(0);
					params.add((String)txnData.get(x));//rgtn
					paramTypes.add(0);
					
					quries.add(updQry.toString());
					paramsList.add(params);
					paramTypesList.add(paramTypes);
			//	}									
				
			}
			try 
			{
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)txnData.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in inner catch updateTxnRiskDecisionReconMakerRecords", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL);
				insertResult = -1;
			}			
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateTxnRiskDecisionReconMakerRecords", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL);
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


	public int updateTxnCloseMaker(ArrayList  txnData)
	{
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer updQry		                     = null;
		StringBuffer insQry		                     = null;		
		int insertResult		                     = -1;
		
		String groupId = "";
		if(txnData.size() > 0)
		{
			int index = txnData.size()-1;
			groupId = (String)txnData.get(index);
		}
		
		try
		{
			for(int x=1; x < txnData.size()-1; x = x+4)
			{
				if(((String)txnData.get(x+1)).equals("A"))
				{
					insQry		= new StringBuffer();
					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();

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
					insQry.append("		      ?,						");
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



					params.add((String)txnData.get(x+2));
					paramTypes.add(0);
					params.add((String)txnData.get(x+3));
					paramTypes.add(0);
					params.add((String)txnData.get(0));
					paramTypes.add(0);
					params.add((String)txnData.get(x));
					paramTypes.add(0);

					quries.add(insQry.toString());
					paramsList.add(params);
					paramTypesList.add(paramTypes);
					
				}
				else
				{
					updQry		= new StringBuffer();
					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();

					updQry.append(" UPDATE  TransactionStatusDetails SET	");
					updQry.append("		statusCode			= ? ,			");
					updQry.append("		subStatusCode		= ? ,			");
					updQry.append("		updatedBy			= ? ,			");
					updQry.append("		updatedDate			= GETDATE()		");	
					updQry.append("	WHERE 									");
					updQry.append("		rgtn				= ?				");
					updQry.append("	AND	  recordStatus		= 'U'			");

					params.add((String)txnData.get(x+2));
					paramTypes.add(0);
					params.add((String)txnData.get(x+3));
					paramTypes.add(0);
					params.add((String)txnData.get(0));
					paramTypes.add(0);
					params.add((String)txnData.get(x));
					paramTypes.add(0);	
					
					quries.add(updQry.toString());
					paramsList.add(params);
					paramTypesList.add(paramTypes);
				}
			}
			
			//Logger.log("updateTxnCloseMaker"+query + " \n params : " +params , "TransactionReconciliation.java", "updateTxnCloseMaker", null, Logger.INFO);

			insertResult = repository.executeBatch(quries, paramsList, paramTypesList, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateTxnCloseMaker", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL);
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
	
	public ArrayList getTxnReconMakerRecordsExcelPull(ArrayList txnInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		
		String fileNumber 				= (String)txnInfo.get(7);
	//	String returnStatus				= (String)txnInfo.get(8);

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

		if(((String)txnInfo.get(6)).equals("122"))
		{
			query.append(" 	CONVERT(VARCHAR, c.authorizedDate, 106) + '@' + CONVERT(VARCHAR(5), c.authorizedDate, 114), "); //24
			query.append(" 	c.amount,	 						");		//25
			query.append(" 		b.amtCalculated,	 				"); //26
			query.append(" 		b.payAmount,	 					");
			query.append(" 		a.conversionRate,	 				");
			query.append(" 		a.groupTxnSpread,	 				");
			query.append(" 		a.rgTxnSpread,	 					"); //30
			query.append(" 		a.merchTxnSpread,	 				");
			query.append(" 		a.totalspread,	 					");
			query.append(" 		b.conversionRateApplied,	 		");
			query.append(" 		b.serviceTaxAmt,	 				");
			query.append(" 		b.eduCessTaxAmt,	 				"); //35
			query.append(" 		b.highEduCessTaxAmt, 				");
		}
		else
		{
			query.append(" 	CONVERT(VARCHAR, b.amtArrivedDate, 106) + '@' + CONVERT(VARCHAR(5), b.amtArrivedDate, 114), "); //24
			query.append(" 	'0' amount,		 					");		//25
			query.append(" 		b.amtCalculated,	 				"); //26
			query.append(" 		b.payAmount,	 					");
			query.append(" 		b.conversionRate,	 				");
			query.append(" 		b.groupTxnSpread,	 				");
			query.append(" 		b.rgTxnSpread,	 					"); //30
			query.append(" 		b.merchTxnSpread,	 				");
			query.append(" 		b.totalspread,	 					");
			query.append(" 		b.conversionRateApplied,	 		");
			query.append(" 		b.serviceTaxAmt,	 				");
			query.append(" 		b.eduCessTaxAmt,	 				"); //35
			query.append(" 		b.highEduCessTaxAmt, 				");
		}
		
		query.append(" 		a.programCode,		 					");	//37
		query.append(" 		f.conversionRate,	 					");	//38
		query.append(" 		f.groupTxnSpread,	 					");	//39
		query.append(" 		f.rgTxnSpread,	 						");	//40
		query.append(" 		f.totalspread,	 						");	//41
		query.append(" 		c.status,	 							");	//42
		query.append("		a.groupTxnFee,							");//43
		query.append("		a.custTxnFee,							");//44
		query.append("		a.txnRefNo								");//45
	
		query.append(" FROM 									");
		query.append(" 		Transactions a	 					");

		if(((String)txnInfo.get(6)).equals("122") )
		{		
			query.append(" 	 LEFT JOIN (SELECT rgtn, amount, authorizedDate,status FROM TxnAmtCollectionStatusDetails WHERE status in ("+ (String)txnInfo.get(8) +")) c ON a.rgtn = c.rgtn		");
		}

		query.append(" 		, TransactionStatusDetails b, 		");
		query.append(" 		Sender d,							");
		query.append(" 		Status e,							");
		query.append(" 		GroupCurrencyRate f					");
		query.append(" WHERE 									");
		query.append(" 		a.rgtn = b.rgtn 					");
		query.append(" AND	a.sendGroupId = d.groupId			");
		query.append(" AND	a.sendUserId = d.userId				");
		query.append(" AND	a.sendLoginId  = d.loginId			");
		query.append(" AND	b.statusCode = e.statusCode			");
		query.append(" AND	((b.recordStatus  = 'A'				");
		query.append("			AND	b.statusCode  = ? )			");

		query.append("		 OR (b.recordStatus  = 'U' 			");
		query.append("		 AND (b.statusCode  = 122 OR b.statusCode  = 201 OR b.statusCode  = 301 OR b.statusCode  = 401)) ) 		");

		query.append(" AND	a.sendGroupId		= ?				"); 
		query.append(" AND	a.sendCountryCode	= ?				"); 
		query.append(" AND	a.sendCurrencyCode	= ?				"); 
		query.append(" AND	a.recvCountryCode	= ?				");  
		query.append(" AND	a.recvCurrencyCode	= ?				"); 
		query.append(" AND	a.sendModeCode		= ?				"); 
		query.append(" AND	a.sendRoleId IN						");
		query.append("			(SELECT roleId FROM role_mst	");
		query.append("			WHERE roleType = 'SEND')		");
		
		query.append(" AND	a.sendAmount 										");
		query.append("		BETWEEN rangeFrom AND rangeTo						");
		query.append(" AND	f.groupId				= a.sendGroupId				");
		query.append(" AND	f.recordStatus			= 'A'						");
		query.append(" AND	f.sendCountryCode		= a.sendCountryCode			");
		query.append(" AND	f.sendCurrencyCode		= a.sendCurrencyCode		");	
		query.append(" AND	f.recvCountryCode		= a.recvCountryCode			");
		query.append(" AND	f.recvCurrencyCode		= a.recvCurrencyCode		");
		query.append(" AND	f.sendModeCode			= a.sendModeCode			");
		query.append(" AND	f.programCode			= a.programCode 			");
		query.append(" AND	f.roleId				= a.sendRoleId 				");
		
		if(!fileNumber.equals(""))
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

		query.append(" ORDER BY a.bookingDate DESC, a.rgtn, b.recordStatus");

		params.add((String)txnInfo.get(6));
		paramTypes.add(0);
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
		
		if(!fileNumber.equals(""))
		{
			params.add((String)txnInfo.get(0));
			paramTypes.add(0);
			params.add((String)txnInfo.get(1));
			paramTypes.add(0);
			params.add((String)txnInfo.get(2));
			paramTypes.add(0);
			params.add((String)txnInfo.get(7));
			paramTypes.add(0);
		}
	
		try
		{
			//Logger.log("getTxnReconMakerRecordsExcel"+query + " \n params : " +params , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)txnInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTxnReconMakerRecordsExcelPull", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL);
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}

		return result;
	}

	public ArrayList getTxnReconCheckerRecordsExcelPull(ArrayList txnInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
		String fileNumber 				= (String)txnInfo.get(7);

		query.append(" SELECT									");
		query.append(" 		a.rgtn,								");
		query.append(" 		a.sendGroupId,						"); 
		query.append(" 		a.sendUserId,						"); 
		query.append(" 		a.sendLoginId,						"); 
		query.append(" 		a.sendRoleId,						"); 
		query.append("		d.firstName,						");
		query.append("		d.middleName,						");
		query.append("		d.lastName, 						");
		query.append(" 		a.sendCountryCode,					"); 
		query.append(" 		a.sendCurrencyCode,					"); 
		query.append(" 		a.sendAmount, 						");
		query.append(" 		CONVERT(VARCHAR, a.bookingDate, 106) + '@' + CONVERT(VARCHAR(5), a.bookingDate, 114), ");
		query.append(" 		a.recvNickName,						"); 
		query.append(" 		a.recvFirstName,					");
		query.append(" 		a.recvMiddleName,					");
		query.append(" 		a.recvLastName, 					");
		query.append(" 		a.recvCountryCode,					");  
		query.append(" 		a.recvCurrencyCode,					"); 
		query.append(" 		a.recvAmount,						"); 
		query.append(" 		a.receiveModeCode,					"); 
		query.append(" 		b.statusCode, 						");//20
		query.append(" 		e.description,	 					");//21	
		query.append(" 		b.recordStatus,	 					");		
		query.append(" 		b.amtArrived,	 					");	
		query.append(" 		CONVERT(VARCHAR, b.amtArrivedDate, 106) + '@' + CONVERT(VARCHAR(5), b.amtArrivedDate, 114), ");
		query.append(" 		b.payAmount,						");
		query.append(" 		b.amtCalculated,	 				"); //26
		query.append(" 		b.payAmount,	 					");
		query.append(" 		b.conversionRate,	 				");
		query.append(" 		b.groupTxnSpread,	 				");
		query.append(" 		b.rgTxnSpread,	 					"); //30
		query.append(" 		b.merchTxnSpread,	 				");
		query.append(" 		b.totalspread,	 					");
		query.append(" 		b.conversionRateApplied,	 		");
		query.append(" 		b.serviceTaxAmt,	 				");
		query.append(" 		b.eduCessTaxAmt,	 				"); //35
		query.append(" 		b.highEduCessTaxAmt, 				");
		query.append("		h.bankName,							"); //37
		query.append("		h.accountNo,						"); //38
		query.append("		g.coverRate,						");	//39
		query.append("		g.ticketNo,							");	//40
		query.append("		a.programCode,						"); //41
		query.append(" 		c.status,	 						");	//42
		query.append("		a.groupTxnFee,						");//43
		query.append("		a.custTxnFee,						");//44
		query.append("		a.txnRefNo							");//45
		query.append(" FROM 									");		
		query.append(" 		Transactions a 					");
		query.append(" 	 LEFT JOIN (SELECT rgtn, amount, authorizedDate,status FROM TxnAmtCollectionStatusDetails WHERE status in ("+ (String)txnInfo.get(8) +")) c ON a.rgtn = c.rgtn		");
		query.append(" 		LEFT OUTER JOIN TransactionDealRate g ON g.rgtn=a.rgtn	");
		query.append("		LEFT OUTER JOIN TransactionStatusDetails b ON a.rgtn =b.rgtn, ");
		query.append(" 		Sender d,							");
		query.append(" 		Status e ,							");
		query.append(" 		TxnAchDtls h						");
		query.append(" WHERE 									");
		query.append(" 		a.rgtn = b.rgtn 					");
		query.append(" AND	a.sendGroupId = d.groupId			");
		query.append(" AND	a.sendUserId = d.userId				");
		query.append(" AND	a.sendLoginId  = d.loginId			");
		query.append(" AND	b.statusCode = e.statusCode			");
		query.append(" AND	b.statusCode		= ? 			");
		query.append(" AND	b.recordStatus		= 'A'			");
		query.append(" AND	a.sendGroupId		= ?				"); 
		query.append(" AND	a.sendCountryCode	= ?				"); 
		query.append(" AND	a.sendCurrencyCode	= ?				"); 
		query.append(" AND	a.recvCountryCode	= ?				");  
		query.append(" AND	a.recvCurrencyCode	= ?				"); 
		query.append(" AND	a.sendModeCode		= ?				"); 
		query.append(" AND	a.sendRoleId IN						");
		query.append("			(SELECT roleId FROM role_mst	");
		query.append("			WHERE roleType = 'SEND')		");
		query.append("	AND	a.rgtn = h.rgtn						");		 

		if(!fileNumber.equals(""))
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
		

		query.append(" ORDER BY a.bookingDate DESC, a.rgtn, b.recordStatus");


		params.add((String)txnInfo.get(6));
		paramTypes.add(0);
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

		

		if(!fileNumber.equals(""))
		{
			params.add((String)txnInfo.get(0));
			paramTypes.add(0);
			params.add((String)txnInfo.get(1));
			paramTypes.add(0);
			params.add((String)txnInfo.get(2));
			paramTypes.add(0);
			params.add((String)txnInfo.get(7));
			paramTypes.add(0);
		}
	
		

		try
		{
			//Logger.log("getManualRecon"+query + " \n params : " +params , "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)txnInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTxnReconCheckerRecordsExcelPull", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query 	   = null;
		}

		return result;
	}
	
}
