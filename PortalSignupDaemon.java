package com.api.remitGuru.component.domain;

import java.util.ArrayList;
import java.util.Date;

import com.api.remitGuru.component.util.EventHandler;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.SingXIntegrations;

public class PortalSignupDaemon {
	com.api.remitGuru.web.controller.SQLRepositoryController repository = new com.api.remitGuru.web.controller.SQLRepositoryController();
	//String groupId = "IDFCIN", loginId="", userId="", url = "";
	
	String FILENAME="PortalSignupDaemon.java", LOGNAME="PortalSignupDaemon";
	
	
	public void executePortalSignupDaemon() {
		Logger.log("executePortalSignupDaemon started at " + (new Date()), FILENAME, LOGNAME, null, Logger.INFO);
		processPortalSignupDaemon();
		Logger.log("executePortalSignupDaemon stopped at " + (new Date()), FILENAME, LOGNAME, null, Logger.INFO);
	}
	
	private void processPortalSignupDaemon()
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

		/*
		 SELECT DATEDIFF(DAY, registrationDate, GETDATE()) AS DaysSinceRegistration, loginId
			FROM Sender
			WHERE
			eventTriggered <> 'Y'
			AND DATEDIFF(DAY, registrationDate, GETDATE()) > 10
			AND userId NOT IN (SELECT userId FROM Receiver)
			AND loginId NOT IN (SELECT loginId FROM SingxTxnCIPDtls);
		 */
		
		query.append(" SELECT DISTINCT							");
		query.append("		loginId						"); //0
		query.append(" FROM										");
		query.append("		Sender 						");
		query.append(" WHERE									");
		query.append(" 		eventTriggered <> 'Y'									");
		query.append(" AND	DATEDIFF(DAY, registrationDate, GETDATE()) > 10			");
		query.append(" AND  userId NOT IN (SELECT userId FROM Receiver) 			");
		query.append(" AND  loginId NOT IN (SELECT loginId FROM SingxTxnCIPDtls)	");

		
		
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
			eventHandler.setEventName("IDFC_Portal_Setup_SX");
			eventRes = eventHandler.raiseEvent();
			
			Logger.log("eventRes  : "+eventRes, FILENAME, LOGNAME,null, Logger.INFO);

		}
		
		//if(eventRes>0) {
			updateEventIsTriggered(loginId, groupId);
		//}
		
	}

	private void updateEventIsTriggered(String loginId2, String groupId2) {
		StringBuffer updQry                        = new StringBuffer();
        ArrayList<Object> params                = new ArrayList<Object>();
        ArrayList<Integer> paramTypes            = new ArrayList<Integer>();
        int             updateResult            = -1;

        try
        {
            //updQry.append(" Update UserLoginDetails     				");
            updQry.append(" Update Sender     							");
            updQry.append("    Set       								");
            updQry.append("        eventTriggered         = 'Y'         ");
            updQry.append(" Where    									");
            updQry.append("      loginId    =    ?    					");
         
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
