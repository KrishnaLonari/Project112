package com.api.remitGuru.component.domain;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.json.JSONObject;

import java.text.SimpleDateFormat;

import com.api.remitGuru.component.util.*;
import com.api.remitGuru.component.util.SingXIntegrations;


public class GetSingxFxDaemon {
	com.api.remitGuru.web.controller.SQLRepositoryController repository = new com.api.remitGuru.web.controller.SQLRepositoryController();
	String groupId = "IDFCIN", loginId="", userId="", url = "";
	SingXIntegrations singXIntegrations = new SingXIntegrations();
	
	public void executeGetRationalFXGetQuoteDtlsDaemon() {
		Logger.log("GetRationalFXGetQuoteDtlsDaemon started at " + (new Date()), "GetRationalFXGetQuoteDtlsDaemon.java", "GetRationalFXGetQuoteDtlsDaemon", null, Logger.INFO);
		processGetSingxFXGetQuoteDtls();
		Logger.log("GetRationalFXGetQuoteDtlsDaemon stopped at " + (new Date()), "GetRationalFXGetQuoteDtlsDaemon.java", "GetRationalFXGetQuoteDtlsDaemon", null, Logger.INFO);
	}
	
	private void processGetSingxFXGetQuoteDtls()
	{
	
		String fromCurrency="";
		String countryCode ="";
	
			ArrayList countryData  = new ArrayList();
			try
				{
					countryData = getCountryDetails("IDFCIN");
					Logger.log("countryData :" + countryData.size(), "SingxFxRate.jsp", "SingxFxRate", null, Logger.INFO);
				}
				catch (Throwable t)
				{
					Logger.log(	"Error in countryData calling", "SingxFxRate.jsp","SingxFxRate", t, Logger.CRITICAL);
				}
				
				
		for ( int i = 0; i < countryData.size(); i++){
			String[] str = (String[]) countryData.get(i);
			 fromCurrency = str[0] == null ? "" : str[0];
			 countryCode = str[1] == null ? "" : str[1];
			 //TODO: skip for IN and GB we want only SG, HK, AU
			 Logger.log("countryCode :" + countryCode, "SingxFxRate.jsp", "SingxFxRate", null, Logger.INFO);
			 
			 if(!"IN,GB".contains(countryCode.toUpperCase()))
				 callExchange(fromCurrency, countryCode, "IDFCIN");
		}
	}

	public ArrayList getCountryDetails(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		query.append("	SELECT									");
		query.append("		a.currencyCode,  								");
		query.append("		a.countryCode  								");
		query.append("	FROM GroupCountryCurrency a, 								");
		query.append("		 country b  								");
		query.append(" WHERE  a.groupid = 'IDFCIN'						");
		query.append(" AND a.countryCode = b.countryCode								");
		query.append(" AND  a.isActive = 'Y' and b.isActive = 'Y'								");
		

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
			Logger.log(" getCountryDetails query : " + query.toString() + "\n params : " + params + "\n result : " + result.size(), "SingxFxRate.jsp", "SingxFxRate", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCountryDetails", "SingxFxRate.jsp", "SingxFxRate", t, Logger.CRITICAL);
		}
		finally
		{
			query 		= null;
			params 		= null;
			paramTypes  = null;
		}
		return result;
	}

	private void callExchange(String fromCurrency, String countryCode, String groupId) {
		
		com.api.remitGuru.component.util.SingXIntegrations singxIntegration=new  com.api.remitGuru.component.util.SingXIntegrations();

		/*
		 public String getFXKongResponse(String url) {
		   
			signXRequest.put("customerId", "test26072023@singx.co");
			signXRequest.put("source", "SG");
			signXRequest.put("groupId", "IDFCIN");
			signXRequest.put("loginId", "0");
			signXRequest.put("userId", "0");
			signXRequest.put("countryCode", "SG");
			signXRequest.put("apiName", "CustStatus");
			signXRequest.put("fromCurrency", "SGD");
			signXRequest.put("toCurrency", "INR");
			signXRequest.put("amount", "1000.00");
			signXRequest.put("type", "Send");
			signXRequest.put("paymentType", "LOCAL_BANK");
		  
		   return excuteEncryptedRequestJava(url,"/business/exchange/v3/", generateExchnageRequest(signXRequest), "POST", "application/json");
		}
		 */
		
		String KONGBASEPATH	= EnvProperties.getPropertyValue("CongTxnBaseURL") == null ? "https://thirdparty-uat.api.gw.idfcfirstbank.com/singx_remit" : EnvProperties.getPropertyValue("CongTxnBaseURL");

	        HashMap<String, String> signXRequest    = new HashMap<String, String>();
	        HashMap<String, String> finalMap        = new HashMap<String, String>();
	        String responseString = "";
	        JSONObject respObj;
	        String ApiUrl = "/business/exchange/v3/";
	        

	        signXRequest.put("customerId", "test26072023@singx.co");
			signXRequest.put("source", "SG");
			signXRequest.put("groupId", "IDFCIN");
			signXRequest.put("loginId", "0");
			signXRequest.put("userId", "0");
			signXRequest.put("countryCode", "SG");
			
			//signXRequest.put("apiName", "CustStatus");
			//signXRequest.put("fromCurrency", "SGD");
			//signXRequest.put("toCurrency", "INR");
			//signXRequest.put("amount", "1000.00");
			//signXRequest.put("type", "Send");
			//signXRequest.put("paymentType", "LOCAL_BANK");
	        //signXRequest.put("groupId", "IDFCIN");
	        //signXRequest.put("loginId", "0");
	        //signXRequest.put("userId", "0");
			
	        signXRequest.put("method", "POST");
	        signXRequest.put("apiName", "TXN_FX_EXCHANGE");
	        signXRequest.put("fromCurrency", fromCurrency);
	        signXRequest.put("toCurrency", "INR");
	        signXRequest.put("amount", "1000.00");
	        signXRequest.put("type", "Send");
	        signXRequest.put("paymentType", "LOCAL_BANK");

	        try {
	        	
	        	KONGBASEPATH = KONGBASEPATH+ApiUrl;
	            finalMap = singxIntegration.callTXNApi(KONGBASEPATH,ApiUrl, signXRequest);
	            responseString = finalMap.get("responseString");
	            Logger.log("responseString : " + responseString, "SingxFxRate.jsp", "SingxFxRate", null, Logger.INFO);
	            
	            respObj= new JSONObject(responseString);
	            
	            //TODO : get key responseString from map you will get -
	            /*
	             {
				  "exchangeRate": 63.683,
				  "singxFee": 5,
				  "totalPayable": 1005,
				  "receiverSingxFee": 318.415,
				  "feeBourneBy": 1,
				  "validUntil": "2025-02-03T11:40:50.110+00:00",
				  "quote": "eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzI1NiJ9.eyJleGNoYW5nZVJhdGUiOjYzLjY4MywidG9Db2RlIjoiSU5SIiwiY292ZXJlZCI6ImUzMD0iLCJpc3MiOiJTaW5nWCIsImV4cCI6MTczODU4Mjg1MCwiZnJvbUNvZGUiOiJTR0QifQ.Lj_-xqS1j0dINyMO4P1iS3xpFBitwfrENZOdqXy_ORM",
				  "errors": [],
				  "infos": [],
				  "sendAmount": 1000,
				  "receiveAmount": 63683,
				  "corridor": "SGD-INR Local Bank Payments"
				}
	            
	            String jsonResponse = "{\r\n"
					+ "				  \"exchangeRate\": 63.683,\r\n"
					+ "				  \"singxFee\": 5,\r\n"
					+ "				  \"totalPayable\": 1005,\r\n"
					+ "				  \"receiverSingxFee\": 318.415,\r\n"
					+ "				  \"feeBourneBy\": 1,\r\n"
					+ "				  \"validUntil\": \"2025-02-03T11:40:50.110+00:00\",\r\n"
					+ "				  \"quote\": \"eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzI1NiJ9.eyJleGNoYW5nZVJhdGUiOjYzLjY4MywidG9Db2RlIjoiSU5SIiwiY292ZXJlZCI6ImUzMD0iLCJpc3MiOiJTaW5nWCIsImV4cCI6MTczODU4Mjg1MCwiZnJvbUNvZGUiOiJTR0QifQ.Lj_-xqS1j0dINyMO4P1iS3xpFBitwfrENZOdqXy_ORM\",\r\n"
					+ "				  \"errors\": [],\r\n"
					+ "				  \"infos\": [],\r\n"
					+ "				  \"sendAmount\": 1000,\r\n"
					+ "				  \"receiveAmount\": 63683,\r\n"
					+ "				  \"corridor\": \"SGD-INR Local Bank Payments\"\r\n"
					+ "				}";
	             */
	             
	            
	            String exRate = String.valueOf(respObj.getDouble("exchangeRate"));
	            String singxFee = String.valueOf(respObj.getDouble("singxFee"));
	            String validUntil = (respObj.has("validUntil") ? respObj.isNull("validUntil")? "" : respObj.getString("validUntil") : "");
	            
	            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
	        	Date frmtDt = new java.util.Date();
	        	validUntil = sdf.format(frmtDt);
	            
	        	String quoteId = (respObj.has("quote") ? respObj.isNull("quote")? "" : respObj.getString("quote") : "");
	        	String SXCorridor = (respObj.has("corridor") ? respObj.isNull("corridor")? "" : respObj.getString("corridor") : "");
	            String corridor = countryCode;
	            
	            if(!exRate.equals(""))
				{
					updateFXSingXQuoteRate(exRate,singxFee,validUntil,quoteId,SXCorridor,corridor);
					
					updateGroupCurrencyRate(exRate, fromCurrency, countryCode, groupId);
					
					Logger.log("exRate : " + exRate, "SingxFxRate.jsp", "SingxFxRate", null, Logger.INFO);
				}
				
	        } catch (Throwable t) {
	            Logger.log("ERROR calling callSignXExistingCustApi ", "SingxFxRate.jsp","SingxFxRate", t, Logger.CRITICAL);

	        }

	    }
		

	private int updateFXSingXQuoteRate(String SXRate,String SXFee, String validUntil,String quoteId, String SXCorridor, String corridor)
	    {
	        StringBuffer updQry              = new StringBuffer();
	        ArrayList<Object> params         = new ArrayList<Object>();
	        ArrayList<Integer> paramTypes    = new ArrayList<Integer>();
	        int  updateResult     			 = -1;

	        try
	        {
	        	ArrayList fxCountryRateData  = new ArrayList();
				fxCountryRateData = getFXSingXQuoteRateDetails(corridor);
				Logger.log("fxCountryRateData :" + fxCountryRateData.size(), "SingxFxRate.jsp", "SingxFxRate", null, Logger.INFO);
	        	
				if(fxCountryRateData != null && fxCountryRateData.size() > 0)
				{
	            updQry.append(" UPDATE FXSingXQuoteRate     		 	");
	            updQry.append("    Set       						 	");
	            updQry.append("        corridor       = ?,           	");
	            updQry.append("        SXCorridor     = ?,    			");
	            updQry.append("        SXFee          = ?,   			");
	            updQry.append("        SXRate         = ?,    			");
	            updQry.append("        quoteId        = ?,    			");
	            updQry.append("        validUntil     = ?,    			");
	            updQry.append("        updatedDate    = GETDATE()  		");
	            updQry.append(" Where     							 	");
	            updQry.append("      corridor    =    ?       	 	    ");

	            params.add(corridor);
	            paramTypes.add(0);
	            params.add(SXCorridor);
	            paramTypes.add(0);
	            params.add(SXFee);
	            paramTypes.add(0);
	            params.add(SXRate);
	            paramTypes.add(0);
	            params.add(quoteId);
	            paramTypes.add(0);
	            params.add(validUntil);
	            paramTypes.add(0);
	            
	            params.add(corridor);
	            paramTypes.add(0);
				}
				else
				{
				updQry.append(" INSERT INTO FXSingXQuoteRate    ");
	            updQry.append(" (	   corridor,           		");
	            updQry.append("        SXCorridor,    			");
	            updQry.append("        SXFee,   				");
	            updQry.append("        SXRate,    				");
	            updQry.append("        quoteId,    				");
	            updQry.append("        validUntil,    			");
	            updQry.append("        createdDate    			");
	            updQry.append(" ) 		     					");
	            updQry.append(" Values(?,?,?,?,?,?,GETDATE())   ");

	            params.add(corridor);
	            paramTypes.add(0);
	            params.add(SXCorridor);
	            paramTypes.add(0);
	            params.add(SXFee);
	            paramTypes.add(0);
	            params.add(SXRate);
	            paramTypes.add(0);
	            params.add(quoteId);
	            paramTypes.add(0);
	            params.add(validUntil);
	            paramTypes.add(0);
				}
	            
	            Logger.log("updateFXSingXQuoteRate: \nQuery: "+updQry+"\nParams: "+params, "SingxFxRate.java", "SingxFxRate", null, Logger.INFO);

	            updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);
	            
	            Logger.log("updateFXSingXQuoteRate updateResult: "+updateResult, "SingxFxRate.java", "SingxFxRate", null, Logger.INFO);
	        }
	        catch (Throwable t)
	        {
	            Logger.log("Error in updateFXSingXQuoteRate", "SingxFxRate.java", "SingxFxRate", t, Logger.CRITICAL);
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
	
	public ArrayList getFXSingXQuoteRateDetails(String corridor)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		query.append("	SELECT					");
		query.append("	SXRate,  				");
		query.append("	SXCorridor  			");
		query.append("	FROM FXSingXQuoteRate	");
		query.append(" WHERE  corridor = ?		");

		params.add(corridor);
        paramTypes.add(0);
        
		try
		{
			result = repository.getRepositoryItems(query,params,paramTypes,groupId);
			Logger.log(" getCountryDetails query : " + query.toString() + "\n params : " + params + "\n result : " + result.size(), "SingxFxRate.jsp", "SingxFxRate", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCountryDetails", "SingxFxRate.jsp", "SingxFxRate", t, Logger.CRITICAL);
		}
		finally
		{
			query 		= null;
			params 		= null;
			paramTypes  = null;
		}
		return result;
	}

	private int updateGroupCurrencyRate(String convRate,String SendCurrencyCode, String SendCountryCode,String groupId)
    {
        StringBuffer updQry                        = new StringBuffer();
        ArrayList<Object> params                = new ArrayList<Object>();
        ArrayList<Integer> paramTypes            = new ArrayList<Integer>();
        int             updateResult            = -1;

        try
        {
            updQry.append(" Update groupCurrencyRate     			");
            updQry.append("    Set       							  ");
            updQry.append("        CONVERSIONRATE         = ?,            ");
            updQry.append("        updatedBy             = 'SYSTEM',    ");
            updQry.append("        updatedDate             = getDate(),    ");
            updQry.append("        authorizedBy         = 'SYSTEM',    ");
            updQry.append("        authorizedDate         = getDate()    ");
            updQry.append(" Where     ");
            updQry.append("      SENDCOUNTRYCODE    =    ?     ");
            updQry.append(" AND     SENDCURRENCYCODE   =  ?       ");
            updQry.append(" AND     RECVCOUNTRYCODE    = 'IN'        ");
            updQry.append(" AND     RECVCURRENCYCODE    = 'INR'        ");

            params.add(convRate);
            paramTypes.add(0);
			params.add(SendCountryCode);
            paramTypes.add(0);
			params.add(SendCurrencyCode);
            paramTypes.add(0);
            
            Logger.log("updateGroupCurrencyRate: \nQuery: "+updQry+"\nParams: "+params, "SingxFxRate.java", "SingxFxRate", null, Logger.INFO);

            updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);
            
            Logger.log("updateGroupCurrencyRate updateResult: "+updateResult, "SingxFxRate.java", "SingxFxRate", null, Logger.INFO);
            	        }
        catch (Throwable t)
        {
            Logger.log("Error in insertRationalFXData", "SingxFxRate.java", "SingxFxRate", t, Logger.CRITICAL);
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
	
	public static String truncateDecimalValue(String orgnlValue, int decimalpoint)
	{
		double value = Double.parseDouble(orgnlValue);
		value = value * Math.pow(10, decimalpoint);
		value = Math.floor(value);
		value = value / Math.pow(10, decimalpoint);
		return Double.toString(value);
	}


}
