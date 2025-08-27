/*
 * @(#)RPTransactions.java	16-Jul-2012
 *
 * Copyright 2012 Avenues. All Rights Reserved.
 * 
 * This software is the proprietary information of Avenues.
 * Use is subject to license terms.
 * 
 */

package com.api.remitGuru.component.domain;


import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.ArrayList;

import com.api.remitGuru.component.controller.TransactionHandlerBean;
import com.api.remitGuru.component.environment.Constants;
import com.api.remitGuru.component.util.EventHandler;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGSequence;
import com.api.remitGuru.component.util.dao.SQLRepository;
/**
*  Class Name:			RPTransactions

*  Class Description:	This class use to Book RP Transactions.

*  Methods List:         

*  Method Description:	

*  List of JSPs associated with this class:	 daemon

*  Version:				1.00, 16-Jul-2012

*  Author:				Avenues
*/

public class RPTransactions implements Serializable {

	/**
	 * This represents a referance of DataAccessLayer class.
	 */

	SQLRepository repository;


	/**
	 *	Default no parameter constructor
	 */

	public RPTransactions(){

		repository = new SQLRepository();
	}
	
	/**
	* This method is used to get the recurring transactions which are due for current date.
	*
	*/	
	public ArrayList getRPTransactionData(String groupId)
	{
		ArrayList rpAL					= null;
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();

		query.append(" SELECT													");
		query.append("		a.rpId,												");
		query.append(" 		a.sendGroupId,										");
		query.append("		a.sendUserId,										");
		query.append("		a.sendLoginId,										");
		query.append("		a.sendRoleId,										");
		query.append("		a.sendCountryCode,									");
		query.append("		a.sendCurrencyCode,									");
		query.append("		a.recvCountryCode,									");
		query.append("		a.recvCurrencyCode,									");
		query.append("		a.sendModeCode,										");
		query.append("		a.programCode,										");
		query.append("		a.recvGroupId,										");
		query.append("		a.recvUserId,										");
		query.append("		a.recvLoginId,										");
		query.append("		a.recvRoleId,										");
		query.append("		a.recvNickName,										");
		query.append("		a.amount,											");
		query.append("		a.achAccId,											");
		query.append("		a.routingNumber,									");
		query.append("		a.accountNo,										");
		query.append("		a.accountType,										");
		query.append("		a.bankName,											");
		query.append("		a.accountHolder,									");
		query.append("		a.purpose,											");
		query.append("		a.personalMsg,										");
		query.append("		a.status,											");
		query.append("		b.roleName AS sendRoleName,							");
		query.append("		b.roleType AS sendRoleType,							");
		query.append("		c.roleName AS recvRoleName,							");	
		query.append("		c.roleType AS recvRoleType,							");
		query.append("		d.receiveModeCode,									");		
		query.append("		'R' accStatus,										");		
		query.append("		'Y' isAccVerified,									");		
		query.append("		'RPTxn' txnType,									");		
		query.append("		'N.A.' groupTransactionId,							");		
		query.append("		'' ip,												");
		query.append("		'' bankBranch,										");
		query.append("		a.promoCode,										"); //37
		query.append("		a.exchangeRate,										"); //38
		query.append("		a.groupTxnSpread,									"); //39
		query.append("		a.isGroupSpreadApplicable,							"); //40
		query.append("		a.rgTxnSpread,										"); //41
		query.append("		a.isRGSpreadApplicable,								"); //42
		query.append("		a.totalspread,										"); //43
		query.append("		a.flatPercFlag,										"); //44
		query.append("		a.fixedRate											"); //45
		query.append(" FROM														");
		query.append("		RecurringPaymentsDetail a,							");
		query.append("		role_mst b,											");
		query.append("		role_mst c,											");
		query.append("		Receiver d											");
		query.append("	WHERE													");
		query.append("		a.sendGroupId	= ?									");
		query.append("	AND	a.recvGroupId	= d.groupId							");
		query.append("	AND a.recvUserId	= d.userId							");                    
		query.append("	AND	a.recvLoginId	= d.loginId							");                    
		query.append("	AND a.recvRoleId	= d.roleId						    ");                 
		query.append("	AND a.recvNickName	= d.nickName						");	
		query.append("	AND a.sendRoleId	= b.roleId							");
		query.append("	AND a.recvRoleId	= c.roleId							");
		query.append("	AND	a.nextDueDate		= CONVERT(VARCHAR(10),GETDATE(),121)");
		query.append("	AND	a.status			= 'A'								");		
		
		params.add(groupId);
		paramTypes.add(0);
		
		try
		{
			Logger.log("getRPTransactionData Query : " + query + "\nparams : " + params, "RPTransactions.java", "RPTransactions", null, Logger.INFO);
			rpAL = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			rpAL = null;
			Logger.log("Error in getRPTransactionData", "RPTransactions.java", "RPTransactions", t, Logger.CRITICAL);
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;
		}

		return rpAL;
	}
	
	/**
	 * This method is to check if the recurring transaction is safe to process.
	 * If yes, it will process the transaction and make entry in RPTransactions table.
	 *
	 */	
	public int checkRPTransactions(String groupId)
	{
		ArrayList rpAL					= null;
		String[] resultAL				= null;
		StringBuffer failTxn			= new StringBuffer();
		StringBuffer successTxn			= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();	
		StringBuffer insQry				= new StringBuffer();
		String status					= "";
		String serialId					= "";
		int result						= -1;
		int failedCount					= 0;	
		long startTime					= System.currentTimeMillis();
		RGSequence rgSeq  				= new RGSequence();
		TransactionHandlerBean thb		= new TransactionHandlerBean();
		
		Logger.log("**********************************START**********************************","RPTransactions.java", "RPTransactions", null, Logger.INFO);	

		try
		{
			rpAL = getRPTransactionData(groupId);
		}
		catch(Throwable t)
		{
			Logger.log("RPTransactions.java  -->  Error in checkRPTransactions() :  getRPTransactionData()", "RPTransactions.java", "RPTransactions", t, Logger.CRITICAL);
		}
					
		if(rpAL != null && rpAL.size() > 0)			
		{			
			Logger.log("Total transactions to be processed	::"+ rpAL.size(),"RPTransactions.java", "RPTransactions", null, Logger.INFO);	

			for(int i=0; i<rpAL.size(); i++)
			{
				String rpTemp[]= (String [])rpAL.get(i);

				resultAL = thb.bookTransaction(rpTemp);

				status = resultAL[1];				
				
				serialId = rgSeq.getNextRPSerialId(rpTemp[0],rpTemp[1]);

				//insert record in RPTransactions table
				insQry = new StringBuffer();			
				insQry.append(" INSERT INTO RPTransactions (	");
				insQry.append("		rpId,						");			
				insQry.append("		serialId,					");
				insQry.append("		amount,						");
				insQry.append("		bookingDate,				");
				insQry.append("		status,						");
				insQry.append("		remark,						");
				insQry.append("		rgtn	)					");
				insQry.append(" VALUES (						");
				insQry.append(" ? ,								");
				insQry.append(" ? ,								");
				insQry.append(" ? ,								");
				insQry.append(" GETDATE() ,						");
				insQry.append(" ? ,								");
				insQry.append(" ? ,								");					
				insQry.append(" ? )								");

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
			
				params.add(rpTemp[0]);//rpId
				paramTypes.add(0);
				params.add(serialId);//serial id
				paramTypes.add(0);
				params.add(rpTemp[16]);//amount
				paramTypes.add(0);				
				params.add(resultAL[1]);//status
				paramTypes.add(0);
				params.add(resultAL[2] == null ? "" :  resultAL[2]);//remark
				paramTypes.add(0);
				params.add(resultAL[0] == null ? "" : resultAL[0]);//rgtn
				paramTypes.add(0);
				
				try
				{
					result = repository.executeQuery(insQry, params, paramTypes, groupId);
				}
				catch(Throwable t)
				{
					Logger.log("RPTransactions.java : Error in checkRPTransactions execute query. rpTemp[0] : " + rpTemp[0] +  "\nserialId : " +  serialId + "\nstatus : " + status, "RPTransactions.java", "RPTransactions", t, Logger.CRITICAL);
				}
						
				//Send Recurring Transaction Booked Mail
				if(status.equals("S"))
				{
					EventHandler eh = new EventHandler();
					eh.setGroupId(rpTemp[1]);
					eh.setLoginId(rpTemp[3]);
					eh.setRgtn(resultAL[0]);
					eh.setEventName(Constants.RP_TXN_BOOKED_MAIL);								
					eh.raiseEvent();
					
					//Send RP BOOKED SMS
					eh.setEventName(Constants.RP_TXN_BOOKED_SMS);
					eh.raiseEvent();					
					successTxn.append("\n"+rpTemp[0]+"|"+ serialId + "|" + status + "|" + resultAL[0]);
				}
				else
				{
					failedCount++;
					failTxn.append("\n"+rpTemp[0]+"|"+ serialId + "|" + status + "|" + resultAL[2]);

				}		

			}

			Logger.log("Number of transactions failed	::"+ failedCount
					+"\nNumber of transactions success	::"+ (rpAL.size() - failedCount)
					+"\n-----------------------------------------------------------------------" 
					+"\nTotal Number of transactions	::"+ rpAL.size()
					+"\nSuccessful Transactions	::"+ successTxn
					+"\nFailed Transactions	::"+ failTxn
					,"RPTransactions.java", "RPTransactions", 
					null, Logger.INFO);	
		}
		else
		{				
			Logger.log("RPTransactions.java : No records found for getRPTransactionData()", "RPTransactions.java", "RPTransactions", null, Logger.INFO);
		}		
		
		rpAL		= null;
		resultAL	= null;
		failTxn		= null;
		successTxn	= null;
		params		= null;
		paramTypes	= null;	
		insQry		= null;
		status		= null;
		serialId	= null;
		rgSeq  		= null;
		thb			= null;
		
		Logger.log("Time taken by the daemon		::"+(System.currentTimeMillis() - startTime)+" ms"+"\n\n**********************************END**********************************","RPTransactions.java", "RPTransactions", null, Logger.INFO);			

		return result;
	}
	
	public ArrayList repeatRemittance(String groupId, String rgtn) 
	{
		ArrayList txnBankData = new ArrayList();
		ArrayList txnData = new ArrayList();

		String wireBankName = "" ,wireBankBranch = "" ,  ibtrBankName = "" , ibtrBankBranch = "" ,ibtrAccNumber = "", nickName = "" , sendMode = "" , receiver = "" , transferAmount = "" , purpose = "" , achAccId = "" , roleType = "" ,userId = "" ,loginId = "", sendRoleId = "", sendRoleName = "" ,recvRoleName = "" , sendRoleType = "" ,  routingNo = "" , achAccountNo = "" , achAccountType = "" , achAccountBankName = "" , achAccountHolder = "" , achRecordStatus = "", sendCountry = "", sendCurrency = "" , recvCountry = "" , recvCurrency = "";

		String [] resultAL	= new String [1];
		String [] temp = null;
		String [] txnDetails	= new String[46];
		
		ArrayList result = new ArrayList();
		
		TransactionReconciliation txnReconciliation = new TransactionReconciliation();
		TransactionQueries txnQueries = new TransactionQueries();
		Receiver recObj = new Receiver();
		Account account = new Account();
		TransactionHandlerBean txnHandlerBean = new TransactionHandlerBean();

		try
		{
			txnData = txnReconciliation.getTransactionDetailsList(groupId, rgtn);// txnReconciliationCntrl
		}
		catch (Throwable t) 
		{
			Logger.log("Error in statusTrackerDtl :: getTransactionDetailsList for rgtn : " + rgtn, "RPTransactions.java", "RPTransactions", t, Logger.CRITICAL);
			txnData = null;
		}
		
		if(txnData != null && txnData.size() > 0)
		{
			String [] tempTxn	= (String [])txnData.get(0);

			sendMode =  tempTxn[9] + "-" + tempTxn[91];
			purpose  =  tempTxn[114];
			transferAmount = tempTxn[11];
			nickName =	tempTxn[30];
			roleType =	tempTxn[34];
			userId	 =	tempTxn[2];
			loginId	 =	tempTxn[3];
			sendRoleId	 =	tempTxn[4];
			
			sendRoleType = tempTxn[32];
			sendRoleName = tempTxn[33];
			recvRoleName = tempTxn[35];
			
			sendCountry =  tempTxn[5];
			sendCurrency =  tempTxn[6];
			recvCountry =  tempTxn[7];
			recvCurrency =  tempTxn[8];
		
			if(sendMode.split("-")[0].equals("ACH") || sendMode.split("-")[0].equals("PAD"))
			{
				txnBankData = new ArrayList();

				try
				{
					txnBankData = txnQueries.getTransactionACHDetails(rgtn, groupId);// txnQueryCntrl
				}
				catch (Throwable t) 
				{
					Logger.log("Error in getTransactionDetailsList for rgtn : " + rgtn, "RPTransactions.java", "RPTransactions", t, Logger.CRITICAL);
					txnBankData = null;
				}

				if(txnBankData != null && txnBankData.size() > 0)
				{
					achAccId = ((String [])txnBankData.get(0))[1];

					if(achAccId != null  && !achAccId.equals(""))
					{
						txnBankData = new ArrayList();

						try
						{
							txnBankData = account.getAccountDtls(groupId , achAccId);// txnQueryCntrl
						}
						catch (Throwable t) 
						{
							Logger.log("Error in getAccountDtls for rgtn : " + rgtn, "RPTransactions.java", "RPTransactions", t, Logger.CRITICAL);
							txnBankData = null;
						}

						if(txnBankData != null && txnBankData.size() > 0)
						{
							routingNo = ((String [])txnBankData.get(0))[9];
							achAccountNo = ((String [])txnBankData.get(0))[10];
							achAccountType = ((String [])txnBankData.get(0))[11];
							achAccountBankName = ((String [])txnBankData.get(0))[8];
							achAccountHolder = ((String [])txnBankData.get(0))[7];
							achRecordStatus = ((String [])txnBankData.get(0))[19];
						}
					}
				}
			}
			else if(sendMode.split("-")[0].equals("WIRE"))
			{
				txnBankData = new ArrayList();

				try
				{
					txnBankData = txnQueries.getTransactionWIREDetails(rgtn, groupId);// txnQueryCntrl
				}
				catch (Throwable t) 
				{
					Logger.log("Error in getTransactionDetailsList for rgtn : " + rgtn, "RPTransactions.java", "RPTransactions", t, Logger.CRITICAL);
					txnBankData = null;
				}

				if(txnBankData != null && txnBankData.size() > 0)
				{
					wireBankName = ((String [])txnBankData.get(0))[1];
					wireBankBranch = ((String [])txnBankData.get(0))[2];
				}
			}
			else if(sendMode.split("-")[0].equals("IBTR"))
			{
				txnBankData = new ArrayList();

				try
				{
					txnBankData = txnQueries.getTransactionIBTRDetails(rgtn, groupId);// txnQueryCntrl
				}
				catch (Throwable t) 
				{
					Logger.log("Error in getTransactionIBTRDetails for rgtn : " + rgtn, "RPTransactions.java", "RPTransactions", t, Logger.CRITICAL);
					txnBankData = null;
				}

				if(txnBankData != null && txnBankData.size() > 0)
				{
					ibtrBankName = ((String [])txnBankData.get(0))[1];
					ibtrAccNumber = ((String [])txnBankData.get(0))[3];
					ibtrBankBranch = ((String [])txnBankData.get(0))[2];
				}
			}
			else if(sendMode.split("-")[0].equals("CIP"))
			{
				txnBankData = new ArrayList();

				try
				{
					txnBankData = txnQueries.getTransactionCIPDetails(rgtn, groupId);// txnQueryCntrl
				}
				catch (Throwable t) 
				{
					Logger.log("Error in getTransactionCIPDetails for rgtn : " + rgtn, "RPTransactions.java", "RPTransactions", t, Logger.CRITICAL);
					txnBankData = null;
				}

				if(txnBankData != null && txnBankData.size() > 0)
				{
					ibtrBankName = ((String [])txnBankData.get(0))[1];
					ibtrAccNumber = ((String [])txnBankData.get(0))[3];
					ibtrBankBranch = ((String [])txnBankData.get(0))[2];
				}
			}
		
			ArrayList userData = new ArrayList();
			ArrayList receiverDtls = new ArrayList();

			userData.add(groupId);
			userData.add(userId);
			userData.add(loginId);
			userData.add(nickName);

			try
			{
				receiverDtls = recObj.getReceiverDetails(userData);
			}
			catch(Throwable t)
			{
				receiverDtls = null;
				Logger.log("receiverAdd Error in getting Receiver details for modify receiver", "RPTransactions.java", "RPTransactions", t, Logger.CRITICAL);
			}

			if(receiverDtls != null && receiverDtls.size() > 0)
			{		
				temp	= (String [])receiverDtls.get(0);
				receiver =  temp[0] + "~" + temp[1] + "~" + temp[2] + "~" + temp[3] + "~" +temp[4] + "~" + temp[21]+ "~" + temp[14] + "~" + roleType + "~" +temp[12];
			}
			else
			{
				Logger.log("No Receiver Details Found ", "RPTransactions.java","RPTransactions", null, Logger.INFO);
			}

			// check receiver transferAmount

			if(!receiver.equals("") &&  (((sendMode.split("-")[0].equals("ACH") || sendMode.split("-")[0].equals("PAD")) && !achAccId.equals("") && !achAccountType.equals("") && !achAccountBankName.equals("") && !achAccountNo.equals("") && !achAccountHolder.equals("") && achRecordStatus.equals("R")) || (!sendMode.split("-")[0].equals("ACH") && !sendMode.split("-")[0].equals("PAD"))))
			{
				Logger.log("Inside if", "RPTransactions.java","RPTransactions", null, Logger.INFO);

				txnDetails[1] = (groupId == null ? "" : groupId);
				txnDetails[2] = (userId == null ? "" : userId);
				txnDetails[3] = (loginId == null ? "" : loginId);
				txnDetails[4] = (sendRoleId == null ? "" : sendRoleId);		//role id tempTxn[5]
				txnDetails[5] = (sendCountry == null ? "" : sendCountry);	//sendCountry							
				txnDetails[6] = (sendCurrency == null ? "" : sendCurrency);	//sendCurrency
				txnDetails[7] = (recvCountry == null ? "" : recvCountry);	//recvCountry							
				txnDetails[8] = (recvCurrency == null ? "" : recvCurrency);	//recvCurrency			
				
				txnDetails[9] =	(sendMode.split("-")[0] == null ? "" : sendMode.split("-")[0]);		//send mode code
				txnDetails[10]=	(sendMode.split("-")[1] == null ? "" : sendMode.split("-")[1]);		//program code						

				txnDetails[11] = (receiver.split("~")[0] == null ? "" : receiver.split("~")[0]);	//recv group id
				txnDetails[12] = (receiver.split("~")[1] == null ? "" : receiver.split("~")[1]);	//recv User id
				txnDetails[13] = (receiver.split("~")[2] == null ? "" : receiver.split("~")[2]);	//recv Login id
				txnDetails[14] = (receiver.split("~")[2] == null ? "" : receiver.split("~")[4]);	//recv Role Id
				txnDetails[15] = (receiver.split("~")[3] == null ? "" : receiver.split("~")[3]);	//recv NickName
				txnDetails[16] = (transferAmount == null ? "" : transferAmount);	//Transaction Amount 
				txnDetails[18] = (routingNo == null ? "" : routingNo);				//routing number 
				
				if(sendMode.split("-")[0].equals("ACH") || sendMode.split("-")[0].equals("PAD"))
				{	
					txnDetails[17] = (achAccId == null ? "" : achAccId);						//ach acc id	
					txnDetails[20] = (achAccountType == null ? "" : achAccountType);			//account type
					txnDetails[21] = (achAccountBankName == null ? "" : achAccountBankName);	//ach bank name 
					txnDetails[19] = (achAccountNo == null ? "" : achAccountNo)	;				//account number 
					txnDetails[22] = (achAccountHolder == null ? "" : achAccountHolder);		//acc holder name  
					txnDetails[36] = "";//bank branch
				}
				else if(sendMode.split("-")[0].equals("WIRE"))
				{
					txnDetails[21] = (wireBankName == null ? "" : wireBankName);	//bank name 
					txnDetails[36] = (wireBankBranch == null ? "" : wireBankBranch);//bank branch	
				}
				else if(sendMode.split("-")[0].equals("IBTR") || sendMode.split("-")[0].equals("CIP"))
				{
					txnDetails[21] = (ibtrBankName == null ? "" : ibtrBankName);		//bank name 
					txnDetails[19] = (ibtrAccNumber == null ? "" : ibtrAccNumber);		//account number
					txnDetails[36] = (ibtrBankBranch == null ? "" : ibtrBankBranch);	//bank branch
				}
				
				txnDetails[23] = (purpose == null ? "" : purpose);	//purpose
				txnDetails[24] = "";	// personal message
				txnDetails[25] = "";	//status
				txnDetails[26] = sendRoleName;	//role name of sender
				txnDetails[27] = sendRoleType;	//role type of sender
				txnDetails[28] = recvRoleName;//role name of receiver

				txnDetails[29] = (roleType == null ? "" : roleType);//recv role type 
				txnDetails[30] = (receiver.split("~")[5] == null ? "" : receiver.split("~")[5]);//Receive mode code 
				txnDetails[31] = (achRecordStatus == null ? "" : achRecordStatus);				//AchRecordStatus

				if(!achRecordStatus.equals(""))
					txnDetails[32] = achRecordStatus.equals("R") ? "Y" :"N";//IsAccountVerified
				else
					txnDetails[32] = "";

				txnDetails[33] = "MobileTxn";//Transaction Type
				txnDetails[34] = "N.A.";//Group txn id
				txnDetails[35] = "127.0.0.1";//Daemon IP Address
				//txnDetails[36] = "";//bank branch
				txnDetails[37] = "";//promoCode				
				
				txnDetails[38] = ""; //exchangeRate
				txnDetails[39] = ""; //groupTxnSpread
				txnDetails[40] = ""; //isGroupSpreadApplicable
				txnDetails[41] = ""; //rgTxnSpread
				txnDetails[42] = ""; //isRGSpreadApplicable
				txnDetails[43] = ""; //totalspread
				txnDetails[44] = ""; //flatPercFlag
				txnDetails[45] = "N"; //fixedRate			                   			                            

				try
				{
					resultAL = txnHandlerBean.bookTransaction(txnDetails);
				}
				catch(Throwable t)
				{
					Logger.log("Error in bookTransaction()  ", "RPTransactions.java","RPTransactions", t, Logger.CRITICAL);
					resultAL[0] = "-1";
				}
			}
			else if(receiver.equals(""))
			{
				resultAL[0] = "-2"; // receiver not found
			}
			else
			{
				Logger.log("No Txn Details Found ", "RPTransactions.java","RPTransactions", null, Logger.INFO);
			}
		}

		if(resultAL[0] != null && !resultAL[0].equals("") && !resultAL[0].equals("-1") && !resultAL[0].equals("-2"))
		 {
			result.add(resultAL[0]);	//rgtn 
			result.add(resultAL[1]);	// S 
			result.add(resultAL[2]);	//Successful
			result.add(resultAL[3]);	//Ref No 
			
			result.add(groupId);		//groupId
			result.add(sendCountry);	//sendCountry
			result.add(sendCurrency);	//sendCurrency
			result.add(recvCountry);	//recvCountry
			result.add(recvCurrency);	//recvCurrency
			result.add(sendMode);		//sendMode
			result.add(loginId);		//loginId
			result.add(transferAmount);		//transferAmount
		 }
		 else if(resultAL[0].equals("-2"))
		 {
			result.add(resultAL[0]);	//Receiver not found
		 }

		return result;
	}

	/**
	 * This main method is to start the daemon
	 *
	 */
	public static void main(String [] args)
	{
		try
		{
			SimpleDateFormat bartDateFormat = new SimpleDateFormat("EEEE-MMMM-dd-yyyy HH:mm:ss");
			java.util.Date currdt = new java.util.Date();

			String datetime = bartDateFormat.format(currdt);
			
			Logger.log("Daemon started at : " + datetime, "RPTransactions.java", "RPTransactions", null, Logger.INFO);

			RPTransactions rpt = new RPTransactions();
			rpt.checkRPTransactions(args[0]);//pass groupId
		
			datetime = bartDateFormat.format(currdt);
			
			Logger.log("Daemon stop at : " + datetime, "RPTransactions.java", "RPTransactions", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in starting RPTransactions Daemon ", "RPTransactions.java", "RPTransactions", t, Logger.CRITICAL);
		}
	}
}
