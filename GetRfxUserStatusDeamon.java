package com.api.remitGuru.component.domain;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.Socket;
import java.net.URL;
import java.security.cert.CertificateException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Map;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLEngine;
import javax.net.ssl.SSLSession;
import javax.net.ssl.TrustManager;

import org.json.JSONArray;
import org.json.JSONObject;

import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;

public class GetRfxUserStatusDeamon
{
	com.api.remitGuru.web.controller.SQLRepositoryController repository = new com.api.remitGuru.web.controller.SQLRepositoryController();

	public int updateUserApproval(String groupId,String loginId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		
		try
		{
			updQry.append(" UPDATE SENDER SET					");
			updQry.append("		isUserRFXApproved = 'Y',		");
			updQry.append("		updatedBy		  = ?,			");
			updQry.append("		updatedDate 	  = GETDATE()	");
			updQry.append("	WHERE								");
			updQry.append("		groupId		= ?					");
			updQry.append("	AND	loginId		= ?					");

			params.add(loginId);
			paramTypes.add(0);
			params.add(groupId);
			paramTypes.add(0);
			params.add(loginId);
			paramTypes.add(0);
				
			updateResult = repository.executeQuery(updQry, params, paramTypes,groupId);
			
			Logger.log("updateUserApproval QUERY updQry : "+updQry + " \n params : " +params + "\n updateResult : " + updateResult , "getRfxUserStatusDeamon.jsp", "getRfxUserStatusDeamon", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateUserApproval QUERY :  ", "getRfxUserStatusDeamon.jsp", "getRfxUserStatusDeamon", t, Logger.CRITICAL);
			updateResult = -1;
		}
		finally
		{
			updQry 		= null;
			params 		= null;
			paramTypes 	= null;
		}
		return updateResult;
	}

	public int statusUpdate(String groupId,String loginId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry		        = new StringBuffer();
		int updateResult 				= -1;

		try
		{
			updQry.append(" UPDATE TransactionStatusDetails SET		");
			updQry.append("		statusCode		= '155'				");
			updQry.append("	WHERE 									");
			updQry.append("	rgtn IN (select rgtn from transactions where sendgroupId=? and sendLoginId =?)	");
			updQry.append("	AND	statusCode		= '154'				");
			updQry.append("	AND	recordStatus	= 'A'				");

			params.add(groupId);
			paramTypes.add(0);
			params.add(loginId);
			paramTypes.add(0);

			updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);
			Logger.log(" updQry : " + updQry+"\n params "+params+"\n updateResult "+updateResult,"getRfxUserStatusDeamon.jsp", "getRfxUserStatusDeamon", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateUserOTPDetails update", "getRfxUserStatusDeamon.jsp", "getRfxUserStatusDeamon", t, Logger.CRITICAL);
			updateResult = -1;
		}
		finally
		{
			updQry	   = null;
			params     = null;
			paramTypes = null;
		}
		return updateResult;
	}

	public String getRGRationalFXDtls(String rationalFXRequest, String api_key, String requestType, String url, String method,String groupId)                               
	{
		String res = "";
		
		if(!rationalFXRequest.equals(""))
		{
			try
			{
				res = getRationalFXDetails(rationalFXRequest, url, method, api_key,groupId);
			}	
			catch(Throwable t)
			{
				Logger.log("Error in RG getRationalFXDetails : \n"+t, "getRfxUserStatusDeamon.jsp", "getRfxUserStatusDeamon", t, Logger.CRITICAL);
			}
		}
		return res;
	}

	public String getRationalFXDetails(String rationalFXRequest, String url, String method, String api_key,String groupId)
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
			//System.out.println("Error:2002 while calling RationalFXResponse REST Service : \n"+e);
			Logger.log("Error:2004 while calling RationalFXResponse REST Service : \n"+e, "getRfxUserStatusDeamon.jsp", "getRfxUserStatusDeamon", e, Logger.CRITICAL);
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
				//System.out.println("Exception : "+e);
				Logger.log("Error:2005 : \n"+e, "getRfxUserStatusDeamon.jsp", "getRfxUserStatusDeamon", e, Logger.CRITICAL);
			}
		}
		return rationalFXResponse;
	}

	protected HttpURLConnection getHTTPConnection(String astargetURL) throws IOException
	{
		HttpURLConnection connection = null;
		URL url = new URL(astargetURL);
		
		String proxyFlag = EnvProperties.getPropertyValue("idfcProxyFlag") == null ? "N" :	EnvProperties.getPropertyValue("idfcProxyFlag");	
		Logger.log("rfx connection proxy flag compliance : "+proxyFlag, "getRfxUserStatusDeamon.jsp", "getRfxUserStatusDeamon", null, Logger.INFO);
		
		if(proxyFlag.equalsIgnoreCase("Y"))
		{
			String proxyUrl = EnvProperties.getPropertyValue("idfcProxyUrl") == null ? "" :	EnvProperties.getPropertyValue("idfcProxyUrl");
			String proxyPort = EnvProperties.getPropertyValue("idfcProxyPort") == null ? "" :	EnvProperties.getPropertyValue("idfcProxyPort");
			System.out.println("sofort connection  : "+proxyUrl+"-"+proxyPort);
			Proxy proxy = new Proxy(Proxy.Type.HTTP, new InetSocketAddress(proxyUrl, Integer.parseInt(proxyPort)));
			
			return connection = (HttpURLConnection) url.openConnection(proxy);
		}
		else
		{
			return connection = (HttpURLConnection) url.openConnection();
		}
	}

	public String[] getNames(JSONObject jo)
	{
		int length = jo.length();
		if(length == 0){
		  return null;
		}
		Iterator i = jo.keys();
		String[] names = new String[length];
		int j = 0;
		while(i.hasNext()){
		  names[j] = ((String)i.next());
		  j++;
		}
		return names;
	}

	public ArrayList getRFXDealResponseId(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append(" SELECT top 10					");
		query.append("		b.responseID,				");
		query.append("		b.loginId					");
		query.append("	FROM 							");
		query.append("		TxnRationalFxDtls b,		");
		query.append("		sender a					");
		query.append("	WHERE 							");
		query.append("	    b.groupId = ?				");
		query.append("	AND b.success 	 = 'true'		");
		query.append("	AND b.requestType = 'Client'	");
		query.append("	AND a.loginId = b.loginId		");
		query.append("	AND (a.isUserRFXApproved is NULL OR a.isUserRFXApproved != 'Y')	");
		query.append("	order by b.createdDate desc		");
		
		params.add(groupId);
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			Logger.log(" getClientId result : " + result.size(), "getRfxUserStatusDeamon.jsp", "getRfxUserStatusDeamon", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getClientId : ", "getRfxUserStatusDeamon.jsp", "getRfxUserStatusDeamon", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query 	   = null;
		}
		
		return result;
	}

	public int updateNoficationStatus(ArrayList personalDetails)
	{    
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		
		try
		{
			updQry.append(" UPDATE TxnRationalFXDtls SET	");
			updQry.append("		notificationUser = ?,		");
			updQry.append("		userUpdatedDate = GETDATE(),");
			updQry.append("		updatedBy = 'SYSTEM_DAEMON',");
			updQry.append("		updatedDate	 = GETDATE()	");
			updQry.append("	WHERE							");
			updQry.append("		groupId		= ?				");
			updQry.append("	AND	requestType	= 'Client'		");
			updQry.append("	AND	success		= 'true'		");
			updQry.append("	AND	responseID	= ?				");

			params.add((String)personalDetails.get(2));
			paramTypes.add(0);
			params.add((String)personalDetails.get(0));
			paramTypes.add(0);
			params.add((String)personalDetails.get(1));
			paramTypes.add(0);
			
			updateResult = repository.executeQuery(updQry, params, paramTypes,(String)personalDetails.get(0));
			Logger.log(" updateNoficationStatus params : " + params + "\n updateResult : " + updateResult, "getRfxUserStatusDeamon.jsp", "getRfxUserStatusDeamon", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateNoficationStatus","getRfxUserStatusDeamon.jsp", "getRfxUserStatusDeamon", t, Logger.CRITICAL);
			updateResult = -1;
		}
		finally
		{
			updQry		= null;
			params 		= null;
			paramTypes 	= null;
		}
		return updateResult;
	}
	
	public void executeRfxStatusDaemon()
	{

		String clientUrl = EnvProperties.getPropertyValue("RFXURLFORCLIENT") == null ? "" :	EnvProperties.getPropertyValue("RFXURLFORCLIENT");
		String api_key = EnvProperties.getPropertyValue("RFXAPIKEYVAL") == null ? "" :	EnvProperties.getPropertyValue("RFXAPIKEYVAL");

		ArrayList txnClientResult = new ArrayList();
		String str[] = null;

		String resUserId = "", resLoginId = "", resResponseID = "", requestType = "GetClient", rationalFXResponse = "", showResponse = "", selectedGroupId = "IDFCIN", method = "GET";

		try
		{
			txnClientResult = getRFXDealResponseId(selectedGroupId);  
		}
		catch(Throwable t)
		{
			Logger.log("Error in getClientId : ", "getRfxUserStatusDeamon.jsp", "getRfxUserStatusDeamon", t, Logger.WARNING);
		}

		if(txnClientResult != null  && txnClientResult.size() > 0 )
		{
			//for(int i=0 ; i < txnClientResult.size(); i++)
			for(int i=0 ; i < txnClientResult.size(); i++)
			{
				str = (String[])txnClientResult.get(i);

				resResponseID = str[0] == null ? "" : str[0];
				resLoginId = str[1] == null ? "" : str[1];

				String rationalFXRequest = resResponseID;

				if(rationalFXRequest != null && !rationalFXRequest.equals(""))
				{

					String url = clientUrl+"/"+rationalFXRequest;

					try
					{
						rationalFXResponse = getRGRationalFXDtls(rationalFXRequest, api_key, requestType, url, method, selectedGroupId);
					}
					catch(Exception e)
					{
						Logger.log("Error in getRGRationalFXDtls : ", "getRfxUserStatusDeamon.jsp", "getRfxUserStatusDeamon", e, Logger.CRITICAL);
					}
					
					//Logger.log(" resResponseID : " + resResponseID +"\n\n RationalFX Get Deal Response : " + rationalFXResponse, "getRfxUserStatusDeamon.jsp", "getRfxUserStatusDeamon", null, Logger.INFO);

					if(rationalFXResponse != null && !rationalFXResponse.equals(""))
					{
						String success = "", message = "", status = "", errorCode = "", error = "", requestStatus = "", responseStatus = "", dateCreated = "", agentReference = "", affiliateCode = "", affiliateSubCode = "", agent = "", brand = "", isCompany = "", isSoleTrader = "", registeredOnline = "", firstDealID = "", lastDealID = "", risk = "", isVerified = "", termsAndConditions = "", occupation = "", migration = "", evResult = "", tranferDisabled = "", onlyOffline = "", houseAccount = "", clientContacts = "", clientContactsId = "", email = "", firstName = "", middleName = "", lastName = "", dateOfBirth = "", gender = "", homePhone = "", workPhone = "", mobilePhone = "", title1 = "", nationality = "", isMainContact = "", currentAddressID = "", addressesId = "", street = "", premise = "", postCode = "", city = "", region = "", country = "", isCurrent = "", responseID = "", recipientsData = "", kycId = "", language = "";
						
						com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();

						try 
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
							Map res 		= trjsonp.readJSONRequestData(ReqData1);	
							kycId			= (String)res.get("response");
						
							ReqData1 = new ArrayList();
							ReqData1.add(kycId);
							Map resFX   	= trjsonp.readJSONRequestData(ReqData1);
							
							responseID			= (String)resFX.get("id");
							dateCreated			= (String)resFX.get("dateCreated");
							agentReference		= (String)resFX.get("agentReference");
							requestStatus		= (String)resFX.get("status");
							affiliateCode		= (String)resFX.get("affiliateCode");
							affiliateSubCode	= (String)resFX.get("affiliateSubCode");
							language			= (String)resFX.get("language");
							agent				= (String)resFX.get("agent");
							brand				= (String)resFX.get("brand");
							isCompany			= (String)resFX.get("isCompany");
							isSoleTrader		= (String)resFX.get("isSoleTrader");
							registeredOnline	= (String)resFX.get("registeredOnline");
							firstDealID			= (String)resFX.get("firstDealID");
							lastDealID			= (String)resFX.get("lastDealID");
							risk				= (String)resFX.get("risk");
							termsAndConditions	= (String)resFX.get("termsAndConditions");
							occupation			= (String)resFX.get("occupation");
							migration			= (String)resFX.get("migration");
							evResult			= (String)resFX.get("evResult");
							tranferDisabled		= (String)resFX.get("tranferDisabled");
							onlyOffline			= (String)resFX.get("onlyOffline");
							houseAccount		= (String)resFX.get("houseAccount");
							isVerified			= (String)resFX.get("isVerified");
							
							ArrayList ReqData2 = new ArrayList();
							ReqData2.add(kycId);
							Map res1 = trjsonp.readJSONRequestData(ReqData2);	
							recipientsData	= (String)res1.get("clientContacts");
							
							JSONArray jsonArray;
							jsonArray = new JSONArray(recipientsData);
							JSONObject jsonObject = jsonArray.getJSONObject(0);
							String S = jsonObject.toString();

							ReqData2 = new ArrayList();
							ReqData2.add(S);
							Map resFX1   	= trjsonp.readJSONRequestData(ReqData2);
							
							clientContactsId	= (String)resFX1.get("id");
							email				= (String)resFX1.get("email");
							firstName			= (String)resFX1.get("firstName");
							middleName			= (String)resFX1.get("middleName");
							lastName			= (String)resFX1.get("lastName");
							dateOfBirth			= (String)resFX1.get("dateOfBirth");
							gender				= (String)resFX1.get("gender");
							homePhone			= (String)resFX1.get("homePhone");
							workPhone			= (String)resFX1.get("workPhone");
							mobilePhone			= (String)resFX1.get("mobilePhone");
							title1				= (String)resFX1.get("title");
							nationality			= (String)resFX1.get("nationality");
							isMainContact		= (String)resFX1.get("isMainContact");
							currentAddressID	= (String)resFX1.get("currentAddressID");
							
							ArrayList ReqData4 = new ArrayList();
							ReqData4.add(S);
							Map res2 = trjsonp.readJSONRequestData(ReqData4);	
							String fields	= (String)res2.get("addresses");
							
							fields = fields.replaceAll("\\[","");
							fields = fields.replaceAll("]","");
							
							ArrayList ReqData5 = new ArrayList();
							ReqData5.add(fields);
							Map resFX2   	= trjsonp.readJSONRequestData(ReqData5);

							addressesId		= (String)resFX2.get("id");
							street			= (String)resFX2.get("street");
							premise			= (String)resFX2.get("premise");
							city			= (String)resFX2.get("city");
							region			= (String)resFX2.get("region");
							country			= (String)resFX2.get("country");
							isCurrent		= (String)resFX2.get("isCurrent");
							
							//Logger.log(" success :" + success +"\n message : " + message + "\n requestStatus : "+requestStatus  +"\n status : "+status + "\n errorCode : " + errorCode+ "\n error : "+error + "\n responseStatus :" + responseStatus +"\n agent : "+agent + "\n brand : " + brand+ "\n isCompany : "+isCompany + "\n agentReference : " + agentReference+ "\n affiliateCode : "+affiliateCode + "\n affiliateSubCode : " + affiliateSubCode+ "\n isSoleTrader : " + isSoleTrader+ "\n registeredOnline : " + registeredOnline + "\n firstDealID : " + firstDealID + "\n lastDealID : " + lastDealID + "\n risk : " + risk + "\n isVerified : " + isVerified + "\n termsAndConditions : " + termsAndConditions + "\n occupation : " + occupation + "\n migration : "+migration + "\n evResult : " + evResult + "\n tranferDisabled : "+tranferDisabled + "\n onlyOffline : " + onlyOffline+ "\n houseAccount : " + houseAccount+ "\n clientContacts : "+clientContacts + "\n clientContactsId : " + clientContactsId+ "\n email : " + email + "\n firstName : " + firstName + "\n middleName : " + middleName + "\n lastName : " + lastName + "\n dateOfBirth : " + dateOfBirth + "\n gender : " + gender + "\n homePhone : " + homePhone + "\n workPhone : " + workPhone + "\n mobilePhone : " + mobilePhone + "\n title : " + title1 + "\n nationality : " + nationality + "\n isMainContact : " + isMainContact + "\n currentAddressID : " + currentAddressID + "\n addressesId : " + addressesId + "\n street : " + street+ "\n premise : "+premise + "\n postCode : " + postCode + "\n city : " + city + "\n region : " + region+ "\n country : " + country + "\n isCurrent : " + isCurrent, "getRfxUserStatusDeamon.jsp", "getRfxUserStatusDeamon", null, Logger.INFO);
						}	
						catch(Exception e)
						{
							Logger.log("Error in parsing RationalFX Get Deal Response : ", "getRfxUserStatusDeamon.jsp", "getRfxUserStatusDeamon", e, Logger.CRITICAL);
						}
						
						if(evResult == null)
							evResult = "";
						
						Logger.log("\n success : " + success + "\n evResult : " + evResult + "\n isVerified : " + isVerified + "\n requestStatus : " + requestStatus + "\n agentReference : " + agentReference + "\n resResponseID : " + resResponseID, "getRfxUserStatusDeamon.jsp", "getRfxUserStatusDeamon", null, Logger.INFO);
						
						// Update evResult
						if(!"".equalsIgnoreCase(requestStatus))
						{
							ArrayList statusDetails = new ArrayList();
					
							statusDetails.add("IDFCIN");		//0
							statusDetails.add(resResponseID);	//1
							statusDetails.add(requestStatus);	//2
							
							int statusDtlsResult = 1;
						
							try
							{
								statusDtlsResult = updateNoficationStatus(statusDetails);
							}
							catch(Throwable t)
							{
								statusDtlsResult = -1;
								Logger.log("Error while updateNoficationStatus : ", "getRfxUserStatusDeamon.jsp", "getRfxUserStatusDeamon", t, Logger.CRITICAL);
							}

							if(statusDtlsResult != -1 )
							{
								//Logger.log("\n evResult Record Updated Successfully ", "getRfxUserStatusDeamon.jsp", "getRfxUserStatusDeamon", null, Logger.INFO);
							}
							else
							{
								Logger.log("\n evResult Fail to Update Record","getRfxUserStatusDeamon.jsp","getRfxUserStatusDeamon", null, Logger.INFO);
							}
							
							if(requestStatus.equalsIgnoreCase("VERIFIED") || requestStatus.equalsIgnoreCase("ACTIVE") || requestStatus.equalsIgnoreCase("PASS") || requestStatus.equalsIgnoreCase("REFER"))
							{
								int approvalResult = -1;
								try 
								{
									approvalResult = updateUserApproval(selectedGroupId,resLoginId);	
									Logger.log(" approvalResult : "+approvalResult, "getRfxUserStatusDeamon.jsp", "getRfxUserStatusDeamon", null, Logger.INFO);
									
									if(approvalResult !=-1)
									{
										int result	=	statusUpdate(selectedGroupId,resLoginId);
										Logger.log(" statusUpdate() result : "+result, "getRfxUserStatusDeamon.jsp", "getRfxUserStatusDeamon", null, Logger.INFO);
									}
								}
								catch(Throwable t)
								{
									approvalResult = -1;
									Logger.log(" Error in calling approvalResult() : ", "getRfxUserStatusDeamon.jsp", "getRfxUserStatusDeamon", t, Logger.CRITICAL);
								}
							}
						}
						else
						{
							Logger.log("\n In Else evResult : " + evResult, "getRfxUserStatusDeamon.jsp", "getRfxUserStatusDeamon", null, Logger.INFO);
						}
					}
					else
					{
						Logger.log("NO Response from RationalFX Get Client API rationalFXResponse : " + rationalFXResponse, "getRfxUserStatusDeamon.jsp", "getRfxUserStatusDeamon", null, Logger.INFO);
						//out.println("No Response from RationalFX Get Client API rationalFXResponse : " + rationalFXResponse);
					}
				}
				else
				{
					Logger.log("Request is blank for RationalFX Get Client API resLoginId : " + resLoginId, "getRfxUserStatusDeamon.jsp", "getRfxUserStatusDeamon", null, Logger.INFO);
				}
			}
		}
		else
		{
			Logger.log(" No Data Found ", "getRfxUserStatusDeamon.jsp", "getRfxUserStatusDeamon", null, Logger.INFO);
			//out.println("No Data Found Fot RationalFX Get Client API");
		}
	}
}