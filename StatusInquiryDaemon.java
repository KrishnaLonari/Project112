package com.api.remitGuru.component.domain;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

import org.json.JSONObject;

import com.api.remitGuru.component.util.EncryptionDecryption;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;
import com.avenue.Controllers.LastMileH2HAPI;
import com.avenue.Entity.StatusInquiryBulkTxnDto;
import com.avenue.Entity.StatusInquiryResponseDetails;
import com.avenue.Entity.StatusInquiryResponseEntity;

public class StatusInquiryDaemon {

	com.api.remitGuru.web.controller.SQLRepositoryController repository = new com.api.remitGuru.web.controller.SQLRepositoryController();
	String statusInquiryURL = EnvProperties.getPropertyValue("statusInquiryURL") == null ? "" :	EnvProperties.getPropertyValue("statusInquiryURL");
	String rationalFXCreateDealURL = EnvProperties.getPropertyValue("rationalFXCreateDealURL") == null ? "" :	EnvProperties.getPropertyValue("rationalFXCreateDealURL");
	String rationalFXCreateDealApiKey = EnvProperties.getPropertyValue("rationalFXCreateDealApiKey") == null ? "" :	EnvProperties.getPropertyValue("rationalFXCreateDealApiKey");
	String statusInquiryNoOfDays = EnvProperties.getPropertyValue("statusInquiryNoOfDays") == null ? "" :	EnvProperties.getPropertyValue("statusInquiryNoOfDays");

	public void executeStatusInquiryDaemon() {
		Logger.log("StatusInquiryDaemon started at " + (new Date()), "StatusInquiryDaemon.java", "StatusInquiryDaemon", null, Logger.INFO);
		processStatusInquiryAPI();
		Logger.log("StatusInquiryDaemon stopped at " + (new Date()), "StatusInquiryDaemon.java", "StatusInquiryDaemon", null, Logger.INFO);
	}

	public void processStatusInquiryAPI() 
	{
		LastMileH2HAPI lastMileH2HApi = new LastMileH2HAPI();
		String rgtn="",txnRef="",comma=" , ",statusInquiryRequest="",statusInquiryResponse="",loginId="",groupId="",
				userId="",type="statusInquiryApi";
		ArrayList<StatusInquiryBulkTxnDto> statusInquiryBulkTxnDto;
		List<StatusInquiryResponseDetails> bulkResponseData;
		StatusInquiryResponseEntity resEnt;
		StatusInquiryResponseDetails resDetails;
		ArrayList<ArrayList<String>> responseDataAL = new ArrayList<ArrayList<String>>();
		try
		{
			ArrayList getTxns156 = getTxns156();
			if(getTxns156 != null && getTxns156.size() > 0)
			{	

				String  reqDateTm="", corporateRefNo="", orgnlMsgId="", iLRefNo="", transactionDate="", paymentType="", 
						reservedFieldD1="",	reservedFieldD2="", reservedFieldD3="", reservedFieldD4="", reservedFieldD5="";
				

				for (int q = 0; q < getTxns156.size(); q++)
				{
					statusInquiryBulkTxnDto 		= new ArrayList<StatusInquiryBulkTxnDto>();
					rgtn=""; txnRef=""; comma="";
					String[] temp = (String[]) getTxns156.get(q);
					/*if(getTxns156.size() == 1)
						comma="";  */
					SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ssaa");
					rgtn			= rgtn+(temp[0] == null ? "" : temp[0])+comma;
					txnRef			= txnRef+(temp[20] == null ? "" : temp[20])+comma;
					corporateRefNo 	= temp[20] == null ? "" : temp[20];
					orgnlMsgId		= temp[25] == null ? "" : temp[25];
					loginId			= temp[22] == null ? "" : temp[22];
					groupId			= temp[23] == null ? "" : temp[23];
					userId          = temp[24] == null ? "" : temp[24];
					StatusInquiryBulkTxnDto StatusInquiryTxnDto=new StatusInquiryBulkTxnDto(
							reqDateTm,corporateRefNo,orgnlMsgId,iLRefNo,transactionDate,paymentType,
							reservedFieldD1,reservedFieldD2,reservedFieldD3,reservedFieldD4,reservedFieldD5);
					statusInquiryBulkTxnDto.add(StatusInquiryTxnDto);

					statusInquiryRequest = lastMileH2HApi.getStatusInquiryRequest(statusInquiryBulkTxnDto);
					Logger.log("statusInquiryRequest: "+statusInquiryRequest, "StatusInquiryDaemon.java", "StatusInquiryDaemon", null, Logger.INFO);

					if(!statusInquiryRequest.equals(""))
					{	
						try
						{
							String 	resOrgnlMsgId="", resILRefNo="", resTransactionDate="", resPaymentType="",errorMsg="",
									resCorporateRefNo="",resStatusCode="",resTransactionStatus="",resBeneficiaryNameMatch="",resTransferAmount="",
									resBeneficiaryAccountNo="",resTransactionProcessingDtTm="",resUTRNo="",resStatusRemarks="", 
									resReservedFieldD1="",resReqDateTm="",resReservedFieldD2="", resReservedFieldD3="", resReservedFieldD4="", 
									resReservedFieldD5="";

							statusInquiryResponse	=	lastMileH2HApi.sendRequestToClient(statusInquiryURL, statusInquiryRequest, "application/json");
							Logger.log("Response of statusInquiry: \n"+statusInquiryResponse, "StatusInquiryDaemon.java", "StatusInquiryDaemon", null,Logger.INFO);

							if(statusInquiryResponse != null &&  !statusInquiryResponse.equals(""))
							{	
								resEnt = new StatusInquiryResponseEntity();
								
								resEnt = lastMileH2HApi.getStatusInquiryResponse(statusInquiryResponse);
								errorMsg =  resEnt.getErrorMsg() == null ? "": resEnt.getErrorMsg();

								if(errorMsg.equals("") || errorMsg == null) 
								{
									bulkResponseData = new ArrayList<StatusInquiryResponseDetails>();
									
									bulkResponseData = resEnt.getStatusInquiryResponse().getDetails();
									if (bulkResponseData != null && bulkResponseData.size() > 0) 
									{
										for(int r=0; r < bulkResponseData.size(); r++)
										{
											responseDataAL = new ArrayList<ArrayList<String>>();
											resDetails = new StatusInquiryResponseDetails();
											
											ArrayList<String> responseData = new ArrayList<String>();
											resDetails = bulkResponseData.get(r);
											resCorporateRefNo	 			= resDetails.getCorporateRefNo() == null ? "": resDetails.getCorporateRefNo();
											resReqDateTm		 			= resDetails.getReqDateTm() == null ? "": resDetails.getReqDateTm();	
											resOrgnlMsgId	 				= resDetails.getOrgnlMsgId() == null ? "": resDetails.getOrgnlMsgId();
											resILRefNo		     			= resDetails.getiLRefNo() == null ? "": resDetails.getiLRefNo();
											resTransactionDate			 	= resDetails.getTransactionDate() == null ? "": resDetails.getTransactionDate();
											resPaymentType		 			= resDetails.getPaymentType() == null ? "": resDetails.getPaymentType();
											reservedFieldD1					= resDetails.getReservedFieldD1() == null ? "": resDetails.getReservedFieldD1();
											reservedFieldD2	 				= resDetails.getReservedFieldD2() == null ? "": resDetails.getReservedFieldD2();
											reservedFieldD3					= resDetails.getReservedFieldD3() == null ? "": resDetails.getReservedFieldD3();
											reservedFieldD4					= resDetails.getReservedFieldD4() == null ? "": resDetails.getReservedFieldD4();
											reservedFieldD5					= resDetails.getReservedFieldD5() == null ? "": resDetails.getReservedFieldD5();
											resStatusCode		 			= resDetails.getStatusCode() == null ? "": resDetails.getStatusCode();
											resTransactionStatus 			= resDetails.getTransactionStatus() == null ? "": resDetails.getTransactionStatus();
											resBeneficiaryNameMatch 		= resDetails.getBeneficiaryNameMatch() == null ? "": resDetails.getBeneficiaryNameMatch();
											resTransferAmount				= resDetails.getTransferAmount() == null ? "": resDetails.getTransferAmount();
											resBeneficiaryAccountNo			= resDetails.getBeneficiaryAccountNo() == null ? "": resDetails.getBeneficiaryAccountNo();
											resTransactionProcessingDtTm	= resDetails.getTransactionProcessingDtTm() == null ? "": resDetails.getTransactionProcessingDtTm();
											resUTRNo						= resDetails.getuTRNo() == null ? "": resDetails.getuTRNo();
											resStatusRemarks				= resDetails.getStatusRemarks() == null ? "": resDetails.getStatusRemarks();

											responseData.add(resCorporateRefNo); 	
											responseData.add(resReqDateTm);	
											responseData.add(transactionDate); 
											responseData.add(resStatusCode);	
											responseData.add(resILRefNo);
											responseData.add(paymentType);	
											responseData.add(resOrgnlMsgId);
											responseData.add(resStatusRemarks);							
											responseData.add(reservedFieldD1);				
											responseData.add(reservedFieldD2);	
											responseData.add(reservedFieldD3);				
											responseData.add(reservedFieldD4);				
											responseData.add(reservedFieldD5);				

											responseDataAL.add(responseData);
										}
										try
										{
											storeInitiatePaymentApi(groupId,loginId,userId,responseDataAL,statusInquiryRequest,statusInquiryResponse,txnRef,rgtn,type);

											String []txnRefNoSplit=txnRef.split(",");
											String []rgtnSplit=rgtn.split(",");

											for(int i=0;i<txnRefNoSplit.length;i++)
											{	
												String  txnRefTemp	=	txnRefNoSplit[i].trim();
												String  rgtnTemp	=	rgtnSplit[i].trim();

												for(int j=0;j<responseDataAL.size();j++)
												{	
													if(responseDataAL.get(j).get(0).equals(txnRefTemp))
													{
														String responseStatusCode = responseDataAL.get(j).get(3).toString() == null ? "" : responseDataAL.get(j).get(3).toString();
														if(responseStatusCode.equalsIgnoreCase("106"))
														{
															ArrayList txnGetStatus = new ArrayList();
															String statusCodeDetails[] = null;

															String statusCodeDb = "";

															try {
																txnGetStatus = getTXNStatusCode(txnRefTemp, "IDFCIN");
															} catch (Throwable t) {
																Logger.log("Error in getKYCId : ", "StatusInquiryDaemon.java", "StatusInquiryDaemon", t,
																		Logger.WARNING);
															}

															if (txnGetStatus != null && txnGetStatus.size() > 0) {
																for (int k = 0; k < txnGetStatus.size(); k++) {
																	statusCodeDetails = (String[]) txnGetStatus.get(k);
																	statusCodeDb = statusCodeDetails[0] == null ? "" : statusCodeDetails[0];
																	if (!statusCodeDb.equals("152")) {
															Logger.log("calling updateTxnstatusDtls() for txnRefNo: "+responseDataAL.get(j).get(0)+"\tRgtn: "+rgtnTemp+"\t statusCode: "+responseStatusCode, "StatusInquiryDaemon.java", "StatusInquiryDaemon", null, Logger.INFO);
															int updateTxnstatus152 = updateTxnstatus152(groupId,loginId,responseDataAL.get(j),rgtnTemp);
															if(updateTxnstatus152 == 1)
															{
																Logger.log("*************** createDeal() STARTs for rgtn: "+rgtnTemp+" *******************", "StatusInquiryDaemon.java", "StatusInquiryDaemon", null, Logger.INFO);
																createDeal(rgtnTemp);
																Logger.log("*************** createDeal() END for rgtn: "+rgtnTemp+" *******************", "StatusInquiryDaemon.java", "StatusInquiryDaemon", null, Logger.INFO);
															}
																	}
																}
															}

															break;
														}
														else if(responseStatusCode.equalsIgnoreCase("301") || responseStatusCode.equalsIgnoreCase("801"))
														{
															Logger.log("calling updateTransactionCancelStatus() for txnRefNo: "+responseDataAL.get(j).get(0)+"\tRgtn: "+rgtnTemp+"\t statusCode: "+responseStatusCode, "StatusInquiryDaemon.java", "StatusInquiryDaemon", null, Logger.INFO);
															ArrayList<String> transactionData = new ArrayList<String>();
															ArrayList txnDtls = new ArrayList();
															String sendAmount="", recvCountryCode="", recvCurrencyCode="",sendRoleId="", sendCountryCode="", sendCurrencyCode="",errDesc="";
															txnDtls = getTxnDetails(groupId, rgtnTemp);
															if(txnDtls != null && txnDtls.size()>0)
															{
																sendAmount = ((String[])txnDtls.get(0))[5];
																recvCountryCode = ((String[])txnDtls.get(0))[1];
																recvCurrencyCode = ((String[])txnDtls.get(0))[2];
																loginId = ((String[])txnDtls.get(0))[3];
																userId = ((String[])txnDtls.get(0))[4];
																sendRoleId = ((String[])txnDtls.get(0))[6];
																sendCountryCode = ((String[])txnDtls.get(0))[7];
																sendCurrencyCode = ((String[])txnDtls.get(0))[8];
																errDesc = responseDataAL.get(j).get(7) == null ? "" : responseDataAL.get(j).get(7);

																transactionData.add(rgtnTemp);							//0
																transactionData.add(groupId);    						//1
																transactionData.add(userId);     						//2
																transactionData.add(loginId);    						//3
																transactionData.add(sendRoleId);	          			//4
																transactionData.add(sendCountryCode);       			//5
																transactionData.add(sendCurrencyCode);       			//6
																transactionData.add(recvCountryCode);					//7
																transactionData.add(recvCurrencyCode);           		//8
																transactionData.add(sendAmount);		         	 	//9
																int result2 = -1;
																try
																{
																	result2 = updateTransactionCancelStatus(transactionData, "30101", errDesc);
																	Logger.log("updateTransactionCancelStatus result : "+result2, "StatusInquiryDaemon.java", "StatusInquiryDaemon",null, Logger.INFO);
																}
																catch(Throwable t)
																{
																	Logger.log("Error in updateTransactionCancelStatus rgtn : "+rgtnTemp, "StatusInquiryDaemon.java", "StatusInquiryDaemon",t, Logger.CRITICAL);
																}
															}
															break;
														}
													}
												}
											}
										}
										catch(Throwable t)
										{
											Logger.log("Some Exception storing in DB: ", "StatusInquiryDaemon.java", "StatusInquiryDaemon", t, Logger.CRITICAL);
										}
									}
								}
								else
								{
									Logger.log("Some Exception in statusInquiryResponse: "+statusInquiryResponse+"\n ErrorMsg: "+errorMsg, "StatusInquiryDaemon.java", "StatusInquiryDaemon",null , Logger.INFO);
								}
							}
							else
							{
								Logger.log("Response is empty in processStatusInquiryAPI: "+statusInquiryResponse+"\n"+errorMsg, "StatusInquiryDaemon.java", "StatusInquiryDaemon",null , Logger.INFO);
							}			
						}
						catch (Throwable t) 
						{
							Logger.log("Error in processStatusInquiryAPI Response:" , "StatusInquiryDaemon.java", "StatusInquiryDaemon",t, Logger.CRITICAL);
						}
					}
					else
					{
						Logger.log("Error in processStatusInquiryAPI request ::", "StatusInquiryDaemon.java", "StatusInquiryDaemon",null , Logger.INFO);
					}
				}
			}
			else
			{
				Logger.log("No Txns Found to be pushed in lastMile", "StatusInquiryDaemon.java", "StatusInquiryDaemon",null , Logger.INFO);
			}	
		}
		catch(Throwable t)
		{
			Logger.log("Exception in processStatusInquiryAPI: " , "StatusInquiryDaemon.java", "StatusInquiryDaemon",t, Logger.CRITICAL);
		}
	}


	public ArrayList getTxns156()
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();			

		query.append(" SELECT									");
		query.append(" 		a.rgtn,								");//0
		query.append(" 		a.recordStatus,						");//1
		query.append(" 		a.statusCode,						");//2
		query.append(" 		a.subStatusCode,					");//3
		query.append(" 		a.amtArrived,						");//4
		query.append(" 		a.amtArrivedDate,					");//5
		query.append(" 		a.amtCalculated,					");//6
		query.append(" 		a.payAmount,						");//7
		query.append(" 		a.payDate,							");//8
		query.append(" 		a.conversionRate,					");//9
		query.append(" 		a.groupTxnSpread,					");//10
		query.append(" 		a.rgTxnSpread,						");//11
		query.append(" 		a.merchTxnSpread,					");//12
		query.append(" 		a.totalspread,						");//13
		query.append(" 		a.spreadFlatPercFlag,				");//14
		query.append(" 		a.conversionRateApplied,			");//15
		query.append(" 		a.serviceTaxAmt,					");//16
		query.append(" 		a.eduCessTaxAmt,					");//17
		query.append(" 		a.highEduCessTaxAmt,				");//18
		query.append(" 		a.statusRemarks,					");//19
		query.append(" 		b.corporteRefNo,        			");//20
		query.append(" 		b.transactionDate,        			");//21
		query.append(" 		b.loginId,        					");//22
		query.append(" 		b.groupId,        					");//23
		query.append(" 		b.UserId,	        				");//24
		query.append(" 		b.orgnlReqId	        			");//25
		query.append(" 		from							   	"); 
		query.append(" 		TransactionStatusDetails  a   		");
		query.append(" 		INNER	JOIN		    			");
		query.append(" 		lastMileH2HApi  b      		  		");
		query.append(" 		 ON a.rgtn=b.rgtn       			");
		query.append(" 	Where					    			");
		query.append(" 		CONVERT(date, getdate()) >= DATEADD(day,"+statusInquiryNoOfDays+",CONVERT(date, b.transactionDate))      			");
		query.append(" 	AND	a.statusCode = '156'      			");
		query.append(" 	AND	a.recordStatus = 'A'      			");

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,"IDFCIN");
			Logger.log("getTxns156: \nquery : "+query + " \n params : " +params+"\n resultSize: "+result.size() , "StatusInquiryDaemon.java", "StatusInquiryDaemon", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTxns156 : ", "StatusInquiryDaemon.java", "StatusInquiryDaemon", t, Logger.CRITICAL);
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
		}
		return result;
	}

	public int storeInitiatePaymentApi(String groupIdjava,String loginIdjava,String userIdjava ,ArrayList responseDataAL,String request,String clientResponse,String txnRef,String rgtn,String type)
	{ 	
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry 			= new StringBuffer();
		int result 						= -1; 			
		try
		{
			String fullRequest = request,fullResponse =clientResponse, corporteRefNo ="",responseStatusCode ="" ,responseStatusRemark ="",tempResponseStatusCode="",status ="";

			if(responseDataAL != null && responseDataAL.size()>0)		
			{
				for(int i=0; i < responseDataAL.size(); i++)
				{	
					ArrayList bulkResponse	= (ArrayList)responseDataAL.get(i);
					String comma	= " ,";

					if(i == responseDataAL.size()-1)
					{
						comma	= ""; 
					}

					if(bulkResponse != null && bulkResponse.size() > 0 )
					{	
						tempResponseStatusCode  = bulkResponse.get(3).toString();
						corporteRefNo			= corporteRefNo+bulkResponse.get(0)+comma;
						responseStatusCode		= responseStatusCode+bulkResponse.get(3)+comma;
						responseStatusRemark	= responseStatusRemark+bulkResponse.get(7)+comma;

						if(tempResponseStatusCode.equalsIgnoreCase("103"))
						{
							status	=status+"success"+comma;
						}
						else if(tempResponseStatusCode.equalsIgnoreCase("301") || tempResponseStatusCode.equalsIgnoreCase("801"))
						{
							status	=status+"fail"+comma;
						}
						else
						{
							status 	=status+"underProcess/error"+comma;
						}
					}
				}
			}
			insQry.append("INSERT INTO InitiatePaymentApi( 	");
			insQry.append("	groupId, 						");//0
			insQry.append("	userId,	  						");//1
			insQry.append("	loginId,  						");//2
			insQry.append("	rgtn,							");//3
			insQry.append("	txnRefNo,						");//4
			insQry.append("	status,							");//5
			insQry.append(" fullRequest,                    ");//6
			insQry.append(" fullResponse,                   ");//7
			insQry.append(" corporteRefNo,                  ");//8
			insQry.append(" responseStatusCode,				");//9
			insQry.append(" responseStatusRemark,           ");//10
			insQry.append(" type,          					");//11
			insQry.append(" createdDate,                    ");//12
			insQry.append(" createdBy,                      ");//13
			insQry.append(" updatedDate,					");//14	
			insQry.append(" updatedBy )                     ");//15
			insQry.append(" values                     		");           
			insQry.append("	(	?,                     		");//0
			insQry.append("		?,                     		");//1
			insQry.append("		?,                     		");//2
			insQry.append("		?,                     		");//3
			insQry.append("		?,                     		");//4
			insQry.append("		?,                     		");//5
			insQry.append("		?,                     		");//6
			insQry.append("		?,                     		");//7
			insQry.append("		?,                     	 	");//8
			insQry.append("		?,                     	 	");//9
			insQry.append("		?,                     	 	");//10
			insQry.append("		?,                     	 	");//11
			insQry.append("		GETDATE(),	          		");//12
			insQry.append("		?,	                   	 	");//13
			insQry.append("		GETDATE(),	            	");//14
			insQry.append("		?	)			    	 	");//15

			params.add(groupIdjava);
			paramTypes.add(0);
			params.add(userIdjava);
			paramTypes.add(0);
			params.add(loginIdjava);
			paramTypes.add(0);
			params.add(rgtn);
			paramTypes.add(0);
			params.add(txnRef);
			paramTypes.add(0);
			params.add(status);
			paramTypes.add(0);
			params.add(fullRequest);
			paramTypes.add(0);
			params.add(fullResponse);
			paramTypes.add(0);
			params.add(corporteRefNo);
			paramTypes.add(0);
			params.add(responseStatusCode);
			paramTypes.add(0);
			params.add(responseStatusRemark);
			paramTypes.add(0);
			params.add(type);
			paramTypes.add(0);
			params.add(loginIdjava);
			paramTypes.add(0);
			params.add(loginIdjava);
			paramTypes.add(0);

			try
			{
				result = repository.executeQuery(insQry, params, paramTypes,groupIdjava);
				Logger.log("storeInitiatePaymentApi: \nquery : "+insQry + " \n params : " +params+"\n result: "+result , "StatusInquiryDaemon.java", "StatusInquiryDaemon", null, Logger.INFO);
			}
			catch(Throwable t)
			{
				Logger.log("Error in storeInitiatePaymentApi : ", "StatusInquiryDaemon.java", "StatusInquiryDaemon", t, Logger.CRITICAL);
			}
			finally
			{
				params     	= null;
				paramTypes 	= null;
				insQry 		= null;
			}
			return result;
		}
		catch(Throwable t)
		{
			Logger.log("Error in storeInitiatePaymentApi Reading Data : ", "StatusInquiryDaemon.java", "StatusInquiryDaemon", t, Logger.CRITICAL);
			result = -1;
			return result;
		}				
	}

	public int updateTxnstatus152(String groupIdjava,String loginIdjava,ArrayList<String> responseData,String rgtn)
	{ 	
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQuery 			= new StringBuffer();
		int result 						= -1;
		try
		{
			updQuery.append(" UPDATE TransactionStatusDetails	SET ");			
			updQuery.append(" 	statuscode			=	'152', 		");
			updQuery.append("	updatedBy		 	=   'SYSTEM',	"); 
			updQuery.append("	updatedDate	 		=   getDate(),	"); 
			updQuery.append("	authorizedBy	 	=   'SYSTEM',	"); 
			updQuery.append("	authorizedDate	 	=   getDate()	");
			updQuery.append(" WHERE rgtn				=	?		");

			params.add(rgtn);
			paramTypes.add(0);

			result = repository.executeQuery(updQuery, params, paramTypes,groupIdjava);
			Logger.log("updateTxnstatus152: \nquery : "+updQuery + " \n params : " +params+"\n result: "+result , "StatusInquiryDaemon.java", "StatusInquiryDaemon", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateTxnstatus152 Updating Data : ", "StatusInquiryDaemon.java", "StatusInquiryDaemon", t, Logger.CRITICAL);
			result = -1;
		}
		return result;
	}

	public ArrayList getTxnDetails(String groupId, String rgtn)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		query.append(" SELECT 							");	
		query.append("			recvAmount,				");	//0
		query.append("			recvCountryCode,		");	//1
		query.append("			recvCurrencyCode,		");	//2
		query.append("			sendLoginId,			");	//3
		query.append("			sendUserId,				");	//4
		query.append("			sendAmount,				");	//5
		query.append("			sendRoleId,				");	//6
		query.append("			sendCountryCode,		");	//7
		query.append("			sendCurrencyCode		");	//8
		query.append("  FROM    transactions			");  
		query.append("  WHERE 							");
		query.append("		 rgtn  = ?					");

		params.add(rgtn);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			Logger.log("getTxnDetails query : "+query + "\n params : " + params+"\n result: "+result.size(), "StatusInquiryDaemon.java", "StatusInquiryDaemon", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTxnDetails", "StatusInquiryDaemon.java", "StatusInquiryDaemon", t, Logger.CRITICAL);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}

	public int updateTransactionCancelStatus(ArrayList<String> txnData, String subStatus,String remarks)
	{
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer insQry		                     = new StringBuffer();
		int insertResult		                     = -1;

		try
		{
			insQry.append("	UPDATE TransactionStatusDetails SET statusCode = '301' , subStatusCode = ? ,updatedBy= ?, updatedDate = getDate(), authorizedby= ?,authorizedDate = getDate(), statusRemarks = ?  WHERE rgtn = ?  ");

			quries.add(insQry.toString());		

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add(subStatus);
			paramTypes.add(0);
			params.add("SYSTEM");
			paramTypes.add(0);
			params.add("SYSTEM");
			paramTypes.add(0);
			params.add(remarks);
			paramTypes.add(0);
			params.add((String)txnData.get(0));
			paramTypes.add(0);

			paramsList.add(params);
			paramTypesList.add(paramTypes);

			insQry		= new StringBuffer();

			insQry.append("	UPDATE PromoBenefits SET isActive = 'N',updatedBy=?,updatedDate=getDate() WHERE rgtn = ? ");

			quries.add(insQry.toString());

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add("SYSTEM");
			paramTypes.add(0);
			params.add((String)txnData.get(0));
			paramTypes.add(0);

			paramsList.add(params);
			paramTypesList.add(paramTypes);

			insQry		= new StringBuffer();

			insQry.append(" UPDATE SenderTransactionDetails SET		");
			insQry.append(" 	pendingAmt				= pendingAmt			- "+ ((String)txnData.get(9)) +",	");
			insQry.append(" 	pendingTxns				= pendingTxns			- 1									"); 	
			insQry.append(" WHERE							");
			insQry.append("		groupId				= ?		"); 
			insQry.append(" AND	userId				= ?		"); 
			insQry.append(" AND	loginId				= ?		"); 
			insQry.append(" AND	roleId				= ?		");
			insQry.append(" AND	sendCountryCode		= ?		");
			insQry.append(" AND	sendCurrencyCode	= ?		");
			insQry.append(" AND	recvCountryCode		= ?		");
			insQry.append(" AND	recvCurrencyCode	= ?		");
			insQry.append(" AND	pendingTxns > 0				");

			quries.add(insQry.toString());

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)txnData.get(1)); //Group Id
			paramTypes.add(0);
			params.add((String)txnData.get(2));  //sendUserId
			paramTypes.add(0);
			params.add((String)txnData.get(3));  //sendLoginId
			paramTypes.add(0);
			params.add((String)txnData.get(4));  //sendRoleId
			paramTypes.add(0);
			params.add((String)txnData.get(5)); //sendCountryCode
			paramTypes.add(0);
			params.add((String)txnData.get(6));
			paramTypes.add(0);
			params.add((String)txnData.get(7)); //recvCountryCode
			paramTypes.add(0);
			params.add((String)txnData.get(8));
			paramTypes.add(0);

			paramsList.add(params);
			paramTypesList.add(paramTypes);	

			try 
			{
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)txnData.get(1));
				Logger.log("Tag updateTransactionCancelStatus quries " + quries + "\n paramsList : " +  paramsList + "\n insertResult : " + insertResult, "StatusInquiryDaemon.java", "StatusInquiryDaemon", null, Logger.INFO);
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in updateTransactionCancelStatus inner catch", "StatusInquiryDaemon.java", "StatusInquiryDaemon", t, Logger.CRITICAL);
			}
			finally
			{
				insQry	          = null;
				quries	          = null;
				params            = null;
				paramTypes        = null;
				paramsList        = null;
				paramTypesList    = null;
			}
		}
		catch(Exception e)
		{
			Logger.log("Error in updateTransactionCancelStatus outer catch", "StatusInquiryDaemon.java", "StatusInquiryDaemon",e, Logger.CRITICAL);
		}

		return insertResult;
	}

	public String createDeal(String txnRefNo) {
		String strGroupId = "IDFCIN", sendCountry = "", sendCurrency = "", recvCountry = "", recvCurrency = "",
				rgtn = "", sendUserId = "", sendLoginId = "", deliveryFee = "", discount = "", paymentMethod = "",
				fircPurposeDeal = "", fircPurposeKYC = "", msg = "", url =rationalFXCreateDealURL, api_key = rationalFXCreateDealApiKey, exRate = "",
				groupTxnFee = "", decAccNo = "", address = "", address2 = "", address3 = "", state = "", zip = "",
				custTxnFee = "", recvFirstName = "", recvAccnumber = "", recvMicr = "", recvBankName = "",
				recvFullName = "", recvLastName = "", requestType = "", date = "", address1 = "", recvNickName = "",
				city = "", street = "", recvbankbranch = "", recvAmount = "", sendAmount = "", recvBankAdd = "",
				recvbankcity = "", recvbankstate = "", dealStatus = "";

		boolean isClientRegistered = false;
		try {
			isClientRegistered = isClientRegistered(txnRefNo, strGroupId);
			Logger.log("isClientRegistered : " + isClientRegistered, "StatusInquiryDaemon.java", "StatusInquiryDaemon",null, Logger.INFO);
		} catch (Throwable t) {
			Logger.log("Error in Calling isClientRegistered : ", "StatusInquiryDaemon.java", "StatusInquiryDaemon", t, Logger.CRITICAL);
		}
		ArrayList getsenderDetails = new ArrayList();
		try {
			getsenderDetails = getSenderData(strGroupId, txnRefNo);
		} catch (Throwable t) {
			Logger.log("Error in Calling isClientRegistered : ", "StatusInquiryDaemon.java", "StatusInquiryDaemon", t,Logger.WARNING);
		}
		if (getsenderDetails != null && getsenderDetails.size() > 0) 
		{
			String[] temp = (String[]) getsenderDetails.get(0);
			rgtn = temp[0] == null ? "" : temp[0];
			sendUserId = temp[2] == null ? "" : temp[2];
			recvNickName = temp[12] == null ? "" : temp[12];
			sendLoginId = temp[3] == null ? "" : temp[3];
			sendCountry = temp[8] == null ? "" : temp[8];
			recvCountry = temp[16] == null ? "" : temp[16];
			sendCurrency = temp[9] == null ? "" : temp[9];
			recvCurrency = temp[17] == null ? "" : temp[17];
			address1 = temp[35] == null ? "" : temp[35];
			address2 = temp[36] == null ? "" : temp[36];
			address3 = temp[40] == null ? "" : temp[40];
			zip = temp[37] == null ? "" : temp[37];
			state = temp[38] == null ? "" : temp[38];
			street = temp[50] == null ? "" : temp[50];
			recvbankbranch = temp[51] == null ? "" : temp[51];
			recvAmount = temp[18] == null ? "" : temp[18];
			sendAmount = temp[10] == null ? "" : temp[10];
			recvbankcity = temp[52] == null ? "" : temp[52];
			recvbankstate = temp[53] == null ? "" : temp[53];
			city = temp[38] == null ? "" : temp[38];
			exRate = temp[66] == null ? "" : temp[66];
			groupTxnFee = temp[60] == null ? "" : temp[60];
			custTxnFee = temp[61] == null ? "" : temp[61];
			fircPurposeKYC = temp[34] == null ? "" : temp[34];
			recvFirstName = temp[13] == null ? "" : temp[13];
			recvLastName = temp[15] == null ? "" : temp[15];
			recvFullName = temp[13] + " " + temp[14] + " " + temp[15];
			recvAccnumber = temp[30] == null ? "" : temp[30];
			recvMicr = temp[29] == null ? "" : temp[29];
			recvBankName = temp[31] == null ? "" : temp[31];
		}
		if (!isClientRegistered) {
			Logger.log(" client not registered 22333: "+isClientRegistered, "StatusInquiryDaemon.java", "StatusInquiryDaemon", null, Logger.INFO);
			return "";
		}
		ArrayList txnClientResult = new ArrayList();
		String str[] = null;

		String clientResponseID = "", isClientRegSuccess = "";

		try 
		{
			txnClientResult = getClientId(txnRefNo, "IDFCIN");
		} 
		catch (Throwable t) 
		{
			Logger.log("Error in getClientId : ", "StatusInquiryDaemon.java", "StatusInquiryDaemon", t, Logger.WARNING);
		}

		if (txnClientResult != null && txnClientResult.size() > 0) 
		{
			for (int i = 0; i < txnClientResult.size(); i++) 
			{
				str = (String[]) txnClientResult.get(i);
				clientResponseID = str[4] == null ? "" : str[4];
				isClientRegSuccess = str[5] == null ? "" : str[5];
			}
		}
		ArrayList txnClientDealResult = new ArrayList();
		String strDeal[] = null;

		String kycResponseID = "", isKYCSuccess = "";

		try
		{
			txnClientDealResult = getKYCId(txnRefNo, strGroupId);
		} 
		catch (Throwable t)
		{
			Logger.log("Error in getKYCId : ", "StatusInquiryDaemon.java", "StatusInquiryDaemon", t, Logger.WARNING);
		}

		if (txnClientDealResult != null && txnClientDealResult.size() > 0) 
		{
			for (int i = 0; i < txnClientDealResult.size(); i++) 
			{
				strDeal = (String[]) txnClientDealResult.get(i);

				kycResponseID = strDeal[4] == null ? "" : strDeal[4];
				isKYCSuccess = strDeal[5] == null ? "" : strDeal[5];
			}
		} 
		else 
		{
			Logger.log(" client not registered 333: ", "StatusInquiryDaemon.java", "StatusInquiryDaemon", null,	Logger.INFO);
			return "";
		}

		Logger.log(" LoginId : " + sendLoginId + "\n clientResponseID : " + clientResponseID + "\n isClientSuccess : "
				+ isClientRegSuccess + "\n isKYCSuccess : " + isKYCSuccess + "\n kycResponseID : " + kycResponseID,
				"StatusInquiryDaemon.java", "StatusInquiryDaemon", null, Logger.INFO);

		if (isClientRegSuccess.equals("true") && isKYCSuccess.equals("true") && !clientResponseID.equals("")) 
		{
			ArrayList sofortData = new ArrayList();
			boolean isSofortTxn = false;

			sofortData.add(strGroupId);
			sofortData.add(txnRefNo);

			try
			{
				isSofortTxn = isSofortTxn(sofortData);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in Calling isSofortTxn : ", "StatusInquiryDaemon.java", "StatusInquiryDaemon", t, Logger.CRITICAL);
			}

			if (isSofortTxn)
			{
				paymentMethod = "SOFORT";
			} 
			else
			{
				paymentMethod = "BANK_TRANSFER";
			}

			try
			{
				EncryptionDecryption encDec = EncryptionDecryption.getEncryptionDecryption();
				decAccNo = encDec.decryptString(recvAccnumber.trim());
				Logger.log("Decrypting data StatusInquiryDaemon: " + recvAccnumber + " after dec : " + decAccNo, "StatusInquiryDaemon.java", "StatusInquiryDaemon", null, Logger.INFO);
			} 
			catch (Throwable t) 
			{
				decAccNo = recvAccnumber;
				Logger.log("Error while decrypting data StatusInquiryDaemon: " + decAccNo, "StatusInquiryDaemon.java", "StatusInquiryDaemon", t, Logger.CRITICAL);
			}
			recvAccnumber = decAccNo;
			requestType = "clientDeal";

			Logger.log(" LoginId : " + sendLoginId + "  Inside Client Deal API : ", "StatusInquiryDaemon.java", "StatusInquiryDaemon", null, Logger.INFO);

			SimpleDateFormat sdf1 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			try 
			{
				date = sdf1.format(new java.util.Date());
			} 
			catch (Exception e)
			{
				Logger.log("Error in ClientDeal SimpleDateFormat : ", "StatusInquiryDaemon.java", "StatusInquiryDaemon",e, Logger.CRITICAL);
			}
			deliveryFee = "0.00";
			discount = "0.00";
			double sendAmountD 	= Double.parseDouble(sendAmount);
			double exRateD 		= Double.parseDouble(exRate);
			
			recvAmount		= "" + (sendAmountD * exRateD);
			// client Deal request

			if (fircPurposeKYC.equals("")) {
				fircPurposeKYC = "FAMILY_SUPPORT";
			}

			if (fircPurposeKYC.equals("FAMILY_SUPPORT"))
			{
				fircPurposeDeal = "PC01";
			} 
			else if (fircPurposeKYC.equals("EMIGRATING")) 
			{
				fircPurposeDeal = "PC02";
			} 
			else if (fircPurposeKYC.equals("PENSION")) 
			{
				fircPurposeDeal = "PC03";
			} 
			else if (fircPurposeKYC.equals("PROPERTY_SALE_PUR_MAIN")) 
			{
				fircPurposeDeal = "PC04";
			} 
			else if (fircPurposeKYC.equals("REPAYMENT_LOAN")) 
			{
				fircPurposeDeal = "PC05";
			} 
			else if (fircPurposeKYC.equals("SUPPLIER_INV_PAYMENTS")) 
			{
				fircPurposeDeal = "PC06";
			} 
			else if (fircPurposeKYC.equals("TRANSFER_OWN_ACCOUNT")) 
			{
				fircPurposeDeal = "PC07";
			} 
			else if (fircPurposeKYC.equals("TUITION_FEES")) 
			{
				fircPurposeDeal = "PC08";
			} 
			else 
			{
				fircPurposeDeal = "PC01";
			}

			if (address2.contains("'"))
				address2 = address2.replaceAll("'", "");
			if (address3.contains("'"))
				address3 = address3.replaceAll("'", "");
			if (address1.contains("'"))
				address1 = address1.replaceAll("'", "");
			address = address1 + ", " + address2 + ", " + address3 + ", " + street + ", " + city + ", " + state + ", " + zip;
			recvBankAdd = recvbankbranch + " " + recvbankcity + " " + recvbankstate;

			String rationalFXRequest = "{\"date\":\"" + date + "\",\"currencySell\":\"" + sendCurrency
					+ "\",\"currencyBuy\":\"" + recvCurrency + "\",\"countryFrom\":\"" + sendCountry
					+ "\",\"countryTo\":\"" + recvCountry + "\",\"amountSell\":\"" + sendAmount + "\",\"amountBuy\":\""
					+ recvAmount + "\",\"rateQuoted\":\"" + exRate + "\",\"paymentFee\":\"" + groupTxnFee
					+ "\",\"transferFee\":\"" + custTxnFee + "\",\"deliveryFee\":\"" + deliveryFee
					+ "\",\"discount\":\"" + discount + "\",\"clientID\":\"" + clientResponseID
					+ "\",\"agentReference\":\"" + rgtn + "\",\"paymentReference\":\"" + rgtn
					+ "\",\"paymentMethod\":\"" + paymentMethod + "\",\"paymentPurpose\":\"" + fircPurposeDeal
					+ "\",\"additionalReference\":\"\",\"recipient\":{\"clientID\":\"" + clientResponseID
					+ "\",\"agentReference\":\"" + rgtn + "\",\"country\":\"" + recvCountry + "\",\"currency\":\""
					+ recvCurrency + "\",\"firstname\":\"" + recvFirstName + "\",\"surname\":\"" + recvLastName
					+ "\",\"company\":false,\"fields\":{\"accountName\":\"" + recvFullName + "\",\"accountNumber\":\""
					+ recvAccnumber + "\",\"address1\":\"" + address + "\",\"bankName\":\"" + recvBankName
					+ "\",\"bankAddress\":\"" + recvBankAdd + "\",\"ifscCode\":\"" + recvMicr + "\"}}}";

			String rationalFXResponse = "", method = "POST";

			try 
			{
				rationalFXResponse = getRGRationalFXDtls(rationalFXRequest, api_key, requestType, url, method); // rationalFX
			} 
			catch (Exception e) 
			{
				Logger.log("Error in getRGRationalFXDtls : ", "StatusInquiryDaemon.java", "StatusInquiryDaemon", e,Logger.CRITICAL);
			} 

			Logger.log(" LoginId : " + sendLoginId + "\n\n RationalFXRequest : " + rationalFXRequest+ "\n RationalFXResponse : " + rationalFXResponse + "\n address : " + address,
					"StatusInquiryDaemon.java", "StatusInquiryDaemon", null, Logger.INFO);

			if (rationalFXResponse != null && !rationalFXResponse.equals("")) 
			{
				String success = "", message = "", responseID = "", errorCode = "", error = "", kycId = "";
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();

				if (rationalFXResponse.contains("success")) 
				{
					try 
					{
						JSONObject jsonObjectCob = new JSONObject(rationalFXResponse);

						ArrayList ReqData = new ArrayList();
						ReqData.add(rationalFXResponse);
						Map responseHm = trjsonp.readJSONRequestData(ReqData);

						success = (String) responseHm.get("success");
						message = (String) responseHm.get("message");
						dealStatus = (String) responseHm.get("status");
						errorCode = (String) responseHm.get("errorCode");
						error = (String) responseHm.get("error");

						if (dealStatus.contains("200")) {
							dealStatus = "Deal DONE SuccessFully";
						} else if (dealStatus.contains("403")) {
							dealStatus = "Deal Fail";
						} else if (dealStatus.contains("400")) {
							dealStatus = "Deal Request Parameter Missing";
						}

						msg = msg + rgtn + "~" + sendLoginId + "~" + dealStatus + "|";

						ArrayList ReqData1 = new ArrayList();
						ReqData1.add(rationalFXResponse);
						Map res = trjsonp.readJSONRequestData(ReqData1);
						kycId = (String) res.get("response");

						ReqData1 = new ArrayList();
						ReqData1.add(kycId);
						Map resFX = trjsonp.readJSONRequestData(ReqData1);
						responseID = (String) resFX.get("id");
					} 
					catch (Exception e) 
					{
						Logger.log("Error in parsing RationalFX ClientDeal Response : ", "StatusInquiryDaemon.java", "StatusInquiryDaemon", e, Logger.CRITICAL);
					}
				} 
				else if (rationalFXResponse.contains("Error:2002") || rationalFXResponse.contains("Error:2001")) 
				{
					try 
					{
						if (rationalFXResponse.contains("Error:2002"))
							msg = msg + "Error While Calling RationalFXResponse Client REST Service|";
						if (rationalFXResponse.contains("Error:2001"))
							msg = msg + "Error While Reading Command Line Arguments|";
					} 
					catch (Exception e) 
					{
						Logger.log("Error In ClientDeal Responce : ", "StatusInquiryDaemon.java", "StatusInquiryDaemon",
								e, Logger.CRITICAL);
					}
				}
				else 
				{
					try 
					{
						msg = msg + rationalFXResponse + "|";
					} 
					catch (Exception e)
					{
						Logger.log("Error In ClientDeal Responce : ", "StatusInquiryDaemon.java", "StatusInquiryDaemon",e, Logger.CRITICAL);
					}
				}

				ArrayList RFXList = new ArrayList();

				RFXList.add(strGroupId); 		// 0
				RFXList.add(sendUserId); 		// 1
				RFXList.add(sendLoginId); 		// 2
				RFXList.add("ClientDeal"); 		// 3
				RFXList.add(rationalFXRequest); // 6
				RFXList.add(rationalFXResponse);// 7
				RFXList.add(success); 			// 8
				RFXList.add(message); 			// 9
				RFXList.add(responseID); 		// 10
				RFXList.add(dealStatus); 		// 13
				RFXList.add(errorCode); 		// 14
				RFXList.add(error); 			// 15
				RFXList.add(rgtn); 				// 12
				RFXList.add(recvNickName); 		// 13

				int RFXListInsertId = -1;

				try 
				{
					RFXListInsertId = insertRationalFXData(RFXList);
				} 
				catch (Throwable t)
				{
					Logger.log(" LoginId : " + sendLoginId + " Error in calling ClientDeal insertRationalFXData : ", "StatusInquiryDaemon.java", "StatusInquiryDaemon", t, Logger.CRITICAL);
				}

				if (RFXListInsertId != -1) 
				{
					Logger.log(" LoginId : " + sendLoginId + "    ClientDeal Data inserted Successfully ","StatusInquiryDaemon.java", "StatusInquiryDaemon", null, Logger.INFO);
				} 
				else
				{
					Logger.log(" LoginId : " + sendLoginId + "   Fail to insert ClientDeal Record ", "StatusInquiryDaemon.java", "StatusInquiryDaemon", null, Logger.INFO);
				}
			} 
			else 
			{
				msg = msg + "NO Response from RationalFX ClientDeal API|";
				Logger.log("NO Response from RationalFX ClientDeal API ", "StatusInquiryDaemon.java", "StatusInquiryDaemon", null, Logger.INFO);
			}
		} 
		else 
		{
			Logger.log(" client not registered11 : ", "StatusInquiryDaemon.java", "StatusInquiryDaemon", null, Logger.INFO);
		}
		return dealStatus;
	}
	
	public ArrayList getTXNStatusCode(String rgtn, String groupId) {
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();

		query.append(" SELECT 								");
		query.append("		statusCode	   					");// 0
		query.append("	FROM 								");
		query.append("		TransactionStatusDetails				");
		query.append("	WHERE 								");
		query.append(
				"	    rgtn= (select rgtn from Transactions where txnRefNo= ?  and sendGroupId='IDFCIN')				");

		params.add(rgtn);
		paramTypes.add(0);

		try {
			// Logger.log("query : "+query + " \n params : " +params , "StatusTracker.java",
			// "statusUpdateLMTransaction", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		} catch (Throwable t) {
			Logger.log("Error in getKYCId : ", "StatusInquiryDaemon.java", "StatusInquiryDaemon", t, Logger.CRITICAL);
		} finally {
			params = null;
			paramTypes = null;
			query = null;
		}
		return result;
	}

	public boolean isClientRegistered(String rgtn, String groupId) {
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();
		boolean isClientRegistered = false;

		query.append(" SELECT 								");
		query.append("		a.groupId,	   					");// 0
		query.append("		a.userId,						");// 1
		query.append("		a.loginId						");// 2
		query.append("	FROM 								");
		query.append("		TxnRationalFxDtls a	,			");
		query.append("		Transactions t					");
		query.append("	WHERE 								");
		query.append("	    a.groupId 	  = t.sendGroupId	");
		query.append("	AND a.loginId 	  = t.sendLoginId	");
		query.append("	AND a.userId 	  = t.sendUserId	");
		query.append("	AND t.rgtn 	  = ?					");
		query.append("	AND t.sendGroupId 	  = ?			");
		query.append("	AND a.success 	  = 'true'			");
		query.append("	AND a.requestType = 'Client'		");

		params.add(rgtn);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);

		try {
			//
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			Logger.log("isClientRegistered:\nquery : " + query + " \n params : " + params + " \n resultSize : " + result.size(), "StatusInquiryDaemon.java", "StatusInquiryDaemon", null, Logger.INFO);
			if (result != null && result.size() > 0) {
				isClientRegistered = true;
			}
		} catch (Throwable t) {
			Logger.log("Error in isClientRegistered : ", "StatusInquiryDaemon.java", "StatusInquiryDaemon", t,
					Logger.CRITICAL);
		} finally {
			params = null;
			paramTypes = null;
			query = null;
		}

		return isClientRegistered;
	}

	public ArrayList getSenderData(String groupId, String rgtn) {
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();

		query.append("   SELECT								");
		query.append("	 		a.rgtn,						");
		query.append("	 		a.sendGroupId,				");
		query.append("	 		a.sendUserId,				");
		query.append("	 		a.sendLoginId,				");
		query.append("	 		a.sendRoleId,				");
		query.append("			c.firstName,				");
		query.append("			c.middleName,				");
		query.append("			c.lastName, 				");
		query.append("	 		a.sendCountryCode,			");
		query.append("	 		a.sendCurrencyCode,			");
		query.append("	 		a.sendAmount, 				"); // 10
		query.append("	 		CONVERT(VARCHAR, a.bookingDate, 106) + '' + CONVERT(VARCHAR(5), a.bookingDate, 114), ");
		query.append("	 		a.recvNickName,				");
		query.append("	 		a.recvFirstName,			");
		query.append("	 		a.recvMiddleName,			");
		query.append("	 		a.recvLastName, 			");
		query.append("	 		a.recvCountryCode,			");
		query.append("	 		a.recvCurrencyCode,			");
		query.append("	 		a.recvAmount,				");
		query.append("	 		a.receiveModeCode,			");
		query.append("	 		b.statusCode, 				"); // 20
		query.append("	 		d.description,	 			");
		query.append("	 		b.recordStatus,	 			");
		query.append("	 		b.amtArrived,	 			");
		query.append("	 	CONVERT(VARCHAR, b.amtArrivedDate, 106) + '' + CONVERT(VARCHAR(5), b.amtArrivedDate, 114), ");
		query.append("	 	'0' amount,			 					");
		query.append("	 		g.subStatusCode, 					");
		query.append("	 		g.description,	 					");
		query.append("	 		a.txnRefNo,	 						");
		query.append("	 		a.recvMicr,	 						");
		query.append("	 		a.recvAccnumber,	 				"); // 30
		query.append("	 		a.recvBankName,	 					");
		query.append("	 		CONVERT(VARCHAR(19), e.dob, 120),	");
		query.append("	 		e.gender,		 					");
		query.append("			a.fircPurpose,						");
		query.append("			c.address1,							");
		query.append("			c.address2,							");
		query.append("			c.address3,							");
		query.append("			c.city,								");
		query.append("			c.countryCode,						");
		query.append("			c.zip,								"); // 40
		query.append("			c.state,							");
		query.append("			c.passportNo,						");
		query.append("			c.passportIssuePlace,				");
		query.append("			c.passportExpiryDt,					");
		query.append("			c.nationality,						");
		query.append("			c.language,							");
		query.append("			c.emailId,							");
		query.append("			c.mobile,							");
		query.append("			c.telNo,							");
		query.append("			c.street,							"); // 50
		query.append("			a.recvbankbranch,					");
		query.append("			a.recvbankcity,						");
		query.append("			a.recvbankstate,					");
		query.append("			a.recvPinCode,						");
		query.append("			a.recvDob,							");
		query.append("			a.recvCity,							");
		query.append("			a.recvState,						");
		query.append("			a.recvAccType,						");
		query.append("			a.recvAddress,						");
		query.append("			a.groupTxnFee,					    "); // 60
		query.append("			a.custTxnFee,						");
		query.append("			f.frequency,						");
		query.append("			f.fundsSource,						");
		query.append("			f.organization,						");
		query.append("			a.feeFlatPercFlag,					");
		query.append("			a.conversionRate,					");
		query.append("			a.programCode						");
		query.append("	 	FROM				 					");
		query.append(
				"	 		Transactions a LEFT JOIN SenderOtherDetails f ON a.sendGroupId = f.groupId AND a.sendUserId = f.userId AND a.sendLoginId  = f.loginId,");
		query.append(
				"	 		TransactionStatusDetails b LEFT JOIN SubStatus g ON b.subStatusCode = g.subStatusCode,");
		query.append("	 		Sender c,	 									");
		query.append("	 		Status d,	 						            ");
		query.append("	 		UserMaster e	 					            ");
		query.append("	 	WHERE				 							    ");
		query.append("	 		a.rgtn = b.rgtn 					            ");
		query.append("	 AND	a.sendGroupId = c.groupId			            ");
		query.append("	 AND	a.sendUserId = c.userId				            ");
		query.append("	 AND	a.sendLoginId  = c.loginId			            ");
		query.append("	 AND	a.sendGroupId = e.groupId			            ");
		query.append("	 AND	a.sendUserId = e.userId				            ");
		query.append("	 AND	a.sendLoginId  = e.loginId			            ");
		query.append("	 AND	b.statusCode = d.statusCode			            ");
		query.append("	                                                        ");
		query.append("	 AND	a.rgtn IN							            ");
		query.append("	 (SELECT a.rgtn 		 								");
		query.append("	 FROM 									                ");
		query.append("	 		Transactions a,	 					            ");
		query.append("	 		TransactionStatusDetails b	 		            ");
		query.append("	 WHERE 									                ");
		query.append("	 		a.rgtn = b.rgtn 							    ");
		query.append("	 AND	b.recordStatus = 'A'                            ");
		query.append("	 AND	a.txnRefNo= ? 									");
		query.append("	 AND	a.sendGroupId		= ?				 	");
		query.append("	 AND	a.sendRoleId IN						            ");
		query.append("				(SELECT roleId FROM role_mst	            ");
		query.append("				WHERE roleType = 'SEND')                    ");
		query.append("	 )										                ");
		query.append("	 ORDER BY a.bookingDate ASC, a.rgtn, b.recordStatus     ");

		params.add(rgtn);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);

		try {
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			Logger.log("getSenderKYCDetails:\nquery : " + query + "\n params" + params + "\n result " + result.size(), "StatusInquiryDaemon.java","StatusInquiryDaemon", null, Logger.INFO);
		} catch (Throwable t) {
			Logger.log("Error in getSenderKYCDetails", "StatusInquiryDaemon.java", "StatusInquiryDaemon", t, Logger.CRITICAL);
		} finally {
			params = null;
			paramTypes = null;
			query = null;
		}

		return result;
	}

	public ArrayList getClientId(String rgtn, String groupId) {
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();

		query.append(" SELECT 								");
		query.append("		a.groupId,	   					");// 0
		query.append("		a.userId,						");// 1
		query.append("		a.loginId,						");// 2
		query.append("		a.requestType,	   				");// 3
		query.append("		a.responseID,					");// 4
		query.append("		a.success,						");// 5
		query.append("		a.message						");// 6
		query.append("	FROM 								");
		query.append("		TxnRationalFxDtls a	,			");
		query.append("		Transactions t					");
		query.append("	WHERE 								");
		query.append("	    a.groupId 	  = t.sendGroupId	");
		query.append("	AND a.loginId 	  = t.sendLoginId	");
		query.append("	AND a.userId 	  = t.sendUserId	");
		query.append("	AND t.txnRefNo 	  = ?				");
		query.append("	AND t.sendGroupId 	  = ?			");
		query.append("	AND a.success 	  = 'true'			");
		query.append("	AND a.requestType = 'Client'		");

		params.add(rgtn);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);

		try 
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			Logger.log("getClientId:\nQuery: "+query+"\nParams:"+params+"\nResult: "+result.size(), "StatusInquiryDaemon.java", "StatusInquiryDaemon", null, Logger.INFO);
		} 
		catch (Throwable t) 
		{
			Logger.log("Error in getClientId : ", "StatusInquiryDaemon.java", "StatusInquiryDaemon", t, Logger.CRITICAL);
		} 
		finally {
			params = null;
			paramTypes = null;
			query = null;
		}
		return result;
	}

	public ArrayList getKYCId(String rgtn, String groupId) {
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();

		query.append(" SELECT 								");
		query.append("		a.groupId,	   					");// 0
		query.append("		a.userId,						");// 1
		query.append("		a.loginId,						");// 2
		query.append("		a.requestType,	   				");// 3
		query.append("		a.responseID,					");// 4
		query.append("		a.success,						");// 5
		query.append("		a.message						");// 6
		query.append("	FROM 								");
		query.append("		TxnRationalFxDtls a,			");
		query.append("		Transactions t					");
		query.append("	WHERE 								");
		query.append("	    a.groupId 	  = t.sendGroupId	");
		query.append("	AND a.loginId 	  = t.sendLoginId	");
		query.append("	AND a.userId 	  = t.sendUserId	");
		query.append("	AND t.txnRefNo 	  = ?				");
		query.append("	AND t.sendGroupId 	  = ?			");
		query.append("	AND a.success 	  = 'true'			");
		query.append("	AND a.requestType = 'ClientKYC'		");

		params.add(rgtn);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);

		try 
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			Logger.log("getKYCId:\nquery : "+query + " \n params : " +params +"\nReultSize: "+result.size(), "StatusInquiryDaemon.java", "StatusInquiryDaemon", null, Logger.INFO);
		} 
		catch (Throwable t) 
		{
			Logger.log("Error in getKYCId : ", "StatusInquiryDaemon.java", "StatusInquiryDaemon", t, Logger.CRITICAL);
		} 
		finally
		{
			params = null;
			paramTypes = null;
			query = null;
		}

		return result;
	}

	public boolean isSofortTxn(ArrayList txnData) {
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();
		boolean isSofortTxn = false;

		query.append(" SELECT 								");
		query.append("		rgtn	   						");
		query.append("	FROM 								");
		query.append("		TxnSofortDtls					");
		query.append("	WHERE 								");
		query.append("	    txnRefNo	 	  = ?				");

		params.add((String) txnData.get(1));
		paramTypes.add(0);

		try 
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String) txnData.get(0));
			Logger.log("isSofortTxn:\nquery : "+query + " \n params : " +params +"\nResultSize: "+result.size(), "StatusInquiryDaemon.java", "StatusInquiryDaemon", null, Logger.INFO);

			if (result != null && result.size() > 0) {
				isSofortTxn = true;
			}
		} 
		catch (Throwable t) 
		{
			Logger.log("Error in isSofortTxn : ", "StatusInquiryDaemon.java", "StatusInquiryDaemon", t,	Logger.CRITICAL);
		} finally
		{
			params = null;
			paramTypes = null;
			query = null;
		}
		return isSofortTxn;
	}

	public String getRGRationalFXDtls(String rationalFXRequest, String api_key, String requestType, String url, String method)
	{
		String res = "";

		if (!rationalFXRequest.equals("")) {
			try {
				res = getRationalFXDetails(rationalFXRequest, url, method, api_key);
			} catch (Throwable t) {
				Logger.log("Error in RG getRationalFXDetails : \n" + t, "getRationalFXGetQuoteDtls.java", "getRationalFXGetQuoteDtls", t, Logger.CRITICAL);
			}
		}
		return res;
	}

	public String getRationalFXDetails(String rationalFXRequest, String url, String method, String api_key) 
	{
		HttpURLConnection connection = null;
		BufferedReader in = null;
		OutputStreamWriter out1 = null;
		String rationalFXResponse = "";
		try 
		{
			connection = getHTTPConnection(url);
			connection.setRequestMethod(method);
			connection.setRequestProperty("Content-Type", "application/json");
			connection.setRequestProperty("api-key", api_key);
			connection.setConnectTimeout(50000);
			connection.setReadTimeout(50000);
			connection.setDoOutput(true);
			connection.setDoInput(true);
			connection.setUseCaches(false);

			if (method.equals("POST")) {
				out1 = new OutputStreamWriter(connection.getOutputStream());
				out1.write(rationalFXRequest);
				out1.flush();
			}

			if (method.equals("PUT")) {
				out1 = new OutputStreamWriter(connection.getOutputStream());
				out1.write(rationalFXRequest);
				out1.flush();
			}

			InputStream is = null;

			if (connection.getResponseCode() >= 400) {
				is = connection.getErrorStream();
			} else {
				is = connection.getInputStream();
			}

			in = new BufferedReader(new InputStreamReader(is));

			String line = "";

			while ((line = in.readLine()) != null) {
				rationalFXResponse = rationalFXResponse + line;
			}
		} catch (Exception e) {
			Logger.log("Error:2004 while calling RationalFXResponse REST Service : \n" + e, "StatusInquiryDaemon.java",	"StatusInquiryDaemon", e, Logger.CRITICAL);
		} finally {
			try {
				if (in != null) {
					in.close();
				}
				if (out1 != null) {
					out1.close();
				}
				if (connection != null) {
					connection.disconnect();
				}
			} catch (IOException e) {
				Logger.log("Error:2005 : \n" + e, "StatusInquiryDaemon.java", "StatusInquiryDaemon", e, Logger.CRITICAL);
			}
		}
		return rationalFXResponse;
	}

	protected HttpURLConnection getHTTPConnection(String astargetURL) throws IOException {
		HttpURLConnection connection = null;
		URL url = new URL(astargetURL);
		
		String proxyFlag = EnvProperties.getPropertyValue("idfcProxyFlag") == null ? "N" :	EnvProperties.getPropertyValue("idfcProxyFlag");
		
		System.out.println("rfx connection proxy flag status inq: "+proxyFlag);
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

	public int insertRationalFXData(ArrayList RFXList) {
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer insQry = new StringBuffer();
		int insertResult = -1;

		try {
			insQry.append(" INSERT INTO TxnRationalFxDtls( 	 	");
			insQry.append("		groupId,						");
			insQry.append("		userId,							");
			insQry.append("		loginId,						");
			insQry.append("		requestType,					");
			insQry.append("		request,						");
			insQry.append("		response,						");
			insQry.append("		success,						");
			insQry.append("		message,						");
			insQry.append("		responseID,						");
			insQry.append("		status,							");
			insQry.append("		errorCode,						");
			insQry.append("		error,							");
			insQry.append("		rgtn,							");
			insQry.append("		nickName,						");
			insQry.append("		createdDate ) VALUES (			");
			insQry.append("		? , ? , ? , ? , ? , ? , ? , ? , ? , ? , ? , ? , ? , ? , GETDATE())	 ");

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
			params.add((String) RFXList.get(11));
			paramTypes.add(0);
			params.add((String) RFXList.get(12));
			paramTypes.add(0);
			params.add((String) RFXList.get(13));
			paramTypes.add(0);

			try {
				insertResult = repository.executeQuery(insQry, params, paramTypes, (String) RFXList.get(0));
				Logger.log(" insertRationalFXData Request Type : " + ((String) RFXList.get(3)) + "\n insQry : " + insQry+ "\n params : " + params + "\n insertResult : " + insertResult, "StatusInquiryDaemon.java", "StatusInquiryDaemon", null, Logger.INFO);
			} catch (Throwable t) {
				Logger.log("Error in insertRationalFXData", "StatusInquiryDaemon.java", "StatusInquiryDaemon", t, Logger.CRITICAL);
				insertResult = -1;
			}
		} catch (Throwable t) {
			Logger.log("Error in insertRationalFXData", "StatusInquiryDaemon.java", "StatusInquiryDaemon", t, Logger.CRITICAL);
			insertResult = -1;
		} finally {
			params = null;
			paramTypes = null;
			insQry = null;
		}
		return insertResult;
	}

}
