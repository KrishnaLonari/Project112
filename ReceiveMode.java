/*
 * @(#)ReceiveMode.java	29-Mar-2012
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
*  Class Name:			ReceiveMode

*  Class Description:	This class use to manage ReceiveMode details.

*  Methods List:         
 
    public int addReceiveMode(ArrayList receiveModeInfo);
	
	public int checkReceiveModeExists(String receiveModeCode);
	
	public ArrayList getReceiveModeDetails(String receiveModeCode);
	
	public int modifyReceiveMode(ArrayList formData);
	
	public ArrayList getReceiveModeList();
	
	public int addCountryCurrencyReceiveMode(ArrayList countryCurrencyInfo);
	
	public int checkCountryCurrencyReceiveModeExists(String countryCode, String currencyCode, String receiveModeCode);
	
	public ArrayList getCountryCurrencyReceiveModeList();
	
	public ArrayList getGroupCountryCurrencyReceiveModeList(String groupId);
	
	public int mapGroupCountryCurrencyReceiveMode(ArrayList grpCntCurData);
	
	public int checkGroupCountryCurrencyReceiveModeExists(String groupId, String countryCode, String currencyCode,String receiveModeCode);
	
	public ArrayList getGroupCountryCurrencyReceiveModeList(String groupId, String recvCountryCode);
	
	
*  Method Description:	

*  List of JSPs associated with this class:	 secure/admin/addReceiveModeAction.jsp

*  Version:				1.00, 29-Mar-2012

*  Author:				Shankar
*/

public class ReceiveMode implements Serializable{
	
	/**
	 * This represents a referance of DataAccessLayer class.
	 */
	
	SQLRepository repository;
	
	/**
	 *	Default no parameter constructor
	 */

	public ReceiveMode(){

		repository = new SQLRepository();
	}
	
	public int addReceiveMode(ArrayList receiveModeInfo)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;

		try
		{
			int result = checkReceiveModeExists((String)receiveModeInfo.get(0),(String)receiveModeInfo.get(2));

			if (result != -9)
			{
				insQry.append(" INSERT INTO ReceiveMode (		");
				insQry.append("		receiveModeCode,			");
				insQry.append("		receiveModeDesc ) VALUES (	");
				insQry.append("		?, ? )						");

				params.add(((String)receiveModeInfo.get(0)).toUpperCase());
				paramTypes.add(0);
				params.add((String)receiveModeInfo.get(1));
				paramTypes.add(0);

				try 
				{
					//Logger.log("addReceiveMode: "+insQry.toString(), "ReceiveMode.java", "ReceiveMode", null, Logger.INFO);
					insertResult = repository.executeQuery(insQry, params, paramTypes, (String)receiveModeInfo.get(2));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in addReceiveMode", "ReceiveMode.java", "ReceiveMode", t, Logger.CRITICAL);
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
			Logger.log("Error in addReceiveMode", "ReceiveMode.java", "ReceiveMode", t, Logger.CRITICAL);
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
	
	public int checkReceiveModeExists(String receiveModeCode, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result 						= 1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT receiveModeCode FROM ReceiveMode WHERE upper(receiveModeCode) = upper( ? )");

		params.add(receiveModeCode);
		paramTypes.add(0);
		
		try
		{
			//Logger.log("checkReceiveModeExists : "+selectRecordQry.toString(), "ReceiveMode.java", "ReceiveMode", null, Logger.INFO);
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);
			
			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkReceiveModeExists", "ReceiveMode.java", "ReceiveMode", t, Logger.CRITICAL);
			recordData = null;
		}
		finally
		{
			params          = null;
			paramTypes      = null;
			recordData      = null;
			selectRecordQry = null;
		}	
		
		return result;
	}
	
	public ArrayList getReceiveModeDetails(String receiveModeCode, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		query.append(" SELECT                     ");
		query.append("		receiveModeCode,      ");
		query.append("		receiveModeDesc		  ");
		query.append(" FROM						  ");
		query.append("		ReceiveMode			  ");
		query.append(" WHERE					  ");
		query.append("		receiveModeCode = ?	  ");

		params.add(receiveModeCode);
		paramTypes.add(0);

		try
		{
			//Logger.log("getReceiveModeDetails"+query, "ReceiveMode.java", "ReceiveMode", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getReceiveModeDetails", "ReceiveMode.java", "ReceiveMode", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;	
			query      = null;
		}

		return result;
	}
	
	public int modifyReceiveMode(ArrayList formData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry             = new StringBuffer();
		int updateResult                = -1;
		
		try
		{
			updQry.append(" UPDATE	ReceiveMode  SET	");
			updQry.append("		receiveModeDesc	= ?		");	
			updQry.append(" WHERE						");
			updQry.append("		receiveModeCode	= ?		");
			
			params.add((String)formData.get(1));
			paramTypes.add(0);
			params.add(((String)formData.get(0)).toUpperCase());
			paramTypes.add(0);

			//Logger.log("modifyReceiveMode: "+updQry.toString(), "ReceiveMode.java", "ReceiveMode", null, Logger.INFO);
			updateResult = repository.executeQuery(updQry, params, paramTypes, (String)formData.get(2));			
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyReceiveMode", "ReceiveMode.java", "ReceiveMode", t, Logger.CRITICAL);
			updateResult = -1;
		}
		finally
		{
			params     = null;
			paramTypes = null;	
			updQry     = null;
		}
		
		return updateResult;
	}	

	public ArrayList getReceiveModeList(String groupId)
	{
		ArrayList result   = new ArrayList();
		StringBuffer query = new StringBuffer();

		query.append(" SELECT					");
		query.append("		receiveModeCode,	");
		query.append("		receiveModeDesc		");
		query.append(" FROM						");
		query.append("		ReceiveMode	 		");
		query.append(" ORDER BY					");
		query.append("		receiveModeDesc		");

		try
		{
			//Logger.log("getReceiveModeList"+query, "ReceiveMode.java", "ReceiveMode", null, Logger.INFO);
			result = repository.getRepositoryItems(query, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getReceiveModeList", "ReceiveMode.java", "ReceiveMode", t, Logger.CRITICAL);
		}
		finally
		{			
			query=null;
		}

		return result;
	}

	public int addCountryCurrencyReceiveMode(ArrayList countryCurrencyInfo)
	{  
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult				= -1;

		try
		{
			int result = checkCountryCurrencyReceiveModeExists((String)countryCurrencyInfo.get(0), (String)countryCurrencyInfo.get(1),(String)countryCurrencyInfo.get(2), (String)countryCurrencyInfo.get(3) );

			if (result != -9)
			{
				insQry.append(" INSERT INTO CountryCurrencyReceiveMode(  ");
				insQry.append("		countryCode,				         ");
				insQry.append("		currencyCode,				         ");	
				insQry.append("		receiveModeCode)				     ");
				insQry.append("		VALUES (?, ?, ?)                     ");

				params.add((String)countryCurrencyInfo.get(0));
				paramTypes.add(0);
				params.add((String)countryCurrencyInfo.get(1));
				paramTypes.add(0);
				params.add((String)countryCurrencyInfo.get(2));
				paramTypes.add(0);
				
				try 
				{
					//Logger.log("checkCountryCurrencyReceiveModeExists : "+insQry.toString(), "checkCountryCurrencyReceive.java", "checkCountryCurrencyReceive", null, Logger.INFO);
					insertResult = repository.executeQuery(insQry, params, paramTypes, (String)countryCurrencyInfo.get(3));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in addCountryCurrencyReceiveMode", "checkCountryCurrencyReceive.java", "checkCountryCurrencyReceive", t, Logger.CRITICAL);
					insertResult = -1;
				}
				finally
				{
					insQry     = null;
					paramTypes = null;
					params	   = null;					
				}
			}
			else
			{
			
				insertResult = result;
			}	
		}
		catch(Throwable t)
		{
			Logger.log("Error in addCountryCurrencyReceiveMode", "addCountryCurrencyReceiveMode.java", "addCountryCurrencyReceiveMode", t, Logger.CRITICAL);
			insertResult = -1;
		}
		finally
		{
			params     = null;
			paramTypes = null;
		}

		return insertResult;
	} 
	
	public int checkCountryCurrencyReceiveModeExists(String countryCode, String currencyCode, String receiveModeCode, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result                      = 1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT countryCode FROM CountryCurrencyReceiveMode WHERE upper(countryCode) = upper( ? ) and upper(currencyCode) = upper( ? ) and upper(receiveModeCode) = upper( ? )");

		params.add(countryCode);
		paramTypes.add(0);
		params.add(currencyCode);
		paramTypes.add(0);
		params.add(receiveModeCode);
		paramTypes.add(0);
		
		try
		{
			//Logger.log("checkCountryCurrencyReceiveModeExists : "+selectRecordQry.toString(), "CountryCurrencyReceiveMode.java", "CountryCurrencyReceiveMode", null, Logger.INFO);
			recordData = repository.getRepositoryItems(selectRecordQry,params, paramTypes, groupId);		

			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkCountryCurrencyReceiveModeExists", "CountryCurrencyReceiveMode.java", "CountryCurrencyReceiveMode", t, Logger.CRITICAL);
			recordData = null;
		}
		finally
		{			
			recordData = null;
			paramTypes = null;
			params     = null;
		}	

		return result;
	}
	
	public ArrayList getCountryCurrencyReceiveModeList(String groupId)
	{
		ArrayList result   = new ArrayList();
		StringBuffer query = new StringBuffer();

		query.append(" SELECT									   ");
		query.append(" 		a.countryCode,						   ");
		query.append(" 		b.country,							   ");
		query.append(" 		a.currencyCode, 					   ");
		query.append(" 		c.currency, 						   ");
		query.append("		a.receiveModeCode, 					   ");
		query.append(" 		d.receiveModeDesc 					   ");
		query.append(" FROM 									   ");
		query.append(" 		CountryCurrencyReceiveMode a, 		   ");
		query.append(" 		Country  b, 						   ");
		query.append(" 		Currency c, 						   ");
		query.append(" 		ReceiveMode d					       ");
		query.append(" WHERE 									   ");
		query.append(" 		a.countryCode = b.countryCode		   ");
		query.append(" AND	a.currencyCode = c.currencyCode		   ");
		query.append(" AND	a.receiveModeCode = d.receiveModeCode  ");

		try
		{
			//Logger.log("getCountryCurrencyReceiveModeList"+query, "CountryCurrencyReceiveMode.java", "CountryCurrencyReceiveMode", null, Logger.INFO);
			result = repository.getRepositoryItems(query, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCountryCurrencyReceiveModeList", "CountryCurrencyReceiveMode.java", "CountryCurrencyReceiveMode", t, Logger.CRITICAL);
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	public ArrayList getGroupCountryCurrencyReceiveModeList(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();		

		query.append(" SELECT										");
		query.append(" 		a.groupId,								");
		query.append(" 		b.groupName,							");
		query.append(" 		a.countryCode,							");
		query.append(" 		c.country, 								");
		query.append(" 		a.currencyCode, 						");
		query.append(" 		d.currency, 							");
		query.append(" 		e.receiveModeCode, 						");
		query.append(" 		e.receiveModeDesc, 						");
		query.append("		a.isActive								");
		query.append(" FROM 										");
		query.append(" 		GroupCountryCurrencyReceiveMode a, 		");
		query.append(" 		GroupMaster b, 							");
		query.append(" 		Country c,								");
		query.append(" 		Currency d,								");
		query.append(" 		ReceiveMode e							");
		query.append(" WHERE 										");
		query.append(" 		a.groupId = b.groupId 					");
		query.append(" AND	a.countryCode = c.countryCode			");
		query.append(" AND	a.currencyCode = d.currencyCode			");
		query.append(" AND	a.receiveModeCode  = e.receiveModeCode	");
		query.append(" AND	a.isActive	= 'Y'						");
		query.append(" AND	a.groupId	= ?							");
	
		params.add(groupId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupCountryCurrencyReceiveModeList", "Country.java", "Country", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public int mapGroupCountryCurrencyReceiveMode(ArrayList grpCntCurData)
	{  
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;

		try
		{
			int result = checkGroupCountryCurrencyReceiveModeExists((String)grpCntCurData.get(1), (String)grpCntCurData.get(2), (String)grpCntCurData.get(3),(String)grpCntCurData.get(4));

			if (result != -9)
			{
				insQry.append(" INSERT INTO GroupCountryCurrencyReceiveMode(		");
				insQry.append("		groupId,										");
				insQry.append("		countryCode,									");	
				insQry.append("		currencyCode,									");	
				insQry.append("		receiveModeCode,								");	
				insQry.append("		isActive,										");
				insQry.append("		updatedBy,										");
				insQry.append("		updatedDate)									");
				insQry.append("		VALUES (?, ?, ?, ?, 'Y',?, GETDATE())");

				params.add((String)grpCntCurData.get(1));
				paramTypes.add(0);
				params.add((String)grpCntCurData.get(2));
				paramTypes.add(0);
				params.add((String)grpCntCurData.get(3));
				paramTypes.add(0);
				params.add((String)grpCntCurData.get(4));
				paramTypes.add(0);
				params.add((String)grpCntCurData.get(0));
				paramTypes.add(0);
	
				try 
				{
					//Logger.log("mapGroupCountryCurrencyReceiveMode : "+insQry.toString(), "GroupCountryCurrency.java", "GroupCountryCurrency", null, Logger.INFO);
					insertResult = repository.executeQuery(insQry, params, paramTypes,(String)grpCntCurData.get(1));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in mapGroupCountryCurrencyReceiveMode", "GroupCountryCurrency.java", "GroupCountryCurrency", t, Logger.CRITICAL);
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
			insQry = null;
			params=null;
			paramTypes=null;
		}

		return insertResult;
	} 

	public int checkGroupCountryCurrencyReceiveModeExists(String groupId, String countryCode, String currencyCode,String receiveModeCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result 						= 1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT countryCode FROM GroupCountryCurrencyReceiveMode WHERE upper(groupId) = upper( ? ) and  upper(countryCode) = upper( ? ) and upper(currencyCode) = upper( ? ) and upper(receiveModeCode) = upper( ? ) ");

		params.add(groupId);
		paramTypes.add(0);
		params.add(countryCode);
		paramTypes.add(0);
		params.add(currencyCode);
		paramTypes.add(0);
		params.add(receiveModeCode);
		paramTypes.add(0);
		
		try
		{
			//Logger.log("checkGroupCountryCurrencyReceiveModeExists : "+selectRecordQry.toString(), "GroupCountryCurrency.java", "GroupCountryCurrency", null, Logger.INFO);
			recordData = repository.getRepositoryItems(selectRecordQry,params, paramTypes,groupId);		

			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkGroupCountryCurrencyReceiveModeExists", "GroupCountryCurrency.java", "GroupCountryCurrency", t, Logger.CRITICAL);
			recordData = null;
		}
		finally{
			params      = null;
			paramTypes  = null; 
			recordData  = null;
		}

		return result;
	}
	
	/**
	 * This method provides functionality to get Receive Mode Code DropDown data 
	 * 
	 */
	public ArrayList getGroupCountryCurrencyReceiveModeList(String groupId, String recvCountryCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		

		query.append(" SELECT										");
		query.append(" 		a.groupId,								");
		query.append(" 		b.groupName,							");
		query.append(" 		a.countryCode,							");
		query.append(" 		c.country, 								");
		query.append(" 		a.currencyCode, 						");
		query.append(" 		d.currency, 							");
		query.append(" 		e.receiveModeCode, 						");
		query.append(" 		e.receiveModeDesc, 						");
		query.append("		a.isActive								");
		query.append(" FROM 										");
		query.append(" 		GroupCountryCurrencyReceiveMode a, 		");
		query.append(" 		GroupMaster b, 							");
		query.append(" 		Country c,								");
		query.append(" 		Currency d,								");
		query.append(" 		ReceiveMode e							");
		query.append(" WHERE 										");
		query.append(" 		a.groupId = b.groupId 					");
		query.append(" AND	a.countryCode = c.countryCode			");
		query.append(" AND	a.currencyCode = d.currencyCode			");
		query.append(" AND	a.receiveModeCode  = e.receiveModeCode	");
		query.append(" AND	a.isActive	= 'Y'						");
		query.append(" AND	a.groupId	= ?							");
		query.append(" AND	c.countryCode	= ?						");	

		params.add(groupId);
		paramTypes.add(0);
		params.add(recvCountryCode);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupCountryCurrencyReceiveModeList", "Country.java", "Country", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public int modifyGroupCountryCurrencyReceiveMode(ArrayList grpCtryCurrencyInfo)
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
			for(int x=1; x < grpCtryCurrencyInfo.size(); x = x+5)
			{
				updQry		= new StringBuffer();

				updQry.append(" UPDATE  GroupCountryCurrencyReceiveMode SET		");
				updQry.append("		isActive		= ? ,						");
				updQry.append("		updatedBy		= ? ,						");
				updQry.append("		updatedDate		= GETDATE()					");	
				updQry.append("	WHERE 											");
				updQry.append("		groupId			= ?							");
				updQry.append("	AND	countryCode		= ?							");
				updQry.append("	AND	currencyCode	= ?							");
				updQry.append("	AND	receiveModeCode	= ?							");
			
				quries.add(updQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
			
				params.add((String)grpCtryCurrencyInfo.get(x+4));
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
				Logger.log("Error in modifyGroupCountryCurrencyReceiveMode", "Group.java", "Group", t, Logger.CRITICAL);
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyGroupCountryCurrencyReceiveMode", "Group.java", "Group", t, Logger.CRITICAL);
			insertResult = -1;
		}
		finally
		{
			updQry 			= null;
			quries			= null;
			params    		= null;
			paramTypes 		= null;
			paramsList 		= null;
			paramTypesList 	= null;
		}

		return insertResult;
	} 
	
	public ArrayList getGroupCountryCurrencyReceiveMode(String groupId,String countryCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();		

		query.append(" SELECT										");
		query.append(" 		a.groupId,								");
		query.append(" 		b.groupName,							");
		query.append(" 		a.countryCode,							");
		query.append(" 		c.country, 								");
		query.append(" 		a.currencyCode, 						");
		query.append(" 		d.currency, 							");
		query.append(" 		e.receiveModeCode, 						");
		query.append(" 		e.receiveModeDesc, 						");
		query.append("		a.isActive								");
		query.append(" FROM 										");
		query.append(" 		GroupCountryCurrencyReceiveMode a, 		");
		query.append(" 		GroupMaster b, 							");
		query.append(" 		Country c,								");
		query.append(" 		Currency d,								");
		query.append(" 		ReceiveMode e							");
		query.append(" WHERE 										");
		query.append(" 		a.groupId = b.groupId 					");
		query.append(" AND	a.countryCode = c.countryCode			");
		query.append(" AND	a.currencyCode = d.currencyCode			");
		query.append(" AND	a.receiveModeCode  = e.receiveModeCode	");
		query.append(" AND	a.groupId	= ?							");
	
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
			Logger.log("Error in getGroupCountryCurrencyReceiveModeList", "Country.java", "Country", t, Logger.CRITICAL);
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
