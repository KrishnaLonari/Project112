package com.api.remitGuru.component.domain;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

import com.api.remitGuru.component.util.EventHandler;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.SingXIntegrations;

public class RateAlertDaemon {
	final String LOGNAME="RateAlertDaemon.java";
	final String FILENAME="RateAlertDaemon";
	
	com.api.remitGuru.web.controller.SQLRepositoryController repository = new com.api.remitGuru.web.controller.SQLRepositoryController();
	String groupId = "IDFCIN", loginId="", userId="", url = "";
	SingXIntegrations singXIntegrations = new SingXIntegrations();
	public void executeRateAlertDaemon() {
		Logger.log("GetRationalFXGetQuoteDtlsDaemon started at " + (new Date()), LOGNAME,FILENAME, null, Logger.INFO);
		processRateAlert();
		Logger.log("GetRationalFXGetQuoteDtlsDaemon stopped at " + (new Date()), LOGNAME,FILENAME, null, Logger.INFO);
	}
	
	private void processRateAlert()
	{
		Date date = new Date();
		SimpleDateFormat formatter = new SimpleDateFormat("dd MMMM yyyy");
		String strDate = formatter.format(date);
		ArrayList getUniqueCurrencyValues = new ArrayList();
		ArrayList getExchangeRateValues = new ArrayList();
		String uniqueCurrency = "",uniqueCountry = "";
		int mailCount = 0;
		try
		{
			getUniqueCurrencyValues = getUniqueCurrency(groupId);
			
		}catch(Throwable t)
		{
			Logger.log("Error in getUniqueCurrencyValues", LOGNAME,FILENAME, t, Logger.CRITICAL);
		}

		if(getUniqueCurrencyValues != null && getUniqueCurrencyValues.size() > 0)
		{
			for(int j=0; j < getUniqueCurrencyValues.size(); j++)
			{
				ArrayList<String> userExchangeRateData = new ArrayList<String>();
				ArrayList checkRateFlagResult = new ArrayList();
				String[] tempCurr = (String[]) getUniqueCurrencyValues.get(j);
				uniqueCurrency = tempCurr[0] == null ? "" : tempCurr[0];
				uniqueCountry  = tempCurr[1] == null ? "" : tempCurr[1];

				userExchangeRateData.add(groupId);	//0
				userExchangeRateData.add(uniqueCountry);   			//1 sendCountry
				userExchangeRateData.add(uniqueCurrency);           //2 sendCurrency
				userExchangeRateData.add("IN");                     //3 recvCountry
				userExchangeRateData.add("INR");                    //4 recvCurrency
				userExchangeRateData.add("CIP");                    //5
				userExchangeRateData.add("FER");                    //6
				userExchangeRateData.add("SYSTEM");   				//7

				try
				{
					//checkRateFlagResult = checkRateFlag(userExchangeRateData);
					//Logger.log(" checkRateFlagResult size : "+ checkRateFlagResult.size()+"\n uniqueCurrency : "+uniqueCurrency, "RateAlertDaemonIDFCIN.jsp", "RateAlertDaemonIDFCIN",null, Logger.INFO);
				}
				catch(Throwable t)
				{
					Logger.log("Error while call checkRateFlag ", LOGNAME,FILENAME, t, Logger.CRITICAL);
				}
				//String Flag = "N";
				/* if(checkRateFlagResult.size() > 0 && checkRateFlagResult != null)
				{
					String[] temp1 			= (String[]) checkRateFlagResult.get(0);
					Flag					= temp1[0] == null ? "N" : temp1[0];
					Logger.log(" Flag  : "+ Flag+"\n uniqueCurrency : "+uniqueCurrency, "RateAlertDaemonIDFCIN.jsp", "RateAlertDaemonIDFCIN",null, Logger.INFO);

				} */
				
				//int FlagDisable=0;
				
		   //if(Flag.equals("Y"))
			//{	

				try
				{
					getExchangeRateValues = getExchangeRateDtls(userExchangeRateData);
					Logger.log(" getExchangeRateValues.size()  : "+ getExchangeRateValues.size(), LOGNAME,FILENAME,null, Logger.INFO);

				}
				catch(Throwable t)
				{
					Logger.log("Error in getExchangeRateValues", LOGNAME,FILENAME, t, Logger.CRITICAL);
				}
				
				//boolean DcbGFlag = false;
				//boolean DcbLFlag = false;
				//int count = 0;
				if(getExchangeRateValues != null && getExchangeRateValues.size() > 0)
				{
					DecimalFormat df = new DecimalFormat("0.00####");
//					DecimalFormat df 			= new DecimalFormat("#.00#############"); // added by Rohan Lad to match client requirement of no rounding off given on email 12/Dec/2024

					for (int i=0;i<getExchangeRateValues.size();i++)
					{
						String[] temp 			= (String[]) getExchangeRateValues.get(i);
						String conversionRate	= temp[17] == null ? "" : temp[17];
						String exchangeRate		= temp[11] == null ? "" : temp[11];
						String totalSpread		= temp[18] == null ? "" : temp[18];
						String sendCountryCode  = temp[4] == null ? "" : temp[4];
						String sendCurrencyCode = temp[5] == null ? "" : temp[5];
						String recvCountryCode  = temp[6] == null ? "" : temp[6];
						String recvCurrencyCode = temp[7] == null ? "" : temp[7];
						String userflag			= temp[16] == null ? "" : temp[16];
						String userExRateId		= temp[2] == null ? "" : temp[2];
						String mailSendCountStr	= temp[22] == null ? "0" : temp[22];
						String dateDiff			= temp[23] == null ? "" : temp[23];
						String firstName		= temp[20] == null ? "" : temp[20];
						String lastName			= temp[21] == null ? "" : temp[21];
						String mobile			= temp[24] == null ? "" : temp[24];
						String estTxnBookDate	= temp[25] == null ? "" : temp[25];
						String frequency		= temp[26] == null ? "" : temp[26];
						String startDate		= temp[27] == null ? "" : temp[27];
						String isRegistred		= temp[28] == null ? "" : temp[28];
						String custName=firstName+" "+lastName;

						boolean mailSendFlag 	= false;
						
						DecimalFormat dfExRate = new DecimalFormat("#.00##");
//						DecimalFormat dfExRate 			= new DecimalFormat("#.00#############"); // added by Rohan Lad to match client requirement of no rounding off given on email 12/Dec/2024

						if(temp[19].equalsIgnoreCase("F"))
						{
							conversionRate	= dfExRate.format(Double.parseDouble("" + conversionRate) - Double.parseDouble("" +totalSpread));
							Logger.log(" conversionRate 2  : "+ conversionRate, "RateAlertDaemonIDFCIN.jsp", "RateAlertDaemonIDFCIN",null, Logger.INFO);

						}
						else 
						{
							conversionRate = String.valueOf(Double.parseDouble(""+conversionRate) - (Double.parseDouble(""+conversionRate) * Double.parseDouble(""+totalSpread)));
											Logger.log(" conversionRate 3  : "+ conversionRate, "RateAlertDaemonIDFCIN.jsp", "RateAlertDaemonIDFCIN",null, Logger.INFO);

						}
						/*

						if(conversionRate.substring(conversionRate.indexOf('.')+1,conversionRate.length()).length() > 2)
						{
							conversionRate = conversionRate.substring(0,conversionRate.indexOf('.')+3);
						}
*/
						/* if(count == 2){
							count=0;
						}
						 */
						//if((temp[0].equals("IDFCIN")))
						//{
							/* if(Double.parseDouble(exchangeRate) <= Double.parseDouble(conversionRate) && temp[16].equals("L"))
							{
								mailSendFlag = true;
								DcbLFlag=true;
								count=count+1;
							}
							else*/
							
							if(Double.parseDouble(conversionRate) >= Double.parseDouble(exchangeRate) )
							{ 
								mailSendFlag = true;
								//DcbGFlag=true;
								//count=count+1;

							}

						//}
						Logger.log("*** RATE ALERT DAEMON DATA ***", LOGNAME,FILENAME, null, Logger.INFO);

						Logger.log(" Loginid : " + (temp[1] == null ? "" : temp[1]) +
								   "\n GroupId  : " + (temp[0] == null ? "" : temp[0])+
								   "\n sendCountryCode   : " + sendCountryCode+
								   "\n sendCurrencyCode  : " + sendCurrencyCode+
								   "\n recvCountryCode 	 : " + recvCountryCode+
								   "\n recvCurrencyCode  : " + recvCurrencyCode+
								   "\n mailSendCountStr : "+mailSendCountStr+
								   "\n mailSendFlag : "+mailSendFlag +
								   "\n dateDiff : "+dateDiff +
								   "\n Double.parseDouble(exchangeRate UserExchangeRateDBR Table): "+Double.parseDouble(exchangeRate)+
								   "\n Double.parseDouble(conversionRate GroupCurrencyRate Table) : "+Double.parseDouble(conversionRate)+
								   "\n mobile : "+mobile +
								   "\n userExRateId : "+userExRateId+
								   "\n custName : "+custName+
								   "\n estTxnBookDate : "+estTxnBookDate+
								   "\n startDate : "+startDate+
								   "\n isRegistred : "+isRegistred+
								   "\n frequency : "+frequency, LOGNAME,FILENAME, null, Logger.INFO);
						
						int mailSendCount = 0;
						mailSendCount = Integer.parseInt(mailSendCountStr);
					    boolean sendflag 	= false;
					    
						if(mailSendFlag)
						{	
							
							if(temp[0].equals("IDFCIN"))
							{
								Logger.log("mailSendCountStr :: "+mailSendCountStr +"\n dateDiff in days of last sended mail : "+dateDiff, LOGNAME,FILENAME, null, Logger.INFO);

								
								if((mailSendCount < 1) && frequency.contains("Daily"))
								{
									sendflag 	= true;
									Logger.log("CASE 1 :: for Login Id :" +temp[1]+" sendflag : "+sendflag +"\n frequency : "+frequency+"\n mailSendCount : "+mailSendCount, LOGNAME,FILENAME, null, Logger.INFO);
									
								}
								else if((mailSendCount < 2) && frequency.contains("Twice"))
								{
									sendflag 	= true;
									Logger.log("CASE 2 :: for Login Id :" +temp[1]+" sendflag : "+sendflag +"\n frequency : "+frequency+"\n mailSendCount : "+mailSendCount, LOGNAME,FILENAME, null, Logger.INFO);

								}
								else if((mailSendCount < 3) && frequency.contains("Thrice"))
								{
									sendflag 	= true;
									Logger.log("CASE 3 :: for Login Id :" +temp[1]+" sendflag : "+sendflag +"\n frequency : "+frequency+"\n mailSendCount : "+mailSendCount, LOGNAME,FILENAME, null, Logger.INFO);

								}
								
								
								if(sendflag)
								{
								
								String mailStatus="";
								
								
								try
								{
									//mailStatus = emailSentMethodIDFCIN(temp[0],temp[1],custName,df.format(Double.parseDouble(""+conversionRate)),strDate,secure,recvCurrencyCode);
									//mailStatus =  emailSentMethod(temp[0],temp[1],custName);
									
									int eventRes=-1;
									EventHandler eventHandler=new EventHandler();
									eventHandler.setGroupId(temp[0]);
									eventHandler.setLoginId(temp[1]);
									if(isRegistred!= null && isRegistred.equalsIgnoreCase("Y"))
									{
										eventHandler.setEventName("Rate_Match");
									}else {
										eventHandler.setEventName("RATE_MATCH_NRC");
									}
									eventRes = eventHandler.raiseEvent();
									
									Logger.log("eventRes  : "+eventRes, LOGNAME, FILENAME,null, Logger.INFO);
									
									mailStatus = eventRes>0 ? "true" : "false";
									
									Logger.log("mailStatus  : "+mailStatus, LOGNAME, FILENAME,null, Logger.INFO);
	
									if(mailStatus.trim().equalsIgnoreCase("true"))
									{
										mailCount++;
										mailSendCount++;
										Logger.log("mailStatus : " + mailStatus+"\n Mail Sended For IDFCIN User ==>"+temp[1]+" For  Rate : "+Double.parseDouble(exchangeRate), LOGNAME,FILENAME, null, Logger.INFO);

									}else
									{
										Logger.log("mailStatus : " + mailStatus+"\n Mail NOT Sended For IDFCIN User ==>"+temp[1]+" For  Rate : "+Double.parseDouble(exchangeRate), LOGNAME,FILENAME, null, Logger.INFO);
									}
									
								}
								catch(Throwable t)
								{
									Logger.log("ERROR IN calling emailSentMethodIDFCIN ", LOGNAME,FILENAME, t, Logger.CRITICAL);
								}
								
								if(mailStatus.trim().equalsIgnoreCase("true"))
								{
									ArrayList mailUpdtData = new ArrayList();
									
									mailUpdtData.add(temp[0]);//0 - GroupId
									mailUpdtData.add(temp[1]);//1 - LoginId		
									mailUpdtData.add(sendCountryCode);//2
									mailUpdtData.add(sendCurrencyCode);//3
									mailUpdtData.add("SYSTEM");//4
									mailUpdtData.add(String.valueOf(mailSendCount));//5
									mailUpdtData.add(userExRateId);//6
									
									/* int userExRateIdPlus = 0;
									userExRateIdPlus = Integer.parseInt(userExRateId);
									userExRateIdPlus = (userExRateIdPlus+1);
									
									mailUpdtData.add(String.valueOf(userExRateIdPlus));//7
			 */
									int updtRes=-1;
								 	
								 	try
								 	{
								 		updtRes = updateMailCountDtls(mailUpdtData);
								 		Logger.log("updtRes  : "+ updtRes, LOGNAME,FILENAME, null, Logger.INFO);
								 	}
								 	catch(Throwable t)
								 	{
								 		Logger.log("Error in calling updateMailCountDtls ", LOGNAME,FILENAME, t, Logger.CRITICAL);
								 	} 
								
								}
								
							}
								

							}
						}//mailsendflag
					}//getExchangeRateValues for loop
				}//getExchangeRateValues if
				
		  }//getUniqueCurrencyValues for loop
			
		}	//getUniqueCurrencyValues if

	}
	
	public String emailSentMethod(String strGroupId, String emailId, String Name)
	{
		String result1	= "false";
		String from		= "support@remitguru.com";
		String to 		= emailId;
		//String to 		= "rohan@yopmail.com";
		String subject	= "Rate Alert IDFC First Bank";
		String mailContent = new String();
		mailContent = new String();
		mailContent = mailContent + "Dear " + Name + ",\n\n";
		mailContent = mailContent + "As per your request, we are glad to inform you that the rate has now touched your desired level";
		mailContent = mailContent + "\n\nWarm Regards,";
		mailContent = mailContent + "\nIDFC FIRTS Bank";
		com.api.remitGuru.component.util.MailPool mp = new com.api.remitGuru.component.util.MailPool();
		try
		{
			result1 = mp.simpleMailSend(to, from, "", "", subject, mailContent, "", strGroupId);
			Logger.log("mail send Result: " + result1 + "for  email ID : " + to, LOGNAME,FILENAME, null, Logger.INFO);

		}
		catch(Throwable t)
		{
			Logger.log("Error emailSentMethodDCB for Group Id : " + strGroupId + " Login ID : " + to, LOGNAME,FILENAME, t, Logger.CRITICAL);
		}
		return result1;
	}


	public int updateMailCountDtls(ArrayList Info)
	{    
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;

		try
		{					
			updQry.append(" UPDATE	UserExchangeRate  SET				");
			updQry.append("		 mailSendCount		= ?					");
			updQry.append("		,mailSendDate		= GETDATE()			");
			updQry.append("		,updatedby		    = ?					");
			updQry.append("		,updateddate		= GETDATE()			");
			updQry.append(" WHERE	groupid			= ?					");
			updQry.append(" AND	sendCountryCode		= ?					");
			updQry.append(" AND	sendCurrencyCode	= ?					"); 
			updQry.append(" AND	loginId				= ?					"); 
			updQry.append(" AND	userExRateId		= ?					"); 

			params.add((String)Info.get(5));//mailSendCount
			paramTypes.add(0);
			params.add((String)Info.get(4));//updatedby
			paramTypes.add(0);
			params.add((String)Info.get(0));//groupid
			paramTypes.add(0);
			params.add((String)Info.get(2));//sendCountryCode
			paramTypes.add(0);	
			params.add((String)Info.get(3));//sendCurrencyCode
			paramTypes.add(0); 
			params.add((String)Info.get(1));//loginId
			paramTypes.add(0); 
			params.add((String)Info.get(6));//userExRateId
			paramTypes.add(0);
			/* params.add((String)Info.get(7));//userExRateIdPlus
			paramTypes.add(0); */
		
			updateResult = repository.executeQuery(updQry, params, paramTypes,(String)Info.get(0));	
			Logger.log("updateMailCountDtls Qry : "+ updQry + " \n  params : " + params + "\n updateResult : " + updateResult, LOGNAME,FILENAME, null, Logger.INFO);

		}
		catch(Throwable t)
		{
			Logger.log("Error in updateMailCountDtls", LOGNAME,FILENAME, t, Logger.CRITICAL);
			updateResult = -1;
		}
		finally
		{
			updQry      = null;
			params      = null;
			paramTypes  = null;
		}
		
		return updateResult;
	}
	
	public ArrayList getUniqueCurrency(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append("	SELECT							");  
		query.append("		distinct sendCurrencyCode	");
		query.append("		,sendCountryCode			");  
		query.append("	FROM GroupCurrencyRate			");  
		query.append("		WHERE groupId = ?			"); 
		query.append("		AND isActive= 'Y'			"); 
		query.append("		AND recvCountryCode='IN'	"); 

		params.add(groupId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			Logger.log("getUniqueCurrency : "+ query + " \n  params : " + params + "\n result : " + result.size(), LOGNAME,FILENAME, null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getUniqueCurrency", LOGNAME,FILENAME, t, Logger.CRITICAL);
		}
		finally
		{
			query      = null;
			params     = null; 
			paramTypes = null;
		}

		return result;
	}

	public ArrayList checkRateFlag(ArrayList info)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append("	SELECT							");  
		query.append("		Flag						");  
		query.append("	FROM checkRateFlag				");  
		query.append("		WHERE groupId = ?			"); 
		query.append("		AND recvCurrencyCode= ?		"); 
		query.append("		AND recvCountryCode= ?		"); 


		params.add((String)info.get(0));
		paramTypes.add(0);
		params.add((String)info.get(3));
		paramTypes.add(0);
		params.add((String)info.get(7));
		paramTypes.add(0);
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String)info.get(0));
			Logger.log("checkRateFlag Qry : "+ query + " \n  params : " + params + "\n result : " + result.size(), LOGNAME,FILENAME, null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getUniqueCurrency", LOGNAME,FILENAME, t, Logger.CRITICAL);
		}
		finally
		{
			query      = null;
			params     = null; 
			paramTypes = null;
		}

		return result;
	}
	public int updateRateFlag(ArrayList Info)
	{    
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;

		try
		{				
			updQry.append(" UPDATE	checkRateFlag  SET					");
			updQry.append("		 Flag				= 'N'				");
			updQry.append("		,updatedby		    = ?					");
			updQry.append("		,updateddate		= GETDATE()			");
			updQry.append(" WHERE	groupid			= ?					");
			updQry.append(" AND	recvCurrencyCode	= ?					");
			updQry.append(" AND	recvCountryCode		= ?					"); 

			params.add((String)Info.get(6));//updatedby
			paramTypes.add(0);
			params.add((String)Info.get(0));//groupid
			paramTypes.add(0);
			params.add((String)Info.get(3));//recvCurrencyCode
			paramTypes.add(0);	
			params.add((String)Info.get(7));//recvCountryCode
			paramTypes.add(0);  
		
			updateResult = repository.executeQuery(updQry, params, paramTypes,(String)Info.get(0));	
			Logger.log("updateRateFlag Qry : "+ updQry + " \n  params : " + params + "\n updateResult : " + updateResult, LOGNAME,FILENAME, null, Logger.INFO);

		}
		catch(Throwable t)
		{
			Logger.log("Error in updateRateFlag", LOGNAME,FILENAME, t, Logger.CRITICAL);
			updateResult = -1;
		}
		finally
		{
			updQry      = null;
			params      = null;
			paramTypes  = null;
		}
		
		return updateResult;
	}
	
	public ArrayList getExchangeRateDtls(ArrayList userExchangeRateData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append("	SELECT																					");  
		query.append("		*																					");  
		query.append("	FROM																					");  
		query.append("		(																					");  
		query.append("			SELECT																			");  
		query.append("				a.groupid,																	"); //0
		query.append("				a.loginid,																	"); //1
		query.append("				a.userexrateid,																"); //2
		query.append("				a.sendroleid,																"); //3
		query.append("				a.sendcountrycode,															"); //4
		query.append("				a.sendcurrencycode,															"); //5
		query.append("				a.recvcountrycode,															"); //6 
		query.append("				a.recvcurrencycode,															"); //7
		query.append("				a.sendmodecode,																"); //8 
		query.append("				a.programcode,																"); //9 
		query.append("				a.recvroleid,																"); //10 
		query.append("				a.exchangerate,																"); //11 
		query.append("				CONVERT(VARCHAR(10), a.expiryDate, 120) expiryDate,							"); //12 
		query.append("				a.createddate,																"); //13 
		query.append("				a.createdby,																"); //14
		query.append("				a.updatedby,																"); //15
		query.append("				a.userflag,																	"); //16
		query.append("				b.conversionrate,															"); //17
		query.append("				b.totalspread,																"); //18
		query.append("				b.flatPercFlag,																"); //19
		query.append("				a.firstName,																"); //20
		query.append("				a.lastName,																	"); //21
		query.append("				a.mailSendCount,															"); //22
		query.append("				DATEDIFF(day, CONVERT(VARCHAR(10), GETDATE(), 10), a.mailSendDate) as dateDiff,	"); //23
		query.append("				a.mobile,																	"); //24
		query.append("				a.estTxnBookDate,															"); //25
		query.append("				a.frequency,																"); //26
		query.append("				a.startDate,																	"); //27
		query.append("				a.isRegistered																	"); //28


		query.append("			FROM																			");
		query.append("				UserExchangeRate a,														");
		query.append("				(																			");
		query.append("					SELECT																	");
		query.append("						TOP 1 conversionrate,												");  
		query.append("						totalspread,														");  
		query.append("						flatPercFlag														");
		query.append("					FROM    																");
		query.append("						GroupCurrencyRate													");
		query.append("					WHERE																	");
		query.append("						groupid = ?															");
		query.append("						AND sendcountrycode = ?												");
		query.append("						AND sendcurrencycode = ?											");
		query.append("					    AND recvCountryCode  = ?											");
		query.append("					    AND recvcurrencycode = ?											");
		query.append("					    AND sendmodecode = ?												");  
		query.append("					    AND programcode = ?													");  
		query.append("					    AND isactive = 'Y'													");
		query.append("					    AND recordstatus = 'A'												");
		query.append("					ORDER BY																");
		query.append("					    conversionrate DESC,												");
		query.append("					    totalspread ASC														");
		query.append("			    ) b																			");  
		query.append("			WHERE																			");  
		query.append("			    groupid = ?																	");
		query.append("			    AND a.isactive = 'Y'														");
		query.append("			    AND sendroleid = 2															");
		query.append("			    AND sendcountrycode = ?														");  
		query.append("			    AND sendcurrencycode = ?													");
		query.append("				AND recvCountryCode  = ?													");
		query.append("			    AND recvcurrencycode = ?													");
		query.append("			    AND sendmodecode = ?														");
		query.append("			    AND programcode = ?															");
		query.append("			    AND a.expiryDate >= CONVERT(VARCHAR, GETDATE(), 102)						");  
		query.append("			    AND a.startDate  <= CONVERT(VARCHAR, GETDATE(), 102)						");  
		query.append("		)																					");  
		query.append("		AS innerQuery																		");  



		params.add((String)userExchangeRateData.get(0));//groupId
		paramTypes.add(0);
		params.add((String)userExchangeRateData.get(1));//sendCountryCode
		paramTypes.add(0);
		params.add((String)userExchangeRateData.get(2));//sendCurrencyCode
		paramTypes.add(0);
		params.add((String)userExchangeRateData.get(3));//recvCountryCode
		paramTypes.add(0);
		params.add((String)userExchangeRateData.get(4));//recvCurrencyCode
		paramTypes.add(0);
		params.add((String)userExchangeRateData.get(5));//sendModeCode
		paramTypes.add(0);
		params.add((String)userExchangeRateData.get(6));//programCode
		paramTypes.add(0);

		params.add((String)userExchangeRateData.get(0));//groupId
		paramTypes.add(0);
		params.add((String)userExchangeRateData.get(1));//sendCountryCode
		paramTypes.add(0);
		params.add((String)userExchangeRateData.get(2));//sendCurrencyCode
		paramTypes.add(0);
		params.add((String)userExchangeRateData.get(3));//recvCountryCode
		paramTypes.add(0);
		params.add((String)userExchangeRateData.get(4));//recvCurrencyCode
		paramTypes.add(0);
		params.add((String)userExchangeRateData.get(5));//sendModeCode
		paramTypes.add(0);
		params.add((String)userExchangeRateData.get(6));//programCode
		paramTypes.add(0);


		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String)userExchangeRateData.get(0));
			Logger.log("getExchangeRateDtls : "+ query + " \n  params : " + params + "\n result : " + result.size(), LOGNAME,FILENAME, null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getExchangeRateDtls", LOGNAME,FILENAME, t, Logger.CRITICAL);
		}
		finally
		{
			query      = null;
			params     = null; 
			paramTypes = null;
		}

		return result;
	}

}
