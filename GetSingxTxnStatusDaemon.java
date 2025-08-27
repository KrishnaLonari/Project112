package com.api.remitGuru.component.domain;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.json.JSONObject;

import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.EventHandler;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.SingXIntegrations;

public class GetSingxTxnStatusDaemon {
	com.api.remitGuru.web.controller.SQLRepositoryController repository = new com.api.remitGuru.web.controller.SQLRepositoryController();
	String groupId = "IDFCIN", loginId="", userId="", url = "";
	
	String FILENAME="GetSingxTxnStatusDaemon.java", LOGNAME="GetSingxTxnStatusDaemon";
	
	SingXIntegrations singXIntegrations = new SingXIntegrations();
	
	public void executeGetSingxTxnStatusDaemon() {
		Logger.log("executeGetSingxTxnStatusDaemon started at " + (new Date()), FILENAME,LOGNAME, null, Logger.INFO);
		processGetSingxTxnStatus();
		Logger.log("executeGetSingxTxnStatusDaemon stopped at " + (new Date()), FILENAME,LOGNAME, null, Logger.INFO);
	}
	
	public String fetchLatestSingxTxnStatus(String rgtn, String groupId, String loginId, String FILENAME, String LOGNAME) {
	    Logger.log("fetchLatestSingxTxnStatus started at " + new Date(), FILENAME, LOGNAME, null, Logger.INFO);
	    try {
	        String responseAPIString = callTxnStatusAPI(rgtn, groupId, loginId);
	        Logger.log("responseAPIString " + responseAPIString, FILENAME, LOGNAME, null, Logger.INFO);

	        if (responseAPIString == null || responseAPIString.isEmpty()) {
	            Logger.log("responseAPIString is null or empty", FILENAME, LOGNAME, null, Logger.ERROR);
	            return "Error: Empty response from API";
	        }

	        String readresponseAPIString = processGetSingxTxnStatus(responseAPIString, rgtn, groupId, loginId);
	        Logger.log("fetchLatestSingxTxnStatus completed at " + new Date(), FILENAME, LOGNAME, null, Logger.INFO);
	        return readresponseAPIString;
	    } catch (Exception e) {
	        Logger.log("Exception in fetchLatestSingxTxnStatus: " + e.getMessage(), FILENAME, LOGNAME, null, Logger.ERROR);
	        return "Error: Exception occurred while fetching status";
	    }
	}

	private String processGetSingxTxnStatus(String responseString,String rgtn, String groupId, String loginId)
	{
		String getAPIStatus="",statusCode="",SXTxnStatus = ""; 
		
		//responseString=callTxnStatusAPI(rgtn, groupId,loginId);
		
		if(responseString!=null || !responseString.isEmpty()) {
			try {
				JSONObject txnObj=new JSONObject(responseString);
				
				if(txnObj.has("status") && !txnObj.getString("status").isEmpty()){
					SXTxnStatus=txnObj.getString("status");
					Logger.log("txnStatus : "+SXTxnStatus, FILENAME, LOGNAME, null, Logger.INFO);
					
					statusCode	=	getFableStatusMapping(SXTxnStatus);
					//update the latest status fetch from the singx
					int updResult = -1;
					if(!"".equals(statusCode))
					{
						try 
						{
							updResult = updateTransactionStatusDetails(rgtn, groupId, statusCode);
						} 
						catch (Throwable t) 
						{
							Logger.log("ERROR  in calling updateTransactionStatusDetails for rgtn : " + rgtn,FILENAME,LOGNAME, t, Logger.CRITICAL);
						}
					}
				}
			}catch(Throwable t) {
			Logger.log("TException in processing !" + t, FILENAME, LOGNAME, null, Logger.CRITICAL);

		}
			
		}
		
		
		//statusCode ="151";
		return statusCode;
	}
	
	private void processGetSingxTxnStatus()
	{
		String rgtn="", countryCode="", loginId=""; 

		ArrayList txnData  = new ArrayList();
		try
		{
			txnData = getEligibleTxns("IDFCIN");
			Logger.log("txnData :" + txnData.size(), FILENAME,LOGNAME, null, Logger.INFO);
		}
		catch (Throwable t)
		{
			Logger.log(	"Error in countryData calling", FILENAME,LOGNAME, t, Logger.CRITICAL);
		}
				
		String responseString="";		
		for ( int i = 0; i < txnData.size(); i++){
			String[] str = (String[]) txnData.get(i);
			 rgtn = str[2] == null ? "" : str[2];
			 countryCode = str[4] == null ? "" : str[4];
			 loginId = str[1] == null ? "" : str[1];

			 responseString=callTxnStatusAPI(rgtn, "IDFCIN", loginId);
			 
			 processResponse(responseString, rgtn, "IDFCIN", loginId);
		}

	}
	
	private void processResponse(String responseString, String rgtn ,String groupId, String loginId) {
		
		if(responseString==null || responseString.isEmpty()) {
			Logger.log("TXN details api responseString is empty!", FILENAME, LOGNAME, null, Logger.CRITICAL);
			return; 
		}
			try {
				JSONObject txnObj=new JSONObject(responseString);
				String SXTxnStatus = "", statusCode="",singXTxnId="";
				int updResult = -1;
				
				if(txnObj.has("status") && !txnObj.getString("status").isEmpty()){
					SXTxnStatus=txnObj.getString("status");
					Logger.log("txnStatus : "+SXTxnStatus, FILENAME, LOGNAME, null, Logger.INFO);
					
					statusCode	=	getFableStatusMapping(SXTxnStatus);
					
					if(!"".equals(statusCode))
					{
						try 
						{
							updResult = updateTransactionStatusDetails(rgtn, groupId, statusCode);
						} 
						catch (Throwable t) 
						{
							Logger.log("ERROR  in calling updateTransactionStatusDetails for rgtn : " + rgtn,FILENAME,LOGNAME, t, Logger.CRITICAL);
						}
					}
					
					Logger.log("updateTransactionStatusDetails : updResult :" + updResult, FILENAME,LOGNAME, null, Logger.INFO);
		
				}
				else {
					Logger.log("status is missing in TXN details api responseString !", FILENAME, LOGNAME, null, Logger.WARNING);
				}
				if (txnObj.has("singXTxnId") && !txnObj.getString("singXTxnId").isEmpty()) {
					singXTxnId = txnObj.getString("singXTxnId");
					Logger.log("singXTxnId : " + singXTxnId, FILENAME, LOGNAME, null, Logger.INFO);
					if (!"".equals(singXTxnId)) {
						try {
							updResult = updateTransactionsSingxTxnId(rgtn, groupId, singXTxnId);
						} catch (Throwable t) {
							Logger.log("ERROR  in calling updateTransactionStatusDetails for rgtn : " + rgtn, FILENAME,
									LOGNAME, t, Logger.CRITICAL);
						}

					}

				}
				else {
					Logger.log("singXTxnId is missing in TXN details api responseString !", FILENAME, LOGNAME, null, Logger.WARNING);
				}
				
				if(updResult > 0)
				{					
					
					String eventNameStr="";
					
					if("121".equals(statusCode) || "304".equals(statusCode) || "122".equals(statusCode) || "302".equals(statusCode)) 
					{
						eventNameStr="";
					}
		
					else if("301".equals(statusCode)) 
					{
						eventNameStr="IDFC_TXN_EXP_SX";
					}
					else if("203".equals(statusCode)) 
					{
						eventNameStr="IDFC_TXN_SUCCESS_RECEIVER";
					}
					else if("152".equals(statusCode)) 
					{
						eventNameStr="IDFC_TXN_STATUS_COMPLETE";
					}
					else if("150".equals(statusCode) || "151".equals(statusCode)) 
					{
						eventNameStr="TRANSACTION HOLD_Mail";
					}
					else if("307".equals(statusCode)) 
					{
						eventNameStr="IDFC_TXN_STATUS_REJECTED";
					}
					
					if(!eventNameStr.isEmpty()) {
						EventHandler eh = new EventHandler();
						eh.setGroupId(groupId); // Group Id
						eh.setUserId(loginId); // User Id
						eh.setRgtn(rgtn); // RGTN
		
						eh.setEventName(eventNameStr);
						eh.raiseEvent();
						
						if("203".equals(statusCode)) {
							eh.setEventName("IDFC_TXN_STATUS_SUCCESS");
							eh.raiseEvent();
						}
					}
					
					ArrayList txnData = new ArrayList();
					
					txnData.add("");//userinfo loginid
					txnData.add(groupId);//strGroupId
					txnData.add("");//sendCountry
					txnData.add("");//sendCurrency
					txnData.add("");//sendModeCode
					txnData.add("");//recvCountry
					txnData.add("");//recvCurrency
					txnData.add("");//prevStatusCode
		                        
					txnData.add(rgtn);//rgtn
					txnData.add(statusCode);//recordStatus
					txnData.add(statusCode);//status
					txnData.add("");//amount	
					txnData.add("");//sendUserId	
					txnData.add("");//sendLoginId	
					txnData.add("");//sendRoleId
					int result = -1;
					result = updateTxnReconChecker(txnData);
				}	
				
				
			}catch(Throwable t) {
			Logger.log("TException in processing !", FILENAME, LOGNAME, null, Logger.CRITICAL);

		}
		
	}

	private String getFableStatusMapping(String sXTxnStatus) {
		
		String DRStatusCode	=	"";
		sXTxnStatus 		= 	sXTxnStatus.trim();
		
		Logger.log("sXTxnStatus : "+sXTxnStatus, FILENAME, LOGNAME, null, Logger.WARNING);

		
		if(sXTxnStatus.equalsIgnoreCase("Transfer Initiated")) 
			DRStatusCode	=	"101";
		else if(sXTxnStatus.equalsIgnoreCase("Processing Payment") 	|| sXTxnStatus.equalsIgnoreCase("Amount Matched"))
			DRStatusCode	=	"152";
		else if(sXTxnStatus.equalsIgnoreCase("Validity Expired")) 
			DRStatusCode	=	"301";
		else if(sXTxnStatus.equalsIgnoreCase("Funds in Transit") 	|| sXTxnStatus.equalsIgnoreCase("Ready to Transfer")) 
			DRStatusCode	=	"202";
		else if(sXTxnStatus.equalsIgnoreCase("Payment Successful") 	|| sXTxnStatus.equalsIgnoreCase("Fund Transferred")) 
			DRStatusCode	=	"203";
		else if(sXTxnStatus.equalsIgnoreCase("Payment Failed") 		|| sXTxnStatus.equalsIgnoreCase("Unable to credit")) 
			DRStatusCode	=	"307";
		else if(sXTxnStatus.equalsIgnoreCase("Sender Under Review")) 
			DRStatusCode	=	"150";
		else if(sXTxnStatus.equalsIgnoreCase("Receiver Under Review")) 
			DRStatusCode	=	"151";
		else
			Logger.log("sXTxnStatus other than handlled! sXTxnStatus : "+sXTxnStatus, FILENAME, LOGNAME, null, Logger.WARNING);

		Logger.log("DRStatusCode : "+DRStatusCode, FILENAME, LOGNAME, null, Logger.WARNING);

		
		return DRStatusCode;
	}

	private String callTxnStatusAPI(String rgtn, String groupId, String loginId) {
		String TXNBASEPATH	= EnvProperties.getPropertyValue("TxnBaseURL") == null ? "https://external-api-uat.singx.co/business" : EnvProperties.getPropertyValue("TxnBaseURL");
		String KONGBASEPATH	= EnvProperties.getPropertyValue("CongTxnBaseURL") == null ? "https://thirdparty-uat.api.gw.idfcfirstbank.com/singx_remit" : EnvProperties.getPropertyValue("CongTxnBaseURL");
		
		SingXIntegrations integrations=new SingXIntegrations();
		HashMap<String, String> signXRequest	= new HashMap<String, String>();
		HashMap<String, String> getReqMap		= new HashMap<String, String>();
		HashMap<String, String> finalMap		= new HashMap<String, String>();
		String apiStatus = "", responseString="";
		String ApiUrl = "/business/transactions/mass/v2/"+rgtn;
		
		signXRequest.put("groupId", groupId);
		signXRequest.put("loginId", loginId);
		signXRequest.put("userId", loginId);
		signXRequest.put("method", "GET");
		signXRequest.put("apiName", "TXN_ALL_TRANSACTIONS");
		
		
				
		try {
        	KONGBASEPATH = KONGBASEPATH+ApiUrl;

			finalMap = integrations.callTXNApi(KONGBASEPATH,ApiUrl, signXRequest);
			responseString=finalMap.get("responseString");
			apiStatus = finalMap.get("status");
			Logger.log("apiStatus : " + apiStatus, FILENAME, LOGNAME, null, Logger.INFO);
			Logger.log("responseString : " + responseString, FILENAME, LOGNAME, null, Logger.INFO);
			
			System.out.println(apiStatus);
		} catch (Throwable t) {
			Logger.log("ERROR calling callAllTxn ", FILENAME, LOGNAME, t, Logger.CRITICAL);
			
		}
		
		return responseString;
		
	}
	
	public ArrayList getEligibleTxns(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();
		
		query.append(" SELECT DISTINCT							");
		query.append("		a.sendUserId,						"); //0
		query.append("		c.loginId,							"); //1
		query.append("		a.rgtn,								"); //2
		query.append("		a.txnRefNo,							"); //3
		query.append("		a.sendCountryCode					"); //4
		query.append(" FROM										");
		query.append("		Transactions a,						");
		query.append("		TransactionStatusDetails b,			");
		query.append("		usermaster c						");
		query.append(" WHERE									");
		query.append("		a.rgtn			= b.rgtn			");
		query.append(" AND	a.sendGroupId	= ?					");
		query.append(" AND	a.sendGroupId	= c.groupId			");
		query.append(" AND	a.sendUserId	= c.userId			");
		query.append(" AND	b.statusCode NOT IN ('301','302','203')	");
		query.append(" AND	b.recordStatus	= 'A'				");
		query.append(" AND	(a.singxTransactionId IS NOT NULL OR a.singxTransactionId != '') ");

		params.add(groupId);
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query,params,paramTypes,groupId);
			Logger.log(" getEligibleTxns query : " + query.toString() + "\n params : " + params + "\n result : " + result.size(), FILENAME,LOGNAME, null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getStatusDetails", FILENAME,LOGNAME, t, Logger.CRITICAL);
		}
		finally
		{
			query 		= null;
			params 		= null;
			paramTypes  = null;
		}
		return result;
	}
	
	public int updateTransactionStatusDetails(String rgtn, String groupid, String statusCode) 
	{
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer updQry = new StringBuffer();
		int updateResult = -1;

		try
		{
			updQry.append(" UPDATE transactionstatusdetails 	");
			updQry.append("		set statusCode = ?,				"); // 0
			updQry.append("		updatedDate=GETDATE(),			"); // 1
			updQry.append("		updatedBy='-7'					"); // 2

			params.add(statusCode);
			paramTypes.add(0);
			
			if ("203".equals(statusCode))
			{
				updQry.append("	 	,payAmount = (SELECT recvAmount FROM transactions WHERE rgtn = ?)	");
				
				params.add(rgtn);
				paramTypes.add(0);
			}

			updQry.append("		where rgtn = ? 					"); // 3
			updQry.append("		AND statusCode != ?				"); // 4

			params.add(rgtn);
			paramTypes.add(0);
			params.add(statusCode);
			paramTypes.add(0);

			try
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes, groupid);

				Logger.log("updateTransactionStatusDetails updQry : " + updQry + "\n params : " + params + "\n updateResult : " + updateResult, FILENAME, LOGNAME, null, Logger.INFO);
			} 
			catch (Throwable t) 
			{
				Logger.log("Error in updateTransactionStatusDetails Inner : ", FILENAME, LOGNAME, t, Logger.CRITICAL);
				updateResult = -1;
			}
		} 
		catch (Throwable t) 
		{
			Logger.log("Error in updateTransactionStatusDetails : ", FILENAME, LOGNAME, t,Logger.CRITICAL);
			updateResult = -1;
		} 
		finally 
		{
			params = null;
			paramTypes = null;
			updQry = null;
		}

		return updateResult;
	}
	
	
	public int updateTransactionsSingxTxnId(String rgtn, String groupid, String SXTxnId) 
	{
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer updQry = new StringBuffer();
		int updateResult = -1;

		try
		{
			updQry.append(" UPDATE Transactions				 	");
			updQry.append("		set singxRDA_Ref_No = ?,		"); // 0
			updQry.append("		updatedDate=GETDATE()			"); // 1

			params.add(SXTxnId);
			paramTypes.add(0);
			
			updQry.append("		where rgtn = ? 					"); // 3

			params.add(rgtn);
			paramTypes.add(0);
			

			try
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes, groupid);

				Logger.log("updateTransactionsSingxTxnId updQry : " + updQry + "\n params : " + params + "\n updateResult : " + updateResult, FILENAME, LOGNAME, null, Logger.INFO);
			} 
			catch (Throwable t) 
			{
				Logger.log("Error in updateTransactionsSingxTxnId Inner : ", FILENAME, LOGNAME, t, Logger.CRITICAL);
				updateResult = -1;
			}
		} 
		catch (Throwable t) 
		{
			Logger.log("Error in updateTransactionsSingxTxnId : ", FILENAME, LOGNAME, t,Logger.CRITICAL);
			updateResult = -1;
		} 
		finally 
		{
			params = null;
			paramTypes = null;
			updQry = null;
		}

		return updateResult;
	}
	
	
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
			Logger.log("Error in calling getPromoBenefitsData.", FILENAME,LOGNAME, t, Logger.CRITICAL);	
		}
		/* PROMO CODE GET DATA END*/


		for(int x=dataArrayStart; x < txnData.size(); x = x+7)
		{
			status		= (String)txnData.get(x+2);

			if(((String)txnData.get(x+2)).equals("203")) //Amount Arrived - 201 before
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
					Logger.log("inside refer friend for RGTN : " + ((String)txnData.get(x)), FILENAME,LOGNAME, null, Logger.INFO);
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
						Logger.log("inside 1 : " +((String[])promoDtls.get(0))[0]+ "\t"+((String)txnData.get(x)), FILENAME,LOGNAME, null, Logger.INFO);
						
						ArrayList value = (ArrayList) promoBenefitsMap.get((String)txnData.get(x));
						if(value != null && value.size() > 0)
						{
							for(int j=0;j<value.size();j++)
							{
								String [] temp = (String [])value.get(j);
								Logger.log("in map:"+(String)txnData.get(x) + " = " + temp[1] + "\t" + ((String[])promoDtls.get(0))[0], FILENAME,LOGNAME, null, Logger.INFO);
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
							Logger.log("inside 2 "  , FILENAME,LOGNAME, null, Logger.INFO);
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
								Logger.log("Error in getCreditPoints", FILENAME,LOGNAME, t, Logger.CRITICAL);
							}
							
							if(referPointsDtls != null && referPointsDtls.size() > 0)
							{
								Logger.log("inside 3 : " + ((String[])referPointsDtls.get(0))[1], FILENAME,LOGNAME, null, Logger.INFO);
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
							Logger.log("Error in getCreditPoints", FILENAME,LOGNAME, t, Logger.CRITICAL);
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
					
					Logger.log("generateTransactionQueries Refer a Friend : " + insQry.toString() + "\nparams : " + params, FILENAME,LOGNAME, null, Logger.INFO);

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
				//Logger.log("promoBenefitsAL::" + promoBenefitsAL + "rgtn::"+ ((String)txnData.get(x)), "TransactionReconciliation.java", "StatusTracker.java", null, Logger.INFO);

				if(promoBenefitsAL != null && promoBenefitsAL.size() > 0)
				{
					for(int i=0; i < promoBenefitsAL.size(); i++)
					{	
						String [] temp	= (String [])promoBenefitsAL.get(i);	
						String lpPromoName = "LP~" + (String)txnData.get(2) + "~" + (String)txnData.get(3) + "~" + (String)txnData.get(5) + "~" + (String)txnData.get(6) ;

						if(temp[7].contains("RAF-"))//promo code
						{		
							Logger.log("in if>>>"+temp[7], "TransactionReconciliation.java", "StatusTracker.java", null, Logger.INFO);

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
							
							Logger.log("generateTransactionQueries Refer a Friend Q : " + insQry.toString() + "\nparams : " + params, FILENAME,LOGNAME, null, Logger.INFO);

							paramsList.add(params);
							paramTypesList.add(paramTypes);	
						}
						else if(temp[7].contains("LP-"))//doubt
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
							
							Logger.log("generateTransactionQueries Loyalty Payment Q : " + insQry.toString() + "\nparams : " + params, FILENAME,LOGNAME, null, Logger.INFO);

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
							
							Logger.log("generateTransactionQueries Loyalty Payment Q : " + insQry.toString() + "\nparams : " + params, FILENAME,LOGNAME, null, Logger.INFO);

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

				/* MAILER ON AMT ARRIVED*/
			}
			else if(((String)txnData.get(x+2)).equals("305") || ((String)txnData.get(x+2)).equals("306")) //Transaction Closed-305 306(301 before)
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
			
		}				

		try 
		{
			Logger.log("TransactionReconciliation Checker \n Final Queries : "+ quries +  "  \n  paramsList : "  + paramsList , FILENAME,LOGNAME, null, Logger.INFO);
			
			insertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)txnData.get(1));				
			Logger.log("TransactionReconciliation Checker \n insert result: "+ insertResult, FILENAME,LOGNAME, null, Logger.INFO);
			
		}
		catch (Throwable t) 
		{
			
			Logger.log("Error in updateTxnReconChecker", FILENAME,LOGNAME, t, Logger.CRITICAL);
			insertResult = -1;
		}

	}
	catch(Throwable t)
	{
		
		Logger.log("Error in updateTxnReconChecker", FILENAME,LOGNAME, t, Logger.CRITICAL);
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
}
