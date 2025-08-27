/*
 * @(#)Referral.java	12-July-2012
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
import com.api.remitGuru.component.util.RGUserDataObj;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.component.util.EventHandler;
import com.api.remitGuru.component.environment.Constants;


/**
*  Class Name:			Referral

*  Class Description:	This class use to manage Referral details.

*  Methods List:      
*  
*   public ArrayList updateReferralDetails(String referralId, String groupId);
	
	public ArrayList getCreditPoints(ArrayList referralData);
	
	public ArrayList getReferralDetails(String refId,String emailId, String groupId);
	
	public ArrayList getReferralDetails(String referralId, String groupId);
	
	public ArrayList createReferrerStatement(ArrayList referrerInfo);
	
	public ArrayList getStmt(String groupId, String loginId);
	
	public int createReferral(ArrayList referralInfo);
	
	public ArrayList generateReferFriendQueries(RGUserDataObj rgUserDataObj);
	
	public int addReferralCreditPoints(ArrayList ReferralPoints);
	
	public ArrayList getReferralCreditPointsDetails(String groupId,String currencyCode,String eventType);
	
	public int modfifyReferralCreditPoints(ArrayList ReferralCreditPoints);
	
	public ArrayList referFriendPopDetails(String groupId, String loginId);

	public ArrayList getReferralList(ArrayList referralDataParam);
	
	public ArrayList getRORBalance(String loginId,String groupId);

	public int createReferralReg(ArrayList referralInfo);

	
    
*      Method Description:	

*  List of JSPs associated with this class:	 .jsp

*  Version:				1.00, 12-July-2012

*  Author:				Shankar
*/

 

public class Referral implements Serializable {
	
	
	/**
	 * This represents a referance of DataAccessLayer class.
	 */

	SQLRepository repository;
	
	/**
	 *	Default no parameter constructor
	 */

	public Referral(){

		repository = new SQLRepository();
	}
	
	public ArrayList updateReferralDetails(String referralId, String groupId)
	{ 
		
		ArrayList<Object> params					= new ArrayList<Object>();
		ArrayList<Integer> paramTypes				= new ArrayList<Integer>();
		ArrayList<Object> updateQuery				= new ArrayList<Object>();
		StringBuffer updQry		                    = new StringBuffer();		
		
		updQry.append(" UPDATE ReferralDetails SET			 ");
		updQry.append("		status			= 'R', 			 ");
		updQry.append("		updatedDate		= GETDATE()		 ");
		updQry.append("	WHERE 								 ");
		updQry.append("		referralId			= ?			 ");		
		
		params.add(referralId);
		paramTypes.add(0);											
		
		updateQuery.add(updQry);
		updateQuery.add(params);
		updateQuery.add(paramTypes);
		
		updQry         = null;			
		params         = null;
		paramTypes     = null;		

		return updateQuery;
	}

	public ArrayList getCreditPoints(ArrayList referralData)
	{		
		ArrayList<Object> params			= new ArrayList<Object>();
		ArrayList<Integer> paramTypes		= new ArrayList<Integer>();
		StringBuffer query					= new StringBuffer();
		ArrayList result					= new ArrayList();		

		query.append(" SELECT							");			
		query.append("		recvCurrencyCode, 			");
		query.append("		amount,						");
		query.append("		sendCountryCode,			");
		query.append("		sendCurrencyCode,			");
		query.append("		recvCountryCode				");
		query.append(" FROM								");
		query.append("		ReferralCreditPointsMaster	");
		query.append(" WHERE							");
		query.append("		groupId = ?					");
		query.append(" AND	eventType = ?				");
		query.append(" AND	sendCountryCode = ?			");
		query.append(" AND	sendCurrencyCode = ?		");
		query.append(" AND	recvCountryCode  = ?		");
		query.append(" AND	recvCurrencyCode = ?		");
		query.append(" AND	isActive = 'Y'				");
		
		params.add((String)referralData.get(0));//groupId
		paramTypes.add(0);
		params.add((String)referralData.get(1));//eventType
		paramTypes.add(0);
		params.add((String)referralData.get(2));//sendCountryCode
		paramTypes.add(0);
		params.add((String)referralData.get(3));//sendCurrencyCode
		paramTypes.add(0);
		params.add((String)referralData.get(4));//recvCountryCode
		paramTypes.add(0);
		params.add((String)referralData.get(5));//recvCurrencyCode
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)referralData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCreditPoints", "Referral.java", "Referral", t, Logger.CRITICAL);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}

	public ArrayList getReferralDetails(String refId,String emailId, String groupId)
	{		
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		query.append(" SELECT							");			
		query.append("		referrerUserId,				");
		query.append("		referrerGroupId,			");
		query.append("		referrerLoginId				");
		query.append(" FROM								");
		query.append("		ReferralDetails				");
		query.append(" WHERE							");
		query.append("		referralId = ?			    ");
		query.append(" AND	referralEmailId = ?			");
		
		params.add(refId);
		paramTypes.add(0);
		params.add(emailId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getReferralDetails", "Referral.java", "Referral", t, Logger.CRITICAL);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getReferralDetails(String referralId, String groupId)
	{			
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		query.append(" SELECT							");			
		query.append("		referrerUserId, 			");
		query.append("		referralEmailId,			");
		query.append("		referralCountryCode 		");
		query.append(" FROM								");
		query.append("		ReferralDetails				");
		query.append(" WHERE							");
		query.append("		referralId = ?				");
					
		params.add(referralId);
		paramTypes.add(0);
		

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getReferralDetails", "ReferralDetails.java", "ReferralDetails", t, Logger.CRITICAL);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}

	public ArrayList createReferrerStatement(ArrayList referrerInfo)
	{  		
		ArrayList<Object> params				= new ArrayList<Object>();
		ArrayList<Integer> paramTypes			= new ArrayList<Integer>();
		StringBuffer insQry						= new StringBuffer();		
		ArrayList<Object> insertQuery			= new ArrayList<Object>();
		
		insQry.append(" INSERT INTO referrerstatement (						");
		insQry.append("		groupId,										");   
		insQry.append("		userId,											");   
		insQry.append("		loginId,										");  
		insQry.append("		referralId	,									");   
		insQry.append("		eventDate,										"); 
		insQry.append("		eventType,										");  
		insQry.append("		eventNo,										");			         
		insQry.append("		particulars,									");  
		insQry.append("		claimType,										");
		insQry.append("		currencycode,									");				
		insQry.append("		amount	,										");
		insQry.append("		canRedeem	,									");
		insQry.append("     createdBy,										");                
		insQry.append("     createdDate,									");   
		insQry.append("     updatedBy,										");    
		insQry.append("     updatedDate)   VALUES (							"); 
		insQry.append(" ?,													");
		insQry.append("	?,													");
		insQry.append(" ?,													");
		insQry.append(" ?,													");
		insQry.append(" GETDATE(),											");
		insQry.append(" 'R',												");
		insQry.append(" ?,													");
		insQry.append(" '',													");
		insQry.append(" 'C',												");
		insQry.append(" ?,													");
		insQry.append(" ?,													");
		insQry.append(" 'N',												");
		insQry.append(" ?,													");
		insQry.append(" GETDATE(),											");
		insQry.append(" ?,													");
		insQry.append(" GETDATE())											");

		params		= new ArrayList<Object>();
		paramTypes	= new ArrayList<Integer>();

		params.add((String)referrerInfo.get(0)); 
		paramTypes.add(0);
		params.add((String)referrerInfo.get(1)); 
		paramTypes.add(0);
		params.add((String)referrerInfo.get(2)); 
		paramTypes.add(0);
		params.add((String)referrerInfo.get(3)); 
		paramTypes.add(0);
		params.add((String)referrerInfo.get(4)); 
		paramTypes.add(0);
		params.add((String)referrerInfo.get(5)); 
		paramTypes.add(0);
		params.add((String)referrerInfo.get(6)); 
		paramTypes.add(0);		
		params.add((String)referrerInfo.get(7));// created by
		paramTypes.add(0);
		params.add((String)referrerInfo.get(7));// updatedBy
		paramTypes.add(0);

		insertQuery.add(insQry);
		insertQuery.add(params);
		insertQuery.add(paramTypes);

		params     = null;
		paramTypes = null;
		insQry     = null;
		
		return insertQuery;
	}
	
	public ArrayList getStmt(String groupId, String loginId)
	{		
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		query.append(" SELECT											");
		query.append(" 		b.referralId,								");
		query.append(" 		b.referralEmailId,							");
		query.append(" 		b.referralFirstName,						");
		query.append(" 		b.referralLastName,							");
		query.append(" 		convert(varchar, b.referralDate, 105) ,		");
		query.append(" 		b.status,									");
		query.append(" 		ISNULL(a.reg ,'0'),							");
		query.append(" 		ISNULL(a.txn ,'0'),							");
		query.append(" 		ISNULL(a.debitTxn ,'0')						");
		query.append(" FROM												");
		query.append(" 		ReferralDetails b LEFT JOIN					");
		query.append(" 		(											");
		query.append(" 			SELECT									");
		query.append(" 				referralId,							");
		query.append(" 				SUM(reg) reg,						");
		query.append(" 				SUM(txn) txn,						");
		query.append(" 				SUM(debitTxn) debitTxn				");
		query.append(" 	FROM  (									         ");
		query.append(" 				SELECT								");
		query.append(" 					referralId,						");
		query.append(" 					(CASE eventtype WHEN 'R' THEN SUM(amount) END) reg, ");
		query.append(" 					(CASE eventtype WHEN 'T' THEN   					");
		query.append(" 					 	(CASE 	WHEN claimType='C' THEN SUM(amount)		");
		query.append(" 					 	END) 						");
		query.append(" 					 END) txn, 						");
		query.append(" 					(CASE 	WHEN claimType='D' THEN SUM(amount)			");
		query.append(" 					END) debitTxn					");		
		query.append(" 				FROM								");
		query.append(" 					ReferrerStatement				");
		query.append(" 				WHERE								");
		query.append(" 					groupId = ?						");
		query.append(" 				AND loginId = ?						");
		query.append(" 				GROUP BY							");
		query.append(" 					referralId, eventtype, claimType) sheet	");
		query.append(" 			GROUP BY referralId						");
		query.append(" 		) a ON a.referralId = b.referralId			");
		query.append(" WHERE											");
		query.append(" 		b.referrerGroupId = ?						");
		query.append(" AND		b.referrerLoginId = ?					");

		params.add(groupId);
		paramTypes.add(0);
		params.add(loginId);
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
			Logger.log("Error in getStmt", "Statement.java", "Statement", t, Logger.CRITICAL);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public int createReferral(ArrayList referralInfo)
	{    
		ArrayList queries								= new ArrayList();
		ArrayList<ArrayList<Object>> paramsList 		= new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList 	= new ArrayList<ArrayList<Integer>>();
		StringBuffer insQry								= new StringBuffer();
		ArrayList resultCheckFlag 						= new ArrayList();
		boolean result									= false;
		ArrayList<Object> params						= new ArrayList<Object>();
		ArrayList<Integer> paramTypes					= new ArrayList<Integer>();
		int insertResult = -1;	
		
		insQry.append(" INSERT INTO ReferralDetails (					");
		insQry.append("		referrerGroupId,							");   
		insQry.append("		referrerUserId,								");   
		insQry.append("		referrerLoginId,							");  
		insQry.append("		referralDate,								");   
		insQry.append("		referralFirstName,							"); 
		insQry.append("		referralLastName,							");  
		insQry.append("		referralEmailId,							");			         
		insQry.append("		referralMobile,								");  
		insQry.append("		referralcountryCode,						");
		insQry.append("		status,										");				
		insQry.append("     updatedDate,								");
		insQry.append("     source	)									");
		insQry.append("		VALUES (									"); 
		insQry.append(" ?,?,?,GETDATE(),?,?,?,?,?,'P',GETDATE(),?)		");

		params.add((String)referralInfo.get(0)); 
		paramTypes.add(0);
		params.add((String)referralInfo.get(1)); 
		paramTypes.add(0);
		params.add((String)referralInfo.get(2)); 
		paramTypes.add(0);
		params.add((String)referralInfo.get(3)); 
		paramTypes.add(0);
		params.add((String)referralInfo.get(4)); 
		paramTypes.add(0);
		params.add((String)referralInfo.get(5)); 
		paramTypes.add(0);
		params.add((String)referralInfo.get(6)); 
		paramTypes.add(0);
		params.add((String)referralInfo.get(7)); 
		paramTypes.add(0);
		params.add((String)referralInfo.get(10)); 
		paramTypes.add(0);
		
		try 
		{
			insertResult = repository.retrieveIdentity(insQry, params, paramTypes,(String)referralInfo.get(0));
			
			if(insertResult >= 0)
			{
				//Send Mail to the referral
				EventHandler eh = new EventHandler();
				eh.setGroupId((String)referralInfo.get(0)); //groupId
				eh.setLoginId((String)referralInfo.get(2)); //loginId
				eh.setReferralId(Integer.toString(insertResult));
				eh.setSubject((String)referralInfo.get(8) + " " + (String)referralInfo.get(9) + " has recommended you to RemitGuru");
				eh.setEventName("REFERRAL_MAIL_CUSTOM_SUBJECT");
				eh.raiseEvent();
				
				//Send Registration SMS
				eh.setEventName(Constants.REFERRAL_SMS);
				eh.raiseEvent();				
			}		
		}
		catch (Throwable t) 
		{
			Logger.log("Error in getReferralDetailsAction", "Referral.java", "Referral", t, Logger.CRITICAL);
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
	
	public ArrayList generateReferFriendQueries(RGUserDataObj regDataObj, String userId)
	{
		RGUser rgUser					= new RGUser();
		//PromoCode promoCode				= new PromoCode();
		ArrayList queryList				= new ArrayList();
		ArrayList<Object> referrerData	= new ArrayList<Object>();
		ArrayList creditPointsData		= new ArrayList();
		ArrayList referralDetailsData	= new ArrayList();		
		//ArrayList promoData				= new ArrayList();	

		try
		{				
			//query creditPointsMaster table and referralDetails table
			if(regDataObj.getMarketingRef() != null)
			{
				String refId = (regDataObj.getMarketingRef().split("~"))[1];
				
				ArrayList countryData = new ArrayList();
				String currencyCode = "";
				ArrayList referralData = new ArrayList();				
				Country country = new Country();
				
				try
				{
					countryData = country.getCurrencyDetails(regDataObj.getLoggedInGroupId(),regDataObj.getCountryCode(),"SEND");
				}
				catch(Throwable t)
				{
					Logger.log("Error in getCurrencyDetails", "Referral.java", "Referral", t, Logger.CRITICAL);
				}
				
				if(countryData!= null && countryData.size() > 0)
				{
					currencyCode = ((String[])countryData.get(0))[3];
				}
				else
				{
					Logger.log("No currency found for country " + regDataObj.getCountryCode() + " for user " + regDataObj.getLoginId() , "Referral.java", "Referral", null, Logger.INFO);
				}
				
				referralData.add(regDataObj.getLoggedInGroupId());
				referralData.add("R");// For Registration
				referralData.add(regDataObj.getCountryCode());
				referralData.add(currencyCode);
				referralData.add("IN");
				referralData.add("INR");
				
				try{
					creditPointsData  = getCreditPoints(referralData); 
				}
				catch(Throwable t)
				{
					Logger.log("Error in generateReferFriendQueries :  getCreditPoints", "Referral.java", "Referral", t, Logger.CRITICAL);
				}
	
				if(creditPointsData!=null && creditPointsData.size()>0)
				{					
					String [] creditPointstemp			= (String [])creditPointsData.get(0);
	
					try{
						referralDetailsData = getReferralDetails(refId,regDataObj.getEmailId(), regDataObj.getGroupId());
					}
					catch(Throwable t)
					{
						Logger.log("Error in generateReferFriendQueries : getReferralDetails", "Referral.java", "Referral", t, Logger.CRITICAL);
					}
	
					if(referralDetailsData!= null &&  referralDetailsData.size()>0)
					{
						if(referralDetailsData.size()==1)
						{
							String [] referralDetailstemp = (String [])referralDetailsData.get(0);							
							
							referrerData.add(referralDetailstemp[1]);//group id
							referrerData.add(referralDetailstemp[0]);//ref id
							referrerData.add(referralDetailstemp[2]);//login id
							referrerData.add(refId);//referral id
	
							try 
							{
								referrerData.add(userId);
							} 
							catch (Throwable t) 
							{							
								Logger.log("Error in generateReferFriendQueries : getUserId", "Referral.java", "Referral", t, Logger.CRITICAL);
							} 
	
							referrerData.add(creditPointstemp[0]);//currency code
							referrerData.add(creditPointstemp[1]);//amount
							referrerData.add(regDataObj.getLoginId());//login id of new user
							//Then insert the data in referrerStatement table
							queryList.add(createReferrerStatement(referrerData));
													
							//update referraldetails table, change flag from 'P' to 'R'
							queryList.add(updateReferralDetails(refId,referralDetailstemp[1]));
							
							//add data in promo benefits
							/*ArrayList promoMasterDtls = new ArrayList();
							ArrayList promoDtls = new ArrayList();
							try
							{
								promoMasterDtls = promoCode.getPromoMasterDetails("RAF~GBP~INR",regDataObj.getLoggedInGroupId());
							}
							catch(Throwable t)
							{
								Logger.log("Error in getPromoMasterDetails", "Referral.java", "Referral", t, Logger.CRITICAL);
							}
							
							if(promoMasterDtls!=null && promoMasterDtls.size() > 0)
							{
								try
								{
									promoDtls = promoCode.getPromoDetails(((String [])promoMasterDtls.get(0))[0]);
								}
								catch(Throwable t)
								{
									Logger.log("Error in getPromoDetails", "Referral.java", "Referral", t, Logger.CRITICAL);
								}
								
								if(promoDtls!=null && promoDtls.size() > 0)
								{
									promoData.add(userId+"0001");//rgtn
									promoData.add(((String [])promoMasterDtls.get(0))[0]);//promoId 
									promoData.add("B");//promoEvent
									promoData.add(((String [])promoDtls.get(0))[0]);//promoType
									promoData.add(((String [])promoDtls.get(0))[1]);//value
									promoData.add(((String [])promoDtls.get(0))[2]);//flatPercent flag
									promoData.add("");//eligibilityCode
									promoData.add("");//eligibilityPromoValue
									promoData.add("");//eligibilityValue
									promoData.add("0");//promoPriiority
									
									queryList.add(promoCode.createPromoBenefits(promoData));
								}
							}*/
						}
						else
						{
							Logger.log("Duplicate records of the referral.", "Referral.java", "Referral", null, Logger.INFO);
						}
					}
					else
					{
						Logger.log("No records of the referral.", "Referral.java", "Referral", null, Logger.INFO);
					}
				}
				else
				{
					Logger.log("Credit points not defined for registration in master table. For Group ID : " + regDataObj.getLoggedInGroupId() +" and Login Id : " + regDataObj.getLoggedInEmailId(), "Referral.java", "Referral", null, Logger.INFO);
				}
			}
			else
			{
				Logger.log("Marketing Ref is Null. For Group ID : " + regDataObj.getLoggedInGroupId() +" and Login Id : " + regDataObj.getLoggedInEmailId(), "Referral.java", "Referral", null, Logger.INFO);
			}
		}
		catch (Throwable t)
		{
			Logger.log("Error in generateReferFriendQueries", "Referral.java", "Referral", t, Logger.CRITICAL);
			queryList = null;
		}
		finally
		{
			rgUser     			= null;
			referrerData 		= null;
			creditPointsData 	= null;
			referralDetailsData = null;
		}

		return queryList;
	}
	
	public int addReferralCreditPoints(ArrayList ReferralPoints)
	{  
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;

		try
		{
			int result = checkReferralCreditPoints((String)ReferralPoints.get(1),(String)ReferralPoints.get(2),(String)ReferralPoints.get(3),(String)ReferralPoints.get(5),(String)ReferralPoints.get(6),(String)ReferralPoints.get(7));

			if (result != -9)
			{
				insQry.append(" INSERT INTO	ReferralCreditPointsMaster(		");
				insQry.append("		groupId,								");  
				insQry.append("		eventType,								"); 
				insQry.append("		recvCurrencyCode,						"); 
				insQry.append("		amount,									"); 
				insQry.append("		isActive,								");                        
				insQry.append("		createdBy,								"); 
				insQry.append("		createdDate,							");								
				insQry.append("		updatedBy,								");
				insQry.append("		updatedDate,							");
				insQry.append("		sendCountryCode,						");
				insQry.append("		sendCurrencyCode,						");
				insQry.append("		recvCountryCode) VALUES (				"); 							                                                   
				insQry.append("		 ?, ?, ?, ?, 							");								     
				insQry.append("		?,	?, GETDATE(),	?,					");								      
				insQry.append("		GETDATE(), ?, ?, ?)						");								      
																												    
				params.add((String)ReferralPoints.get(1));
				paramTypes.add(0);
				params.add((String)ReferralPoints.get(2)); 
				paramTypes.add(0);
				params.add((String)ReferralPoints.get(3));
				paramTypes.add(0);
				params.add((String)ReferralPoints.get(4));
				paramTypes.add(0);
				params.add("Y");			
				paramTypes.add(0);
				params.add((String)ReferralPoints.get(0));
				paramTypes.add(0);
				params.add((String)ReferralPoints.get(0));
				paramTypes.add(0);
				params.add((String)ReferralPoints.get(5));//sendCountryCode
				paramTypes.add(0);
				params.add((String)ReferralPoints.get(6));//sendCurrencyCode
				paramTypes.add(0);
				params.add((String)ReferralPoints.get(7));//recvCountryCode
				paramTypes.add(0);
				
				try 
				{
					//Logger.log("addReferralCreditPoints : " + insQry.toString(), "addReferralCreditPoints.java", "addReferralCreditPoints", null, Logger.INFO);
					insertResult = repository.executeQuery(insQry, params, paramTypes,(String)ReferralPoints.get(1));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in addReferralCreditPoints", "addReferralCreditPoints.java", "ReferralCreditPoints", t, Logger.CRITICAL);
					insertResult = -1;
				}
			}
			else
			{
				insertResult = result;
			}	
		}
		catch(Throwable t)
		{
			Logger.log("Error in addReferralCreditPoints", "ReferralCreditPoints.java", "ReferralCreditPoints", t, Logger.CRITICAL);
			insertResult = -1;
		}
		finally
		{
			insQry     = null;
			params     = null;
			paramTypes = null;	
		}

		return insertResult;
	} 

	public int checkReferralCreditPoints(String groupId,String eventType,String recvCurrencyCode,String sendCountryCode, String sendCurrencyCode, String recvCountryCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result						= 1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT groupId,eventType,recvCurrencyCode FROM ReferralCreditPointsMaster WHERE upper(groupId) = upper( ? ) AND  upper(eventType) = upper( ? ) AND upper(sendCountryCode) = upper( ? ) AND upper(sendCurrencyCode) = upper( ? ) AND upper(recvCountryCode) = upper( ? ) AND upper(recvCurrencyCode) = upper( ? )");

		params.add(groupId);
		paramTypes.add(0);
		params.add(eventType);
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
			recordData = repository.getRepositoryItems(selectRecordQry,params, paramTypes,groupId);		

			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkReferralCreditPoints", "ReferralCreditPoints.java", "addReferralCreditPoints", t, Logger.CRITICAL);
			recordData = null;
		}
		finally
		{
			selectRecordQry = null;
			params          = null;
			paramTypes      = null;
		}

		return result;
	}
	
	public ArrayList getReferralCreditPointsDetails(String groupId,String recvCurrencyCode,String eventType,String sendCountryCode, String sendCurrencyCode, String recvCountryCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		query.append(" SELECT                   ");
		query.append("		eventType,			");
		query.append("		recvCurrencyCode,	");
		query.append("		amount,			    ");
		query.append("		isActive,			");
		query.append("		sendCountryCode,	");
		query.append("		sendCurrencyCode,	");
		query.append("		recvCountryCode		");
		query.append(" FROM						");
		query.append("		ReferralCreditPointsMaster	");
		query.append(" WHERE					");
		query.append("		groupId = ?			");
		query.append("	AND	recvCurrencyCode = ?");
		query.append("	AND	eventType = ?		");
		query.append("	AND	sendCountryCode = ?	");
		query.append("	AND	sendCurrencyCode = ?");
		query.append("	AND	recvCountryCode = ?	");

		params.add(groupId);
		paramTypes.add(0);
		params.add(recvCurrencyCode);
		paramTypes.add(0);
		params.add(eventType);
		paramTypes.add(0);
		params.add(sendCountryCode);
		paramTypes.add(0);
		params.add(sendCurrencyCode);
		paramTypes.add(0);
		params.add(recvCountryCode);
		paramTypes.add(0);


		try
		{
			//Logger.log("getReferralCreditPointsDetails"+query, "ReferralCreditPoints.java", "ReferralCreditPoints", null, Logger.INFO);
			result = repository.getRepositoryItems(query,params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getReferralCreditPointsDetails", "ReferralCreditPoints.java", "ReferralCreditPoints", t, Logger.CRITICAL);
		}

		return result;
	}
	
	public int modfifyReferralCreditPoints(ArrayList ReferralCreditPoints)
	{    
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;

		try
		{				
			updQry.append(" UPDATE	ReferralCreditPointsMaster  SET	");
			updQry.append("			amount			= ?,		"); 
			updQry.append("			isActive		= ?,		"); 
			updQry.append("			updatedBy		= ?,		"); 
			updQry.append("			updatedDate		= GETDATE()	"); 
			updQry.append(" WHERE	groupId			= ?			"); 
			updQry.append(" AND		recvCurrencyCode	= ?		"); 
			updQry.append(" AND		eventType	    = ?			"); 
			updQry.append(" AND		sendCountryCode	    = ?		");
			updQry.append(" AND		sendCurrencyCode	    = ?	");
			updQry.append(" AND		recvCountryCode	    = ?		");

			params.add((String)ReferralCreditPoints.get(3));
			paramTypes.add(0);
			params.add((String)ReferralCreditPoints.get(4));
			paramTypes.add(0);
			params.add((String)ReferralCreditPoints.get(5));
			paramTypes.add(0);
			
			params.add((String)ReferralCreditPoints.get(0));
			paramTypes.add(0);
			params.add((String)ReferralCreditPoints.get(1));
			paramTypes.add(0);
			params.add((String)ReferralCreditPoints.get(2));
			paramTypes.add(0);
			params.add((String)ReferralCreditPoints.get(6));
			paramTypes.add(0);
			params.add((String)ReferralCreditPoints.get(7));
			paramTypes.add(0);
			params.add((String)ReferralCreditPoints.get(8));
			paramTypes.add(0);

			Logger.log("modfifyReferralCreditPoints: "+updQry.toString(), "modfifyReferralCreditPoints.java", "ReferralCreditPoints", null, Logger.INFO);
			updateResult = repository.executeQuery(updQry, params, paramTypes,(String)ReferralCreditPoints.get(0));	
			
		}
		
		catch(Throwable t)
		{
			Logger.log("Error in modfifyReferralCreditPoints", "ReferralCreditPoints.java", "ReferralCreditPoints", t, Logger.CRITICAL);
			updateResult = -1;
		}

		finally
		{
			updQry     = null;
			params     = null;
			paramTypes = null;
		}

		return updateResult;
	}
	
	public ArrayList referFriendPopDetails(String groupId, String loginId,String rgtn)
	{		
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();	


		query.append(" 	SELECT										"); 					
		query.append(" 		b.rgtn,									"); 
		query.append("		b.recvNickName,							"); 
		query.append(" 		b.recvFirstName,						"); 
		query.append(" 		b.recvLastName,							"); 
		query.append(" 		CONVERT(VARCHAR(20),b.bookingDate,106),	"); 
		query.append(" 		amount,									"); 
		query.append(" 		a.currencyCode, 						");
		query.append(" 		b.txnRefNo 								"); 
		query.append(" 	FROM 										"); 
		query.append(" 		ReferrerStatement a,					"); 
		query.append(" 		Transactions b							"); 
		query.append(" 	WHERE 										"); 
		query.append(" 		a.eventNo = b.rgtn						"); 
		query.append(" 	AND a.claimType = 'D'						"); 
		query.append(" 	AND	a.groupId = ?							"); 
		query.append(" 	AND	a.loginId = ?							"); 
		
		if(!rgtn.equals(""))
			query.append(" 	AND	b.rgtn = ?							"); 									

		params.add(groupId);
		paramTypes.add(0);
		params.add(loginId);
		paramTypes.add(0);
		
		if(!rgtn.equals(""))
		{			
			params.add(rgtn);
			paramTypes.add(0);
		}		
		

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in referFriendPop", "referFriendPop.java", "referFriendPop", t, Logger.CRITICAL);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
		
	public ArrayList getReferralPassbook(String groupId, String loginId)
	{		
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		query.append(" SELECT											");
		query.append(" 		convert(varchar(20) ,b.referralId),			");
		query.append(" 		b.referralEmailId,							");
		query.append(" 		b.referralFirstName,						");
		query.append(" 		b.referralLastName,							");
		query.append(" 		convert(varchar, b.referralDate, 106) date1,");
		query.append(" 		b.status,									");
		query.append(" 		ISNULL(a.reg ,'0'),							");
		query.append(" 		ISNULL(a.txn ,'0'),							");
		query.append(" 		ISNULL(a.debitTxn ,'0'),					");
		query.append(" 		'' currencyCode								");
		query.append(" FROM												");
		query.append(" 		ReferralDetails b LEFT JOIN					");
		query.append(" 		(											");
		query.append(" 			SELECT									");
		query.append(" 				referralId,							");
		query.append(" 				SUM(reg) reg,						");
		query.append(" 				SUM(txn) txn,						");
		query.append(" 				SUM(debitTxn) debitTxn				");
		query.append(" 	FROM  (									         ");
		query.append(" 				SELECT								");
		query.append(" 					referralId,						");
		query.append(" 					(CASE eventtype WHEN 'R' THEN SUM(amount) END) reg, ");
		query.append(" 					(CASE eventtype WHEN 'T' THEN   					");
		query.append(" 					 	(CASE 	WHEN claimType='C' THEN SUM(amount)		");
		query.append(" 					 	END) 						");
		query.append(" 					 END) txn, 						");
		query.append(" 					(CASE 	WHEN claimType='D' THEN SUM(amount)			");
		query.append(" 					END) debitTxn					");		
		query.append(" 				FROM								");
		query.append(" 					ReferrerStatement				");
		query.append(" 				WHERE								");
		query.append(" 					groupId = ?						");
		query.append(" 				AND loginId = ?						");
		query.append(" 				GROUP BY							");
		query.append(" 					referralId, eventtype, claimType) sheet	");
		query.append(" 			GROUP BY referralId						");
		query.append(" 		) a ON a.referralId = b.referralId			");
		query.append(" WHERE											");
		query.append(" 		b.referrerGroupId = ?						");
		query.append(" AND		b.referrerLoginId = ?					");
		query.append("					UNION							");
		query.append("SELECT											");
		query.append("		b.txnRefNo referralId,						");
		query.append("		b.recvNickName referralEmailId,				");
		query.append("		b.recvFirstName,							");
		query.append("		b.recvLastName,								");
		query.append("		CONVERT(VARCHAR(20),b.bookingDate,106) date1,	");
		query.append("		'D' status,									");
		query.append("		'0' amt1,									");
		query.append("		amount,										");
		query.append("		'0' amt2,									");
		query.append("		a.currencyCode								");
		query.append("FROM												");
		query.append("		ReferrerStatement a, Transactions b			");
		query.append("WHERE												");
		query.append("		a.eventNo = b.rgtn							");
		query.append("		AND a.claimType = 'D'						");
		query.append("		AND a.groupId = ?							");
		query.append("		AND a.loginId = ?							");
		query.append("		ORDER BY date1								");


		params.add(groupId);
		paramTypes.add(0);
		params.add(loginId);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);
		params.add(loginId);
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
			Logger.log("Error in getStmt", "Statement.java", "Statement", t, Logger.CRITICAL);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public boolean checkIsReferral(ArrayList userInfo)
	{
		ArrayList result   				= new ArrayList();
		StringBuffer query 				= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" 	SELECT											");
		query.append(" 		userId										");	
		query.append(" 	FROM											");
		query.append(" 		Sender										");		
		query.append(" 	WHERE											");
		query.append(" 		groupId = ?									");
		query.append(" 		AND userId = ?								");
		query.append(" 		AND loginId = ?								");
		query.append(" 		AND marketingRef LIKE '%ReferFriend~%'		");
				
		params.add((String)userInfo.get(0));
		paramTypes.add(0);
		params.add((String)userInfo.get(1));
		paramTypes.add(0);
		params.add((String)userInfo.get(2));
		paramTypes.add(0);

		try
		{
			//Logger.log("checkIsReferral : " + query + "\nparams : " + params.toString(), "Referral.java", "Referral", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)userInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkIsReferral", "Referral.java", "Referral", t, Logger.CRITICAL);
		}
		finally
		{
			query 		= null;
			params 		= null;
			paramTypes  = null;
		}
		
		if(result!=null && result.size() > 0)
			return true;
		else 
			return false;	
		
	}


	public ArrayList getReferralList(ArrayList referralDataParam)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();
		try
		{
			selectQry.append(" SELECT								");
			selectQry.append("		  a.referralId,		   			"); //0 
			selectQry.append("		  a.referrerGroupId,	   		"); //1
			selectQry.append("		  a.referrerUserId,      		"); //2
			selectQry.append("		  a.referrerLoginId,      		"); //3  
			selectQry.append("	      CONVERT(VARCHAR, a.referralDate, 106),    "); //4  
			selectQry.append("	      a.referralFirstName,       	"); //5 
			selectQry.append("	      a.referralLastName,        	"); //6  
			selectQry.append("	      a.referralEmailId,         	"); //7 
			selectQry.append("	      a.referralMobile,          	"); //8  
			selectQry.append("	      a.referralCountryCode,     	"); //9   
			selectQry.append("	      a.status,                  	"); //10       
			selectQry.append("	      b.firstName,                  "); //11       
			selectQry.append("	      b.lastName,                  	"); //12       
			selectQry.append("	      a.source                  	"); //13       
			selectQry.append("  FROM								");
			selectQry.append("		ReferralDetails a,				"); 
			selectQry.append("		Sender b						"); 
			selectQry.append("  WHERE								");
			selectQry.append("		a.referrerGroupId = ?			");
			selectQry.append(" AND									");
			selectQry.append(" 		a.referrerLoginId = b.loginId	");
			selectQry.append(" AND									");
			selectQry.append(" 		a.referrerGroupId = b.groupId	");
			selectQry.append(" AND									");
			selectQry.append(" a.referralDate BETWEEN CONVERT(datetime, ? + ' 00:00',104) AND CONVERT(datetime, ? + ' 23:59',104)");
			
			if(!((String)referralDataParam.get(1)).equals(""))
			{
				selectQry.append("  AND					 ");			
				selectQry.append("  a.referrerLoginId =  ? ");		
			}
			if(!((String)referralDataParam.get(4)).equals(""))
			{
				selectQry.append("  AND					 ");			
				selectQry.append("  a.status =  ?			 ");		
			}
			if(!((String)referralDataParam.get(6)).equals(""))
			{
				selectQry.append("  AND					 ");			
				selectQry.append("  a.referralCountryCode =  ?	 ");		
			}
			if(!((String)referralDataParam.get(5)).equals(""))
			{
				selectQry.append("  AND					 ");			
				selectQry.append("  a.source =  ?	     ");		
			}
			selectQry.append("    ORDER BY a.referralDate desc  "	);
			
			params.add(referralDataParam.get(0));
			paramTypes.add(0);
			params.add(referralDataParam.get(2)); 
			paramTypes.add(0);	
			params.add(referralDataParam.get(3)); 
			paramTypes.add(0);	

			if(!((String)referralDataParam.get(1)).equals(""))
			{
				params.add(referralDataParam.get(1));
				paramTypes.add(0);
			}
			if(!((String)referralDataParam.get(4)).equals(""))
			{
				params.add(referralDataParam.get(4));
				paramTypes.add(0);
			}
			if(!((String)referralDataParam.get(6)).equals(""))
			{
				params.add(referralDataParam.get(6));
				paramTypes.add(0);
			}
			if(!((String)referralDataParam.get(5)).equals(""))
			{
				params.add(referralDataParam.get(5));
				paramTypes.add(0);
			}

			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,(String)referralDataParam.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getReferralList() ", "Referral.java", "Referral", t, Logger.CRITICAL);				
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in getReferralList() ", "Referral.java", "Referral", t, Logger.CRITICAL);
			
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		return result;
	}


	public ArrayList getRORBalance(String loginId,String groupId)
	{
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append("	SELECT																					");
		query.append("		groupId, loginId, isnull(sum(CR),0)- isnull(sum(dr),0) - isnull(sum(rdr),0) balance	");
		query.append("	FROM (																					");
		query.append("	SELECT																					");
		query.append("		groupId, loginId,																	");
		query.append("		(CASE claimType WHEN 'C' THEN SUM(amount) END) Cr,									");
		query.append("		(CASE claimType WHEN 'D' THEN SUM(amount) END) Dr, '0' RDR							");
		query.append("	FROM																					");
		query.append("		ReferrerStatement																	");	
		query.append("	WHERE																					");
		query.append("		loginId = ?																			");
		query.append("	AND	groupId = ?																			"); 
		query.append("	AND	canRedeem = 'Y'																		"); 
		query.append("		GROUP BY groupId, loginId, claimType												"); 
		query.append("  UNION																					"); 
		query.append("	SELECT																					"); 
		query.append("		c.sendGroupId , c.sendLoginId , '0' Cr, '0' dr  ,sum(value) RDR						"); 
		query.append("	FROM																					");
		query.append("		PromoBenefits a, TransactionStatusDetails b, Transactions c, PromoMaster d			"); 
		query.append("	WHERE																					"); 
		query.append("		c.rgtn = a.rgtn																		");	
		query.append("	AND	c.rgtn = b.rgtn																		"); 
		query.append("	AND	 b.rgtn = a.rgtn																	"); 
		query.append("	AND a.promoid = d.promoid																"); 
		query.append("	AND	c.sendLoginId  = ?																	");
		query.append("	AND c.sendgroupId = ?																	"); 
		query.append("	AND	b.recordStatus = 'A'																"); 
		query.append("	AND	b.statusCode in (101, 151, 152)														");
		query.append("	AND d.promoCode like 'RAF-%'															"); 
		query.append("	AND	a.isActive = 'Y'																	"); 
		query.append("	GROUP BY c.sendGroupId , c.sendLoginId													"); 
		query.append(" ) a																						"); 
		query.append(" GROUP BY groupId, loginId																");


		params.add(loginId);							
		paramTypes.add(0);	
		params.add(groupId);					
		paramTypes.add(0);	
		params.add(loginId);					
		paramTypes.add(0);	
		params.add(groupId);				
		paramTypes.add(0);	

		try
		{
			result = repository.getRepositoryItems(query,params,paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRORBalance", "getTotalRedeemableCredit.java", "getRORBalance", t, Logger.CRITICAL);
		}
		finally
		{
			params 			= null;
			paramTypes 		= null;
			query			= null;
		}
		return result;
	}
	
	public ArrayList getReferralDetailsList(String referralId, String groupId)
	{			
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		query.append(" SELECT							");			
		query.append("		 referrerGroupId,      		");
		query.append("		 referrerUserId,       		");
		query.append("		 referrerLoginId,      		");
		query.append("		 referralDate,         		");
		query.append("		 referralFirstName,    		");
		query.append("		 referralLastName,     		");
		query.append("		 referralEmailId,      		");
		query.append("		 referralMobile				");
		query.append(" FROM								");
		query.append("		ReferralDetails				");
		query.append(" WHERE							");
		query.append("		referralId = ?				");
					
		params.add(referralId);
		paramTypes.add(0);
		

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getReferralDetails", "ReferralDetails.java", "ReferralDetails", t, Logger.CRITICAL);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}

	public int createReferralReg(ArrayList referralInfo)
	{    
		StringBuffer insQry								= new StringBuffer();
		ArrayList<Object> params						= new ArrayList<Object>();
		ArrayList<Integer> paramTypes					= new ArrayList<Integer>();
		int insertResult = -1;	
		
		insQry.append(" INSERT INTO ReferralDetails (					");
		insQry.append("		referrerGroupId,							");   
		insQry.append("		referrerUserId,								");   
		insQry.append("		referrerLoginId,							");  
		insQry.append("		referralDate,								");   
		insQry.append("		referralFirstName,							"); 
		insQry.append("		referralLastName,							");  
		insQry.append("		referralEmailId,							");			         
		insQry.append("		referralMobile,								");  
		insQry.append("		referralcountryCode,						");
		insQry.append("		status,										");				
		insQry.append("     updatedDate,								");
		insQry.append("     source )									");
		insQry.append("		VALUES (									"); 
		insQry.append(" ?,?,?,GETDATE(),?,?,?,?,?,'R',GETDATE(),?)		");

		params.add((String)referralInfo.get(0)); 
		paramTypes.add(0);
		params.add((String)referralInfo.get(1)); 
		paramTypes.add(0);
		params.add((String)referralInfo.get(2)); 
		paramTypes.add(0);
		params.add((String)referralInfo.get(3)); 
		paramTypes.add(0);
		params.add((String)referralInfo.get(4)); 
		paramTypes.add(0);
		params.add((String)referralInfo.get(5)); 
		paramTypes.add(0);
		params.add((String)referralInfo.get(6)); 
		paramTypes.add(0);
		params.add((String)referralInfo.get(7)); 
		paramTypes.add(0);
		params.add((String)referralInfo.get(8)); 
		paramTypes.add(0);
		
		try 
		{
			insertResult = repository.retrieveIdentity(insQry, params, paramTypes,(String)referralInfo.get(0));
		}
		catch (Throwable t) 
		{
			Logger.log("Error in getReferralDetailsAction", "Referral.java", "Referral", t, Logger.CRITICAL);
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
}
