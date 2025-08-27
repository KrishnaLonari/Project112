package com.api.remitGuru.component.domain;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.api.remitGuru.component.util.EncryptionDecryption;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;
import com.avenue.Controllers.LastMileH2HAPI;
import com.avenue.Entity.InitiatePaymentBulkTxnDTO;
import com.avenue.Entity.InitiatePaymentResponseData;
import com.avenue.Entity.InitiatePaymentResponseEntity;

public class InitiatePaymentDaemon {

	com.api.remitGuru.web.controller.SQLRepositoryController repository = new com.api.remitGuru.web.controller.SQLRepositoryController();
	String groupId = "IDFCIN", loginId="", userId="";
	String initiatePaymentURL = EnvProperties.getPropertyValue("initiatePaymentURL") == null ? "" :	EnvProperties.getPropertyValue("initiatePaymentURL");


	public void executeInitiatePaymentDaemon() {
		Logger.log("InitiatePaymentDaemon started at " + (new Date()), "InitiatePaymentDaemon.java", "InitiatePaymentDaemon", null, Logger.INFO);
		processInitiatePayment();
		Logger.log("InitiatePaymentDaemon stopped at " + (new Date()), "InitiatePaymentDaemon.java", "InitiatePaymentDaemon", null, Logger.INFO);
	}


	private void processInitiatePayment() {
		LastMileH2HAPI lastMileH2HApi = new LastMileH2HAPI();
		ArrayList<InitiatePaymentBulkTxnDTO> initiateBulkTxnDTO ;
		List<InitiatePaymentResponseData> bulkResponseData;
		InitiatePaymentResponseEntity resEnt;
		InitiatePaymentResponseData resData;
		ArrayList<ArrayList<String>> responseDataAL = new  ArrayList<ArrayList<String>>();

		String  corporateRefNo ="", paymentType ="", transferAmount ="", transactionDate ="", beneficiaryIFSC ="", beneBankName ="", beneBankAddr1 = "", beneBankAddr2 ="", beneBankAddr3 = "",
				beneficiaryAccountType ="", beneficiaryAccountNo ="",  beneficiaryName ="", beneficiaryLName = "", beneficiaryAddress1 ="",
				beneficiaryAddress2 ="", beneficiaryAddress3 ="", beneficiaryZIPCode ="", beneficiaryEmail ="",
				beneficiaryMobileNo ="", shipmentDate ="", vpaAddress ="", iECode ="", panCard ="", purposeID ="", 
				invoiceNumber ="", serviceUtilizeCntry ="", remitterName ="", remitterLName = "",  remitterID ="", remitterAddress1 ="", 
				remitterAddress2 ="", remitterAddress3 ="", remitterZIPCode ="", remitterEmail ="", remitterMobileNo ="", 
				remitterCountry ="", txnProcessType="", reservedFieldD1 ="", reservedFieldD2 ="", reservedFieldD3 ="", reservedFieldD4 ="",
				reservedFieldD5 ="", rgtn="", errorMsg="",resCorporateRefNo="",resUtrNo="",
				resTransactionDate="",resStatusCode="",resTransactionStatus="",resBeneficiaryNameMatch="",resResponseDtTm="",
				resStatusRemarks="",resReservedFieldD1="",resReservedFieldD2="",resReservedFieldD3="",resReservedFieldD4="",
				resReservedFieldD5="", rgtnList="", txnRefList="",txnRefNo="", rgtncomma=" , ", reqType = "initiatePaymentApi", orgnlReqId="", remitterAccountNo = "", senderBankName = "", sortCode = "";
		try
		{
			ArrayList getTxns155 = new ArrayList();
			getTxns155 = getTxns155();

			if(getTxns155 != null && getTxns155.size() > 0)
			{
				for(int i = 0; i < getTxns155.size(); i++) 
				{
					rgtnList=""; txnRefList=""; rgtncomma="";
					initiateBulkTxnDTO = new ArrayList<InitiatePaymentBulkTxnDTO>();
					
					//if(getTxns155.size() == 1 || i == getTxns155.size()-1)
						//rgtncomma="";
					String[] temp1 = (String[]) getTxns155.get(i);
					loginId = temp1[3] == null ? "" : temp1[3];
					userId = temp1[4] == null ? "" : temp1[4];

					rgtn = temp1[0] == null ? "" : temp1[0];
					rgtnList = rgtnList+rgtn+rgtncomma;

					ArrayList txnData = getTxnData(rgtn);
					if(txnData != null && txnData.size() > 0)
					{
						for(int j =0; j< txnData.size(); j++) 
						{	
							SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ssaa");
							String [] temp = (String[])txnData.get(j);
							corporateRefNo = temp[28] == null ? "" : temp[28];
							paymentType    = "6";
							transferAmount = temp[18] == null ? "" : temp[18];
							transactionDate = "";//temp[11] == null ? "" : temp[11];
							transactionDate = "";//sdf.format(new SimpleDateFormat("dd MMM yyyy HH:mm").parse(transactionDate));
							beneficiaryIFSC = temp[29] == null ? "" : temp[29];
							beneficiaryAccountType = "10";
							beneficiaryAccountNo = temp[30] == null ? "" : temp[30];
							beneBankName = temp[31] == null ? "" : temp[31];
							beneBankAddr1 = temp[51] == null ? "" : temp[51];
							beneBankAddr2 = temp[52] == null ? "" : temp[52];
							beneBankAddr3 = temp[53] == null ? "" : temp[53];
							
							String decAccNo = "";
							try
							{
								EncryptionDecryption encDec = EncryptionDecryption.getEncryptionDecryption();
								decAccNo = encDec.decryptString(beneficiaryAccountNo.trim());
							}
							catch(Throwable t)
							{
								decAccNo = beneficiaryAccountNo;
								Logger.log("Error while decrypting data in initiate payment : "+beneficiaryAccountNo, "InitiatePaymentDaemon.java", "InitiatePaymentDaemon", t, Logger.CRITICAL);
							}
							
							beneficiaryAccountNo = decAccNo;
								
							
							beneficiaryName = (temp[13] == null ? "" : temp[13]);
							beneficiaryLName = (temp[15] == null ? "" : temp[15]);
							beneficiaryAddress1 = temp[59] == null ? "NA" : (temp[59].equals("") ? "NA" : temp[59]);
							beneficiaryAddress2 = temp[56] == null ? "" : temp[56];
							beneficiaryAddress3 = temp[57] == null ? "" : temp[57];
							beneficiaryZIPCode = temp[54] == null ? "" : temp[54];
							beneficiaryEmail = temp[65] == null ? "" : temp[65];
							beneficiaryMobileNo = temp[66] == null ? (paymentType.equals("6") ? "+91-9019119201" : "") : ((temp[66].trim().equals("") && paymentType.equals("6")) ? "+91-9019119201" : temp[66]);
							txnRefList=txnRefList+corporateRefNo+rgtncomma;

							try
							{
								ArrayList sndrKycDtls = getSenderKycDetails(loginId);
								if(sndrKycDtls != null && sndrKycDtls.size() > 0)
								{
									panCard = ((String[])sndrKycDtls.get(0))[0];
									panCard = panCard == null ? "" : panCard;
								}
							}
							catch(Throwable t)
							{
								Logger.log("Error calling getSenderKycDetails", "InitiatePaymentDaemon.java", "InitiatePaymentDaemon", t, Logger.CRITICAL);
							}

							purposeID = temp[34].trim() == null ? "" : temp[34].trim();
							Logger.log("purposeID before validation: "+purposeID, "InitiatePaymentDaemon.java", "InitiatePaymentDaemon", null, Logger.INFO);
							
							try
							{
								ArrayList purposeMasterDtls = getPurposeMasterDtls(purposeID);
								if(purposeMasterDtls != null && purposeMasterDtls.size() > 0)
								{
									purposeID = ((String[])purposeMasterDtls.get(0))[0];
									purposeID = purposeID == null ? "" : purposeID;
								}
							}
							catch(Throwable t)
							{
								Logger.log("Error calling getPurposeMasterDtls", "InitiatePaymentDaemon.java", "InitiatePaymentDaemon", t, Logger.CRITICAL);
							}
							
							if(purposeID.equalsIgnoreCase(""))
							{
								purposeID = "61";
							}

							remitterName = temp[5] == null ? "" : temp[5];
							remitterLName = (temp[7] == null ? "" : temp[7]);
							remitterAddress1 = temp[35] == null ? "" : temp[35] + (temp[50] == null ? "" : " "+temp[50]);
							remitterAddress2 = temp[38] == null ? "" : temp[38];
							remitterAddress3 = temp[41] == null ? "" : temp[41];
							remitterZIPCode = temp[40] == null ? "" : temp[40];
							remitterEmail = temp[47] == null ? "" : temp[47];
							remitterMobileNo = "+"+(temp[48] == null ? "" : temp[48]);
							if(remitterMobileNo.indexOf("-") > -1)
							{
								//remitterMobileNo = remitterMobileNo.substring(remitterMobileNo.indexOf("-")+1, remitterMobileNo.length());
							}
							remitterCountry = temp[39] == null ? "" : temp[39];
							txnProcessType = "DR";
							remitterAccountNo = temp[68] == null ? "" : temp[68];
							
							String encAccNo = "", tempAccNo = "";
							tempAccNo = remitterAccountNo;
							try
							{
								EncryptionDecryption encDec = EncryptionDecryption.getEncryptionDecryption();
								encAccNo = encDec.decryptString(tempAccNo.trim());
							}
							catch(Throwable t)
							{
								encAccNo = tempAccNo;
								Logger.log("Error while encrypting data", "InitiatePaymentDaemon.jsp", "InitiatePaymentDaemon", t, Logger.CRITICAL);
							}
							
							remitterAccountNo = encAccNo;
							
							senderBankName = temp[69] == null ? "" : temp[69];
							reservedFieldD1 = temp[69] == null ? "" : temp[69];
							
							sortCode = temp[70] == null ? "" : temp[70];

							Logger.log("corporateRefNo: "+corporateRefNo+" paymentType: "+paymentType+" transferAmount: "+transferAmount+
									" transactionDate: "+transactionDate+" beneficiaryIFSC: "+beneficiaryIFSC+" beneBankName: "+beneBankName+" beneBankAddr1: "+beneBankAddr1+" beneBankAddr2: "+beneBankAddr2+" beneBankAddr3: "+beneBankAddr3+" beneficiaryAccountType: "+beneficiaryAccountType+
									" beneficiaryAccountNo: "+beneficiaryAccountNo+" beneficiaryName: "+beneficiaryName+" beneficiaryLName: "+beneficiaryLName+" beneficiaryAddress1: "+beneficiaryAddress1+
									" beneficiaryAddress2: "+beneficiaryAddress2+" beneficiaryAddress3: "+beneficiaryAddress3+
									" beneficiaryZIPCode: "+beneficiaryZIPCode+" beneficiaryEmail: "+beneficiaryEmail+
									" beneficiaryMobileNo: "+beneficiaryMobileNo+" shipmentDate: "+shipmentDate+" vpaAddress: "+vpaAddress+
									" iECode: "+iECode+" panCard: "+panCard+" purposeID: "+purposeID+" invoiceNumber: "+invoiceNumber+
									" serviceUtilizeCntry: "+serviceUtilizeCntry+" remitterName: "+remitterName+" remitterLName: "+remitterLName+" remitterID: "+remitterID+
									" remitterAddress1: "+remitterAddress1+" remitterAddress2: "+remitterAddress2+" remitterAddress3: "+remitterAddress3+
									" remitterZIPCode: "+remitterZIPCode+" remitterEmail: "+remitterEmail+" remitterMobileNo: "+remitterMobileNo+
									" remitterCountry: "+remitterCountry+" reservedFieldD1: "+reservedFieldD1+" reservedFieldD2: "+reservedFieldD2+
									" reservedFieldD3: "+reservedFieldD3+" reservedFieldD4: "+reservedFieldD4+" reservedFieldD5: "+reservedFieldD5+" remitterAccountNo: "+remitterAccountNo+" senderBankName: "+senderBankName+" sortCode: "+sortCode,
									"InitiatePaymentDaemon.java", "InitiatePaymentDaemon", null, Logger.INFO);

							String beneficiaryMName = "";
							String remitterMName = "";
							
							initiateBulkTxnDTO.add(new InitiatePaymentBulkTxnDTO(corporateRefNo, paymentType, transferAmount, transactionDate, beneficiaryIFSC, beneBankName, beneBankAddr1, beneBankAddr2, beneBankAddr3, 
									beneficiaryAccountType, beneficiaryAccountNo, beneficiaryName, beneficiaryMName, beneficiaryLName, beneficiaryAddress1, 
									beneficiaryAddress2, beneficiaryAddress3, beneficiaryZIPCode, beneficiaryEmail, 
									beneficiaryMobileNo, shipmentDate, vpaAddress, iECode, panCard, purposeID, 
									invoiceNumber, serviceUtilizeCntry, remitterName, remitterMName, remitterLName, remitterID, remitterAccountNo, remitterAddress1, 
									remitterAddress2, remitterAddress3, remitterZIPCode, remitterEmail, remitterMobileNo, 
									remitterCountry, txnProcessType, reservedFieldD1, reservedFieldD2, reservedFieldD3, reservedFieldD4, reservedFieldD5));
						}
					}
					else 
					{
						Logger.log("TransactionData Not Found for rgtn:"+rgtn, "InitiatePaymentDaemon.java", "InitiatePaymentDaemon", null, Logger.INFO);
					}
					Logger.log("initiateBulkTxnDTO for all Txns155: "+initiateBulkTxnDTO.toString(), "InitiatePaymentDaemon.java", "InitiatePaymentDaemon", null, Logger.INFO);

					String initiatePaymentRequest = lastMileH2HApi.getInitiatePaymentRequest(initiateBulkTxnDTO);
					Logger.log("Request of Initiate Payment: \n"+initiatePaymentRequest, "InitiatePaymentDaemon.java", "InitiatePaymentDaemon", null, Logger.INFO);

					String clientResponse = lastMileH2HApi.sendRequestToClient(initiatePaymentURL, initiatePaymentRequest, "application/json");
					Logger.log("Response of Initiate Payment: \n"+clientResponse, "InitiatePaymentDaemon.java", "InitiatePaymentDaemon", null,Logger.INFO);

					if(clientResponse != null && !clientResponse.equals(""))
					{
						resEnt = new InitiatePaymentResponseEntity();
						resEnt = lastMileH2HApi.getInitiatePaymentResponse(clientResponse);
						errorMsg =  resEnt.getExpMsg() == null ? "": resEnt.getExpMsg();
						if(errorMsg.equals("") || errorMsg == null) 
						{
							bulkResponseData = new ArrayList<InitiatePaymentResponseData>();
							
							orgnlReqId = resEnt.getInitiatePaymentResponse().getResponseHeader().getReqId();
							bulkResponseData = resEnt.getInitiatePaymentResponse().getResponseData();
							if (bulkResponseData != null && bulkResponseData.size() > 0) 
							{
								for(int r=0; r < bulkResponseData.size(); r++)
								{
									responseDataAL = new ArrayList<ArrayList<String>>();
									resData = new InitiatePaymentResponseData();
									ArrayList<String> responseData = new ArrayList<String>();

									resData = bulkResponseData.get(r);
									resCorporateRefNo = resData.getCorporateRefNo() == null ? "": resData.getCorporateRefNo();
									resUtrNo = resData.getUtrNo() == null ? "": resData.getUtrNo();
									resTransactionDate = resData.getTransactionDate() == null ? "": resData.getTransactionDate();
									resStatusCode = resData.getStatusCode() == null ? "": resData.getStatusCode();
									resTransactionStatus = resData.getTransactionStatus() == null ? "": resData.getTransactionStatus();
									resBeneficiaryNameMatch = resData.getBeneficiaryNameMatch() == null ? "": resData.getBeneficiaryNameMatch();
									resResponseDtTm = resData.getResponseDtTm() == null ? "": resData.getResponseDtTm();
									resStatusRemarks = resData.getStatusRemarks() == null ? "": resData.getStatusRemarks();
									resReservedFieldD1 = resData.getReservedFieldD1() == null ? "": resData.getReservedFieldD1();
									resReservedFieldD2 = resData.getReservedFieldD2() == null ? "": resData.getReservedFieldD2();
									resReservedFieldD3 = resData.getReservedFieldD3() == null ? "": resData.getReservedFieldD3();
									resReservedFieldD4 = resData.getReservedFieldD4() == null ? "": resData.getReservedFieldD4();
									resReservedFieldD5 = resData.getReservedFieldD5() == null ? "": resData.getReservedFieldD5();

									responseData.add(resCorporateRefNo);
									responseData.add(resUtrNo);
									responseData.add(resTransactionDate);
									responseData.add(resStatusCode); //3
									responseData.add(resTransactionStatus);
									responseData.add(resBeneficiaryNameMatch);
									responseData.add(resResponseDtTm);
									responseData.add(resStatusRemarks);  //7
									responseData.add(resReservedFieldD1);
									responseData.add(resReservedFieldD2);
									responseData.add(resReservedFieldD3);
									responseData.add(resReservedFieldD4);
									responseData.add(resReservedFieldD5);

									responseDataAL.add(responseData);

									if(resStatusCode.equals("100")) 
									{
										ArrayList getRgtn = getRgtn(resCorporateRefNo);
										if(getRgtn != null && getRgtn.size() > 0)
										{
											String resRgtn = ((String[])getRgtn.get(0))[0];
											int updateTxnStatusDetails156 = updateTxnStatusDetails156(resRgtn);
										}
									}
									else
									{
										Logger.log("Different Response Code other than success: "+resStatusCode+"\t : "+resStatusRemarks, "InitiatePaymentDaemon.java", "InitiatePaymentDaemon", null, Logger.INFO);
									}
								}
								try
								{
									storeInitiatePaymentApi(groupId,loginId,userId,responseDataAL,initiatePaymentRequest,clientResponse,txnRefList,rgtnList,reqType); 

									String []txnRefNoSplit=txnRefList.split(",");
									String []rgtnSplit=rgtnList.split(",");

									for(int u=0; u <txnRefNoSplit.length; u++)
									{	
										String  txnRefTemp	=	txnRefNoSplit[u].trim();
										String  rgtnTemp	=	rgtnSplit[u].trim();	
										for(int j=0;j<responseDataAL.size();j++)
										{	
											if(responseDataAL.get(j).get(0).equals(txnRefTemp))
											{	
												Logger.log("calling storeLastMileH2HApi() for: "+responseDataAL.get(j).get(0)+"\nTxnRef: "+txnRefTemp+"\tRgtn: "+rgtnTemp+"\tOrgnlReqId: "+orgnlReqId, "InitiatePaymentDaemon.java", "InitiatePaymentDaemon", null, Logger.INFO);
												storeLastMileH2HApi(groupId,loginId,userId,responseDataAL.get(j),txnRefTemp,rgtnTemp,orgnlReqId);
												break;
											}
										}
									}
								}
								catch(Throwable t)
								{
									Logger.log("Some Exception storing in DB: ", "InitiatePaymentDaemon.java", "InitiatePaymentDaemon", t, Logger.CRITICAL);
								}
							}
						}
						else
						{
							Logger.log("Some Exception in Response: "+clientResponse+"\n ErrorMg: "+errorMsg, "InitiatePaymentDaemon.java", "InitiatePaymentDaemon", null, Logger.INFO);
						}
					}
					else
					{
						Logger.log("Response is empty in processInitiatePayment: "+clientResponse, "InitiatePaymentDaemon.java", "InitiatePaymentDaemon", null, Logger.INFO);
					}
				}
			}
			else
			{
				Logger.log("No Txns Found to be pushed in lastMile", "InitiatePaymentDaemon.java", "InitiatePaymentDaemon", null, Logger.INFO);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Exception in processInitiatePayment: ", "InitiatePaymentDaemon.java", "InitiatePaymentDaemon", t, Logger.CRITICAL);
		}
	}

	public ArrayList getTxns155()
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();			

		query.append(" SELECT																				");
		query.append(" 		t1.rgtn,																		");	//0
		query.append(" 		t1.statusCode,																	");	//1
		query.append(" 		t2.refNo,																		");	//2
		query.append(" 		t3.sendLoginId,																	");	//3
		query.append(" 		t3.sendUserId																	");	//4
		query.append(" 	From																				"); 
		query.append(" 		TransactionStatusDetails t1, TxnAmtCollectionStatusDetails t2, transactions t3	"); 
		query.append(" 	where	t1.rgtn = t2.rgtn															");
		query.append(" 	and		t1.rgtn = t3.rgtn															");
		query.append(" 	and		t1.statusCode = '155'														");
		query.append(" 	and		t2.status = 'A'																");

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			Logger.log("getTxns155 : \nselQry: "+query+"\nParams: "+params+"\nResultSize: "+result.size(), "InitiatePaymentDaemon.java", "InitiatePaymentDaemon", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTxns155 : ", "InitiatePaymentDaemon.java", "InitiatePaymentDaemon", t, Logger.CRITICAL);
		} 
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}
		return result;
	}

	public ArrayList getTxnData(String rgtn)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();			

		query.append(" SELECT									");
		query.append(" 		a.rgtn,								");//0
		query.append(" 		a.sendGroupId,						");//1
		query.append(" 		a.sendUserId,						"); 
		query.append(" 		a.sendLoginId,						");//3
		query.append(" 		a.sendRoleId,						"); 
		query.append("		c.firstName,						");//5
		query.append("		c.middleName,						");
		query.append("		c.lastName, 						");
		query.append(" 		a.sendCountryCode,					"); 
		query.append(" 		a.sendCurrencyCode,					"); 
		query.append(" 		a.sendAmount, 						");//10
		query.append(" 		CONVERT(VARCHAR, a.bookingDate, 106) + ' ' + CONVERT(VARCHAR(5), a.bookingDate, 114), ");
		query.append(" 		a.recvNickName,						");
		query.append(" 		a.recvFirstName,					");//13
		query.append(" 		a.recvMiddleName,					");
		query.append(" 		a.recvLastName, 					");//15
		query.append(" 		a.recvCountryCode,					");  
		query.append(" 		a.recvCurrencyCode,					"); 
		query.append(" 		a.recvAmount,						");//18 
		query.append(" 		a.receiveModeCode,					"); 
		query.append(" 		b.statusCode, 						");//20
		query.append(" 		d.description,	 					");		
		query.append(" 		b.recordStatus,	 					");		
		query.append(" 		b.amtArrived,	 					");
		query.append(" 	CONVERT(VARCHAR, b.amtArrivedDate, 106) + '' + CONVERT(VARCHAR(5), b.amtArrivedDate, 114), "); //24
		query.append(" 	'0' amount,			 					");		//25
		query.append(" 		g.subStatusCode, 					");//26
		query.append(" 		g.description,	 					");
		query.append(" 		a.txnRefNo,	 						");//28
		query.append(" 		a.recvMicr,	 						");//29
		query.append(" 		a.recvAccnumber,	 				");//30
		query.append(" 		a.recvBankName,	 					");//31
		query.append(" 		CONVERT(VARCHAR(19), e.dob, 120),	");//32
		query.append(" 		e.gender,		 					");//33
		query.append("		a.fircPurpose,						");//34
		query.append("		c.address1,							");//35
		query.append("		c.address2,							");//36
		query.append("		c.address3,							");//37
		query.append("		c.city,								");//38
		query.append("		c.countryCode,						");//39
		query.append("		c.zip,								");//40
		query.append("		c.state,							");//41
		query.append("		c.passportNo,						");//42
		query.append("		c.passportIssuePlace,				");//43
		query.append("		c.passportExpiryDt,					");//44
		query.append("		c.nationality,						");//45
		query.append("		c.language,							");//46
		query.append("		c.emailId,							");//47
		query.append("		c.mobile,							");//48
		query.append("		c.telNo,							");//49
		query.append("		c.street,							");//50
		query.append("		a.recvbankbranch,					");//51
		query.append("		a.recvbankcity,						");//52
		query.append("		a.recvbankstate,					");//53
		query.append("		a.recvPinCode,						");//54
		query.append("		a.recvDob,							");//55
		query.append("		a.recvCity,							");//56
		query.append("		a.recvState,						");//57
		query.append("		a.recvAccType,						");//58
		query.append("		a.recvAddress,						");//59
		query.append("		a.groupTxnFee,						");//60
		query.append("		a.custTxnFee,						");//61
		query.append("		f.frequency,						");//62
		query.append("		f.fundsSource,						");//63
		query.append("		f.organization,						");//64
		query.append("		a.recvEmailID,						");//65
		query.append("		a.recvMobileNo,						");//66
		query.append("		a.txnRefNo,							");//67
		query.append("		CASE						    	");
		query.append("			WHEN a.sendModeCode='WIRE' THEN l.bankBranch ");
		query.append("			WHEN a.sendModeCode='IBTR' THEN k.accountNo ");
		query.append("			WHEN a.sendModeCode='CIP' THEN j.accountNo  ");
		query.append("		END 'accNo',			    			"); //68
		query.append("		CASE						    				");
		query.append("			WHEN a.sendModeCode='WIRE' THEN l.bankName  ");
		query.append("			WHEN a.sendModeCode='IBTR' THEN k.bankName  ");
		query.append("			WHEN a.sendModeCode='CIP' THEN j.bankName   ");
		query.append("		END 'Bank Name',					    "); //69
		query.append("		CASE						    				");
		query.append("			WHEN a.sendModeCode='WIRE' THEN l.bankName  ");
		query.append("			WHEN a.sendModeCode='IBTR' THEN k.bankName  ");
		query.append("			WHEN a.sendModeCode='CIP' THEN j.swiftCode   ");
		query.append("		END 'Swift Code'					    "); //70
		query.append(" 	FROM				 					");		
		query.append(" 		Transactions a LEFT JOIN SenderOtherDetails f ON a.sendGroupId = f.groupId AND a.sendUserId = f.userId AND a.sendLoginId  = f.loginId");
		query.append("		LEFT JOIN TxnCipDtls j ON a.rgtn = j.rgtn	    ");
		query.append("		LEFT JOIN TxnIbtrDtls k ON a.rgtn = k.rgtn	    ");
		query.append("		LEFT JOIN TxnWireDtls l ON a.rgtn = l.rgtn,	    ");
		query.append(" 		TransactionStatusDetails b LEFT JOIN SubStatus g ON b.subStatusCode = g.subStatusCode,");
		query.append(" 		Sender c,	 						");
		query.append(" 		Status d,	 						");
		query.append(" 		UserMaster e	 					");
		query.append(" 	WHERE				 					");		
		query.append(" 		a.sendGroupId = ?					");
		query.append(" AND	a.rgtn = ?							");
		query.append(" AND	a.rgtn = b.rgtn 					");
		query.append(" AND	a.sendGroupId = c.groupId			");
		query.append(" AND	a.sendUserId = c.userId				");
		query.append(" AND	a.sendLoginId  = c.loginId			");
		query.append(" AND	a.sendGroupId = e.groupId			");
		query.append(" AND	a.sendUserId = e.userId				");
		query.append(" AND	a.sendLoginId  = e.loginId			");
		query.append(" AND	b.statusCode = d.statusCode			");
		query.append(" AND	b.recordStatus = 'A'				");

		params.add(groupId);
		paramTypes.add(0);
		params.add(rgtn);
		paramTypes.add(0);

		try
		{
			Logger.log("query : "+query + " \n params : " +params , "InitiatePaymentDaemon.java", "InitiatePaymentDaemon", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRFXTxnData : ", "InitiatePaymentDaemon.java", "InitiatePaymentDaemon", t, Logger.CRITICAL);
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}
		return result;
	}

	public ArrayList getSenderKycDetails(String loginId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();			

		query.append(" SELECT									");
		query.append(" 		panNo								");
		query.append(" 	From									"); 
		query.append(" 		SenderKYCDetails					"); 
		query.append(" 	where	loginId=?						");

		params.add(loginId);
		paramTypes.add(0);
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			Logger.log("getSenderKycDetails:\nQuery: "+query+"\nParams: "+params+"\nResultSize: "+result.size(), "InitiatePaymentDaemon.java", "InitiatePaymentDaemon", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getSenderKycDetails : ", "InitiatePaymentDaemon.java", "InitiatePaymentDaemon", t, Logger.CRITICAL);
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}
		return result;

	}
	
	public ArrayList getPurposeMasterDtls(String purposeID)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();			

		query.append(" SELECT						");
		query.append(" 		lmPurposeId				");
		query.append(" 	From						"); 
		query.append(" 		purposeMaster			"); 
		query.append(" 	where	purposeName = ?		");

		params.add(purposeID);
		paramTypes.add(0);
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			Logger.log("getPurposeMasterDtls:\nQuery: "+query+"\nParams: "+params+"\nResultSize: "+result.size(), "InitiatePaymentDaemon.java", "InitiatePaymentDaemon", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getPurposeMasterDtls : ", "InitiatePaymentDaemon.java", "InitiatePaymentDaemon", t, Logger.CRITICAL);
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}
		return result;

	}

	public int updateTxnStatusDetails156(String rgtn)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry				= new StringBuffer();
		int updateResult				= -1;

		try
		{	
			updQry.append("	UPDATE TransactionStatusDetails								");
			updQry.append("	SET															");
			updQry.append("		STATUSCODE = '156',										");
			updQry.append("		STATUSREMARKS = 'Transaction Submitted to lastMile',	");
			updQry.append("		UPDATEDBY = 'SYSTEM',									");
			updQry.append("		UPDATEDDATE = getDate(),								");
			updQry.append("		AUTHORIZEDBY = 'SYSTEM',								");
			updQry.append("		AUTHORIZEDDATE = getDate()								");
			updQry.append("	WHERE														");
			updQry.append("		RGTN = ?												");

			params.add(rgtn); //rgtn
			paramTypes.add(0);

			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,groupId);
				Logger.log("updateTxnStatusDetails156 updQry: "+updQry+"\n params :"+params+"\n updateResult:"+updateResult, "InitiatePaymentDaemon.java", "InitiatePaymentDaemon", null, Logger.INFO);
			}
			catch (Throwable t) 
			{
				updateResult = -1;
				Logger.log("Error in Inside updateTxnStatusDetails156 : " + t, "InitiatePaymentDaemon.java", "InitiatePaymentDaemon", t, Logger.CRITICAL);
			}
		}
		catch(Throwable t)
		{
			updateResult = -1;
			Logger.log("Error in updateTxnStatusDetails156 : " + t, "InitiatePaymentDaemon.java", "InitiatePaymentDaemon", t, Logger.CRITICAL);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			updQry 	= null;
		}
		return updateResult;
	}

	public ArrayList getRgtn(String txnRefNo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();			

		query.append(" SELECT								");
		query.append(" 		rgtn							");	//0
		query.append(" 	From								"); 
		query.append(" 		Transactions					"); 
		query.append(" 	where								");
		query.append(" 		txnRefNo = ?					");

		params.add(txnRefNo);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			Logger.log("getRgtn : \nselQry: "+query+"\nParams: "+params+"\nResultSize: "+result.size(), "InitiatePaymentDaemon.java", "InitiatePaymentDaemon", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRgtn : ", "InitiatePaymentDaemon.java", "InitiatePaymentDaemon", t, Logger.CRITICAL);
		} 
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}
		return result;
	}

	public int storeInitiatePaymentApi(String groupId,String loginId,String userId ,ArrayList responseDataAL,String initiatePaymentRequest,String clientResponse,String txnRef,String rgtn,String type)
	{ 	
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry 			= new StringBuffer();
		int result 						= -1; 			
		try
		{
			String fullRequest = initiatePaymentRequest,fullResponse =clientResponse, corporteRefNo ="",responseStatusCode ="" ,responseStatusRemark ="",tempResponseStatusCode="",status ="";

			if(responseDataAL != null && responseDataAL.size()>0)		
			{
				for(int i=0; i < responseDataAL.size(); i++)
				{	
					ArrayList bulkResponse	= (ArrayList)responseDataAL.get(i);
					String comma	= " ,";

					if(i == responseDataAL.size()-1)
						comma	= ""; 

					if(bulkResponse != null && bulkResponse.size() > 0 )
					{	
						tempResponseStatusCode  = bulkResponse.get(3).toString();
						corporteRefNo			= corporteRefNo+bulkResponse.get(0)+comma;
						responseStatusCode		= responseStatusCode+bulkResponse.get(3)+comma;
						responseStatusRemark	= responseStatusRemark+bulkResponse.get(7)+comma;

						if(tempResponseStatusCode.equalsIgnoreCase("100"))
						{
							status	=status+"success"+comma;
						}
						else
						{
							status 	=status+"error"+comma;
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
			insQry.append("		GETDATE(),	          		");//11
			insQry.append("		?,	                   	 	");//12
			insQry.append("		GETDATE(),	            	");//13
			insQry.append("		?	)			    	 	");//14

			params.add(groupId);
			paramTypes.add(0);
			params.add(userId);
			paramTypes.add(0);
			params.add(loginId);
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
			params.add(loginId);
			paramTypes.add(0);
			params.add(loginId);
			paramTypes.add(0);

			try
			{
				result = repository.executeQuery(insQry, params, paramTypes,groupId);
				Logger.log("storeInitiatePaymentApi:\nquery : "+insQry + " \n params : " +params+"\n result: "+result , "InitiatePaymentDaemon.java", "InitiatePaymentDaemon", null, Logger.INFO);
			}
			catch(Throwable t)
			{
				Logger.log("Error in storeInitiatePaymentApi : ", "InitiatePaymentDaemon.java", "InitiatePaymentDaemon", t, Logger.CRITICAL);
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
			Logger.log("Error in storeInitiatePaymentApi Reading Data : ", "InitiatePaymentDaemon.java", "InitiatePaymentDaemon", t, Logger.CRITICAL);
			result = -1;
			return result;
		}				
	}

	public int storeLastMileH2HApi(String groupIdJsp,String loginIdJsp,String userIdJsp ,ArrayList<String> responseData,String txnRef,String rgtn,String orgnlReqId)
	{ 	

		ArrayList<Object> params1		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes1	= new ArrayList<Integer>();
		StringBuffer selQuery 			= new StringBuffer();
		ArrayList selResult 			= new ArrayList();			

		selQuery.append(" SELECT						");
		selQuery.append(" 	rgtn						");
		selQuery.append(" 	from	lastMileH2HApi		");
		selQuery.append(" where		txnRefNo	= ?		");

		params1.add(txnRef);
		paramTypes1.add(0);
		try
		{	
			selResult = repository.getRepositoryItems(selQuery, params1, paramTypes1,groupIdJsp);
			Logger.log("storeLastMileH2HApi:\nquery : "+selQuery + " \n params : " +params1 +"\n result: "+selResult.size(), "InitiatePaymentDaemon.java", "InitiatePaymentDaemon", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in storeLastMileH2HApi Reading Data : ", "InitiatePaymentDaemon.java", "InitiatePaymentDaemon", t, Logger.CRITICAL);
			int result = -1;
			return result;
		}


		if(selResult.size()>0	&&	selResult!=null )
		{
			ArrayList<Object> params		= new ArrayList<Object>();
			ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
			StringBuffer updQuery 			= new StringBuffer();
			int result 						= -1;
			try
			{
				String corporteRefNo ="",responseStatusCode ="" ,responseStatusRemark ="",status ="",responseTransactionDate="";

				if(responseData != null && responseData.size()>0)		
				{
					for(int i=0; i < responseData.size(); i++)
					{	


						if(responseData != null && responseData.size() > 0 )
						{	
							corporteRefNo			= responseData.get(0).toString();
							responseStatusCode		= responseData.get(3).toString();
							responseStatusRemark	= responseData.get(7).toString();
							responseTransactionDate	= responseData.get(2).toString();
							if(responseStatusCode.equalsIgnoreCase("100"))
							{
								status	="success";
							}
							else
							{
								status 	="error";
							}
						}
					}
				}

				updQuery.append("UPDATE lastMileH2HApi	SET			");
				updQuery.append(" corporteRefNo 			=	?,  ");//1
				updQuery.append(" transactionDate			= 	?,  ");//2
				updQuery.append(" status					=	?, 	");//3
				updQuery.append(" responseStatusCode		=	?, 	");//4
				updQuery.append(" responseStatusRemark		=	?, 	");//5
				updQuery.append(" orgnlReqId				=	?, 	");//6
				updQuery.append(" updatedBy					=	?, 	");//7
				updQuery.append(" updatedDate		=	GetDate() 	");//8
				updQuery.append(" WHERE txnRefNo			=	?  	");//9


				params.add(corporteRefNo);
				paramTypes.add(0);
				params.add(responseTransactionDate);
				paramTypes.add(0);
				params.add(status);
				paramTypes.add(0);
				params.add(responseStatusCode);
				paramTypes.add(0);
				params.add(responseStatusRemark);
				paramTypes.add(0);
				params.add(orgnlReqId);
				paramTypes.add(0);
				params.add(loginIdJsp);
				paramTypes.add(0);
				params.add(txnRef);
				paramTypes.add(0);

				result = repository.executeQuery(updQuery, params, paramTypes,groupIdJsp);
				Logger.log("storeLastMileH2HApi:\nquery : "+updQuery + " \n params : " +params+"\n result: "+result , "InitiatePaymentDaemon.java", "InitiatePaymentDaemon", null, Logger.INFO);



				return result;
			}
			catch(Throwable t)
			{
				Logger.log("Error in storeLastMileH2HApi Updating Data : ", "InitiatePaymentDaemon.java", "InitiatePaymentDaemon", t, Logger.CRITICAL);
				result = -1;
				return result;
			}

		}	
		else 
		{
			ArrayList<Object> params		= new ArrayList<Object>();
			ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
			StringBuffer insQry 			= new StringBuffer();
			int result 						= -1; 			
			try
			{
				String corporteRefNo ="",responseStatusCode ="" ,responseStatusRemark ="",status ="",responseTransactionDate="";

				if(responseData != null && responseData.size()>0)		
				{
					for(int i=0; i < responseData.size(); i++)
					{	


						if(responseData != null && responseData.size() > 0 )
						{	
							corporteRefNo			= responseData.get(0).toString();
							responseStatusCode		= responseData.get(3).toString();
							responseStatusRemark	= responseData.get(7).toString();
							responseTransactionDate	= responseData.get(2).toString();
							if(responseStatusCode.equalsIgnoreCase("100"))
							{
								status	="success";
							}
							else
							{
								status 	="error";
							}
						}
					}
				}
				insQry.append("INSERT INTO lastMileH2HApi( 		");
				insQry.append("	groupId, 						");//0
				insQry.append("	userId,	  						");//1
				insQry.append("	loginId,  						");//2
				insQry.append("	rgtn,							");//3
				insQry.append("	txnRefNo,						");//4
				insQry.append(" corporteRefNo,                  ");//5
				insQry.append(" transactionDate,                ");//6
				insQry.append("	status,							");//7
				insQry.append(" responseStatusCode,				");//8
				insQry.append(" responseStatusRemark,           ");//9    
				insQry.append(" orgnlReqId,        				");//10
				insQry.append(" createdDate,                    ");//11
				insQry.append(" createdBy,                      ");//12
				insQry.append(" updatedDate,					");//13
				insQry.append(" updatedBy )                     ");//14
				insQry.append(" values                     		");           
				insQry.append("	(	?,                     		");//0
				insQry.append("		?,                     		");//1
				insQry.append("		?,                     		");//2
				insQry.append("		?,                     		");//3
				insQry.append("		?,                     		");//4
				insQry.append("		?,                     		");//5
				insQry.append("		?,		 	                ");//6
				insQry.append("		?,                     	 	");//7
				insQry.append("		?,                     	 	");//8
				insQry.append("		?,                     	 	");//9 
				insQry.append("		?,                     	 	");//10
				insQry.append("		GETDATE(),	          		");//11
				insQry.append("		?,	                   	 	");//12
				insQry.append("		GETDATE(),	            	");//13
				insQry.append("		?	)			    	 	");//14

				params.add(groupIdJsp);
				paramTypes.add(0);
				params.add(userIdJsp);
				paramTypes.add(0);
				params.add(loginIdJsp);
				paramTypes.add(0);
				params.add(rgtn);
				paramTypes.add(0);
				params.add(txnRef);
				paramTypes.add(0);
				params.add(corporteRefNo);
				paramTypes.add(0);
				params.add(responseTransactionDate);
				paramTypes.add(0);
				params.add(status);
				paramTypes.add(0);
				params.add(responseStatusCode);
				paramTypes.add(0);
				params.add(responseStatusRemark);
				paramTypes.add(0);
				params.add(orgnlReqId);
				paramTypes.add(0);
				params.add(loginIdJsp);
				paramTypes.add(0);
				params.add(loginIdJsp);
				paramTypes.add(0);

				result = repository.executeQuery(insQry, params, paramTypes,groupIdJsp);
				Logger.log("storeLastMileH2HApi:\nquery : "+insQry + " \n params : " +params+"\n result: "+result , "InitiatePaymentDaemon.java", "InitiatePaymentDaemon", null, Logger.INFO);


				return result;
			}
			catch(Throwable t)
			{
				Logger.log("Error in storeLastMileH2HApi inserting Data : ", "InitiatePaymentDaemon.java", "InitiatePaymentDaemon", t, Logger.CRITICAL);
				result = -1;
				return result;
			}

		}

	}


}
