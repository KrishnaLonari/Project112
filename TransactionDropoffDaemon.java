package com.api.remitGuru.component.domain;

import java.util.ArrayList;
import java.util.Date;

import com.api.remitGuru.component.util.EventHandler;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.SingXIntegrations;

public class TransactionDropoffDaemon {
	com.api.remitGuru.web.controller.SQLRepositoryController repository = new com.api.remitGuru.web.controller.SQLRepositoryController();
	//String groupId = "IDFCIN", loginId="", userId="", url = "";
	
	String FILENAME="TransactionDropoffDaemon.java", LOGNAME="TransactionDropoffDaemon";
	
	SingXIntegrations singXIntegrations = new SingXIntegrations();
	
	public void executeTransactionDropoffDaemon() {
		Logger.log("executeGetSingxTxnStatusDaemon started at " + (new Date()), FILENAME, LOGNAME, null, Logger.INFO);
		processTransactionDropoffDaemon();
		Logger.log("executeGetSingxTxnStatusDaemon stopped at " + (new Date()), FILENAME, LOGNAME, null, Logger.INFO);
	}
	
	private void processTransactionDropoffDaemon()
	{
		String loginId="", groupId="IDFCIN";

		ArrayList txnData  = new ArrayList();
		try
		{
			txnData = getEligibleLoginIds("IDFCIN");
			Logger.log("txnData :" + txnData.size(), FILENAME, LOGNAME, null, Logger.INFO);
		}
		catch (Throwable t)
		{
			Logger.log(	"Error in countryData calling", FILENAME, LOGNAME, t, Logger.CRITICAL);
		}
				
				
		for ( int i = 0; i < txnData.size(); i++){
			String[] str = (String[]) txnData.get(i);
			loginId = str[0] == null ? "" : str[0];
			 
			raiseEvent(loginId, groupId);
		}

	}
	
	public ArrayList getEligibleLoginIds(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		
		query.append(" SELECT DISTINCT							");
		query.append("		loginId								"); //0
		query.append(" FROM										");
		query.append("		UserLoginDetails u					");
		query.append(" WHERE									");
		query.append(" 		u.eventTriggered <> 'Y'	AND			");
		query.append(" 	loginTime >= DATEADD(HOUR, -2, GETDATE()) and loginTime <=DATEADD(HOUR, -1, GETDATE())			");
		query.append(" AND  userId NOT IN (					");
		query.append(" SELECT sendUserId FROM Transactions WHERE CAST(bookingDate AS DATE) = CAST(GETDATE() AS DATE)		");
		query.append(" ) 									");
		
		try
		{
			result = repository.getRepositoryItems(query,params,paramTypes,groupId);
			Logger.log(" getEligibleLoginIds query : " + query.toString() + "\n params : " + params + "\n result : " + result.size(), FILENAME,LOGNAME, null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getEligibleLoginIds", FILENAME,LOGNAME, t, Logger.CRITICAL);
		}
		finally
		{
			query 		= null;
			params 		= null;
			paramTypes  = null;
		}
		return result;
	}

	public void raiseEvent(String loginId, String groupId) {
		
		int eventRes=-1;
		
		if(true)
		{
			EventHandler eventHandler=new EventHandler();
			eventHandler.setGroupId(groupId);
			eventHandler.setLoginId(loginId);
			eventHandler.setEventName("IDFC_Initiate_Transaction_SX");
			eventRes = eventHandler.raiseEvent();
			
			Logger.log("eventRes  : "+eventRes, FILENAME, LOGNAME,null, Logger.INFO);

		}
		
		if( eventRes > 0 ) {
			updateEventIsTriggered(loginId, groupId);
		}
		
	}

	private void updateEventIsTriggered(String loginId2, String groupId2) {
		StringBuffer updQry                        = new StringBuffer();
        ArrayList<Object> params                = new ArrayList<Object>();
        ArrayList<Integer> paramTypes            = new ArrayList<Integer>();
        int             updateResult            = -1;

        try
        {
            updQry.append(" Update UserLoginDetails     								");
            updQry.append("    Set       								 	 ");
            updQry.append("        eventTriggered         = 'Y'            ");
            updQry.append(" Where    										 ");
            updQry.append("      loginId    =    ?    						 ");
         
            params.add(loginId2);
            paramTypes.add(0);
			
			
            updateResult = repository.executeQuery(updQry, params, paramTypes, groupId2);
            Logger.log("updateEventIsTriggered: \nQuery: "+updQry+"\nParams: "+params+"\nResult: "+updateResult, FILENAME, LOGNAME, null, Logger.INFO);
        }
        catch (Throwable t)
        {
            Logger.log("Error in updateEventIsTriggered", FILENAME, LOGNAME, t, Logger.CRITICAL);
            updateResult = -1;
        }
        finally
        {
            params = null;
            paramTypes = null;
            updQry = null;
        }
        
		
	}
	
	
}
