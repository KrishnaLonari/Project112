/*
 * @(#)GroupCountryCurrency.java	23-April-2012
 *
 * Copyright 2012 Avenues. All Rights Reserved.
 * 
 * This software is the proprietary information of Avenues.
 * Use is subject to license terms.
 * 
 */
package com.api.remitGuru.component.domain;

import java.io.Serializable;
import java.util.ArrayList;

import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.dao.SQLRepository;

/**
*  Class Name:			GroupCountryCurrency

*  Class Description:	This class use to manage GroupCountryCurrency details.

*  Methods List:         
  
   public int mapGroupCountryCurrency(ArrayList grpCntCurData);
	
	public int checkGroupCountryCurrencyExists(String groupId, String countryCode, String currencyCode);
	
	public ArrayList getGroupCountryCurrency(String groupId);
	
	public int modifyGroupCountryCurrency(ArrayList grpCtryCurrencyInfo);
	
	public int mapGroupRecvCountryCurrency(ArrayList grpCntCurData);
	
	public int checkGroupRecvCountryCurrencyExists(String groupId, String countryCode, String currencyCode);
	
	public ArrayList getGroupRecvCountryCurrency(String groupId);
	
	public int modifyGroupRecvCountryCurrency(ArrayList grpCtryCurrencyInfo);
	
	public int mapGroupReceivingCountryCurrency(ArrayList grpCntCurData);
	
	public int checkGroupReceivingCountryCurrencyExists(String groupId, String sendCountryCode, String sendCurrencyCode, String recvCountryCode,String recvCurrencyCode);
	
	public int modifyGroupCountryCurrencyReceivingCountryCurrency(ArrayList grpCtryCurrencyInfo);
	
	public ArrayList getGroupCountryCurrencyReceivingList(String groupId);

	public ArrayList getActiveGroupRecvCountryCurrency(String groupId);
	

*  Method Description:	

*  List of JSPs associated with this class:	 secure/admin/addGroupCountryCurrencyAction.jsp

*  Version:				1.00, 23-April-2012

*  Author:				Shankar
*/

public class GroupCountryCurrency implements Serializable{
	
	/**
	 * This represents a referance of DataAccessLayer class.
	 */

	SQLRepository repository;
	
	/**
	 *	Default no parameter constructor
	 */

	public GroupCountryCurrency(){

		repository = new SQLRepository();
	}
	
	public int mapGroupCountryCurrency(ArrayList grpCntCurData)
	{  
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;

		try
		{
			int result = checkGroupCountryCurrencyExists((String)grpCntCurData.get(1), (String)grpCntCurData.get(2), (String)grpCntCurData.get(3));

			if (result != -9)
			{
				insQry.append(" INSERT INTO GroupCountryCurrency(		");
				insQry.append("		groupId,							");
				insQry.append("		countryCode,						");	
				insQry.append("		currencyCode,						");	
				insQry.append("		isActive,							");
				insQry.append("		updatedBy,							");
				insQry.append("		updatedDate)						");
				insQry.append("		VALUES (?, ?, ?, 'Y',?, GETDATE())	");

				params.add((String)grpCntCurData.get(1));
				paramTypes.add(0);
				params.add((String)grpCntCurData.get(2));
				paramTypes.add(0);
				params.add((String)grpCntCurData.get(3));
				paramTypes.add(0);
				params.add((String)grpCntCurData.get(0));
				paramTypes.add(0);
	
				try 
				{
					//Logger.log("mapGroupCountryCurrency : "+insQry.toString(), "GroupCountryCurrency.java", "GroupCountryCurrency", null, Logger.INFO);
					insertResult = repository.executeQuery(insQry, params, paramTypes,(String)grpCntCurData.get(1));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in mapGroupCountryCurrency", "GroupCountryCurrency.java", "GroupCountryCurrency", t, Logger.CRITICAL);
					insertResult = -1;
				}
			}
			else
			{
				insertResult = result;
			}	
		}
		catch(Throwable t)
		{
			Logger.log("Error in addGroupCountryCurrency", "GroupCountryCurrency.java", "GroupCountryCurrency", t, Logger.CRITICAL);
			insertResult = -1;
		}
		finally{
			insQry     = null;
			params     =null;
			paramTypes =null;
		}

		return insertResult;
	}
	
	public int checkGroupCountryCurrencyExists(String groupId, String countryCode, String currencyCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result                      = 1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT countryCode FROM GroupCountryCurrency WHERE upper(groupId) = upper( ? ) and  upper(countryCode) = upper( ? ) and upper(currencyCode) = upper( ? )");

		params.add(groupId);
		paramTypes.add(0);
		params.add(countryCode);
		paramTypes.add(0);
		params.add(currencyCode);
		paramTypes.add(0);
		
		try
		{
			//Logger.log("checkGroupCountryCurrencyExists : "+selectRecordQry.toString(), "GroupCountryCurrency.java", "GroupCountryCurrency", null, Logger.INFO);
			recordData = repository.getRepositoryItems(selectRecordQry,params, paramTypes,groupId);		

			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkGroupCountryCurrencyExists", "GroupCountryCurrency.java", "GroupCountryCurrency", t, Logger.CRITICAL);
			recordData = null;
		}
		finally{
			params     = null;
			paramTypes = null; 
			recordData = null;
		}

		return result;
	}
	
	public ArrayList getGroupCountryCurrency(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();		

		query.append(" SELECT									");
		query.append(" 		a.groupId,							");
		query.append(" 		b.groupName,						");
		query.append(" 		a.countryCode,						");
		query.append(" 		c.country, 							");
		query.append(" 		a.currencyCode, 					");
		query.append(" 		d.currency, 						");
		query.append("		a.isActive							");
		query.append(" FROM 									");
		query.append(" 		GroupCountryCurrency a, 			");
		query.append(" 		GroupMaster b, 						");
		query.append(" 		Country c,							");
		query.append(" 		Currency d							");
		query.append(" WHERE 									");
		query.append(" 		a.groupId = b.groupId 				");
		query.append(" AND	a.countryCode = c.countryCode		");
		query.append(" AND	a.currencyCode = d.currencyCode		");
		query.append(" AND	a.groupId = ?						");
		query.append(" ORDER BY c.countryCode 					");

		params.add(groupId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupCountryCurrency", "GroupCountryCurrency.java", "GroupCountryCurrency", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public ArrayList getActiveGroupCountryCurrency(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();		

		query.append(" SELECT									");
		query.append(" 		a.groupId,							");
		query.append(" 		b.groupName,						");
		query.append(" 		a.countryCode,						");
		query.append(" 		c.country, 							");
		query.append(" 		a.currencyCode, 					");
		query.append(" 		d.currency, 						");
		query.append("		a.isActive,							");
		query.append("		c.timeZone							");
		query.append(" FROM 									");
		query.append(" 		GroupCountryCurrency a, 			");
		query.append(" 		GroupMaster b, 						");
		query.append(" 		Country c,							");
		query.append(" 		Currency d							");
		query.append(" WHERE 									");
		query.append(" 		a.groupId = b.groupId 				");
		query.append(" AND	a.countryCode = c.countryCode		");
		query.append(" AND	a.currencyCode = d.currencyCode		");
		query.append(" AND	a.isActive = 'Y'					");
		query.append(" AND	c.isActive = 'Y'					");
		query.append(" AND	a.groupId = ?						");
		query.append(" ORDER BY c.displayOrder 					");

		params.add(groupId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupCountryCurrency", "GroupCountryCurrency.java", "GroupCountryCurrency", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	
	public ArrayList getActiveGroupCountryCurrencyForProgramCode(String groupId,String programCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();		

		query.append(" SELECT DISTINCT							");
		query.append(" 		a.groupId,							");
		query.append(" 		b.groupName,						");
		query.append(" 		a.countryCode,						");
		query.append(" 		c.country, 							");
		query.append(" 		a.currencyCode, 					");
		query.append(" 		d.currency, 						");
		query.append("		a.isActive,							");
		query.append("		c.displayOrder						");
		query.append(" FROM 									");
		query.append(" 		GroupCountryCurrency a, 			");
		query.append(" 		GroupMaster b, 						");
		query.append(" 		Country c,							");
		query.append(" 		Currency d,							");
		query.append(" 		GroupCountryCurrencySendModeProgram	e,");
		query.append(" 		SendMode f,							");
		query.append(" 		Program g							");
		query.append(" WHERE 									");
		query.append(" 		a.groupId = b.groupId 				");
		query.append(" AND	a.countryCode = c.countryCode		");
		query.append(" AND	a.currencyCode = d.currencyCode		");
		query.append(" AND	a.isActive = 'Y'					");
		query.append(" AND	c.isActive = 'Y'					");
		query.append(" AND	a.groupId = ?						");
		query.append(" AND 	e.countryCode   = c.countryCode		");
		query.append(" AND	e.currencyCode  = d.currencyCode	");
		query.append(" AND	e.sendModeCode  = f.sendModeCode	");
		query.append(" AND	e.programCode   = g.programCode		");
		query.append(" AND	e.isActive = 'Y'					");
		query.append(" AND	e.programCode IN ('" + programCode + "')		");
		query.append(" AND	e.groupId = ?						");
		query.append(" ORDER BY c.displayOrder 					");

		params.add(groupId);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getActiveGroupCountryCurrencyForProgramCode", "GroupCountryCurrency.java", "GroupCountryCurrency", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public int modifyGroupCountryCurrency(ArrayList grpCtryCurrencyInfo)
	{  
		ArrayList quries	                          =  new ArrayList();
		ArrayList<ArrayList<Object>> paramsList       =  new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList  =  new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		              =  null;
		ArrayList<Integer> paramTypes	              =  null;
		StringBuffer updQry		                      =  new StringBuffer();
		int insertResult		                      =  -1;		

		try
		{
			for(int x=1; x < grpCtryCurrencyInfo.size(); x = x+4)
			{
				updQry		= new StringBuffer();

				updQry.append(" UPDATE  GroupCountryCurrency SET		");
				updQry.append("		isActive		= ? ,				");
				updQry.append("		updatedBy		= ? ,				");
				updQry.append("		updatedDate		= GETDATE()			");	
				updQry.append("	WHERE 									");
				updQry.append("		groupId			= ?					");
				updQry.append("	AND	countryCode		= ?					");
				updQry.append("	AND	currencyCode	= ?					");
			
				quries.add(updQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
			
				params.add((String)grpCtryCurrencyInfo.get(x+3));
				paramTypes.add(0);
				params.add((String)grpCtryCurrencyInfo.get(0));
				paramTypes.add(0);
				params.add((String)grpCtryCurrencyInfo.get(x));
				paramTypes.add(0);
				params.add((String)grpCtryCurrencyInfo.get(x+1));
				paramTypes.add(0);
				params.add((String)grpCtryCurrencyInfo.get(x+2));
				paramTypes.add(0);

				paramsList.add(params);
				paramTypesList.add(paramTypes);
			}	

			try 
			{
				//Logger.log("modifyGroupCountryCurrency : "+updQry.toString(), "Group.java", "Group", null, Logger.INFO);
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)grpCtryCurrencyInfo.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in modifyGroupCountryCurrency", "GroupCountryCurrency.java", "GroupCountryCurrency", t, Logger.CRITICAL);
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyGroupCountryCurrency", "GroupCountryCurrency.java", "GroupCountryCurrency", t, Logger.CRITICAL);
			insertResult = -1;
		}
		finally
		{
			updQry          = null;
			quries	        = null;
			params          = null;
			paramTypes      = null;
			paramsList      = null;
			paramTypesList  = null;
		}

		return insertResult;
	} 
	
	public int mapGroupRecvCountryCurrency(ArrayList grpCntCurData)
	{  
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;

		try
		{
			int result = checkGroupRecvCountryCurrencyExists((String)grpCntCurData.get(1), (String)grpCntCurData.get(2), (String)grpCntCurData.get(3));

			if (result != -9)
			{
				insQry.append(" INSERT INTO GroupRecvCountryCurrency(		");
				insQry.append("		groupId,								");
				insQry.append("		countryCode,							");	
				insQry.append("		currencyCode,							");	
				insQry.append("		isActive,								");
				insQry.append("		updatedBy,								");
				insQry.append("		updatedDate)							");
				insQry.append("		VALUES (?, ?, ?, 'Y',?, GETDATE())		");

				params.add((String)grpCntCurData.get(1));
				paramTypes.add(0);
				params.add((String)grpCntCurData.get(2));
				paramTypes.add(0);
				params.add((String)grpCntCurData.get(3));
				paramTypes.add(0);
				params.add((String)grpCntCurData.get(0));
				paramTypes.add(0);
	
				try 
				{
					//Logger.log("mapGroupRecvCountryCurrency : "+insQry.toString(), "GroupCountryCurrency.java", "GroupCountryCurrency", null, Logger.INFO);
					insertResult = repository.executeQuery(insQry, params, paramTypes,(String)grpCntCurData.get(1));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in mapGroupRecvCountryCurrency", "GroupCountryCurrency.java", "GroupCountryCurrency", t, Logger.CRITICAL);
					insertResult = -1;
				}
			}
			else
			{
			
				insertResult = result;
			}	
		}
		catch(Throwable t)
		{
			Logger.log("Error in addGroupCountryCurrency", "GroupCountryCurrency.java", "GroupCountryCurrency", t, Logger.CRITICAL);
			insertResult = -1;
		}
		finally
		{
			insQry     = null;
			params     = null;
			paramTypes = null;
		}

		return insertResult;
	}
	
	public int checkGroupRecvCountryCurrencyExists(String groupId, String countryCode, String currencyCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result                      = 1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT countryCode FROM GroupRecvCountryCurrency WHERE upper(groupId) = upper( ? ) and  upper(countryCode) = upper( ? ) and upper(currencyCode) = upper( ? )");

		params.add(groupId);
		paramTypes.add(0);
		params.add(countryCode);
		paramTypes.add(0);
		params.add(currencyCode);
		paramTypes.add(0);
		
		try
		{
			//Logger.log("checkGroupRecvCountryCurrencyExists : "+selectRecordQry.toString(), "GroupCountryCurrency.java", "GroupCountryCurrency", null, Logger.INFO);
			recordData = repository.getRepositoryItems(selectRecordQry,params, paramTypes,groupId);		

			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkGroupRecvCountryCurrencyExists", "GroupCountryCurrency.java", "GroupCountryCurrency", t, Logger.CRITICAL);
			recordData = null;
		}
		finally
		{
			params     = null;
			paramTypes = null; 
			recordData = null;
		}

		return result;
	}
	
	public ArrayList getGroupRecvCountryCurrency(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();		

		query.append(" SELECT									");
		query.append(" 		a.groupId,							");
		query.append(" 		b.groupName,						");
		query.append(" 		a.countryCode,						");
		query.append(" 		c.country, 							");
		query.append(" 		a.currencyCode, 					");
		query.append(" 		d.currency, 						");
		query.append("		a.isActive							");
		query.append(" FROM 									");
		query.append(" 		GroupRecvCountryCurrency a, 		");
		query.append(" 		GroupMaster b, 						");
		query.append(" 		Country c,							");
		query.append(" 		Currency d							");
		query.append(" WHERE 									");
		query.append(" 		a.groupId = b.groupId 				");
		query.append(" AND	a.countryCode = c.countryCode		");
		query.append(" AND	a.currencyCode = d.currencyCode		");
		query.append(" AND	a.groupId = ?						");

		params.add(groupId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupRecvCountryCurrencyList", "GroupCountryCurrency.java", "GroupCountryCurrency", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public int modifyGroupRecvCountryCurrency(ArrayList grpCtryCurrencyInfo)
	{  
		ArrayList quries								= new ArrayList();
		ArrayList<ArrayList<Object>> paramsList 		= new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList 	= new ArrayList<ArrayList<Integer>>();
		StringBuffer updQry								= new StringBuffer();
		ArrayList<Object> params						= null;
		ArrayList<Integer> paramTypes					= null;
		int insertResult								= -1;		

		try
		{
			for(int x=1; x < grpCtryCurrencyInfo.size(); x = x+4)
			{
				updQry		= new StringBuffer();

				updQry.append(" UPDATE  GroupRecvCountryCurrency SET	");
				updQry.append("		isActive		= ? ,				");
				updQry.append("		updatedBy		= ? ,				");
				updQry.append("		updatedDate		= GETDATE()			");	
				updQry.append("	WHERE 									");
				updQry.append("		groupId			= ?					");
				updQry.append("	AND	countryCode		= ?					");
				updQry.append("	AND	currencyCode	= ?					");
			
				quries.add(updQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
			
				params.add((String)grpCtryCurrencyInfo.get(x+3));
				paramTypes.add(0);
				params.add((String)grpCtryCurrencyInfo.get(0));
				paramTypes.add(0);
				params.add((String)grpCtryCurrencyInfo.get(x));
				paramTypes.add(0);
				params.add((String)grpCtryCurrencyInfo.get(x+1));
				paramTypes.add(0);
				params.add((String)grpCtryCurrencyInfo.get(x+2));
				paramTypes.add(0);

				paramsList.add(params);
				paramTypesList.add(paramTypes);
			}	

			try 
			{
				//Logger.log("modifyGroupRecvCountryCurrency : "+updQry.toString(), "Group.java", "Group", null, Logger.INFO);
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)grpCtryCurrencyInfo.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in modifyGroupRecvCountryCurrency", "GroupCountryCurrency.java", "GroupCountryCurrency", t, Logger.CRITICAL);
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyGroupRecvCountryCurrency", "GroupCountryCurrency.java", "GroupCountryCurrency", t, Logger.CRITICAL);
			insertResult = -1;
		}
		finally
		{
			updQry         = null;
			quries	       = null;
			params         = null;
			paramTypes     = null;
			paramsList     = null;
			paramTypesList = null;
		}

		return insertResult;
	} 
	
	public int mapGroupReceivingCountryCurrency(ArrayList grpCntCurData)
	{  
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;

		try
		{
			int result = checkGroupReceivingCountryCurrencyExists((String)grpCntCurData.get(1), (String)grpCntCurData.get(2), (String)grpCntCurData.get(3), (String)grpCntCurData.get(4),(String)grpCntCurData.get(5));
	
			if (result != -9)
			{
				insQry.append(" INSERT INTO GroupCountryCurrencyReceivingCountryCurrency(	");
				insQry.append("		groupId,												");
				insQry.append("		sendCountryCode,										");	
				insQry.append("		sendCurrencyCode,										");	
				insQry.append("		recvCountryCode,										");	
				insQry.append("		recvCurrencyCode,										");	
				insQry.append("		isActive,												");
				insQry.append("		updatedBy,												");
				insQry.append("		updatedDate)											");
				insQry.append("		VALUES (?, ?, ?, ?, ?, 'Y',?, GETDATE())				");

				params.add((String)grpCntCurData.get(1));
				paramTypes.add(0);
				params.add((String)grpCntCurData.get(2));
				paramTypes.add(0);
				params.add((String)grpCntCurData.get(3));
				paramTypes.add(0);
				params.add((String)grpCntCurData.get(4));
				paramTypes.add(0);
				params.add((String)grpCntCurData.get(5));
				paramTypes.add(0);
				params.add((String)grpCntCurData.get(0));
				paramTypes.add(0);


				try 
				{
					//Logger.log("mapGroupReceivingCountryCurrency : "+insQry.toString(), "GroupCountryCurrency.java", "GroupCountryCurrency", null, Logger.INFO);
					insertResult = repository.executeQuery(insQry, params, paramTypes,(String)grpCntCurData.get(1));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in mapGroupReceivingCountryCurrency", "GroupCountryCurrency.java", "GroupCountryCurrency", t, Logger.CRITICAL);
					insertResult = -1;
				}
			}
			else
			{
				insertResult = result;
			}	
		}
		catch(Throwable t)
		{
			Logger.log("Error in addGroupCountryCurrency", "GroupCountryCurrency.java", "GroupCountryCurrency", t, Logger.CRITICAL);
			insertResult = -1;
		}
		finally
		{
			params     = null;
			paramTypes = null;
		}

		return insertResult;
	}
	
	public int checkGroupReceivingCountryCurrencyExists(String groupId, String sendCountryCode, String sendCurrencyCode, String recvCountryCode,String recvCurrencyCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result                      = 1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT sendCountryCode FROM GroupCountryCurrencyReceivingCountryCurrency WHERE upper(groupId) = upper( ? ) and  upper(sendCountryCode) = upper( ? ) and upper(sendCurrencyCode) = upper( ? ) and upper(recvCountryCode) = upper( ? ) and upper(recvCurrencyCode) = upper( ? )");

		params.add(groupId);
		paramTypes.add(0);
		params.add(sendCountryCode);
		paramTypes.add(0);
		params.add(sendCurrencyCode);
		paramTypes.add(0);
		params.add(recvCountryCode);
		paramTypes.add(0);
		params.add(recvCurrencyCode);
		paramTypes.add(0);

		try
		{
			//Logger.log("checkGroupReceivingCountryCurrencyExists : "+selectRecordQry.toString(), "GroupCountryCurrency.java", "GroupCountryCurrency", null, Logger.INFO);
			recordData = repository.getRepositoryItems(selectRecordQry,params, paramTypes,groupId);		

			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkGroupReceivingCountryCurrencyExists", "GroupCountryCurrency.java", "GroupCountryCurrency", t, Logger.CRITICAL);
			recordData = null;
		}
		finally{
			params     = null;
			paramTypes = null; 
			recordData = null;
		}

		return result;
	}
	
	public int modifyGroupCountryCurrencyReceivingCountryCurrency(ArrayList grpCtryCurrencyInfo)
	{  
		ArrayList quries								= new ArrayList();
		ArrayList<ArrayList<Object>> paramsList 		= new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList 	= new ArrayList<ArrayList<Integer>>();
		StringBuffer updQry		                        = new StringBuffer();
		ArrayList<Object> params		                = null;
		ArrayList<Integer> paramTypes	                = null;
		int insertResult		                        = -1;		

		try
		{
			for(int x=1; x < grpCtryCurrencyInfo.size(); x = x+6)
			{
				updQry		= new StringBuffer();

				updQry.append(" UPDATE  GroupCountryCurrencyReceivingCountryCurrency SET ");
				updQry.append("		isActive		= ? ,						");
				updQry.append("		updatedBy		= ? ,						");
				updQry.append("		updatedDate		= GETDATE()					");	
				updQry.append("	WHERE 											");
				updQry.append("		groupId			    = ?						");
				updQry.append("	AND	sendCountryCode		= ?						");
				updQry.append("	AND	sendCurrencyCode	= ?						");		
				updQry.append("	AND	recvCountryCode	    = ?						");		
				updQry.append("	AND	recvCurrencyCode	= ?						");		
				quries.add(updQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();



				params.add((String)grpCtryCurrencyInfo.get(x+5));
				paramTypes.add(0);
				params.add((String)grpCtryCurrencyInfo.get(0));
				paramTypes.add(0);
				params.add((String)grpCtryCurrencyInfo.get(x));
				paramTypes.add(0);
				params.add((String)grpCtryCurrencyInfo.get(x+1));
				paramTypes.add(0);
				params.add((String)grpCtryCurrencyInfo.get(x+2));
				paramTypes.add(0);
				params.add((String)grpCtryCurrencyInfo.get(x+3));
				paramTypes.add(0);
				params.add((String)grpCtryCurrencyInfo.get(x+4));
				paramTypes.add(0);
				
							
				paramsList.add(params);
				paramTypesList.add(paramTypes);
			}	

			try 
			{
				//Logger.log("modifyGroupCountryCurrencyReceivingCountryCurrency : "+updQry.toString(), "Group.java", "Group", null, Logger.INFO);
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)grpCtryCurrencyInfo.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in modifyGroupCountryCurrencyReceivingCountryCurrency", "Group.java", "Group", t, Logger.CRITICAL);
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyGroupCountryCurrencyReceivingCountryCurrency", "Group.java", "Group", t, Logger.CRITICAL);
			insertResult = -1;
		}
		finally
		{
			updQry 			= null;
			quries			= null;
			params   		= null;
			paramTypes 		= null;
			paramsList 		= null;
			paramTypesList 	= null;
		}

		return insertResult;
	}
	
	public ArrayList getGroupCountryCurrencyReceivingList(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
		
		query.append(" SELECT												");//0
		query.append(" 		a.groupId,										");//1
		query.append(" 		b.countryCode,									");//2
		query.append(" 		b.currencyCode,									");//3
		query.append(" 		c.countryCode,									");//4
		query.append(" 		c.currencyCode, 								");//5
		query.append(" 		a.isActive										");//6
		query.append(" FROM 												");
		query.append(" 		GroupCountryCurrencyReceivingCountryCurrency a,	");
		query.append(" 		GroupCountryCurrency b, 	 					");
		query.append(" 		GroupRecvCountryCurrency c,						");
		query.append(" 		GroupMaster d									");
		query.append(" WHERE 												");
		query.append(" 		a.sendCountryCode  = b.countryCode				");
		query.append("	AND a.sendCurrencyCode = b.currencyCode				");
		query.append("  AND a.recvCountryCode  = c.countryCode				");
		query.append("  AND a.recvCurrencyCode = c.currencyCode				");
		query.append("  AND a.groupId = b.groupId							");
		query.append("  AND c.groupId = b.groupId							");
		query.append("	AND d.groupId=?										");

		params.add(groupId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupCountryCurrencyReceivingList", "Country.java", "Country", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public ArrayList getGroupCountryCurrency(String groupId,String countryCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();		

		query.append(" SELECT									");
		query.append(" 		a.groupId,							");
		query.append(" 		b.groupName,						");
		query.append(" 		a.countryCode,						");
		query.append(" 		c.country, 							");
		query.append(" 		a.currencyCode, 					");
		query.append(" 		d.currency, 						");
		query.append("		a.isActive							");
		query.append(" FROM 									");
		query.append(" 		GroupCountryCurrency a, 			");
		query.append(" 		GroupMaster b, 						");
		query.append(" 		Country c,							");
		query.append(" 		Currency d							");
		query.append(" WHERE 									");
		query.append(" 		a.groupId = b.groupId 				");
		query.append(" AND	a.countryCode = c.countryCode		");
		query.append(" AND	a.currencyCode = d.currencyCode		");
		query.append(" AND	a.groupId = ?						");

		params.add(groupId);
		paramTypes.add(0);

		if (!countryCode.equals(""))	
		{
			query.append(" AND	a.countryCode	= ?					");

			params.add(countryCode);
			paramTypes.add(0);
		}

		query.append(" ORDER BY c.displayOrder 						");

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupCountryCurrency", "GroupCountryCurrency.java", "GroupCountryCurrency", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public ArrayList getGroupCountryCurrencyReceivingList(String groupId,String countryCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
		
		query.append(" SELECT												");//0
		query.append(" 		a.groupId,										");//1
		query.append(" 		b.countryCode,									");//2
		query.append(" 		b.currencyCode,									");//3
		query.append(" 		c.countryCode,									");//4
		query.append(" 		c.currencyCode, 								");//5
		query.append(" 		a.isActive										");//6
		query.append(" FROM 												");
		query.append(" 		GroupCountryCurrencyReceivingCountryCurrency a,	");
		query.append(" 		GroupCountryCurrency b, 	 					");
		query.append(" 		GroupRecvCountryCurrency c						");
		query.append(" WHERE 												");
		query.append(" 		a.sendCountryCode  = b.countryCode				");
		query.append("	AND a.sendCurrencyCode = b.currencyCode				");
		query.append("  AND a.recvCountryCode  = c.countryCode				");
		query.append("  AND a.recvCurrencyCode = c.currencyCode				");
		query.append("  AND a.groupId = b.groupId							");
		query.append("  AND a.groupId = c.groupId							");
		query.append("	AND a.groupId=?										");

		params.add(groupId);
		paramTypes.add(0);

		if (!countryCode.equals(""))	
		{
			query.append(" AND	a.sendCountryCode	= ?					");

			params.add(countryCode);
			paramTypes.add(0);
		}

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupCountryCurrencyReceivingList", "Country.java", "Country", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public ArrayList getGroupRecvCountryCurrency(String groupId,String countryCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();		

		query.append(" SELECT									");
		query.append(" 		a.groupId,							");
		query.append(" 		b.groupName,						");
		query.append(" 		a.countryCode,						");
		query.append(" 		c.country, 							");
		query.append(" 		a.currencyCode, 					");
		query.append(" 		d.currency, 						");
		query.append("		a.isActive							");
		query.append(" FROM 									");
		query.append(" 		GroupRecvCountryCurrency a, 		");
		query.append(" 		GroupMaster b, 						");
		query.append(" 		Country c,							");
		query.append(" 		Currency d							");
		query.append(" WHERE 									");
		query.append(" 		a.groupId = b.groupId 				");
		query.append(" AND	a.countryCode = c.countryCode		");
		query.append(" AND	a.currencyCode = d.currencyCode		");
		query.append(" AND	a.groupId = ?						");

		params.add(groupId);
		paramTypes.add(0);

		if (!countryCode.equals(""))	
		{
			query.append(" AND	a.countryCode	= ?					");

			params.add(countryCode);
			paramTypes.add(0);
		}

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupRecvCountryCurrencyList", "GroupCountryCurrency.java", "GroupCountryCurrency", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}

	public ArrayList getActiveGroupRecvCountryCurrency(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();		

		query.append(" SELECT DISTINCT							");
		query.append(" 		a.groupId,							");
		query.append(" 		b.groupName,						");
		query.append(" 		a.countryCode,						");
		query.append(" 		c.country, 							");
		query.append(" 		a.currencyCode, 					");
		query.append(" 		d.currency, 						");
		query.append("		a.isActive,							");
		query.append("		c.displayOrder						");
		query.append(" FROM 									");
		query.append(" 		GroupRecvCountryCurrency a, 		");
		query.append(" 		GroupMaster b, 						");
		query.append(" 		Country c,							");
		query.append(" 		Currency d							");
		query.append(" WHERE 									");
		query.append(" 		a.groupId = b.groupId 				");
		query.append(" AND	a.countryCode = c.countryCode		");
		query.append(" AND	a.currencyCode = d.currencyCode		");
		query.append(" AND	a.isActive = 'Y'					");
		query.append(" AND	c.isActive = 'Y'					");
		query.append(" AND	a.groupId = ?						");
		query.append(" ORDER BY c.displayOrder 					");

		params.add(groupId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getActiveGroupCountryCurrencyForProgramCode", "GroupCountryCurrency.java", "GroupCountryCurrency", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public ArrayList getActiveGroupRecvCountryCurrency(String groupId, String sendCountryCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();		

		query.append(" SELECT DISTINCT							");
		query.append(" 		a.groupId,							");
		query.append(" 		b.groupName,						");
		query.append(" 		a.recvcountryCode,						");
		query.append(" 		c.country, 							");
		query.append(" 		a.recvcurrencyCode, 					");
		query.append(" 		d.currency, 						");
		query.append("		a.isActive,							");
		query.append("		c.displayOrder						");
		query.append(" FROM 									");
		query.append(" 		GroupCountryCurrencyReceivingCountryCurrency a, 		");
		query.append(" 		GroupMaster b, 						");
		query.append(" 		Country c,							");
		query.append(" 		Currency d							");
		query.append(" WHERE 									");
		query.append(" 		a.groupId = b.groupId 				");
		query.append(" AND	a.recvcountryCode = c.countryCode		");
		query.append(" AND	a.recvcurrencyCode = d.currencyCode		");
		query.append(" AND	a.isActive = 'Y'					");
		query.append(" AND	c.isActive = 'Y'					");
		query.append(" AND	a.groupId = ?						");
		query.append(" AND	a.sendCountryCode = ?				");
		query.append(" ORDER BY c.displayOrder 					");

		params.add(groupId);
		paramTypes.add(0);
		params.add(sendCountryCode);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getActiveGroupCountryCurrencyForProgramCode", "GroupCountryCurrency.java", "GroupCountryCurrency", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
}
