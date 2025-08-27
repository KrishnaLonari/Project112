package com.api.remitGuru.component.domain;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;

import org.apache.commons.lang.StringUtils;

import com.api.remitGuru.component.environment.Constants;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.EventHandler;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.PromoDataObj;
import com.api.remitGuru.component.util.RGSequence;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.TransactionDataObj;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.component.util.DailyUniqueRandomNo;

public class TransactionProcessor {	
	
	private String  rgtn = "0";
	
	// TXNERR1001 = "Error in RGTN Generation."
	private String  txnErrCode = "";   //Tranasction Error Code starts from 1001 eg : TXNERR1001
	private String  txnErrMsg = "";
	private HashMap txnErrParam = new HashMap();

	ArrayList txnQuries							 = new ArrayList();
	ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
	ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();

	String [] receiverDtl = null; // holds receiver details
	
	SQLRepository repository;
	
	public TransactionProcessor(){

		repository = new SQLRepository();
	}

	public TransactionDataObj processTransaction(TransactionDataObj txnObj) {
		
		RGSequence rgSeq = new RGSequence();
		rgtn = rgSeq.generateRGTN(txnObj.getSendGroupId(), txnObj.getSendUserId(), txnObj.getSendLoginId());
		rgSeq = null;

		txnObj.setTxnRefNumber(null);
		txnObj.setRgtn(rgtn);
		
		if(rgtn != null && !rgtn.equals("0"))
		{	
			int insertResult= -1;		
			
			ArrayList recvDtl  = new ArrayList();
			ArrayList recvInfo = new ArrayList();
			
			try
			{
				recvInfo.add(txnObj.getRecvGroupId());
				recvInfo.add(txnObj.getRecvUserId());
				recvInfo.add(txnObj.getRecvLoginId());
				recvInfo.add(txnObj.getRecvNickName());
				
				Receiver receiver = new Receiver();
				
				recvDtl = receiver.getReceiverDetails(recvInfo);
			
				if(recvDtl != null && recvDtl.size() > 0)
				{
					receiverDtl = (String [])recvDtl.get(0);
				}
				
				receiver = null;
				recvInfo = null;
			}
			catch(Throwable t)
			{
				txnErrCode = "TXNERR1002";
				txnErrMsg = "Receiver Details Not Found.";

				Logger.log("Error in processTransaction getReceiverDetails for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getReceiveModeCode() + ", " + txnObj.getTransactionAmount() + ", " + txnObj.getRecvNickName() + ", " + txnObj.getRecvGroupId() + ", " + txnObj.getRecvLoginId() + ", " + txnObj.getWebName() + ", " + txnObj.getIpAddress() + ", " + txnObj.getTxnType() + "]", "TransactionProcessor.java", "Transaction", t, Logger.CRITICAL);
			}

			generateTransactionQueries(txnObj);
			
			try 
			{
				if(txnQuries != null)
				{
					Logger.log("Before executeBatch in  processTransaction : " + txnQuries + "\nparamsList : " + paramsList + "\nparamTypesList : " + paramTypesList, "TransactionProcessor.java", "Transaction", null, Logger.INFO);
	
					insertResult = repository.executeBatch(txnQuries, paramsList, paramTypesList,txnObj.getSendGroupId());
				}
			}
			catch (Throwable t) 
			{
				txnErrCode = "TXNERR1003";
				txnErrMsg = "Error in executeBatch.";

				Logger.log("Error in processTransaction for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getReceiveModeCode() + ", " + txnObj.getTransactionAmount() + ", " + txnObj.getRecvNickName() + ", " + txnObj.getRecvRoleId() + ", " + txnObj.getAchAccId() + ", " + txnObj.getWebName() + ", " + txnObj.getIpAddress() + ", " + txnObj.getTxnType() + "]", "TransactionProcessor.java", "Transaction", t, Logger.CRITICAL);
				insertResult = -1;				
			}
			finally
			{
				txnQuries = null;
				paramsList = null;
				paramTypesList = null;
			}
			
			Logger.log("After executeBatch in  processTransaction : " + insertResult, "TransactionProcessor.java", "Transaction", null, Logger.INFO);

			if(insertResult < 0)
			{
				txnErrCode = "TXNERR1003";
				txnErrMsg = "Error in executeBatch.";
				txnObj.setRgtn("0");
				txnObj.setTxnRefNumber("0");
			}
			else 
			{
				//Send Transaction Booked Mail and SMS
				EventHandler eh = new EventHandler();
				eh.setGroupId(txnObj.getSendGroupId());
				eh.setLoginId(txnObj.getSendLoginId());
				eh.setRgtn(rgtn);
				
				RGUtil rgutil = new RGUtil();
				String txnSrNo = rgutil.getSrNoFromRGTN(txnObj.getRgtn(),txnObj.getSendCountryCode());
				
				if(txnSrNo.equals("0001"))
				{	
					eh.setEventName((txnObj.getSendCountryCode() !=null ? txnObj.getSendCountryCode() +"_"+"IN"+"_" : "")+Constants.FIRST_MAIL_TXN_STATUS_101);
					eh.raiseEvent();
				}
				else
				{
					eh.setEventName((txnObj.getSendCountryCode() !=null ? txnObj.getSendCountryCode() +"_"+"IN"+"_" : "")+Constants.MAIL_TXN_STATUS_101);
					eh.raiseEvent();					
				}
				
				eh.setEventName((txnObj.getSendCountryCode() !=null ? txnObj.getSendCountryCode() +"_"+"IN"+"_" : "")+Constants.SMS_TXN_STATUS_101);				
				eh.raiseEvent();
			}
		}
		else
		{
			txnErrCode = "TXNERR1001";
			txnErrMsg = "Error in RGTN Generation.";
			txnErrParam.put("rgtn", rgtn);
			Logger.log("RGTN Generation Error for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getReceiveModeCode() + ", " + txnObj.getTransactionAmount() + ", " + txnObj.getRecvNickName() + ", " + txnObj.getRecvRoleId() + ", " + txnObj.getAchAccId() + ", " + txnObj.getWebName() + ", " + txnObj.getIpAddress() + ", " + txnObj.getTxnType() + "]", "TransactionProcessor.java", "Transaction", null, Logger.WARNING);
		}

		if(!txnErrCode.equals(""))
		{
			txnObj.setTxnErrCode(txnErrCode);
			txnObj.setTxnErrMsg(txnErrMsg);
			txnObj.setTxnErrParam(txnErrParam);
		}

		return txnObj;
	}
	
	public String getNewReferenceNumberForYearFCNR(String prefix) throws Exception 
	{ 
		ArrayList<Object> params = new ArrayList<Object>(); 
		ArrayList<Integer> paramTypes = new ArrayList<Integer>(); 
		ArrayList result = new ArrayList(); 
		StringBuffer selQry = new StringBuffer(); 
		StringBuffer insQry = new StringBuffer(); 
		String number = "1"; 
		String digiUniqueRefNo = "";
		try 
		{ 
			selQry.append(" select max(refnumber) from digittrefnumberFCNR "); 
			selQry.append(" where refnumber like ? AND"); 
			selQry.append(" refnumber > ?"); 
			
			params.add(prefix+"%");
			paramTypes.add(0);
			
			params.add(prefix);
			paramTypes.add(0);					
			try 
			{ 
				result = repository.getRepositoryItems(selQry, params, paramTypes, "IDFC"); 
				if (result != null && result.size() > 0) 
				{ 
					String[] temp =(String[])result.get(0); 
					String oldref = temp[0]; 
					if (oldref != null) 
					{ 
						number = oldref.substring(prefix.length()); //Increment by 1 number = (Integer.parseInt(number) + 1) + "";
						number = (Integer.parseInt(number) + 1) + "";
					}
				}
				digiUniqueRefNo = prefix + StringUtils.leftPad(number, 6, '0');
				params = new ArrayList<Object>(); 
				paramTypes = new ArrayList<Integer>(); 
				insQry.append(" insert into digittrefnumberFCNR (refnumber) ");
				insQry.append("	values(?) 									 ");
				params.add(digiUniqueRefNo);
				paramTypes.add(0);				
	 			Logger.log("Insert query: "+digiUniqueRefNo, "TransactionProcessor.java", "Transaction", null, Logger.INFO); 
				int insertResult = repository.executeQuery(insQry, params, paramTypes, "IDFC");
			} 
			catch (Throwable t) 
			{ 
				Logger.log("Error in getNewReferenceNumberForYear", "TransactionProcessor.java", "Transaction", t, Logger.CRITICAL); 
			}
		} 
		catch (Throwable t) 
		{ 
			Logger.log("Error in getNewReferenceNumberForYear", "TransactionProcessor.java", "Transaction", t, Logger.CRITICAL); 
		} 
		return digiUniqueRefNo; 
	}

	public String getNewReferenceNumberForYear(String prefix) throws Exception 
	{ 
		ArrayList<Object> params = new ArrayList<Object>(); 
		ArrayList<Integer> paramTypes = new ArrayList<Integer>(); 
		ArrayList result = new ArrayList(); 
		StringBuffer selQry = new StringBuffer(); 
		StringBuffer insQry = new StringBuffer(); 
		String number = "1"; 
		String digiUniqueRefNo = "";
		try 
		{ 
			selQry.append(" select max(refnumber) from digittrefnumber "); 
			selQry.append(" where refnumber like ? AND"); 
			selQry.append(" refnumber > ?"); 
			
			params.add(prefix+"%");
			paramTypes.add(0);
			
			params.add(prefix);
			paramTypes.add(0);					
			try 
			{ 
				result = repository.getRepositoryItems(selQry, params, paramTypes, "IDFC"); 
				if (result != null && result.size() > 0) 
				{ 
					String[] temp =(String[])result.get(0); 
					String oldref = temp[0]; 
					if (oldref != null) 
					{ 
						number = oldref.substring(prefix.length()); //Increment by 1 number = (Integer.parseInt(number) + 1) + "";
						number = (Integer.parseInt(number) + 1) + "";
					}
				}
				digiUniqueRefNo = prefix + StringUtils.leftPad(number, 6, '0');
				params = new ArrayList<Object>(); 
				paramTypes = new ArrayList<Integer>(); 
				insQry.append(" insert into digittrefnumber (refnumber) ");
				insQry.append("	values(?) 									 ");
				params.add(digiUniqueRefNo);
				paramTypes.add(0);				
 				Logger.log("Insert query: "+digiUniqueRefNo, "Transaction.jsp", "Transaction", null, Logger.INFO); 
				int insertResult = repository.executeQuery(insQry, params, paramTypes, "IDFC");
			} 
			catch (Throwable t) 
			{ 
				Logger.log("Error in getNewReferenceNumberForYear", "Transaction.jsp", "Transaction", t, Logger.CRITICAL); 
			}
		} 
		catch (Throwable t) 
		{ 
			Logger.log("Error in getNewReferenceNumberForYear", "Transaction.jsp", "Transaction", t, Logger.CRITICAL); 
		} 
		return digiUniqueRefNo; 
	} 
	
	public void generateTransactionQueries(TransactionDataObj txnObj) {
		
		StringBuffer insQry				= null;
		ArrayList<Object> params		= null;
		ArrayList<Integer> paramTypes	= null;

		txnQuries		= new ArrayList();
		paramsList		= new ArrayList<ArrayList<Object>>();
		paramTypesList	= new ArrayList<ArrayList<Integer>>();

		try
		{
			/*
			Insert in Trasaction Ref Number
			*/
			try
			{
				//Logger.log("In try:" + EnvProperties.getValue("GENERATE_TXN_REF_NO_FOR_COUNTRY"), "TransactionProcessor.java", "Transaction", null, Logger.INFO);
				String genTxnRef = "";
				try{
					genTxnRef = EnvProperties.getValue("GENERATE_TXN_REF_NO_FOR_COUNTRY") == null ? "" : EnvProperties.getValue("GENERATE_TXN_REF_NO_FOR_COUNTRY");
				}
				catch(Throwable t1){
					Logger.log("Error in getting value for GENERATE_TXN_REF_NO_FOR_COUNTRY", "TransactionProcessor.java", "Transaction", t1, Logger.CRITICAL);
				}
				//Logger.log("Before if:" + genTxnRef, "TransactionProcessor.java", "Transaction", null, Logger.INFO);
				if(!genTxnRef.equals(""))
				{
					String [] txnRefCntry = genTxnRef.split(",");
					//Logger.log("In if:" + txnRefCntry.length, "TransactionProcessor.java", "Transaction", null, Logger.INFO);
					boolean isCntry = false;
					String bsbNo = "";
					
					for(int t=0; t<txnRefCntry.length; t++)
					{
						if(txnObj.getSendCountryCode().equals(txnRefCntry[t]))
						{
							String txnRefNo = "";
							try{
								bsbNo = EnvProperties.getValue("BSB_NO_"+ txnObj.getSendCountryCode(), txnObj.getSendGroupId()) == null ? "" : EnvProperties.getValue("BSB_NO_"+ txnObj.getSendCountryCode(), txnObj.getSendGroupId());
							}
							catch(Throwable t1){
								Logger.log("Error in getting value for bsbno" , "TransactionProcessor.java", "Transaction", t1, Logger.CRITICAL);
							}
							
							Logger.log("bsbNo :" +bsbNo , "TransactionProcessor.java", "Transaction", null, Logger.INFO);
							
							if(bsbNo!=null && !bsbNo.equals(""))
							{
								if(txnObj.getSendCountryCode().equals("SG") && txnObj.getSendGroupId().equals("RXM"))
								{
									String randomId = new RGSequence().getRandomGenId(txnRefCntry[t], txnObj.getSendGroupId());
									if(randomId!=null && !randomId.equals(""))
									{
										txnObj.setTxnRefNumber(bsbNo + randomId);
									}								
								}
								else if(txnObj.getSendCountryCode().equals("SG"))
								{
									String txnSrNo = "";
									RGUtil rgUtil = new RGUtil();
									try
									{
										txnSrNo = rgUtil.getSrNoFromRGTN(txnObj.getRgtn(),txnObj.getSendCountryCode());
									}
									catch(Throwable t1)
									{
										Logger.log("Error in getSrNoFromRGTN" , "TransactionProcessor.java", "Transaction", t1, Logger.CRITICAL);
									}						
									
									if (txnSrNo.equals("0001"))
									{
										String randomId = new RGSequence().getRandomGenId(txnRefCntry[t], txnObj.getSendGroupId());
										if(randomId!=null && !randomId.equals(""))
										{
											txnObj.setTxnRefNumber(bsbNo + randomId + txnSrNo);
										}
									}
									else
									{
										ArrayList txnCorridorData	= new ArrayList();
										ArrayList resultLastTxn 	= new ArrayList();
										TransactionQueries objTxnQueries = new TransactionQueries();
										
										txnCorridorData.add(txnObj.getSendGroupId());
										txnCorridorData.add(txnObj.getSendLoginId());
										txnCorridorData.add(txnObj.getSendCountryCode());
										txnCorridorData.add(txnObj.getSendCurrencyCode());
										txnCorridorData.add(txnObj.getRecvCountryCode());
										txnCorridorData.add(txnObj.getRecvCurrencyCode());
										
										try
										{
											resultLastTxn = objTxnQueries.getSenderLastTxnDetail(txnCorridorData);
										}
										catch(Throwable t1)
										{
											Logger.log("Error in getSenderLastTxnDetail." , "TransactionProcessor.java", "Transaction", t1, Logger.CRITICAL);
										}
										finally
										{
											objTxnQueries = null;
											txnCorridorData = null;
										}
										if(resultLastTxn!=null && resultLastTxn.size() >0)
										{
											String [] temp = (String [])resultLastTxn.get(0);
											//txnObj.setTxnRefNumber(temp[18].substring(0,9) + txnSrNo);	
											txnObj.setTxnRefNumber(temp[18].substring(0, (7+txnObj.getSendGroupId().length())) + txnSrNo);
										}	
										else
										{
											String randomId = new RGSequence().getRandomGenId(txnRefCntry[t], txnObj.getSendGroupId());
											if(randomId!=null && !randomId.equals(""))
											{
												txnObj.setTxnRefNumber(bsbNo + randomId + txnSrNo);
											}
										}										
									}															
								}
								else if(txnObj.getSendCountryCode().equals("AU"))
								{
									DailyUniqueRandomNo dm = DailyUniqueRandomNo.getDailyUniqueRandomNoObject();
									String randomId = dm.getRandomNumber();
									if(randomId!=null && !randomId.equals(""))
									{
										txnObj.setTxnRefNumber(bsbNo + randomId);
									}																		
								}
								else
								{
									String randomId = new RGSequence().getRandomGenId(txnRefCntry[t], txnObj.getSendGroupId());
									if(randomId!=null && !randomId.equals(""))
									{
										txnObj.setTxnRefNumber(bsbNo + randomId);
									}
								}								
							}
							else
							{
								Logger.log("BSB No Match not found for: "+txnObj.getSendCountryCode(), "TransactionProcessor.java", "Transaction", null, Logger.CRITICAL);
							}								

							isCntry = true;
						}
						
						if(isCntry)
							break;
					}				
					
				}
				else
				{
					Logger.log("genTxnRef Value not found", "TransactionProcessor.java", "Transaction", null, Logger.INFO);
				}
	
				if(txnObj.getTxnRefNumber()==null || txnObj.equals(""))
				{	
					//txnObj.setTxnRefNumber(txnObj.getSendGroupId() + txnObj.getRgtn());
					if(txnObj.getIsFCNR() == null)
						txnObj.setIsFCNR("N");
					
					String digiRefNumber="";
					SimpleDateFormat sdf5 = new SimpleDateFormat("ddMMyyyy");
					String YEARMONTHDAY  = sdf5.format(new Date());
					
					if(!txnObj.getIsFCNR().equals("Y"))
					{
						try
						{
							digiRefNumber = getNewReferenceNumberForYear("INWDREMI"+YEARMONTHDAY);
						}
						catch(Throwable t)
						{
							Logger.log("Error in generating DIGI Ref No : ", "TransactionProcessor.jsp", "Transaction", t, Logger.WARNING);
						}
						Logger.log("Normal digiRefNumber:" + digiRefNumber, "TransactionProcessor.jsp", "Transaction", null, Logger.INFO);
						txnObj.setTxnRefNumber(digiRefNumber);
					}
					else
					{
						try
						{
							digiRefNumber = getNewReferenceNumberForYearFCNR("FCNR"+txnObj.getRecvCurrencyCode()+YEARMONTHDAY);
						}
						catch(Throwable t)
						{
							Logger.log("Error in generating DIGI Ref No : ", "TransactionProcessor.java", "Transaction", t, Logger.WARNING);
						}
						Logger.log("FCNR digiRefNumber:" + digiRefNumber, "TransactionProcessor.jsp", "Transaction", null, Logger.INFO);
						txnObj.setTxnRefNumber(digiRefNumber);
					}
				}
				
				Logger.log("TxnRefNumber() :" +txnObj.getTxnRefNumber() , "TransactionProcessor.java", "Transaction", null, Logger.INFO);
			}
			catch(Throwable t)
			{
				Logger.log("Error in generating txnRefNo", "TransactionProcessor.java", "Transaction", t, Logger.CRITICAL);
				txnObj.setTxnRefNumber("");
			}
			/* Insert in Trasaction Ref Number End */
			
			//Transaction Table Query
			insQry = new StringBuffer();
			
			insQry.append(" INSERT INTO Transactions (		");
			insQry.append("		rgtn,						");//0			
			insQry.append("		sendGroupId,				");
			insQry.append("		sendUserId,					");
			insQry.append("		sendLoginId,				");
			insQry.append("		sendRoleId,	  				");
			insQry.append("		sendCountryCode,			");//5
			insQry.append("		sendCurrencyCode,			");
			insQry.append("		recvCountryCode,			");
			insQry.append("		recvCurrencyCode,			");
			insQry.append("		sendModeCode,				");
			insQry.append("		programCode,				");//10
			insQry.append("		bookingDate,				");
			insQry.append("		sendAmount,					");//12
			insQry.append("		recvAmount,					");//13
			insQry.append("		conversionRate,				");
			insQry.append("		groupTxnSpread,				");
			insQry.append("		rgTxnSpread,				");
			insQry.append("		merchTxnSpread,				");
			insQry.append("		totalspread,				");
			insQry.append("		spreadflatPercFlag,			");
			insQry.append("		groupTxnFee,   				");
			insQry.append("		custTxnFee,   				");
			insQry.append("		feeFlatPercFlag,         	");
			insQry.append("		groupServiceCharge,			");
			insQry.append("		custServiceCharge,			");
			insQry.append("		serviceChargeFlatPercFlag,	");
			insQry.append("		fircFlag,					");
			insQry.append("		fircFee,					");
			insQry.append("		fircPurpose,				");
			insQry.append("		personalMsg,				");
			insQry.append("		recvGroupId,     			");
			insQry.append("		recvUserId,					");
			insQry.append("		recvLoginId,				");
			insQry.append("		recvRoleId,	  				");
			insQry.append("		recvNickName,         		");
			insQry.append("		recvFirstName,        		");
			insQry.append("		recvMiddleName,        		");
			insQry.append("		recvLastName,        		");
			insQry.append("		recvGender,           		");
			insQry.append("		recvDob,              		");
			insQry.append("		recvAddress,         		");
			insQry.append("		recvCountry,        		");
			insQry.append("		recvState,            		");
			insQry.append("		recvCity,             		");
			insQry.append("		recvPinCode,          		");
			insQry.append("		recvEmailId,            	");
			insQry.append("		recvResPhone,         		");
			insQry.append("		recvOffPhone,         		");
			insQry.append("		recvMobileNo,         		");
			insQry.append("		recvFax,              		");
			insQry.append("		receiveModeCode,			");
			insQry.append("		recvAccHolderName,       	");
			insQry.append("		recvAccNumber,        		");
			insQry.append("		recvAccType, 	 			");
			insQry.append("		recvMicr, 					");
			insQry.append("		recvBankName, 	 			");
			insQry.append("		recvBankBranch, 	 		");
			insQry.append("		recvBankCity, 	 			");
			insQry.append("		recvBankState, 	 			");
			insQry.append("		recvIsSameBank,				");
			insQry.append("		recvNearestLogisticCity,	");
			insQry.append("		isRiskLimitApplicable, 		");
			insQry.append("		outwardTransactionFlag, 	");
			insQry.append("		groupTransactionId,			");
			insQry.append("		isVerificationRequired,		");
			insQry.append("		expDeliveryDate,			");
			insQry.append("		txnRefNo,					");
			insQry.append("		recvSubPurpose,				");
			insQry.append("		recvBankDetails,			");
			insQry.append("		branchCode,					");
			insQry.append("		tellerLoginId,				");
			insQry.append("		channel,					");
			insQry.append("		currConvTax,				");
			insQry.append("		txnFee,						");
			insQry.append("		gst,						");
			insQry.append("		cardRate 	)				");
			insQry.append(" VALUES (						");
			insQry.append(" ? ,	? , ? , ? , ? ,         ");
			insQry.append(" ? ,	? , ? , ? , ? , ? ,     ");
			insQry.append(" GETDATE(),	? , ? , ? , ? , ");
			insQry.append(" ? ,	? , ? , ? , ? , ");
			insQry.append(" ? ,	? , ? , ? , ? , ");
			insQry.append(" ? ,	? , ? , ? , ? , ");
			insQry.append(" ? ,	? , ? , ? , ? , ");
			insQry.append(" ? ,	? , ? , ? , ? , ");
			insQry.append(" ? ,	? , ? , ? , ? , ");
			insQry.append(" ? ,	? , ? , ? , ? , ");
			insQry.append(" ? ,	? , ? , ? , ? , ");
			insQry.append(" ? ,	? , ? , ? , ? , ");
			insQry.append(" ? , ? , ? , ? , GETDATE(), ?, ?,? , ?, ?, ?, ?, ?, ?, ?) ");

			txnQuries.add(insQry.toString());

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
		
			params.add(txnObj.getRgtn());
			paramTypes.add(0);
			params.add(txnObj.getSendGroupId().toUpperCase());
			paramTypes.add(0);
			params.add(txnObj.getSendUserId());
			paramTypes.add(0);
			params.add(txnObj.getSendLoginId().toUpperCase());
			paramTypes.add(0);
			params.add(txnObj.getSendRoleId());
			paramTypes.add(0);
			params.add(txnObj.getSendCountryCode());
			paramTypes.add(0);
			params.add(txnObj.getSendCurrencyCode());
			paramTypes.add(0);
			params.add(txnObj.getRecvCountryCode());
			paramTypes.add(0);
			params.add(txnObj.getRecvCurrencyCode());
			paramTypes.add(0);
			params.add(txnObj.getSendModeCode());
			paramTypes.add(0);
			params.add(txnObj.getProgramCode());
			paramTypes.add(0);
			params.add(txnObj.getTransactionAmount());
			paramTypes.add(0);
			params.add(txnObj.getTransactionDestinationAmount());
			paramTypes.add(0);
			params.add(txnObj.getNetConversionRate());
			paramTypes.add(0);
			params.add(txnObj.getGroupTxnSpread());
			paramTypes.add(0);
			params.add(txnObj.getRgTxnSpread());
			paramTypes.add(0);
			params.add(txnObj.getMerchTxnSpread());
			paramTypes.add(0);
			params.add(txnObj.getTotalSpread());
			paramTypes.add(0);
			params.add(txnObj.getCurrRateFlatPercFlag());
			paramTypes.add(0);
			params.add(txnObj.getGroupTxnFee());
			paramTypes.add(0);
			params.add(txnObj.getCustTxnFee());
			paramTypes.add(0);
			params.add(txnObj.getFeeFlatPercFlag());
			paramTypes.add(0);
			params.add(txnObj.getGroupServiceCharge());
			paramTypes.add(0);
			params.add(txnObj.getCustServiceCharge());
			paramTypes.add(0);
			params.add(txnObj.isServiceChargeDefine() ? txnObj.getServiceChargeFlatPercFlag() : "F");
			paramTypes.add(0);
			params.add(txnObj.getFircFlag());
			paramTypes.add(0);
			params.add(txnObj.getFircFee());
			paramTypes.add(0);
			params.add(txnObj.getTransactionPurpose());
			paramTypes.add(0);
			params.add(txnObj.getTransactionPersonalMessage());
			paramTypes.add(0);
			params.add(txnObj.getRecvGroupId().toUpperCase());
			paramTypes.add(0);
			params.add(txnObj.getRecvUserId());
			paramTypes.add(0);
			params.add(txnObj.getRecvLoginId().toUpperCase());
			paramTypes.add(0);
			params.add(txnObj.getRecvRoleId());
			paramTypes.add(0);
			params.add(txnObj.getRecvNickName());
			paramTypes.add(0);
			
			params.add(receiverDtl[6]);
			paramTypes.add(0);
			params.add(receiverDtl[7]);
			paramTypes.add(0);
			params.add(receiverDtl[8]);
			paramTypes.add(0);
			params.add(receiverDtl[9]);
			paramTypes.add(0);
			params.add(receiverDtl[10]);
			paramTypes.add(0);
			params.add(receiverDtl[11]);
			paramTypes.add(0);
			params.add(receiverDtl[12]);
			paramTypes.add(0);
			params.add(receiverDtl[13]);
			paramTypes.add(0);
			params.add(receiverDtl[14]);
			paramTypes.add(0);
			params.add(receiverDtl[15]);
			paramTypes.add(0);
			params.add(receiverDtl[16]);
			paramTypes.add(0);
			params.add(receiverDtl[17]);
			paramTypes.add(0);
			params.add(receiverDtl[18]);
			paramTypes.add(0);
			params.add(receiverDtl[19]);
			paramTypes.add(0);
			params.add(receiverDtl[20]);
			paramTypes.add(0);
			params.add(receiverDtl[21]);
			paramTypes.add(0);
			params.add(receiverDtl[22]);
			paramTypes.add(0);
			params.add(receiverDtl[23]);
			paramTypes.add(0);
			params.add(receiverDtl[24]);
			paramTypes.add(0);
			params.add(receiverDtl[25]);
			paramTypes.add(0);
			params.add(receiverDtl[26]);
			paramTypes.add(0);
			params.add(receiverDtl[27]);
			paramTypes.add(0);
			params.add(receiverDtl[28]);
			paramTypes.add(0);
			params.add(receiverDtl[29]);
			paramTypes.add(0);
			params.add(receiverDtl[30]);
			paramTypes.add(0);
			params.add(receiverDtl[31]);
			paramTypes.add(0);
			params.add((txnObj.isRiskLimitApplicable()) ? "Y" : "N");
			paramTypes.add(0);
			params.add(txnObj.getOutwardTransactionFlag());
			paramTypes.add(0);
			params.add((txnObj.getGroupTransactionId() == null) ? "N.A." : txnObj.getGroupTransactionId());
			paramTypes.add(0);
			params.add((txnObj.isVerificationRequired()) ? "Y" : "N");
			paramTypes.add(0);
			params.add((txnObj.getTxnRefNumber()));
			paramTypes.add(0);
			params.add((txnObj.getRecvSubPurpose()));
			paramTypes.add(0);
			params.add((txnObj.getRecvBankDetails()));
			paramTypes.add(0);
			params.add(txnObj.getBranchCode());
			paramTypes.add(0);
			params.add(txnObj.getTellerLoginId());
			paramTypes.add(0);
			params.add(txnObj.getChannel());
			paramTypes.add(0);
			params.add(txnObj.getServTax());
			paramTypes.add(0);
			params.add(txnObj.getTotalFee());
			paramTypes.add(0);
			params.add(txnObj.getFeeTax());
			paramTypes.add(0);
			params.add(txnObj.getConversionRate());
			paramTypes.add(0);
			/*params.add(txnObj.getIsFCNR());
			paramTypes.add(0);*/
			
			Logger.log("generateTransactionQueries : " + insQry.toString() + "\nparams : " + params, "TransactionProcessor.java", "Transaction", null, Logger.INFO);

			paramsList.add(params);
			paramTypesList.add(paramTypes);
			//Transaction Table Query
			
			//Transaction KYC Calling Detail Query
			if(txnObj.isKycTimePresent())
			{
				insQry = new StringBuffer();
				
				insQry.append(" INSERT INTO TransactionKYCCallingDetails (	");
				insQry.append("		groupId,		");			
				insQry.append("		rgtn,			");
				insQry.append("		userId,			");
				insQry.append("		loginId,		");
				insQry.append("		createdDate,	");
				insQry.append("		callingDate,	");
				insQry.append("		timeFrom,		");
				insQry.append("		timeTo,			");
				insQry.append("		timeFrom1,		");
				insQry.append("		timeTo1,		");
				
				insQry.append("		senderCallingDate,	");
				insQry.append("		senderTimeFrom,		");
				insQry.append("		senderTimeFrom1,	");
				insQry.append("		senderTimeZone)		");
				
				insQry.append(" VALUES (	");
				insQry.append(" ? ,	");
				insQry.append(" ? ,	");
				insQry.append(" ? , ");
				insQry.append(" ? ,	");
				insQry.append(" GETDATE() ,	");
				insQry.append(" ? ,	");
				insQry.append(" ? ,	");
				insQry.append(" ? ,	");
				insQry.append(" ? ,	");				
				insQry.append(" ? ,	");
				
				insQry.append(" ? ,	");
				insQry.append(" ? ,	");
				insQry.append(" ? ,	");				
				insQry.append(" ? )	");
	
				txnQuries.add(insQry.toString());
	
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
				
				params.add(txnObj.getSendGroupId());
				paramTypes.add(0);
				params.add(txnObj.getRgtn());
				paramTypes.add(0);
				params.add(txnObj.getSendUserId());
				paramTypes.add(0);
				params.add(txnObj.getSendLoginId());
				paramTypes.add(0);
				params.add(txnObj.getKycCallingDate());
				paramTypes.add(2);
				params.add(txnObj.getKycFromTime());
				paramTypes.add(0);
				params.add(txnObj.getKycToTime());
				paramTypes.add(0);
				params.add(txnObj.getKycFromTime1());
				paramTypes.add(0);
				params.add(txnObj.getKycToTime1());
				paramTypes.add(0);
				
				params.add(txnObj.getKycSenderCallingDate());
				paramTypes.add(0);
				params.add(txnObj.getKycSenderTimeFrom());
				paramTypes.add(0);
				params.add(txnObj.getKycSenderTimeFrom1());
				paramTypes.add(0);
				params.add(txnObj.getKycSenderTimeZone());
				paramTypes.add(0);
				
				Logger.log("generateTransactionQueries : " + insQry.toString() + "\nparams : " + params, "TransactionProcessor.java", "Transaction", null, Logger.INFO);
	
				paramsList.add(params);
				paramTypesList.add(paramTypes);
			}			
			//Transaction KYC Calling Detail Query
			
			//Customer Risk Limit
			if(!txnObj.isGlobalRiskLimitApplicable())
			{				
				insQry = new StringBuffer();
				
				insQry.append(" UPDATE GroupCustomerRiskLimitRules	"); 
				insQry.append("	SET isActive = 'N'				"); 
				insQry.append(" WHERE							"); 
				insQry.append("		groupId				= ?		"); 
				insQry.append(" AND	loginId				= ?		");
				insQry.append(" AND	sendCountryCode		= ?		");
				insQry.append(" AND	sendCurrencyCode	= ?		");
				insQry.append(" AND	recvCountryCode		= ?		");
				insQry.append(" AND	recvCurrencyCode	= ?		");
				insQry.append(" AND	sendModeCode		= ?		");
				insQry.append(" AND	programCode			= ?		");
				insQry.append(" AND	roleId				= ?		");
				insQry.append(" AND	isActive			= 'Y'	");
				insQry.append(" AND	allowResetFlag		= 'Y'	");
				
				txnQuries.add(insQry.toString());
				
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
				
				params.add(txnObj.getSendGroupId());
				paramTypes.add(0);
				params.add(txnObj.getSendLoginId());
				paramTypes.add(0);
				params.add(txnObj.getSendCountryCode());
				paramTypes.add(0);
				params.add(txnObj.getSendCurrencyCode());
				paramTypes.add(0);
				params.add(txnObj.getRecvCountryCode());
				paramTypes.add(0);
				params.add(txnObj.getRecvCurrencyCode());
				paramTypes.add(0);				
				params.add(txnObj.getSendModeCode());
				paramTypes.add(0);
				params.add(txnObj.getProgramCode());
				paramTypes.add(0);				
				params.add(txnObj.getSendRoleId());
				paramTypes.add(0);
				
				Logger.log("GroupCustomerRiskLimitRules : " + insQry.toString() + "\nparams : " + params, "TransactionProcessor.java", "Transaction", null, Logger.INFO);
				
				paramsList.add(params);
				paramTypesList.add(paramTypes);
			}
			
			//Customer Risk Limit
			
			//Check for SSN
			if(txnObj.getSsn() != null && !txnObj.getSsn().equals(""))
			{
				insQry		= new StringBuffer();
				
				insQry.append(" UPDATE Sender	SET		");
				insQry.append("		ssn			= ? 	");   
				insQry.append("	WHERE					");   
				insQry.append("		groupId		= ?		");   
				insQry.append("	AND	userId		= ?		");   
				insQry.append("	AND	loginId		= ?		");

				txnQuries.add(insQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
				
				params.add(txnObj.getSsn());
				paramTypes.add(0);
				params.add(txnObj.getSendGroupId());
				paramTypes.add(0);
				params.add(txnObj.getSendUserId());
				paramTypes.add(0);
				params.add(txnObj.getSendLoginId());
				paramTypes.add(0);
				
				Logger.log("generateTransactionQueries SSN : " + insQry.toString() + "\nparams : " + params, "RGTransactionProcessor.java", "Transaction", null, Logger.INFO);

				paramsList.add(params);
				paramTypesList.add(paramTypes);
			}
			//Check for SSN
			
			//Send Mode ACH/PAD Table Query
			if(txnObj.getSendModeCode().equals("ACH") || txnObj.getSendModeCode().equals("PAD"))
			{
				insQry = new StringBuffer();
			
				insQry.append(" INSERT INTO TxnAchDtls (	");
				insQry.append("		rgtn,					");			
				insQry.append("		achAccId,				");
				insQry.append("		routingNumber,			");
				insQry.append("		accountNo,				");
				insQry.append("		accountType,	  		");
				insQry.append("		bankName,				");
				insQry.append("		accountHolder,			");
				insQry.append("		isAccountVerified)		");
				insQry.append(" VALUES (					");
				insQry.append(" ? ,	");
				insQry.append(" ? ,	");
				insQry.append(" ? , ");
				insQry.append(" ? ,	");
				insQry.append(" ? ,	");
				insQry.append(" ? ,	");
				insQry.append(" ? ,	");
				insQry.append(" ? )	");

				txnQuries.add(insQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
			
				params.add(txnObj.getRgtn());
				paramTypes.add(0);
				params.add(txnObj.getAchAccId());
				paramTypes.add(0);
				params.add(txnObj.getRoutingNo());
				paramTypes.add(0);
				params.add(txnObj.getAchAccountNo());
				paramTypes.add(0);
				params.add(txnObj.getAchAccountType());
				paramTypes.add(0);
				params.add(txnObj.getAchBankName());
				paramTypes.add(0);
				params.add(txnObj.getAchAccountHolder());
				paramTypes.add(0);
				params.add(txnObj.getIsAccountVerified());
				paramTypes.add(0);
				
				//Logger.log("generateTransactionQueries ACH : " + insQry.toString() + "\nparams : " + params, "TransactionProcessor.java", "Transaction", null, Logger.INFO);

				paramsList.add(params);
				paramTypesList.add(paramTypes);
			}
			//Send Mode ACH/PAD Table Query
			
			//Send Mode WIRE Table Query
			if(txnObj.getSendModeCode().equals("WIRE"))
			{
				insQry = new StringBuffer();
			
				insQry.append(" INSERT INTO TxnWireDtls (	");
				insQry.append("		rgtn,					");			
				insQry.append("		bankName,				");
				insQry.append("		bankBranch)				");
				insQry.append(" VALUES (					");
				insQry.append(" ? ,	");
				insQry.append(" ? ,	");
				insQry.append(" ? )	");

				txnQuries.add(insQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
			
				params.add(txnObj.getRgtn());
				paramTypes.add(0);
				params.add(txnObj.getWireBankName());
				paramTypes.add(0);
				params.add(txnObj.getWireBankBranch());
				paramTypes.add(0);
				
				Logger.log("generateTransactionQueries WIRE : " + insQry.toString() + "\nparams : " + params, "RGTransactionProcessor.java", "Transaction", null, Logger.INFO);

				paramsList.add(params);
				paramTypesList.add(paramTypes);
			}
			//Send Mode WIRE Table Query

			//Send Mode IBTR Table Query
			if(txnObj.getSendModeCode().equals("IBTR"))
			{
				insQry = new StringBuffer();
			
				insQry.append(" INSERT INTO TxnIbtrDtls (	");
				insQry.append("		rgtn,					");			
				insQry.append("		bankName,				");
				insQry.append("		accountNo,				");
				insQry.append("		bankBranch,				");
				insQry.append("		traceNo,				");
				insQry.append("		swiftCode,				");
				insQry.append("		bsbCode,				");
				insQry.append("		countryCode)			");
				insQry.append(" VALUES (					");
				insQry.append(" ? ,	");
				insQry.append(" ? ,	");
				insQry.append(" ? ,	");
				insQry.append(" ? ,	");
				insQry.append(" ? ,	");
				insQry.append(" ? ,	");
				insQry.append(" ? ,	");
				insQry.append(" ? )	");

				txnQuries.add(insQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
			
				params.add(txnObj.getRgtn());
				paramTypes.add(0);
				params.add(txnObj.getIbtrBankName());
				paramTypes.add(0);
				params.add(txnObj.getIbtrAccountNo());
				paramTypes.add(0);
				params.add(txnObj.getIbtrBankBranch());
				paramTypes.add(0);
				params.add(txnObj.getTraceNo());
				paramTypes.add(0);
				//added two fields for australia 
				params.add(txnObj.getSwiftCode());
				paramTypes.add(0);
				params.add(txnObj.getBsbCode());
				paramTypes.add(0);
				params.add(txnObj.getSendCountryCode());
				paramTypes.add(0);
				
				
				Logger.log("generateTransactionQueries IBTR : " + insQry.toString() + "\nparams : " + params, "RGTransactionProcessor.java", "Transaction", null, Logger.INFO);

				paramsList.add(params);
				paramTypesList.add(paramTypes);
			}
			//Send Mode IBTR Table Query
			
			//Send Mode CIP Table Query
			if(txnObj.getSendModeCode().equals("CIP"))
			{
				insQry = new StringBuffer();
			
				insQry.append(" INSERT INTO TxnCipDtls (	");
				insQry.append("		rgtn,					");			
				insQry.append("		bankName,				");
				insQry.append("		accountNo,				");
				insQry.append("		bankBranch,				");
				insQry.append("		traceNo,				");
				insQry.append("		swiftCode,				");
				insQry.append("		bsbCode,				");
				insQry.append("		countryCode,			");
				insQry.append("		accHolderName,			");
				insQry.append("		accountType)		");
				insQry.append(" VALUES (					");
				insQry.append(" ? ,	");
				insQry.append(" ? ,	");
				insQry.append(" ? ,	");
				insQry.append(" ? ,	");
				insQry.append(" ? ,	");
				insQry.append(" ? ,	");
				insQry.append(" ? ,	");
				insQry.append(" ? ,	");
				insQry.append(" ? ,	");
				insQry.append(" ? )	");

				txnQuries.add(insQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
			
				params.add(txnObj.getRgtn());
				paramTypes.add(0);
				params.add(txnObj.getCipBankName());
				paramTypes.add(0);
				params.add(txnObj.getCipAccountNo());
				paramTypes.add(0);
				params.add(txnObj.getCipBankBranch());
				paramTypes.add(0);
				params.add(txnObj.getTraceNo());
				paramTypes.add(0);
				//added two fields for australia 
				params.add(txnObj.getSwiftCode());
				paramTypes.add(0);
				params.add(txnObj.getBsbCode());
				paramTypes.add(0);
				params.add(txnObj.getSendCountryCode());
				paramTypes.add(0);
				params.add(txnObj.getSenderAccountHolder());
				paramTypes.add(0);	
				params.add(txnObj.getAccountType());
				paramTypes.add(0);
				
				Logger.log("generateTransactionQueries CIP : " + insQry.toString() + "\nparams : " + params, "RGTransactionProcessor.java", "Transaction", null, Logger.INFO);

				paramsList.add(params);
				paramTypesList.add(paramTypes);
			}
			//Send Mode CIP Table Query
			
			//Transaction Status Details Query
			insQry = new StringBuffer();
			
			insQry.append(" INSERT INTO TransactionStatusDetails (	");
			insQry.append("		rgtn,			");			
			insQry.append("		recordStatus,	");
			insQry.append("		statusCode,		");
			insQry.append("		serviceTaxAmt,	");
			insQry.append("		eduCessTaxAmt,	");
			insQry.append("		highEduCessTaxAmt)	");
			insQry.append(" VALUES (			");
			insQry.append(" ? ,		");
			insQry.append(" 'A',	");
			
			if(txnObj.getSendModeCode().equals("ACH") || txnObj.getSendModeCode().equals("PAD"))
			{
				if((txnObj.getIsAccountVerified()).equals("Y"))
					insQry.append(" '101',	"); //Transaction Booked
				else
					insQry.append(" '102',	"); //ACH Transit Active
			}
			else
			{
				insQry.append(" '101', 	"); //Transaction Booked
			}
			
			insQry.append(" ? ,		");
			insQry.append(" ? ,		");
			insQry.append(" ?)		");

			txnQuries.add(insQry.toString());

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
		
			params.add(txnObj.getRgtn());
			paramTypes.add(0);
			
			params.add(txnObj.getServTax());
			paramTypes.add(0);
			params.add(txnObj.getEduCessTax());
			paramTypes.add(0);
			params.add(txnObj.getHighEduCessTax());
			paramTypes.add(0);
			
			Logger.log("generateTransactionQueries : " + insQry.toString() + "\nparams : " + params, "TransactionProcessor.java", "Transaction", null, Logger.INFO);

			paramsList.add(params);
			paramTypesList.add(paramTypes);
			//Transaction Status Details Query

			//Transaction Technical Details Query			
			ArrayList ipData = new ArrayList();
			ipData.add(txnObj.getIpAddress());
			ipData.add(txnObj.getSendGroupId());
			ipData.add(txnObj.getUserIPData());
			
			ArrayList ipResult = new ArrayList();
			RGUser rgUser      = new RGUser();
			
			try
			{
				ipResult = rgUser.getIPCountryStateCityZipData(ipData);
			}
			catch(Throwable t)
			{
				Logger.log("Error in processTransaction getIPCountryStateCityZipData for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getReceiveModeCode() + ", " + txnObj.getTransactionAmount() + ", " + txnObj.getRecvNickName() + ", " + txnObj.getRecvGroupId() + ", " + txnObj.getRecvLoginId() + ", " + txnObj.getWebName() + ", " + txnObj.getIpAddress() + ", " + txnObj.getTxnType() + ", " + txnObj.getIpAddress() + "]", "TransactionProcessor.java", "Transaction", t, Logger.CRITICAL);
			}
			finally
			{
				ipData = null;
			}

			insQry = new StringBuffer();
			
			insQry.append(" INSERT INTO TransactionTechnicalDetails (	");
			insQry.append("		rgtn,			");			
			insQry.append("		groupId,		");
			insQry.append("		webName,		");
			insQry.append("		txnType,		");
			
			if(ipResult != null && ipResult.size() > 0)
			{
				insQry.append("		country_code,	");
				insQry.append("		country_name,	");
				insQry.append("		region,			");
				insQry.append("		city,			");
				insQry.append("		latitude,		");
				insQry.append("		longitude,		");
				insQry.append("		zipcode,		");				
				insQry.append("		time_zone,		");
				insQry.append("		isp_name,		");
				insQry.append("		domain_name,	");
				insQry.append("		netspeed,		");
				insQry.append("		idd_code,		");
				insQry.append("		area_code,		");
			}

			insQry.append("		ipAddress)		");
			insQry.append(" VALUES (			");
			insQry.append(" ? ,	");
			insQry.append(" ? ,	");
			insQry.append(" ? ,	");
			insQry.append(" ? ,	");

			if(ipResult != null && ipResult.size() > 0)
			{
				insQry.append(" ? ,	 ? ,  ? ,  ? ,	 ? ,  ? , ");
				insQry.append(" ? ,	 ? ,  ? ,  ? ,	 ? ,  ? , ? , ");
			}

			insQry.append(" ? )	");

			txnQuries.add(insQry.toString());

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
		
			params.add(txnObj.getRgtn());
			paramTypes.add(0);
			params.add(txnObj.getSendGroupId().toUpperCase());
			paramTypes.add(0);
			params.add(txnObj.getWebName());
			paramTypes.add(0);
			params.add(txnObj.getTxnType());
			paramTypes.add(0);

			if(ipResult != null && ipResult.size() > 0)
			{				
				String ipCountryCode = ((String[]) ipResult.get(0))[2];
				
				if(ipCountryCode != null && ipCountryCode.equals("UK"))
					ipCountryCode = "GB";
				
				params.add(ipCountryCode);
				paramTypes.add(0);
				params.add(((String[]) ipResult.get(0))[3]);
				paramTypes.add(0);
				params.add(((String[]) ipResult.get(0))[4]);
				paramTypes.add(0);
				params.add(((String[]) ipResult.get(0))[5]);
				paramTypes.add(0);
				params.add(((String[]) ipResult.get(0))[6]);
				paramTypes.add(0);
				params.add(((String[]) ipResult.get(0))[7]);
				paramTypes.add(0);
				params.add(((String[]) ipResult.get(0))[8]);
				paramTypes.add(0);
				params.add(((String[]) ipResult.get(0))[9]);
				paramTypes.add(0);
				params.add(((String[]) ipResult.get(0))[10]);
				paramTypes.add(0);
				params.add(((String[]) ipResult.get(0))[11]);
				paramTypes.add(0);
				params.add(((String[]) ipResult.get(0))[12]);
				paramTypes.add(0);
				params.add(((String[]) ipResult.get(0))[13]);
				paramTypes.add(0);
				params.add(((String[]) ipResult.get(0))[14]);
				paramTypes.add(0);
			}

			params.add(txnObj.getIpAddress());
			paramTypes.add(0);

			ipResult = null;
			rgUser	 = null;
			
			Logger.log("generateTransactionQueries : " + insQry.toString() + "\nparams : " + params, "TransactionProcessor.java", "Transaction", null, Logger.INFO);

			paramsList.add(params);
			paramTypesList.add(paramTypes);
			//Transaction Technical Details Query

			//Transaction Limit Details Query
			insQry = new StringBuffer();
			
			insQry.append(" UPDATE SenderTransactionDetails 	");
			insQry.append("	SET									");			
			insQry.append("		pendingAmt = pendingAmt + ? ,	");			
			insQry.append("		pendingTxns  = pendingTxns + 1	");
			insQry.append(" WHERE 							"); 
			insQry.append("		groupId				= ?		"); 
			insQry.append(" AND	userId				= ?		");
			insQry.append(" AND	loginId				= ?		");
			insQry.append(" AND	sendCountryCode		= ?		");
			insQry.append(" AND	sendCurrencyCode	= ?		");
			insQry.append(" AND	recvCountryCode		= ?		");
			insQry.append(" AND	recvCurrencyCode	= ?		");
			insQry.append(" AND	roleId				= ?		");

			txnQuries.add(insQry.toString());

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			params.add(txnObj.getTransactionAmount());
			paramTypes.add(0);
			params.add(txnObj.getSendGroupId());
			paramTypes.add(0);
			params.add(txnObj.getSendUserId());
			paramTypes.add(0);
			params.add(txnObj.getSendLoginId());
			paramTypes.add(0);
			params.add(txnObj.getSendCountryCode());
			paramTypes.add(0);
			params.add(txnObj.getSendCurrencyCode());
			paramTypes.add(0);
			params.add(txnObj.getRecvCountryCode());
			paramTypes.add(0);
			params.add(txnObj.getRecvCurrencyCode());
			paramTypes.add(0);
			params.add(txnObj.getSendRoleId());
			paramTypes.add(0);
			
			Logger.log("generateTransactionQueries Transaction Limit Details Query : " + insQry.toString() + "\nparams : " + params, "TransactionProcessor.java", "Transaction", null, Logger.INFO);
			paramsList.add(params);
			paramTypesList.add(paramTypes);
			//Transaction Limit Details Query	
			
			RGUtil rgutil = new RGUtil();
			String txnSrNo = rgutil.getSrNoFromRGTN(txnObj.getRgtn(),txnObj.getSendCountryCode());
			
			if (txnSrNo.equals("0001"))
			{
				//User Verification Details 0001 Insert Query
				insQry 		= new StringBuffer();					
				
				insQry.append("	INSERT INTO UserVerificationDetails	    "); 
				insQry.append("           (groupId,			      		"); 
				insQry.append("           userId,			      		"); 
				insQry.append("           loginId,			      		"); 
				insQry.append("           firstName,			      	"); 
				insQry.append("           lastName,			      		"); 
				insQry.append("           dob,				      		"); 
				insQry.append("           subPremise,			      	"); 
				insQry.append("           premise,			      		"); 
				insQry.append("           subStreet,			      	"); 
				insQry.append("           street,			      		"); 
				insQry.append("           subLocality,			      	"); 
				insQry.append("           locality,			      		"); 
				insQry.append("           postTown,			      		"); 
				insQry.append("           region,			      		"); 
				insQry.append("           pinCode,			      		"); 
				insQry.append("           state,			      		"); 
				insQry.append("           emailId,			      		"); 
				insQry.append("           passportNo,			      	"); 
				insQry.append("           passportIssuePlace,		    "); 
				insQry.append("           passportExpiryDt,		      	"); 
				insQry.append("           nationality,			      	"); 
				insQry.append("           mrzLine2,			      		"); 
				insQry.append("           PassportPersonalNo,		    "); 
				insQry.append("           drivingLicenseNo,		      	"); 
				insQry.append("           income,			      		"); 
				insQry.append("           martialStatus,		      	"); 
				insQry.append("           ssn,				      		"); 
				insQry.append("           dayTimePhone,			      	"); 
				insQry.append("           workTimePhone,		      	"); 
				insQry.append("           mobile,			      		"); 
				insQry.append("           profession,			      	"); 
				insQry.append("           nameOfOrganisation,		    "); 
				insQry.append("           designation,			      	"); 
				insQry.append("           otherSourceOfIncome,		    "); 
				insQry.append("           yearsInCurrentProfession,	    "); 
				insQry.append("           houseHoldIncome,		      	"); 
				insQry.append("		  	  amountOfOtherIncome,	      	"); 
				insQry.append("           otherDetailsType,		      	"); 
				insQry.append("           otherDetailsValue,		    "); 
				insQry.append("           countryCode,			      	"); 
				insQry.append("           createdBy,			      	"); 
				insQry.append("           createdDate,			      	"); 
				insQry.append("           updatedBy,			      	"); 
				insQry.append("           updatedDate,			      	"); 
				insQry.append("           nin,				      		"); 
				insQry.append("           sin,				      		"); 
				insQry.append("           middleName,		      		"); 
				insQry.append("           callingDate,		      		"); 
				insQry.append("           callingTime,		      		"); 
				insQry.append("           callingTime1,		      		"); 
				insQry.append("           senderCallingDate,		    "); 
				insQry.append("           senderTimeFrom,		      	"); 
				insQry.append("           senderTimeFrom1,		      	"); 				
				insQry.append("           senderTimeZone,	      		"); 
				insQry.append("           uniqueIdentifierType,	      	"); 
				insQry.append("           uniqueIdentifierValue)	    "); 
				insQry.append("	  (SELECT 			      				"); 
				insQry.append("			a.groupId,		      			"); 
				insQry.append("			a.userId,		      			"); 
				insQry.append("			a.loginId,		      			"); 
				insQry.append("			a.firstName,		      		"); 
				insQry.append("			a.lastName,		      			"); 
				insQry.append("			b.dob,			      			"); 
				insQry.append("			a.address1 subPremise,			"); 
				insQry.append("			a.address2 premise,				"); 
				insQry.append("			a.address3 subStreet,		   	"); 
				insQry.append("			a.street,		      			"); 
				insQry.append("			a.address4 subLocality,			"); 
				insQry.append("			a.address5 locality,			"); 
				insQry.append("			a.city postTown,	      		"); 
				insQry.append("			'' region,		      			"); 
				insQry.append("			a.zip pinCode,		   			"); 
				insQry.append("			a.state,		      			"); 
				insQry.append("			a.emailId,		      			"); 
				insQry.append("			a.passportNo,		      		"); 
				insQry.append("			a.passportIssuePlace,	      	"); 
				insQry.append("			a.passportExpiryDt,	      		"); 
				insQry.append("			a.nationality,		      		"); 
				insQry.append("			a.mrzLine2,		      			"); 
				insQry.append("			a.PassportPersonalNo,	      	"); 
				insQry.append("			a.drivingLicenseNo,	      		"); 
				insQry.append("			a.income,		      			"); 
				insQry.append("			'' martialStatus,	      		"); 
				insQry.append("			a.ssn,			      			"); 
				insQry.append("			a.telno dayTimePhone,	   		"); 
				insQry.append("			'' workTimePhone,	      		"); 
				insQry.append("			a.mobile,		     			"); 
				insQry.append("			'' profession,		      		"); 
				insQry.append("			'' nameOfOrganisation,	      	"); 
				insQry.append("			'' designation,		      		"); 
				insQry.append("			'' otherSourceOfIncome,	      	"); 
				insQry.append("			'' yearsInCurrentProfession,  	"); 
				insQry.append("			'' houseHoldIncome,	      		"); 
				insQry.append("			'' amountOfOtherIncome,	      	"); 
				insQry.append("			'' otherDetailsType,	      	"); 
				insQry.append("			'' otherDetailsValue,	      	"); 
				insQry.append("			a.countryCode,		      		"); 
				insQry.append("			'SYSTEM' createdBy,	      		"); 
				insQry.append("			GETDATE() createdDate,	      	"); 
				insQry.append("			'SYSTEM' updatedBy,	      		"); 
				insQry.append("			GETDATE() updatedDate,	      	"); 
				insQry.append("			a.nin,			      			"); 
				insQry.append("			a.sin,			      			"); 
				insQry.append("			a.middlename,	      			"); 
				insQry.append("			c.callingDate,	      			"); 
				insQry.append("			c.timeFrom,	      				"); 
				insQry.append("			c.timeFrom1,	      			"); 
				insQry.append("			c.senderCallingDate,	      	"); 
				insQry.append("			c.senderTimeFrom,	      		"); 
				insQry.append("			c.senderTimeFrom1,	      		"); 
				insQry.append("			c.senderTimeZone,	      		"); 
				insQry.append("			a.uniqueIdentifierType,    		"); 
				insQry.append("			a.uniqueIdentifierValue   		"); 
				insQry.append("	   FROM			      					"); 
				insQry.append("			SENDER a, UserMaster b,	      	"); 
				insQry.append("			TransactionKYCCallingDetails c	");	
				insQry.append("	   WHERE 			      				"); 
				insQry.append("			a.groupId 	= b.groupId	      	"); 
				insQry.append("	   AND	a.userId 	= b.userId	   		"); 
				insQry.append("	   AND	a.loginId 	= b.loginId	      	"); 
				insQry.append("	   AND	a.groupId 	= c.groupId	      	"); 
				insQry.append("	   AND	a.userId 	= c.userId	      	"); 
				insQry.append("	   AND	a.loginId 	= c.loginId	      	"); 
				insQry.append("	   AND	a.groupId = ?		      		"); 
				insQry.append("	   AND	a.userId  = ? 					");
				insQry.append("	   AND	a.loginId = ?	     			");
				insQry.append("	   AND	c.rgtn = ? )	    			");
								
				txnQuries.add(insQry.toString());
				
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
				
				params.add(txnObj.getSendGroupId());
				paramTypes.add(0);
				params.add(txnObj.getSendUserId());
				paramTypes.add(0);
				params.add(txnObj.getSendLoginId());
				paramTypes.add(0);
				params.add(txnObj.getRgtn());
				paramTypes.add(0);
				
				paramsList.add(params);
				paramTypesList.add(paramTypes);
				
				Logger.log("generateTransactionQueries UserVerificationDetails Details Query : " + insQry.toString() + "\nparams : " + params, "TransactionProcessor.java", "Transaction", null, Logger.INFO);				
			}
			
			Boolean isNewTxn = false;
			
			if(!txnSrNo.equals("0001"))
			{
				try
				{
					isNewTxn = new GroupCustomerRiskLimit().isCustNewTxn(txnObj.getSendGroupId(), txnObj.getSendLoginId(), txnObj.getSendCountryCode());
				}
				catch(Throwable t)
				{
					Logger.log("Error in calling isCustNewTxn()", "TransactionProcessor.java", "Transaction", t, Logger.CRITICAL);				
				}
			}
						
			if(txnSrNo.equals("0001") || isNewTxn || txnObj.isVerificationRequired())
			{
				insQry 		= new StringBuffer();					
				
				insQry.append("	INSERT INTO UserVerificationRequest		"); 
				insQry.append("		   (groupId,						"); 
				insQry.append("		   userId,							"); 
				insQry.append("		   loginId,							"); 
				insQry.append("		   rgtn,							"); 
				insQry.append("		   mobileNumber,					"); 
				insQry.append("		   gender,							"); 
				insQry.append("		   forename,						"); 
				insQry.append("		   middlename,						"); 
				insQry.append("		   surname,							"); 
				insQry.append("		   emailAddress,					"); 
				insQry.append("		   ipAddress,						"); 
				insQry.append("		   dlNumber,						"); 
				insQry.append("		   dlMailSort,						"); 
				insQry.append("		   dateOfBirth,						"); 
				insQry.append("		   buildingName,					"); 
				insQry.append("		   buildingNumber,					"); 
				insQry.append("		   flatNumber,						"); 
				insQry.append("		   street,							"); 
				insQry.append("		   city,							"); 
				insQry.append("		   county,							"); 
				insQry.append("		   postCode,						"); 
				insQry.append("		   country,							"); 
				insQry.append("		   homePhone,						"); 
				insQry.append("		   nin,								"); 
				insQry.append("		   mrzLine2,						");//passportMRZ
				insQry.append("		   accNumber,						");
				insQry.append("		   accType,							");
				insQry.append("		   sortCode,						");
				insQry.append("		   bankName,						");				
				insQry.append("		   postedFlag,						"); 
				insQry.append("		   createdDate,						"); 
				insQry.append("		   sin,								"); 
				insQry.append("		   uniqueIdentifierType,			"); 
				insQry.append("		   uniqueIdentifierValue)			"); 
				insQry.append("		 (SELECT							"); 
				insQry.append("			a.groupId,						"); 
				insQry.append("			a.userId,						"); 
				insQry.append("			a.loginId,						"); 
				insQry.append("			? rgtn,							"); 
				insQry.append("			a.mobile,						"); 
				insQry.append("			b.gender,						"); 
				insQry.append("			a.firstName forename,			"); 
				insQry.append("			a.middlename,					"); 
				insQry.append("			a.lastName surname,				"); 
				insQry.append("			a.emailId emailAddress,			"); 
				insQry.append("			?,								"); //ipAddress
				insQry.append("			a.drivingLicenseNo dlNumber,	"); 
				insQry.append("			'false' dlMailSort,				"); 
				insQry.append("			b.dob dateOfBirth,				"); 
				insQry.append("			a.address2 buildingName,		"); 
				insQry.append("			a.address1 buildingNumber,		"); 
				insQry.append("			a.address3 flatNumber,			"); 
				insQry.append("			a.street street,				"); 
				insQry.append("			a.city,							"); 
				insQry.append("			a.state county,					"); 
				insQry.append("			a.zip postCode,					"); 
				insQry.append("			? ,								"); //country
				insQry.append("			a.telno homePhone,				"); 
				insQry.append("			a.nin,							"); 
				insQry.append("			a.mrzLine2 mrzLine2,			"); //passportMRZ
				insQry.append("			? ,								"); //accNumber
				insQry.append("			? ,								"); //accType
				insQry.append("			? ,								"); //sortCode
				insQry.append("			? ,								"); //bankName
				insQry.append("			'P' postedFlag,					"); 
				insQry.append("			GETDATE(),						"); 
				insQry.append("			a.sin,							"); 
				insQry.append("			a.uniqueIdentifierType,			"); 
				insQry.append("			a.uniqueIdentifierValue			"); 
				insQry.append("	   FROM									"); 
				insQry.append("			SENDER a, UserMaster b			"); 
				insQry.append("		WHERE								"); 
				insQry.append("			a.groupId = b.groupId			"); 
				insQry.append("		AND a.loginId = b.loginId			"); 
				insQry.append("		AND a.userId  = b.userId			"); 
				insQry.append("		AND	a.groupId = ?					"); 
				insQry.append("		AND	a.loginId = ?					"); 
				insQry.append("		AND	a.userId  = ?	)				");
								
				txnQuries.add(insQry.toString());
				
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
				
				params.add(txnObj.getRgtn());
				paramTypes.add(0);
				params.add(txnObj.getIpAddress());
				paramTypes.add(0);
				params.add(txnObj.getSendCountryCode());
				paramTypes.add(0);
				
				if (txnObj.getSendModeCode().equalsIgnoreCase("CIP")) {
					
					params.add(txnObj.getCipAccountNo());//accNumber
					paramTypes.add(0);				
					params.add("");//accType
					paramTypes.add(0);				
					params.add("");//sortCode
					paramTypes.add(0);				
					params.add(txnObj.getCipBankName());//bankName
					paramTypes.add(0);				
				}
				else if (txnObj.getSendModeCode().equalsIgnoreCase("IBTR")) {
					
					params.add(txnObj.getIbtrAccountNo());//accNumber
					paramTypes.add(0);				
					params.add("");//accType
					paramTypes.add(0);				
					params.add("");//sortCode
					paramTypes.add(0);				
					params.add(txnObj.getIbtrBankName());//bankName
					paramTypes.add(0);				
				}
				else if (txnObj.getSendModeCode().equalsIgnoreCase("ACH") || txnObj.getSendModeCode().equals("PAD")) {
					
					params.add(txnObj.getAchAccountNo());//accNumber
					paramTypes.add(0);				
					params.add(txnObj.getAchAccountType());//accType
					paramTypes.add(0);
					params.add(txnObj.getRoutingNo());//sortCode
					paramTypes.add(0);			
					params.add(txnObj.getAchBankName());//bankName
					paramTypes.add(0);				
				}
				else {
					
					params.add("");//accNumber
					paramTypes.add(0);				
					params.add("");//accType
					paramTypes.add(0);				
					params.add("");//sortCode
					paramTypes.add(0);				
					params.add("");//bankName
					paramTypes.add(0);				
				}
				
				params.add(txnObj.getSendGroupId());
				paramTypes.add(0);				
				params.add(txnObj.getSendLoginId());
				paramTypes.add(0);
				params.add(txnObj.getSendUserId());
				paramTypes.add(0);
				
				paramsList.add(params);
				paramTypesList.add(paramTypes);
				
				Logger.log("generateTransactionQueries UserVerificationRequest Details Query : " + insQry.toString() + "\nparams : " + params, "TransactionProcessor.java", "Transaction", null, Logger.INFO);				
			}	
			
			//Promo Details Check
			PromoDataObj promoObj = new PromoDataObj();

			promoObj.setSendGroupId(txnObj.getSendGroupId());
			promoObj.setSendUserId(txnObj.getSendUserId());
			promoObj.setSendLoginId(txnObj.getSendLoginId());
			promoObj.setPromoEvent("B");

			promoObj.setRgtn(txnObj.getRgtn());
			promoObj.setTransactionAmount(txnObj.getTransactionAmount());
			promoObj.setPromoCode(txnObj.getPromoCode() == null ? "" : txnObj.getPromoCode());

			promoObj.setSendCountryCode(txnObj.getSendCountryCode());
			promoObj.setSendCurrencyCode(txnObj.getSendCurrencyCode());
			promoObj.setRecvCountryCode(txnObj.getRecvCountryCode());
			promoObj.setRecvCurrencyCode(txnObj.getRecvCurrencyCode());
			promoObj.setSendModeCode(txnObj.getSendModeCode());
			promoObj.setProgramCode(txnObj.getProgramCode());
			promoObj.setReceiveModeCode(txnObj.getReceiveModeCode());
			promoObj.setSendRoleId(txnObj.getSendRoleId());
			
			promoObj.setRecvBankId(receiverDtl[26]);
			
			PromoCode pc = new PromoCode();
			ArrayList promoResult = new ArrayList();

			try
			{
				promoObj = pc.computePromo(promoObj);
				promoResult = promoObj.getPromoResult();
				
				if(promoResult != null && promoResult.size() > 0)
				{	
					for (int i = 0; i < promoResult.size(); i++) 
					{
						String [] temp	= (String [])promoResult.get(i);

						insQry = new StringBuffer();
							
						insQry.append(" INSERT INTO PromoBenefits (	");
						insQry.append(" rgtn,						");			
						insQry.append(" promoId,					");		
						insQry.append(" promoEvent,					");		
						insQry.append(" promoType,					");		
						insQry.append(" value,						");			
						insQry.append(" flatPercFlag,				");		
						insQry.append(" eligibilityCode,			");		
						insQry.append(" eligibilityPromoValue,		");	
						insQry.append(" eligibilityValue,			");	
						insQry.append(" promoPriority,				");		
						insQry.append(" createdDate,				");
						insQry.append(" isActive) VALUES (			");
						insQry.append(" ? ,							");
						insQry.append(" ? ,							");
						insQry.append(" ? ,							");
						insQry.append(" ? ,							");
						insQry.append(" ? ,							");
						insQry.append(" ? ,							");
						insQry.append(" ? ,							");
						insQry.append(" ? ,							");
						insQry.append(" ? ,							");
						insQry.append(" ? ,							");
						insQry.append(" GETDATE(),					");
						insQry.append(" 'Y')						");

						txnQuries.add(insQry.toString());
						
						params		= new ArrayList<Object>();
						paramTypes	= new ArrayList<Integer>();

						params.add(temp[0]);//rgtn
						paramTypes.add(0);
						params.add(temp[1]);//promoId
						paramTypes.add(0);
						params.add(temp[2]);//promoEvent
						paramTypes.add(0);
						params.add(temp[3]);//promoType
						paramTypes.add(0);
						params.add(temp[4]);//value
						paramTypes.add(0);
						params.add(temp[5]);//flatPercFlag
						paramTypes.add(0);
						params.add(temp[6]);//eligibilityCode
						paramTypes.add(0);
						params.add(temp[7]);//eligibilityPromoValue
						paramTypes.add(0);
						params.add(temp[8]);//eligibilityValue
						paramTypes.add(0);
						params.add(temp[9]);//promoPriority
						paramTypes.add(0);

						paramsList.add(params);
						paramTypesList.add(paramTypes);
					} 
				}
				
				promoResult = null;
			}
			catch(Throwable t)
			{
				Logger.log("Error in computePromo for : " + "[" + txnObj.getSendGroupId() + ", " + txnObj.getSendLoginId() + ", " + txnObj.getSendCountryCode()  + ", " + txnObj.getSendCurrencyCode()  + ", " + txnObj.getRecvCountryCode()  + ", " + txnObj.getRecvCurrencyCode() + ", " + txnObj.getSendModeCode()  + ", " + txnObj.getSendRoleId() + ", " + txnObj.getReceiveModeCode() + ", " + txnObj.getTransactionAmount() + ", " + txnObj.getRecvNickName() + ", " + txnObj.getRecvGroupId() + ", " + txnObj.getRecvLoginId() + ", " + txnObj.getWebName() + ", " + txnObj.getIpAddress() + ", " + txnObj.getTxnType() + ", " + txnObj.getPromoCode() + "]", "TransactionProcessor.java", "Transaction", t, Logger.CRITICAL);
			}	
			finally
			{
				promoResult = null;
				promoObj = null;
				pc = null;
			}
			//Promo Details Check
		}
		catch(Throwable t)
		{
			txnErrCode = "TXNERR1004";
			txnErrMsg  = "Error in generateTransactionQueries.";
			
			Logger.log("Error in generateTransactionQueries : txnQuries : " + txnQuries + "\nparamsList : " + paramsList + "\nparamTypesList : " + paramTypesList, "TransactionProcessor.java", "Transaction", t, Logger.CRITICAL);

			txnQuries		= null;
			paramsList		= null;
			paramTypesList	= null;			
		}
		finally
		{
			insQry     = null;
			params 	   = null;
			paramTypes = null;		
		}
	}
	
}
