package com.api.remitGuru.component.domain;
import java.io.BufferedReader;
import java.io.*;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.*;
import java.util.Map;
import java.security.cert.*;
import com.api.remitGuru.component.util.Logger;
import java.net.*;
import javax.net.ssl.*;
import com.api.remitGuru.component.util.EnvProperties;

public class RFXDocumentUploadDaemon {
	static com.api.remitGuru.web.controller.SQLRepositoryController repository = new com.api.remitGuru.web.controller.SQLRepositoryController();

	public void executeRFXDocumentUpload() {
		RFXDocumentUploadDetails("IDFCIN");
	}

	public void RFXDocumentUploadDetails(String groupId) {
		// TODO Auto-generated method stub

		String strGroupId = "IDFCIN";
		String api_key = "";
		api_key=EnvProperties.getPropertyValue("RFXAPIKEYVAL") == null ? "" :	EnvProperties.getPropertyValue("RFXAPIKEYVAL");

		String documentTypeCode = "PASSPORT", category = "A", url = "", msg = "", clientResponseID = "",
				archiveFlag = "N", filePath = "",
				rationalFXResponse = "", rgtn = "", sendLoginId = "", fileNamePP = "", sendUserId = "";
		ArrayList getDetailsClient = new ArrayList();
		try {
			getDetailsClient = getDetailsClient("IDFCIN");
		} catch (Throwable t) {
			Logger.log("Error in Calling isClientRegistered : ", "RFXDocumentUpload.java", "RFXDocumentUpload", t,
					Logger.WARNING);
		}
		if (getDetailsClient != null && getDetailsClient.size() > 0) {
			for (int i = 0; i < getDetailsClient.size(); i++) {
				String[] str = (String[]) getDetailsClient.get(i);

				clientResponseID = str[4] == null ? "" : str[4];
				sendUserId = str[1] == null ? "" : str[1];
				sendLoginId = str[2] == null ? "" : str[2];
				rgtn = "";
				Logger.log("sendLoginId : " + sendLoginId, "RFXDocumentUploadDaemon.java", "RFXDocumentUpload", null, Logger.INFO);
				ArrayList getDocDetails = new ArrayList();
				try {
					getDocDetails = getDocumentDetailsData("IDFCIN", sendLoginId);
				} catch (Throwable t) {
					Logger.log("Error in Calling isClientRegistered : ", "riskDecisionMaker.jsp", "riskDecisionMaker",
							t, Logger.WARNING);
				}
				if (getDocDetails != null && getDocDetails.size() > 0) {
					for (int k = 0; k < getDocDetails.size(); k++) {
						String[] temp = (String[]) getDocDetails.get(k);
						fileNamePP = temp[4] == null ? "" : temp[4];
						if (fileNamePP.indexOf("_PP.") > 0) {
							documentTypeCode = "PASSPORT";
							category = "A";
						} else {
							documentTypeCode = "BANK_STATEMENT_OR_UTILITY_BILL";
							category = "B";
						}

						if (archiveFlag.equals("Y")) {
							filePath = EnvProperties.getValue("KYCDOCPATH") + "riskDocUpload/" + fileNamePP + "";
						} else {
							filePath = EnvProperties.getValue("KYCDOCPATH") + "riskDocUpload/" + fileNamePP + "";
						}
						Logger.log("filePath : " + filePath, "RFXDocumentUploadDaemon.java", "RFXDocumentUpload", null, Logger.INFO);
						url = EnvProperties.getPropertyValue("RFXURLFORCLIENT") == null ? "" :	EnvProperties.getPropertyValue("RFXURLFORCLIENT");
						url = url+"/"+clientResponseID + "/doc";
						try {
							rationalFXResponse = getRGRFXDocumentUploadReq(fileNamePP, url, api_key, documentTypeCode,
									category, filePath,sendUserId); // rationalFX
						} catch (Exception e) {
							Logger.log("Error in getRGRFXDocumentUploadReq : ", "RFXDocumentUploadDaemon.java", "riskDecisionMaker", e,
									Logger.CRITICAL);
						}

						Logger.log("RFXDocumentUpload Document Upload Response : " + rationalFXResponse,
								"riskDecisionMaker.jsp", "riskDecisionMaker", null, Logger.INFO);

						if (rationalFXResponse != null && !rationalFXResponse.equals("")) {
							String documentID = "";

							com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();

							if (rationalFXResponse.contains("documentID")) {
								try {
									ArrayList ReqData = new ArrayList();
									ReqData.add(rationalFXResponse);
									Map responseHm = trjsonp.readJSONRequestData(ReqData);

									documentID = (String) responseHm.get("documentID");

									if (!documentID.equals(""))
										msg = msg + "Document Uploaded Successfully~" + sendLoginId + "|";
									;
									Logger.log(
											"documentID : " + documentID + "\n msg " + msg + "\n loginId "
													+ sendLoginId,
											"RFXDocumentUploadDaemon.java", "RFXDocumentUpload", null, Logger.INFO);
								} catch (Exception e) {
									Logger.log("Error in parsing RFXDocumentUpload Document Upload Response : ",
											"RFXDocumentUploadDaemon.java", "RFXDocumentUpload", e, Logger.CRITICAL);
								}
								if (!documentID.equals("")) {
									int senderRiskUpdate = -1;
									try {
										senderRiskUpdate = senderRiskUpdate("IDFCIN", sendLoginId,fileNamePP);
									} catch (Throwable t) {
										Logger.log(
												" LoginId : " + sendLoginId
														+ "   Error in calling Client insertRationalFXData : ",
												"riskDecisionMaker.jsp", "RFXDocumentUpload", t, Logger.CRITICAL);
									}
									
								} else {
									Logger.log(" error not registerd in RFX LoginId : " + sendLoginId,
											"riskDecisionMaker.jsp", "RFXDocumentUpload", null, Logger.INFO);
								}
							} else if (rationalFXResponse.contains("Error:2002")
									|| rationalFXResponse.contains("Error:2001")) {
								try {
									if (rationalFXResponse.contains("Error:2002"))
										msg = msg + "Error While Calling RationalFXResponse Client REST Service|";
									if (rationalFXResponse.contains("Error:2001"))
										msg = msg + "Error While Reading Command Line Arguments|";
								} catch (Exception e) {
									Logger.log("Error In Document Upload Responce : ", "RFXDocumentUploadDaemon.java",
											"RFXDocumentUpload", e, Logger.CRITICAL);
								}
							} else {
								try {
									msg = msg + rationalFXResponse + "|";
								} catch (Exception e) {
									Logger.log("Error In Document Upload Responce  : ", "RFXDocumentUploadDaemon.java",
											"RFXDocumentUpload", e, Logger.CRITICAL);
								}
							}

							ArrayList RFXList = new ArrayList();

							RFXList.add(strGroupId); // 0
							RFXList.add(sendUserId); // 1
							RFXList.add(sendLoginId); // 2
							RFXList.add("DocUpload"); // 3
							RFXList.add(fileNamePP + " " + clientResponseID); // 4
							RFXList.add(rationalFXResponse); // 5
							RFXList.add(documentID); // 6
							RFXList.add(rgtn); // 7

							int RFXListInsertId = -1;

							try {
								RFXListInsertId = insertRationalFXDataForDoc(RFXList);
							} catch (Throwable t) {
								Logger.log(
										" LoginId : " + sendLoginId
												+ "   Error in calling Client insertRationalFXData : ",
										"RFXDocumentUploadDaemon.java", "RFXDocumentUpload", t, Logger.CRITICAL);
							}

							if (RFXListInsertId != -1) {
								Logger.log(" LoginId : " + sendLoginId + "  Client Record inserted Successfully ",
										"RFXDocumentUploadDaemon.java", "RFXDocumentUpload", null, Logger.INFO);
							} else {
								Logger.log(" LoginId : " + sendLoginId + "  Fail to insert Client Record ",
										"RFXDocumentUploadDaemon.java", "RFXDocumentUpload", null, Logger.INFO);
							}
						} else {
							Logger.log(" LoginId : " + sendLoginId + "     NO Response from RFXDocumentUpload Client API ",
									"RFXDocumentUploadDaemon.java", "RFXDocumentUpload", null, Logger.INFO);
						}
					}
					ArrayList getDocumentUploadDtls = new ArrayList();
					try {
						getDocumentUploadDtls = getDocumentUploadDtls("IDFCIN",sendLoginId);
					} catch (Throwable t) {
						Logger.log("Error in Calling isClientRegistered : ", "RFXDocumentUpload.java", "RFXDocumentUpload", t,
								Logger.WARNING);
					}
					if(getDocumentUploadDtls.size() == 0)
					{
						int RFXSenderFlagUpdate = -1;
						int txnUpdatelagUpdate = -1;
	
						try {
							RFXSenderFlagUpdate = RFXSenderFlagUpdate("IDFCIN", sendLoginId);
							//txnUpdatelagUpdate = txnUpdatelagUpdate("IDFCIN", sendLoginId);
						} catch (Throwable t) {
							Logger.log(
									" LoginId : " + sendLoginId
											+ "   Error in calling Client insertRationalFXData : ",
									"riskDecisionMaker.jsp", "RFXDocumentUpload", t, Logger.CRITICAL);
						}
					}
				}
			}
		}

	}
	public int txnUpdatelagUpdate(String groupId,String loginId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry		        = new StringBuffer();
		int updateResult 				= -1;

		try
		{
			updQry.append(" UPDATE TransactionStatusDetails SET	");
			updQry.append("		statusCode		= '155'				");
			updQry.append("	WHERE 						");
			updQry.append("	rgtn IN (select rgtn from transactions where sendgroupId=? and sendLoginId =?)	");
			updQry.append("	AND	statusCode		= '154'	");
			updQry.append("	AND	recordStatus		= 'A'	");

			params.add(groupId);
			paramTypes.add(0);
			params.add(loginId);
			paramTypes.add(0);

			updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);
			Logger.log(" updQry : " + updQry+"\n params "+params+"\n updateResult "+updateResult,
					"riskDecisionMaker.jsp", "RFXDocumentUpload", null, Logger.INFO);
			
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateUserOTPDetails update", "regAction.jsp", "regAction", t, Logger.CRITICAL);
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
	public int senderRiskUpdate(String groupId,String loginId,String filNamePP)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry		        = new StringBuffer();
		int updateResult 				= -1;

		try
		{
			updQry.append(" UPDATE SenderRiskDocUploadDetails SET	");
			updQry.append("		RFXFlag		= 'S'				");
			updQry.append("	WHERE 						");
			updQry.append("		groupId	= ?				");
			updQry.append("	AND	loginId	= ?				");
			updQry.append("	AND	fileName	= ?				");


			params.add(groupId);
			paramTypes.add(0);
			params.add(loginId);
			paramTypes.add(0);
			params.add(filNamePP);
			paramTypes.add(0);

			updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);
			Logger.log(" updQry : " + updQry+"\n params "+params+"\n updateResult "+updateResult,
					"riskDecisionMaker.jsp", "RFXDocumentUpload", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateUserOTPDetails update", "regAction.jsp", "regAction", t, Logger.CRITICAL);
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
	public int RFXSenderFlagUpdate(String groupId,String loginId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry		        = new StringBuffer();
		int updateResult 				= -1;

		try
		{
			updQry.append(" UPDATE sender SET	");
			updQry.append("		isDocUploadRFX		= 'Y'				");
			updQry.append("	WHERE 						");
			updQry.append("		groupId	= ?				");
			updQry.append("	AND	loginId	= ?				");


			params.add(groupId);
			paramTypes.add(0);
			params.add(loginId);
			paramTypes.add(0);

			updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);
			Logger.log(" updQry : " + updQry+"\n params "+params+"\n updateResult "+updateResult,
					"riskDecisionMaker.jsp", "RFXDocumentUpload", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateUserOTPDetails update", "regAction.jsp", "regAction", t, Logger.CRITICAL);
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
	private String convertStreamToString(InputStream is)
	{
		BufferedReader reader = new BufferedReader(new InputStreamReader(is));
		StringBuilder sb = new StringBuilder();

		String line = null;
		try 
		{
			while ((line = reader.readLine()) != null) 
			{
				sb.append(line);
			}
		}
		catch (IOException e)
		{
			Logger.log("Error 101 : " + e, "RFXDocumentUpload.java", "RFXDocumentUpload", e, Logger.CRITICAL);
		}
		finally
		{
			try
			{
				is.close();
			}
			catch (IOException e)
			{
				Logger.log("Error 102 : " + e, "RFXDocumentUpload.java", "RFXDocumentUpload", e, Logger.CRITICAL);
			}
		}
		return sb.toString();
	}
	
	public String randomDigit(int len)
	{
		String ranNum 	= "0123456789";
		
		java.util.Random random = new java.util.Random();
		
		StringBuilder finalRanString=new StringBuilder(len);
		
		for(int i=0; i<len; i++)
		{
			finalRanString.append( ranNum.charAt( random.nextInt(ranNum.length()) ) );
		}
		return finalRanString.toString();
	}
	
	public String getRGRFXDocumentUploadReq(String fileName, String url, String api_key, String documentTypeCode, String category, String filePath,String userId)
	{
		try
		{
			if(documentTypeCode == null)
				documentTypeCode = "PASSPORT";
			
			if(category == null)
				category = "A";
		}
		catch (Exception e) 
		{
			Logger.log("Error:20009 while reading command line arguments : \n"+e, "RFXDocumentUpload.java", "RFXDocumentUpload", e, Logger.CRITICAL);
		}		
		
		
	    String number = randomDigit(4);
	    String agentReference	=	number.concat(userId);
	   // agentReference = agentReference.substring(4);
	
		Map<String, String> params = new HashMap<String, String>(2);
		params.put("fileName", fileName);
		params.put("documentTypeCode", documentTypeCode);
		params.put("category", category);
		params.put("agentReference", agentReference);
		
		String result = "", fileMimeType = "image/jpeg", filefield = "file";
			
		try
		{
			result = multipartRequest(url, params, filePath, filefield, fileMimeType, api_key);
		}
		catch(Exception e)
		{
			Logger.log("Error:2002 While RFX Doc Upload (multipartRequest) : " + e, "RFXDocumentUpload.java", "RFXDocumentUpload", e, Logger.CRITICAL);
		}

		 return result;
	}

	public String multipartRequest(String urlTo, Map<String, String> parmas, String filepath, String filefield, String fileMimeType, String api_key) throws Exception
	{
		HttpURLConnection connection = null;
		DataOutputStream outputStream = null;
		InputStream inputStream = null;

		String twoHyphens = "--";
		String boundary = "*****" + Long.toString(System.currentTimeMillis()) + "*****";
		String lineEnd = "\r\n";

		String result = "";

		int bytesRead, bytesAvailable, bufferSize;
		byte[] buffer;
		int maxBufferSize = 1 * 1024 * 1024;

		String[] q = filepath.split("/");
		int idx = q.length - 1;

		try
		{
			File file = new File(filepath);
			FileInputStream fileInputStream = new FileInputStream(file);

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

			connection = getHTTPConnection(urlTo);

			connection.setDoInput(true);
			connection.setDoOutput(true);
			connection.setUseCaches(false);

			connection.setRequestMethod("POST");
			connection.setRequestProperty("Connection", "Keep-Alive");
			connection.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + boundary);

			connection.setRequestProperty("api-key", api_key);
			connection.setRequestProperty("test-auth", "true");

			outputStream = new DataOutputStream(connection.getOutputStream());
			outputStream.writeBytes(twoHyphens + boundary + lineEnd);
			outputStream.writeBytes("Content-Disposition: form-data; name=\"" + filefield + "\"; filename=\"" + q[idx] + "\"" + lineEnd);
			outputStream.writeBytes("Content-Type: " + fileMimeType + lineEnd);
			outputStream.writeBytes("Content-Transfer-Encoding: binary" + lineEnd);

			outputStream.writeBytes(lineEnd);

			bytesAvailable = fileInputStream.available();
			bufferSize = Math.min(bytesAvailable, maxBufferSize);
			buffer = new byte[bufferSize];

			bytesRead = fileInputStream.read(buffer, 0, bufferSize);
			while (bytesRead > 0)
			{
				outputStream.write(buffer, 0, bufferSize);
				bytesAvailable = fileInputStream.available();
				bufferSize = Math.min(bytesAvailable, maxBufferSize);
				bytesRead = fileInputStream.read(buffer, 0, bufferSize);
			}

			outputStream.writeBytes(lineEnd);

			// Upload POST Data
			Iterator<String> keys = parmas.keySet().iterator();
			while (keys.hasNext())
			{
				String key = keys.next();
				String value = parmas.get(key);

				outputStream.writeBytes(twoHyphens + boundary + lineEnd);
				outputStream.writeBytes("Content-Disposition: form-data; name=\"" + key + "\"" + lineEnd);
				outputStream.writeBytes("Content-Type: text/plain" + lineEnd);
				outputStream.writeBytes(lineEnd);
				outputStream.writeBytes(value);
				outputStream.writeBytes(lineEnd);
			}

			outputStream.writeBytes(twoHyphens + boundary + twoHyphens + lineEnd);


			if (200 != connection.getResponseCode()) 
			{
				throw new Exception("Failed to upload code:" + connection.getResponseCode() + " " + connection.getResponseMessage());
			}

			inputStream = connection.getInputStream();

			result = this.convertStreamToString(inputStream);

			fileInputStream.close();
			inputStream.close();
			outputStream.flush();
			outputStream.close();

			return result;
		} 
		catch (Exception e) 
		{
			Logger.log("Error : " + e, "RFXDocumentUpload.java", "RFXDocumentUpload", e, Logger.CRITICAL);
			throw new Exception(e);
		}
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
	public int insertRationalFXDataForDoc(ArrayList RFXList)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;

		try
		{
			insQry.append(" INSERT INTO TxnRationalFxDtls( 	 	");
			insQry.append("		groupId,						");
			insQry.append("		userId,							");
			insQry.append("		loginId,						");
			insQry.append("		requestType,					");
			insQry.append("		request,						");
			insQry.append("		response,						");
			insQry.append("		responseID,						");
			insQry.append("		rgtn,							");
			insQry.append("		createdDate ) VALUES (			");
			insQry.append("		? , ? , ? , ? , ? , ? , ? , ? , GETDATE())	");

			params.add((String)RFXList.get(0));
			paramTypes.add(0);
			params.add((String)RFXList.get(1));
			paramTypes.add(0);
			params.add((String)RFXList.get(2));
			paramTypes.add(0);
			params.add((String)RFXList.get(3));
			paramTypes.add(0);
			params.add((String)RFXList.get(4));
			paramTypes.add(0);
			params.add((String)RFXList.get(5));
			paramTypes.add(0);
			params.add((String)RFXList.get(6));
			paramTypes.add(0);
			params.add((String)RFXList.get(7));
			paramTypes.add(0);
			
			try 
			{
				insertResult = repository.executeQuery(insQry, params, paramTypes, (String)RFXList.get(0));
				Logger.log(" Request Type : "+insertResult+"\n insQry : "+insQry + " \n params : " +params , "RFXDocumentUploadDaemon.java", "RFXDocumentUpload", null, Logger.INFO);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in insertRationalFXData", "RFXDocumentUploadDaemon.java", "RFXDocumentUpload", t, Logger.CRITICAL);
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertRationalFXData", "RFXDocumentUploadDaemon.java", "RFXDocumentUpload", t, Logger.CRITICAL);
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
	public ArrayList getDetailsClient(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList 	 result             = new ArrayList();

		query.append("SELECT 									");
		query.append("		a.groupId,	   			            ");
		query.append("		a.userId,				            ");
		query.append("		a.loginId,				            ");
		query.append("		a.requestType,	   		            ");
		query.append("		a.responseID,			            ");
		query.append("		a.success,				            ");
		query.append("		a.message							");
		query.append("	FROM 						            ");
		query.append("		TxnRationalFxDtls a			        ");
		query.append("	WHERE 						            ");
		query.append("		a.groupId 	  = 'IDFCIN'	        ");
		query.append("		AND a.success 	  = 'true'		    ");
		query.append("		AND a.requestType = 'ClientKYC'     ");
		query.append("		AND a.loginId IN (		            ");
		query.append("		SELECT 							    ");
		query.append("			s.loginId					    ");
		query.append("		FROM 							    ");
		query.append("			SenderRiskDocUploadDetails s	");		
		query.append("		WHERE 								");
		query.append("			s.RFXFlag='U' and s.Country='GB')");
		

		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			Logger.log("query : "+query + " \n params : " +params+ " \n result : " +result.size() , "RFXDocumentUploadDaemon.java", "RFXDocumentUpload", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getClientId : ", "RFXDocumentUploadDaemon.java", "RFXDocumentUpload", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query 	   = null;
		}

		return result;
	}
	public ArrayList getDocumentUploadDtls(String groupId,String sendLoginId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList 	 result             = new ArrayList();

		query.append("		SELECT 							    ");
		query.append("			s.loginId					    ");
		query.append("		FROM 							    ");
		query.append("			SenderRiskDocUploadDetails s	");		
		query.append("		WHERE 								");
		query.append("			s.RFXFlag='U' and s.Country='GB' and s.loginId= ? and s.groupId= 'IDFCIN'");
		
		params.add(sendLoginId);
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			Logger.log("query : "+query + " \n params : " +params+ " \n result : " +result.size() , "RFXDocumentUploadDaemon.java", "RFXDocumentUpload", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getClientId : ", "RFXDocumentUploadDaemon.java", "RFXDocumentUpload", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query 	   = null;
		}

		return result;
	}
	public ArrayList getDocumentDetailsData(String groupId,String sendLoginId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList 	 result             = new ArrayList();

		query.append(" SELECT 								");
		query.append("		a.groupId,	   					");//0
		query.append("		a.userId,						");//1
		query.append("		a.loginId,						");//2
		query.append("		a.docType,	   				");//3
		query.append("		a.fileName,					");//4
		query.append("		a.archiveFlag						");//5
		query.append("	FROM 								");
		query.append("		SenderRiskDocUploadDetails a				");
		query.append("	WHERE 								");
		query.append("	    a.groupId 	  = ?				");
		query.append("	AND a.loginId 	  = ?				");
		query.append("	AND a.RFXFlag 	  = 'U'				");

		
		params.add(groupId);
		paramTypes.add(0);
		params.add(sendLoginId);
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			Logger.log("query : "+query + " \n params : " +params+ " \n result : " +result.size() , "RFXDocumentUploadDaemon.java", "RFXDocumentUpload", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getClientId : ", "RFXDocumentUploadDaemon.java", "RFXDocumentUpload", t, Logger.CRITICAL);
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
