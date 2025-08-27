package com.api.remitGuru.component.domain;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.text.SimpleDateFormat;
import java.text.ParseException;
import java.io.*;
import java.net.*;
import java.security.cert.CertificateException;

import com.api.remitGuru.component.util.*;
import java.util.Map;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLEngine;
import javax.net.ssl.SSLSession;
import javax.net.ssl.TrustManager;

import java.text.DateFormat;


public class GetRationalFXGetQuoteDtlsDaemon {
	com.api.remitGuru.web.controller.SQLRepositoryController repository = new com.api.remitGuru.web.controller.SQLRepositoryController();
	String groupId = "IDFCIN", loginId="", userId="", url = "";
	
	String rationalFXGetQuoteURL = EnvProperties.getPropertyValue("rationalFXGetQuoteURL") == null ? "" :	EnvProperties.getPropertyValue("rationalFXGetQuoteURL");
	String rationalFXGetQuoteApiKey = EnvProperties.getPropertyValue("rationalFXGetQuoteApiKey") == null ? "" :	EnvProperties.getPropertyValue("rationalFXGetQuoteApiKey");
	
	public void executeGetRationalFXGetQuoteDtlsDaemon() {

		Logger.log("GetRationalFXGetQuoteDtlsDaemon started at " + (new Date()), "GetRationalFXGetQuoteDtlsDaemon.java", "GetRationalFXGetQuoteDtlsDaemon", null, Logger.INFO);
		processGetRationalFXGetQuoteDtls();
		Logger.log("GetRationalFXGetQuoteDtlsDaemon stopped at " + (new Date()), "GetRationalFXGetQuoteDtlsDaemon.java", "GetRationalFXGetQuoteDtlsDaemon", null, Logger.INFO);
	}

	private void processGetRationalFXGetQuoteDtls()
	{
		try
		{
			com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
			String   success = "", message = "", status = "", errorCode = "", error = "", kycId = "", currencySell = "GBP", currencyBuy = "INR",
					fixedSide = "SELL", deliveryDate = "", requestType = "GetQuote", rationalFXResponse = "", api_key = rationalFXGetQuoteApiKey,
					amount="1" , method="GET", clientRate="", marketRate="";
					
			SimpleDateFormat sdf1 = new SimpleDateFormat("yyyy-MM-dd");
			DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			Date date = new Date();
			String[] splited = dateFormat.format(date).split(" ");
			String[] splited2 = splited[1].split(":");
			deliveryDate = sdf1.format(new java.util.Date());
			int splitedTime = Integer.parseInt(splited2[0]);
			Logger.log(" TAG Before deliveryDate : "+deliveryDate +"\n splitedTime : "+ splitedTime, "GetRationalFXGetQuoteDtlsDaemon.java", "GetRationalFXGetQuoteDtlsDaemon", null, Logger.INFO);
			if(splitedTime >= 20)
			{
				deliveryDate = getNextDate(""+deliveryDate);
			}
			Logger.log(" TAG After deliveryDate : "+deliveryDate, "GetRationalFXGetQuoteDtlsDaemon.java", "GetRationalFXGetQuoteDtlsDaemon", null, Logger.INFO);

			url = rationalFXGetQuoteURL+currencySell+"/"+currencyBuy+"/"+amount+"/"+fixedSide+"/"+deliveryDate+"?api-key="+api_key;
			Logger.log("URL to hit: "+url, "GetRationalFXGetQuoteDtlsDaemon.java", "GetRationalFXGetQuoteDtlsDaemon", null, Logger.INFO);
			rationalFXResponse = getRGRationalFXDtls(currencySell, api_key, requestType, url, method);  //rationalFX.
			Logger.log("Response Received: "+rationalFXResponse, "GetRationalFXGetQuoteDtlsDaemon.java", "GetRationalFXGetQuoteDtlsDaemon", null, Logger.INFO);
			
			if(rationalFXResponse != null && !rationalFXResponse.equals(""))
			{
				ArrayList ReqData = new ArrayList();
				ReqData.add(rationalFXResponse);
				Map responseHm = trjsonp.readJSONRequestData(ReqData);	

				success				= (String)responseHm.get("success");
				message				= (String)responseHm.get("message");
				status				= (String)responseHm.get("status");
				errorCode			= (String)responseHm.get("errorCode");
				error				= (String)responseHm.get("error");
				
				ArrayList ReqData1 = new ArrayList();
				ReqData1.add(rationalFXResponse);
				Map res = trjsonp.readJSONRequestData(ReqData1);	
				kycId			= (String)res.get("response");

				ReqData1 = new ArrayList();
				ReqData1.add(kycId);
				Map resFX   	= trjsonp.readJSONRequestData(ReqData1);

				clientRate		= (String)resFX.get("clientRate");
				marketRate		= (String)resFX.get("marketRate");
				
				ArrayList<String> RFXList = new ArrayList<String>();

				RFXList.add(groupId);				//0
				RFXList.add(userId);				//1
				RFXList.add("SYSTEM");				//2
				RFXList.add(requestType);			//3
				RFXList.add(rationalFXResponse);	//4
				RFXList.add(success);				//5
				RFXList.add(message);				//6
				RFXList.add(status);				//7
				RFXList.add(errorCode);				//8
				RFXList.add(error);					//9
				RFXList.add(url);					//10
				
				int RFXListInsertId	= -1; 			
				RFXListInsertId = insertRationalFXData(RFXList);
				
				if(RFXListInsertId  == 1 )
				{
					Logger.log("Data inserted Successfully ", "GetRationalFXGetQuoteDtlsDaemon.java", "GetRationalFXGetQuoteDtlsDaemon", null, Logger.INFO);
					if(status.equals("200"))
					{
						updateGroupCurrencyRate(truncateDecimalValue(clientRate,2));
					}
				}
				else
				{
					Logger.log("Fail to insert Record in txnrationalfxDtls Table ", "GetRationalFXGetQuoteDtlsDaemon.java", "GetRationalFXGetQuoteDtlsDaemon", null, Logger.INFO);
				}		
			}
			else
			{
				Logger.log("No Response received from RationalFX GetQuote API: "+rationalFXResponse, "GetRationalFXGetQuoteDtlsDaemon.java", "GetRationalFXGetQuoteDtlsDaemon.java", null, Logger.INFO);
			}	
		}
		catch (Throwable t) 
		{
			Logger.log("Error in processGetRationalFXGetQuoteDtls Method: ", "GetRationalFXGetQuoteDtlsDaemon.java", "GetRationalFXGetQuoteDtlsDaemon", t, Logger.CRITICAL);
		}
	}

	private String getNextDate(String curDate) throws ParseException {
		final SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
		final Date date = format.parse(curDate);
		final Calendar calendar = Calendar.getInstance();
		calendar.setTime(date);
		calendar.add(Calendar.DAY_OF_YEAR, 1);
		return format.format(calendar.getTime());
	}

	private int insertRationalFXData(ArrayList<String> RFXList) 
	{
		
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer insQry = new StringBuffer();
		int insertResult = -1;
		
		insQry.append(" INSERT INTO txnrationalfxDtls( 	 	");
		insQry.append("		groupId,						");
		insQry.append("		userId,							");
		insQry.append("		loginId,						");
		insQry.append("		requestType,					");
		insQry.append("		response,						");
		insQry.append("		success,						");
		insQry.append("		message,						");
		insQry.append("		status,							");
		insQry.append("		errorCode,						");
		insQry.append("		error,							");
		insQry.append("		createdDate,					");
		insQry.append("		request ) VALUES (					");
		insQry.append("		? , ? , ? , ? , ? , ? , ? , ? , ? , ? , GETDATE(), ?)	 ");

		params.add((String) RFXList.get(0));
		paramTypes.add(0);
		params.add((String) RFXList.get(1));
		paramTypes.add(0);
		params.add((String) RFXList.get(2));
		paramTypes.add(0);
		params.add((String) RFXList.get(3));
		paramTypes.add(0);
		params.add((String) RFXList.get(4));
		paramTypes.add(0);
		params.add((String) RFXList.get(5));
		paramTypes.add(0);
		params.add((String) RFXList.get(6));
		paramTypes.add(0);
		params.add((String) RFXList.get(7));
		paramTypes.add(0);
		params.add((String) RFXList.get(8));
		paramTypes.add(0);
		params.add((String) RFXList.get(9));
		paramTypes.add(0);
		params.add((String) RFXList.get(10));
		paramTypes.add(0);
		try 
		{
			insertResult = repository.executeQuery(insQry, params, paramTypes, (String) RFXList.get(0));
			Logger.log("insertRationalFXData: \ninsQry : " + insQry + " \n params : " + params+"\nResult: "+insertResult, "GetRationalFXGetQuoteDtlsDaemon.java",	"GetRationalFXGetQuoteDtlsDaemon", null, Logger.INFO);
		}
		catch (Throwable t) 
		{
			Logger.log("Error in insertRationalFXData", "GetRationalFXGetQuoteDtlsDaemon.java",
					"GetRationalFXGetQuoteDtlsDaemon", t, Logger.CRITICAL);
			insertResult = -1;
		}
		return insertResult;
	}
	
	private int updateGroupCurrencyRate(String convRate)
	{
		StringBuffer updQry						= new StringBuffer();
		ArrayList<Object> params				= new ArrayList<Object>();
		ArrayList<Integer> paramTypes			= new ArrayList<Integer>();
		int 			updateResult			= -1;
		
		try
		{
			updQry.append(" Update groupCurrencyRate				");
			updQry.append("	Set										");	
			updQry.append("		CONVERSIONRATE	 	=   ?,			"); 
			updQry.append("		updatedBy		 	=   'SYSTEM',	"); 
			updQry.append("		updatedDate	 		=   getDate(),	"); 
			updQry.append("		authorizedBy	 	=   'SYSTEM',	"); 
			updQry.append("		authorizedDate	 	=   getDate()	"); 
			updQry.append(" Where									"); 
			updQry.append(" 	 SENDCOUNTRYCODE	=	'GB'		"); 
			updQry.append(" AND	 SENDCURRENCYCODE	=	'GBP'		"); 
			updQry.append(" AND	 RECVCOUNTRYCODE	=	'IN'		");
			updQry.append(" AND	 RECVCURRENCYCODE	=	'INR'		");
			
			params.add(convRate);
			paramTypes.add(0);				
			updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);
			Logger.log("updateGroupCurrencyRate: \nQuery: "+updQry+"\nParams: "+params+"\nResult: "+updateResult, "GetRationalFXGetQuoteDtlsDaemon.java", "GetRationalFXGetQuoteDtlsDaemon", null, Logger.INFO);
		}
		catch (Throwable t) 
		{	
			Logger.log("Error in insertRationalFXData", "GetRationalFXGetQuoteDtlsDaemon.java", "GetRationalFXGetQuoteDtlsDaemon", t, Logger.CRITICAL);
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
	
	
	public String getRGRationalFXDtls(String rationalFXRequest, String api_key, String requestType, String url, String method)                               
	{
		String res = "";
		
		if(!rationalFXRequest.equals(""))
		{
			try
			{
				res = getRationalFXDetails(rationalFXRequest, url, method, api_key);
			}	
			catch(Throwable t)
			{
				Logger.log("Error in RG getRationalFXDetails : \n"+t, "getRationalFXGetQuoteDtls.jsp", "getRationalFXGetQuoteDtls", t, Logger.CRITICAL);
			}
		}
		return res;
	}

	public String getRationalFXDetails(String rationalFXRequest, String url, String method, String api_key)
	{
		HttpURLConnection connection = null;
		BufferedReader in = null;
		OutputStreamWriter  out1 = null;
		String rationalFXResponse = "";
		try
		{
			TrustManager[] trustAllCerts = new TrustManager[] { new javax.net.ssl.X509ExtendedTrustManager() {
				@Override
				public java.security.cert.X509Certificate[] getAcceptedIssuers() {
					return null;
				}

				@Override
				public void checkClientTrusted(java.security.cert.X509Certificate[] certs, String authType) {
				}

				@Override
				public void checkServerTrusted(java.security.cert.X509Certificate[] certs, String authType) {
				}

				@Override
				public void checkClientTrusted(java.security.cert.X509Certificate[] xcs, String string, Socket socket) throws CertificateException {
				}

				@Override
				public void checkServerTrusted(java.security.cert.X509Certificate[] xcs, String string, Socket socket) throws CertificateException {
				}

				@Override
				public void checkClientTrusted(java.security.cert.X509Certificate[] xcs, String string, SSLEngine ssle) throws CertificateException {
				}

				@Override
				public void checkServerTrusted(java.security.cert.X509Certificate[] xcs, String string, SSLEngine ssle) throws CertificateException {
				}
			} };
			SSLContext sc = SSLContext.getInstance("SSL");

			sc.init(null, trustAllCerts, new java.security.SecureRandom());

			HttpsURLConnection.setDefaultSSLSocketFactory(sc.getSocketFactory());

			// Create all-trusting host name verifier
			HostnameVerifier allHostsValid = new HostnameVerifier() {
				public boolean verify(String hostname, SSLSession session) {
					return true;
				}
			};

			HttpsURLConnection.setDefaultHostnameVerifier(allHostsValid);
			
			connection = getHTTPConnection(url);
			connection.setRequestMethod(method);
			connection.setRequestProperty("Content-Type", "application/json");
			connection.setRequestProperty("api-key", api_key);
			connection.setConnectTimeout(50000);
			connection.setReadTimeout(50000);
			connection.setDoOutput(true);
			connection.setDoInput(true);
			connection.setUseCaches(false);	
			
			if(method.equals("POST"))
			{
				out1 = new OutputStreamWriter(connection.getOutputStream());
				out1.write(rationalFXRequest);
				out1.flush();
			}
			
			if(method.equals("PUT"))
			{
				out1 = new OutputStreamWriter(connection.getOutputStream());
				out1.write(rationalFXRequest);
				out1.flush();
			}
			
			InputStream is = null;

			if(connection.getResponseCode() >= 400) 
			{
				is = connection.getErrorStream();
			}
			else 
			{
				is = connection.getInputStream();
			}
			in = new BufferedReader(new InputStreamReader(is));
			String line = "";
			while((line = in.readLine()) != null)
			{
				rationalFXResponse = rationalFXResponse + line;
			}
		}
		catch (Exception e) 
		{
			rationalFXResponse="";
			Logger.log("Error:2004 while calling RationalFXResponse REST Service : \n"+e, "getRationalFXGetQuoteDtls.jsp", "getRationalFXGetQuoteDtls", e, Logger.CRITICAL);
		}
		finally
		{
			try
			{
				if(in != null)
				{
					in.close();
				}
				if(out1 != null)
				{
					out1.close();
				}
				if(connection != null)
				{
					connection.disconnect();
				}
			}	
			catch(IOException e)
			{
				Logger.log("Error:2005 : \n"+e, "getRationalFXGetQuoteDtls.jsp", "getRationalFXGetQuoteDtls", e, Logger.CRITICAL);
			}
		}
		return rationalFXResponse;
	}

	protected HttpURLConnection getHTTPConnection(String astargetURL) throws IOException
	{		
		HttpURLConnection connection = null;
		URL url = new URL(astargetURL);
		
		String proxyFlag = EnvProperties.getPropertyValue("idfcProxyFlag") == null ? "N" :	EnvProperties.getPropertyValue("idfcProxyFlag");
		
		System.out.println("rfx connection proxy flag rfx doc : "+proxyFlag);
		if(proxyFlag.equalsIgnoreCase("Y"))
		{
			String proxyUrl = EnvProperties.getPropertyValue("idfcProxyUrl") == null ? "" :	EnvProperties.getPropertyValue("idfcProxyUrl");
			String proxyPort = EnvProperties.getPropertyValue("idfcProxyPort") == null ? "" :	EnvProperties.getPropertyValue("idfcProxyPort");
			System.out.println("sofort connection  : "+proxyUrl+"-"+proxyPort);
			Proxy proxy = new Proxy(Proxy.Type.HTTP, new InetSocketAddress(proxyUrl, Integer.parseInt(proxyPort)));
			
			return connection = (HttpURLConnection)url.openConnection(proxy);
		}
		else
		{
			return connection = (HttpURLConnection)url.openConnection();
		}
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
