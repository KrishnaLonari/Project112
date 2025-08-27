package com.api.remitGuru.component.domain;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;

import org.json.JSONObject;

import com.api.remitGuru.component.util.*;


public class GetSingxCustStatusDaemon {
	com.api.remitGuru.web.controller.SQLRepositoryController repository = new com.api.remitGuru.web.controller.SQLRepositoryController();
	String groupId = "IDFCIN", loginId="", userId="", url = "";
	SingXIntegrations singXIntegrations = new SingXIntegrations();
	final static String FILENAME = "SXCustStatusDaemon.java";
	final static String LOGNAME = "SXCustStatusDaemon";
	public void executeGetSingxCustStatusDaemon() {
		Logger.log("GetRationalFXGetQuoteDtlsDaemon started at " + (new Date()), FILENAME,LOGNAME, null, Logger.INFO);
		processGetSingxCustStatusDtls();
		Logger.log("GetRationalFXGetQuoteDtlsDaemon stopped at " + (new Date()), FILENAME,LOGNAME, null, Logger.INFO);
	}
	
	private void processGetSingxCustStatusDtls()
	{
		String country="";
		String emailId ="";
		String singXVerificationStatus ="";

			ArrayList countryData  = new ArrayList();
			try
				{
					countryData = getStatusDetails("IDFCIN");
					Logger.log("countryData :" + countryData.size(), FILENAME,LOGNAME, null, Logger.INFO);
				}
				catch (Throwable t)
				{
					Logger.log(	"Error in countryData calling", FILENAME,LOGNAME, t, Logger.CRITICAL);
				}
				
				
		for ( int i = 0; i < countryData.size(); i++){
			String[] str = (String[]) countryData.get(i);
			 emailId = str[0] == null ? "" : str[0];
			 country = str[1] == null ? "" : str[1];
			 singXVerificationStatus = str[2] == null ? "" : str[2];
			 
			
			callCustStatus(country, emailId, singXVerificationStatus, "IDFCIN");
		}

	}

	public ArrayList getStatusDetails(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();
		
		

		query.append("	SELECT																			");
		query.append("		a.loginId,  																");
		query.append("		a.corridor, 																");
		query.append("		a.verificationStatus  														");
		query.append("	FROM partnersender a, GroupCountryCurrency b,									");
		query.append("		  country c 																");
		query.append(" WHERE  a.isVerifyFlowComp = 'Y'													");
		query.append(" AND (a.verificationStatus <> 'ONBOARDED' OR a.verificationStatus IS NULL)		");
		query.append("  and a.corridor = b.countryCode													");
		query.append(" AND  b.countryCode = c.countryCode and b.isActive = 'Y' and c.isActive = 'Y';	");
		

		//params.add(promoCode);
		//paramTypes.add(0);
		//params.add(groupId);
		//paramTypes.add(0);
		//params.add(promoCode);
		//paramTypes.add(0);
		//params.add(groupId);
		//paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query,params,paramTypes,groupId);
			Logger.log(" getStatusDetails query : " + query.toString() + "\n params : " + params + "\n result : " + result.size(), FILENAME,LOGNAME, null, Logger.INFO);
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

	
	private String callCustStatus(String country, String emailId, String singXVerificationStatus, String groupId) {
		String KONGBASEPATH	= EnvProperties.getPropertyValue("CongTxnBaseURL") == null ? "https://thirdparty-uat.api.gw.idfcfirstbank.com/singx_remit" : EnvProperties.getPropertyValue("CongTxnBaseURL");
		
		
        String apiStatus = "", source = "SG", ApiUrl = "";
        String customerId = emailId;
        String responseString="";
        HashMap<String, String> signXRequest = new HashMap<String, String>();
        HashMap<String, String> finalMap = new HashMap<String, String>();
		
		Logger.log("country ss : " + country, FILENAME,LOGNAME, null, Logger.INFO);

        signXRequest.put("customerId", customerId);
        signXRequest.put("source", country);
        signXRequest.put("groupId", "IDFCIN");
        signXRequest.put("loginId", customerId);
        signXRequest.put("userId", "0");
        signXRequest.put("countryCode", country);
        //signXRequest.put("countryCode", "SG");
        signXRequest.put("apiName", "CustStatus");

        if (country.equals("SG") || country.equals("HK")) {
            ApiUrl = "/central/external-onboarding/customerstatus";
            signXRequest.put("method", "POST");
        } else if (country.equals("AU")) {
            signXRequest.put("method", "GET");
            ApiUrl = "/au/singx/customer/external/status?customerId=" + customerId;
                    
        }
        KONGBASEPATH = KONGBASEPATH + ApiUrl;
		Logger.log("KONGBASEPATH : " + KONGBASEPATH+", ApiUrl : "+ApiUrl, FILENAME,LOGNAME, null, Logger.INFO);


        try {
            finalMap = singXIntegrations.callApi(KONGBASEPATH,ApiUrl, signXRequest, new ArrayList<>());
            if(finalMap.containsKey("responseString"))
                responseString=finalMap.get("responseString");
            else
                responseString=""; 
            
            if(!responseString.isEmpty()) {
            	JSONObject respObj = new JSONObject(responseString);
            	//{"success":true,"status":"APPLICATION_COMPLETE"} 
            	if(respObj.has("status") && !respObj.isNull("status")) {
            		apiStatus = respObj.getString("status");
            	}
            }
            Logger.log("apiStatus : " + apiStatus, FILENAME,LOGNAME, null, Logger.INFO);

            if(!apiStatus.isEmpty())
			{
		        updateSender(apiStatus, emailId, groupId);
				Logger.log("Result is Updated ", FILENAME,LOGNAME, null, Logger.INFO);
			}
            
            String eventNameStr="";
			
			switch(apiStatus) {
				case "ONBOARDED": 
					eventNameStr = "IDFC_Verification_Completed_SX";
					break;
				case "REJECTED":
					eventNameStr = "IDFC_Verification_Rejected_SX";
					break;
			}

			
			int eventRes=-1;
			EventHandler eventHandler=new EventHandler();
			eventHandler.setGroupId("IDFCIN");
			eventHandler.setLoginId(emailId);
			eventHandler.setEventName(eventNameStr);
			if(!eventNameStr.isEmpty())
				eventRes = eventHandler.raiseEvent();
			
            Logger.log("eventRes : " + eventRes+" for apiStatus : "+apiStatus+", eventNameStr : "+eventNameStr, FILENAME,LOGNAME, null, Logger.INFO);

			
        } catch (Throwable t) {
            Logger.log("ERROR calling callSignXExistingCustApi ", FILENAME,LOGNAME, t, Logger.CRITICAL);
            responseString="";
        }

        return responseString;
    }

private int updateSender(String singXVerificationStatus, String loginId, String groupId)
{
	StringBuffer updQry                        = new StringBuffer();
	ArrayList<Object> params                = new ArrayList<Object>();
	ArrayList<Integer> paramTypes            = new ArrayList<Integer>();
	int             updateResult            = -1;

	try
	{
		updQry.append(" Update partnersender     								");
		updQry.append("    Set       								 	 ");
		updQry.append("        verificationStatus         = ?            ");
		updQry.append(" Where    										 ");
		updQry.append("      loginId    =    ?    						 ");
	 
		params.add(singXVerificationStatus);
		paramTypes.add(0);
		params.add(loginId);
		paramTypes.add(0);
		
		updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);
		Logger.log("updateGroupCurrencyRate: \nQuery: "+updQry+"\nParams: "+params+"\nResult: "+updateResult, FILENAME,LOGNAME, null, Logger.INFO);
	}
	catch (Throwable t)
	{
		Logger.log("Error in insertRationalFXData", FILENAME,LOGNAME, t, Logger.CRITICAL);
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


}
