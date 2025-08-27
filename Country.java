/*
 * @(#)Country.java	30-Mar-2012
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
*  Class Name:			Country

*  Class Description:	This class use to manage Country details.

*  Methods List:        


    public int addCountry(ArrayList countryInfo);
	
	public int checkCountryExists(String countryCode);
	
	public ArrayList getCountryList();
	
	public ArrayList getCountryDetails(String countryCode);
	
	public int modifyCountry(ArrayList formData);
	
	public int addCountryCurrency(ArrayList countryInfo);
	
	public int checkCountryCurrencyExists(String countryCode, String currencyCode);
	
	public ArrayList getCountryCurrencyList();
	
	public ArrayList getActiveStateList(String countryCode);
	
	public ArrayList getActiveCountriesList();
	
	public ArrayList getActiveCityList(String countryCode, String state);
	
	public int addState(ArrayList stateInfo);
	
	public int checkStateExists(String countryCode);
	
	public ArrayList getCountryPhoneCode();
	
	public ArrayList getCountryCurrency(String groupId);
	
	public ArrayList getRecvCountryCurrency(String groupId);
	
	public ArrayList getStateDetails(String countryCode);
	
	public int modifyState(ArrayList formData);
	
	public ArrayList getActiveStateDetails(String countryCode);
	
	public ArrayList getStateCityDetails(String countryCode,String state);

*  Method Description:	

*  List of JSPs associated with this class:	 secure/admin/addCountryAction.jsp

*  Version:				1.00, 30-Mar-2012

*  Author:				Shankar
*/


public class Country implements Serializable {
	
	/**
	 * This represents a referance of DataAccessLayer class.
	 */
	
	SQLRepository repository;
	
	/**
	 *	Default no parameter constructor
	 */

	public Country(){

		repository = new SQLRepository();
	}
	
	public int addCountry(ArrayList countryInfo)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
	   int insertResult		            = -1;

		try
		{
			int result = checkCountryExists((String)countryInfo.get(0),(String)countryInfo.get(9));

			if (result != -9)
			{
				insQry.append(" INSERT INTO Country (					");
				insQry.append("		countryCode,						");
				insQry.append("		country,							");
				insQry.append("		isoCountryCode,						");
				insQry.append("		countryPhoneCode,					");
				insQry.append("		numericCode,						");
				insQry.append("		displayOrder,						");
				insQry.append("		timeZone,							");
				insQry.append("		isNegativeCountry,					");
				insQry.append("		isActive ) VALUES (				    ");
				insQry.append("		? , ? , ? , ? , ? ,?, ?, ?, ?)	    ");

				params.add(((String)countryInfo.get(0)).toUpperCase());
				paramTypes.add(0);
				params.add((String)countryInfo.get(1));
				paramTypes.add(0);
				params.add(((String)countryInfo.get(2)).toUpperCase());
				paramTypes.add(0);
				params.add((String)countryInfo.get(3));
				paramTypes.add(0);
				params.add((String)countryInfo.get(4));
				paramTypes.add(0);
				params.add((String)countryInfo.get(5));
				paramTypes.add(0);
				params.add((String)countryInfo.get(6));
				paramTypes.add(0);
				params.add((String)countryInfo.get(7));
				paramTypes.add(0);
				params.add((String)countryInfo.get(8));
				paramTypes.add(0);

				try 
				{
					//Logger.log("addCountry : "+insQry.toString(), "addCountry.java", "addCountry", null, Logger.INFO);
					insertResult = repository.executeQuery(insQry, params, paramTypes, (String)countryInfo.get(9));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in addCountry", "addCountry.java", "addCountry", t, Logger.CRITICAL);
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
			Logger.log("Error in addCountry", "addCountry.java", "addCountry", t, Logger.CRITICAL);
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
	
	public int checkCountryExists(String countryCode,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		int result                      = 1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT countryCode FROM Country WHERE upper(countryCode) = upper( ? )");

		params.add(countryCode);
		paramTypes.add(0);

		ArrayList recordData  = new ArrayList();
		try
		{
			//Logger.log("checkCountryExists : "+selectRecordQry.toString(), "Country.java", "Country", null, Logger.INFO);
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);	
			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkCountryExists", "Country.java", "Country", t, Logger.CRITICAL);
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
	
	public ArrayList getCountryList(String groupId)
	{
		ArrayList result = new ArrayList();
		StringBuffer query = new StringBuffer();

		query.append(" SELECT					");
		query.append("		countryCode,		");
		query.append("		country,	        ");
		query.append("		isoCountryCode,		");
		query.append("		countryPhoneCode,	");
		query.append("		numericCode,		");
		query.append("		displayOrder,		");
		query.append("		isNegativeCountry,	");
		query.append("		isActive	        ");
		query.append(" FROM						");
		query.append("		Country		 	    ");
		query.append(" ORDER BY					");
		query.append("		countryCode		    ");

		try
		{
			//Logger.log("getCountryList"+query, "Country.java", "Country", null, Logger.INFO);
			result = repository.getRepositoryItems(query, groupId);
			
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCountryList", "Country.java", "Country", t, Logger.CRITICAL);
		}
		finally
		{
			query = null;
		}

		return result;
	}

	public ArrayList getCountryDetails(String countryCode,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();		

		query.append(" SELECT                        ");
		query.append("		countryCode,			 ");
		query.append("		country,		         ");
		query.append("		isoCountryCode,		     ");
		query.append("		countryPhoneCode,	     ");
		query.append("		numericCode,	         ");
		query.append("		displayOrder,		     ");
		query.append("		timeZone,				 ");
		query.append("		isNegativeCountry,		 ");
		query.append("		isActive		         ");
		query.append(" FROM							 ");
		query.append("		Country			         ");
		query.append(" WHERE					     ");
		query.append("		countryCode = ?	         ");

		params.add(countryCode);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query,params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCountryDetails", "Country.java", "Country", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public int modifyCountry(ArrayList formData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult    			= -1;

		try
		{
			updQry.append(" UPDATE	Country  SET              ");
			updQry.append("		country		        = ?,      ");	
			updQry.append("		isoCountryCode	    = ?,      ");	
			updQry.append("		countryPhoneCode    = ?,      ");	
			updQry.append("		numericCode		    = ?,      ");	
			updQry.append("		displayOrder	    = ?,	  ");
            updQry.append("		isNegativeCountry	= ?,      ");
			updQry.append("		isActive	        = ?,	  ");
			updQry.append("		timeZone	        = ?	      ");
			updQry.append(" WHERE							  ");
			updQry.append("		countryCode	        = ?       ");
			
			params.add((String)formData.get(1));
			paramTypes.add(0);
			params.add((String)formData.get(2));
			paramTypes.add(0);
			params.add((String)formData.get(3));
			paramTypes.add(0);
			params.add((String)formData.get(4));
			paramTypes.add(0);
			params.add((String)formData.get(5));
			paramTypes.add(0);
			params.add((String)formData.get(6));
			paramTypes.add(0);
			params.add((String)formData.get(7));
			paramTypes.add(0);
			params.add((String)formData.get(8));
			paramTypes.add(0);
			params.add((String)formData.get(0));
			paramTypes.add(0);
			
			//Logger.log("modifyCountry: "+updQry.toString(), "Country.java", "Country", null, Logger.INFO);
			updateResult = repository.executeQuery(updQry, params, paramTypes, (String)formData.get(9));			
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyCountry", "Country.java", "Country", t, Logger.CRITICAL);
			updateResult = -1;
		}
		finally
		{
			params      = null;
			paramTypes  = null;
			updQry      = null;
		}

		return updateResult;
	}

	public int addCountryCurrency(ArrayList countryInfo)
	{  
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult				= -1;

		try
		{
			int result = checkCountryCurrencyExists((String)countryInfo.get(0), (String)countryInfo.get(1), (String)countryInfo.get(2));

			if (result != -9)
			{
				insQry.append(" INSERT INTO CountryCurrency(	");
				insQry.append("		countryCode,				");
				insQry.append("		currencyCode)				");	
				insQry.append("		VALUES (?, ?)               ");

				params.add((String)countryInfo.get(0));
				paramTypes.add(0);
				params.add((String)countryInfo.get(1));
				paramTypes.add(0);
				
				try 
				{
					//Logger.log("checkCountryCurrencyExists : "+insQry.toString(), "CountryCurrency.java", "CountryCurrency", null, Logger.INFO);
					insertResult = repository.executeQuery(insQry, params, paramTypes, (String)countryInfo.get(2));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in checkCountryCurrencyExists", "CountryCurrency.java", "CountryCurrency", t, Logger.CRITICAL);
					insertResult = -1;
				}
				finally
				{
					insQry 		= null;
					params 		= null;
					paramTypes 	= null;					
				}
			}
			else
			{
			
				insertResult = result;
			}	
		}
		catch(Throwable t)
		{
			Logger.log("Error in addCountryCurrency", "CountryCurrency.java", "CountryCurrency", t, Logger.CRITICAL);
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
	
	public int checkCountryCurrencyExists(String countryCode, String currencyCode,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result                      = 1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT countryCode FROM CountryCurrency WHERE upper(countryCode) = upper( ? ) and upper(currencyCode) = upper( ? )");

		params.add(countryCode);
		paramTypes.add(0);
		params.add(currencyCode);
		paramTypes.add(0);
		
		try
		{
			//Logger.log("checkCountryCurrencyExists : "+selectRecordQry.toString(), "CountryCurrency.java", "CountryCurrency", null, Logger.INFO);
			recordData = repository.getRepositoryItems(selectRecordQry,params, paramTypes, groupId);		
			
			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkCountryCurrencyExists", "CountryCurrency.java", "CountryCurrency", t, Logger.CRITICAL);
			recordData = null;
		}
		finally
		{		
			recordData = null;
			params     = null;
			paramTypes = null;
		}	

		return result;
	}

	public ArrayList getCountryCurrencyList(String groupId)
	{
		ArrayList result   = new ArrayList();
		StringBuffer query = new StringBuffer();

		query.append(" SELECT						        ");
		query.append(" 		a.countryCode,					");
		query.append(" 		b.country, 						");
		query.append("		a.currencyCode, 				");
		query.append(" 		c.currency 						");
		query.append(" FROM 								");
		query.append(" 		CountryCurrency a, 				");
		query.append(" 		Country b, 						");
		query.append(" 		Currency c						");
		query.append(" WHERE 								");
		query.append(" 		a.countryCode = b.countryCode 	");
		query.append(" AND	a.currencyCode = c.currencyCode	");

		try
		{
			//Logger.log("getCountryCurrencyList"+query, "Country.java", "Country", null, Logger.INFO);
			result = repository.getRepositoryItems(query, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCountryCurrencyList", "Country.java", "Country", t, Logger.CRITICAL);
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	public ArrayList getActiveStateList(String countryCode,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		query.append(" SELECT				");
		query.append("		state,			");
		query.append("		stateCode		");
		query.append(" FROM					");
		query.append("		State	 		");
		query.append(" WHERE		 		");
		query.append("		isActive = 'Y'	");
		query.append(" AND	countryCode = ?	");
		query.append(" ORDER BY				");
		query.append("		state			");

		params.add(countryCode);
		paramTypes.add(0);

		try
		{
			//Logger.log("getActiveStateList"+query, "State.java", "State", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getActiveStateList", "Country.java", "State", t, Logger.CRITICAL);
		}
		finally
		{	
			query	   = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getActiveCountriesList(String groupId)
	{
		ArrayList result 	= new ArrayList();
		StringBuffer query 	= new StringBuffer();
		

		query.append(" SELECT					");
		query.append("		countryCode,		");
		query.append("		country,	        ");
		query.append("		isoCountryCode,		");
		query.append("		countryPhoneCode,	");
		query.append("		numericCode,		");
		query.append("		displayOrder,		");
		query.append("		isNegativeCountry,	");
		query.append("		isActive	        ");
		query.append(" FROM						");
		query.append("		Country	 			");
		query.append(" WHERE					");
		query.append("		isActive = 'Y'		");
		query.append(" ORDER BY					");
		query.append("		country				");

		try
		{
			//Logger.log("getActiveCountriesList"+query, "Country.java", "Country", null, Logger.INFO);
			result = repository.getRepositoryItems(query, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getActiveCountriesList", "Country.java", "Country", t, Logger.CRITICAL);
		}

		return result;
	}
	
	public ArrayList getActiveCityList(String countryCode, String state,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		query.append(" SELECT				");
		query.append("		city,			");
		query.append("		cityCode		");
		query.append(" FROM					");
		query.append("		City	 		");
		query.append(" WHERE		 		");
		query.append("		isActive = 'Y'	");
		query.append(" AND	countryCode = ?	");
		query.append(" AND	state		= ?	");
		query.append(" ORDER BY				");
		query.append("		City			");

		params.add(countryCode);
		paramTypes.add(0);
		params.add(state);
		paramTypes.add(0);

		try
		{
			//Logger.log("getActiveCityList"+query, "City.java", "City", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getActiveCityList", "Country.java", "City", t, Logger.CRITICAL);
		}
		finally
		{	
			query	   = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public int addState(ArrayList stateInfo)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;		

		try
		{
			int result = checkStateExists((String)stateInfo.get(0), (String)stateInfo.get(2), (String)stateInfo.get(3));

			if (result != -9)
			{
				insQry.append(" INSERT INTO State(			");
				insQry.append("		countryCode,			");
				insQry.append("		state,					");
				insQry.append("		stateCode,				");
				insQry.append("		isActive ) VALUES (		");
				insQry.append("		? , ? , ? ,?)			");

				params.add(((String)stateInfo.get(0)).toUpperCase());
				paramTypes.add(0);
				params.add((String)stateInfo.get(1));
				paramTypes.add(0);
				params.add(((String)stateInfo.get(2)).toUpperCase());
				paramTypes.add(0);
				params.add("Y");
				paramTypes.add(0);

				try 
				{
					//Logger.log("addState : "+insQry.toString(), "State.java", "State", null, Logger.INFO);
					insertResult = repository.executeQuery(insQry, params, paramTypes, (String)stateInfo.get(3));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in addState", "Country.java", "State", t, Logger.CRITICAL);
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
			Logger.log("Error in addState", "Country.java", "State", t, Logger.CRITICAL);
			insertResult = -1;
		}
		finally
		{	
			insQry	   = null;
			params     = null;
			paramTypes = null;
		}

		return insertResult;
	}
	
	public int checkStateExists(String countryCode, String stateCode,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData            = new ArrayList();
		int result 						= 1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT countryCode FROM State WHERE upper(countryCode) = upper( ? ) and upper(stateCode ) = upper( ? ) ");

		params.add(countryCode);
		paramTypes.add(0);
		params.add(stateCode);
		paramTypes.add(0);
		
		try
		{
			//Logger.log("checkStateExists : "+selectRecordQry.toString(), "State.java", "State", null, Logger.INFO);
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);		
			
			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkStateExists", "State.java", "State", t, Logger.CRITICAL);
			recordData = null;
		}
		finally
		{	
			recordData 		= null;
			selectRecordQry = null;
			params     		= null;
			paramTypes 		= null;
		}		

		return result;
	}	

	/**
	 * This method provides functionality to get Country Code DropDown data for Mobile No co
	 * 
	 */
	public ArrayList getCountryPhoneCode(String groupId)
	{     
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{
			selectQry.append("	SELECT 						");      
			selectQry.append("		  countryPhoneCode,		");//0 
			selectQry.append("		  country,				"); //1
			selectQry.append("		  countryCode,			"); //2
			selectQry.append("		  timeZone,				"); //3
			selectQry.append("		  isoCountryCode,		"); //4
			selectQry.append("		  3numericCode,			"); //5
			selectQry.append("		  displayOrder			"); //6
			selectQry.append("	FROM						"); 
			selectQry.append("		  Country				"); 
			selectQry.append("	WHERE						"); 
			selectQry.append("		  isNegativeCountry='N'	"); 
			selectQry.append("	AND	  isActive='Y'		    "); 
			selectQry.append("	ORDER BY displayOrder	    ");
		
			try 
			{
				result = repository.getRepositoryItems(selectQry, groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getCountryPhoneCode() ", "Country.java", "Country", t, Logger.CRITICAL);				
			}
			
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCountryPhoneCode() ", "Country.jsp", "Country", t, Logger.CRITICAL);	
		}
		finally
		{
			selectQry = null;
		}
		
		return result;
	}

	public ArrayList getCountryCurrency(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result                = new ArrayList();
		StringBuffer query              = new StringBuffer();

		query.append(" SELECT						        ");
		query.append(" 		a.countryCode,					");
		query.append(" 		b.country, 						");
		query.append("		a.currencyCode, 				");
		query.append(" 		c.currency 						");
		query.append(" FROM 								");
		query.append(" 		GroupCountryCurrency a,			");
		query.append(" 		Country b, 						");
		query.append(" 		Currency c						");
		query.append(" WHERE 								");
		query.append(" 		a.countryCode = b.countryCode 	");
		query.append(" AND	a.currencyCode = c.currencyCode	");
		query.append(" AND	a.groupId	 = ?				");

		params.add(groupId);
		paramTypes.add(0);

		try
		{
			//Logger.log("getCountryCurrency"+query, "Country.java", "Country", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCountryCurrency", "Country.java", "Country", t, Logger.CRITICAL);
		}
		finally
		{
			params		= null;
			paramTypes	= null;
			query		= null;
		}

		return result;
	}
	
	public ArrayList getRecvCountryCurrency(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		query.append(" SELECT						        ");
		query.append(" 		a.countryCode,					");
		query.append(" 		b.country, 						");
		query.append("		a.currencyCode, 				");
		query.append(" 		c.currency 						");
		query.append(" FROM 								");
		query.append(" 		GroupRecvCountryCurrency a, 	");
		query.append(" 		Country b, 						");
		query.append(" 		Currency c						");
		query.append(" WHERE 								");
		query.append(" 		a.countryCode = b.countryCode 	");
		query.append(" AND	a.currencyCode = c.currencyCode	");
		query.append(" AND	a.groupId	 = ?				");

		params.add(groupId);
		paramTypes.add(0);

		try
		{
			Logger.log("getRecvCountryCurrency"+query, "Country.java", "Country", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRecvCountryCurrency", "Country.java", "Country", t, Logger.CRITICAL);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			query 		= null;
		}

		return result;
	}
	
	public ArrayList getStateDetails(String countryCode,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		query.append(" SELECT                       ");	
		query.append("		countryCode,			"); 
		query.append("		state,					"); 
		query.append("		stateCode,				");  
		query.append("		isActive				"); 
		query.append(" FROM							");
		query.append("		State					");
		query.append(" WHERE					    ");
		query.append("		countryCode = ?			");

		params.add(countryCode);
		paramTypes.add(0);

		try
		{
			//Logger.log("getStateDetails"+query, "State.java", "State", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getStateDetails", "State.java", "State", t, Logger.CRITICAL);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			query 		= null;
		}

		return result;
	}
	
	public ArrayList getStateDetails(String countryCode, String state,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		query.append(" SELECT                       ");	
		query.append("		countryCode,			"); 
		query.append("		state,					"); 
		query.append("		stateCode,				");  
		query.append("		isActive				"); 
		query.append(" FROM							");
		query.append("		State					");
		query.append(" WHERE					    ");
		query.append("		countryCode = ?			");
		query.append(" AND	state = ?				");

		params.add(countryCode);
		paramTypes.add(0);
		params.add(state);
		paramTypes.add(0);

		try
		{
			//Logger.log("getStateDetails2"+query, "State.java", "State", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getStateDetails2", "State.java", "State", t, Logger.CRITICAL);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			query 		= null;
		}

		return result;
	}
	
	public int modifyState(ArrayList formData)
	{    		 

		ArrayList quries								= new ArrayList();
		ArrayList<ArrayList<Object>> paramsList 		= new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList 	= new ArrayList<ArrayList<Integer>>();
		StringBuffer updQry								= new StringBuffer();
		ArrayList<Object> params						= null;
		ArrayList<Integer> paramTypes					= null;
		int updateResult								= -1;		

		String groupId = ""; 
		if(formData.size() > 0)
		{
			int index = formData.size()-1;
			groupId = (String)formData.get(index);
		}
		
		try
		{
			for(int x=1; x < formData.size()-1; x = x+3)
			{

				updQry		= new StringBuffer();

				updQry.append(" UPDATE	State  SET			");
				updQry.append("			isActive	= ?		");	
				updQry.append(" WHERE	countryCode	= ?		");
				updQry.append(" AND		state		= ?		");
		
				quries.add(updQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

			
				params.add((String)formData.get(x+1));
				paramTypes.add(0);
				params.add((String)formData.get(0));
				paramTypes.add(0);
				params.add((String)formData.get(x));
				paramTypes.add(0);
				paramsList.add(params);
				paramTypesList.add(paramTypes);
			}	

			try 
			{
				//Logger.log("modifyStateAction: "+updQry.toString(), "State.java", "State", null, Logger.INFO);
				updateResult = repository.executeBatch(quries, paramsList, paramTypesList, groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in modifyStateAction", "State.java", "State", t, Logger.CRITICAL);
				updateResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyStateAction", "State.java", "State", t, Logger.CRITICAL);
			updateResult = -1;
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			updQry 		= null;
		}
		return updateResult;
	}
	
	public ArrayList getActiveStateDetails(String countryCode,String groupId)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{	
			selectQry.append("	  SELECT												");  
			selectQry.append("			s.state,										");  
			selectQry.append("			s.stateCode										");  
			selectQry.append("	  FROM													");  
			selectQry.append("			Country	c, State s								");  
			selectQry.append("	  WHERE													");  
			selectQry.append("			c.countryCode 		= s.countryCode				");  
			selectQry.append("	  AND	c.countryCode 		= ?							");  
			selectQry.append("	  AND	c.isNegativeCountry	='N'						");  
			selectQry.append("	  AND	c.isActive			='Y'						");  
			selectQry.append("	  AND	s.isActive			='Y'						");  
			
			if(countryCode.equals("IN"))			
			{
				selectQry.append("	  ORDER BY (CASE 										");  
				selectQry.append("	 		   WHEN s.stateCode = 'Maharashtra'	THEN 0		");  
				selectQry.append("			   WHEN s.stateCode = 'Delhi'		THEN 1		");  
				selectQry.append("			   WHEN s.stateCode = 'Andhra Pradesh'	THEN 2	");  
				selectQry.append("			   WHEN s.stateCode = 'Tamil Nadu'	THEN 3		");  
				selectQry.append("			   WHEN s.stateCode = 'Karnataka'	THEN 4		");  
				selectQry.append("			   WHEN s.stateCode = 'Punjab'		THEN 5		");  
				selectQry.append("			   WHEN s.stateCode = 'Gujarat'		THEN 6 		");  
				selectQry.append("			   ELSE 7										");  
				selectQry.append("			   END),s.stateCode								"); 
			}
			else
			{
				selectQry.append("	  ORDER BY s.stateCode 									");
			}
				
			params.add(countryCode);
			paramTypes.add(0);
			
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getActiveStateDetails() ", "receiverAddAction.java", "receiverAdd", t, Logger.CRITICAL);				
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getActiveStateDetails() ", "receiverAdd.jsp", "receiverAdd", t, Logger.CRITICAL);
			
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		
		return result;
	}
	
	public ArrayList getStateCityList(String countryCode,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		query.append(" SELECT				");
		query.append("		state,			");
		query.append("		stateCode,		"); 
		query.append("		city,			"); 
		query.append("		cityCode		"); 
		query.append(" FROM					");
		query.append("		City	 		");
		query.append(" WHERE			    ");
		query.append("		countryCode = ? ");
		
		params.add(countryCode);
		paramTypes.add(0);

		try
		{
			//Logger.log("getActiveStateCityList"+query, "State.java", "State", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getActiveStateCityList", "State.java", "State", t, Logger.CRITICAL);
		}
		finally
		{
			query  		= null;
			params  	= null;
			paramTypes 	= null;
		}

		return result;
	}
	
	public ArrayList getStateCityDetails(String countryCode,String state,String groupId)
	{     
		ArrayList<Object> params	= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry		= new StringBuffer();
		ArrayList result		= new ArrayList();	

		try
		{
			
			selectQry.append(" SELECT			"); 
			selectQry.append("  	city,		"); 
			selectQry.append("  	cityCode	"); 
			selectQry.append(" FROM				");
			selectQry.append("  	City		");
			selectQry.append(" WHERE			");
			selectQry.append("  	countryCode = ? ");
			selectQry.append("  AND	state = ?		");
			
			params.add(countryCode); 
			paramTypes.add(0);
			params.add(state); 
			paramTypes.add(0);

						
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
				//result = repository.getRepositoryItems(selectQry);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getStateCityDetails", "getStateCityDetails.java", "getStateCityDetails", t, Logger.CRITICAL);
				
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in getStateCityDetails", "getStateCityDetails.java", "getStateCityDetails", t, Logger.CRITICAL);
			
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		
		return result;
	}
	
	
	public ArrayList getCurrencyDetails(String groupId,String countryCode,String sendRecvFlag)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result                = new ArrayList();
		StringBuffer query              = new StringBuffer();

		query.append(" SELECT						        ");
		query.append(" 		a.groupId,						");
		query.append(" 		a.countryCode,					");
		query.append(" 		b.country, 						");
		query.append("		a.currencyCode, 				");
		query.append(" 		c.currency,						");
		query.append(" 		a.isActive						");
		query.append(" FROM 								");
		if(sendRecvFlag.equalsIgnoreCase("RECV"))
			query.append(" 		GroupRecvCountryCurrency a,	");
		else
			query.append(" 		GroupCountryCurrency a,		");
		query.append(" 		Country b, 						");
		query.append(" 		Currency c						");
		query.append(" WHERE 								");
		query.append(" 		a.countryCode = b.countryCode 	");
		query.append(" AND	a.currencyCode = c.currencyCode	");
		query.append(" AND	a.groupId	 	 = ?			");
		query.append(" AND	a.countryCode	 = ?			");

		params.add(groupId);
		paramTypes.add(0);
		params.add(countryCode);
		paramTypes.add(0);

		try
		{
			//Logger.log("getCountryCurrency"+query, "Country.java", "Country", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCurrencyDetails", "Country.java", "Country", t, Logger.CRITICAL);
		}
		finally
		{
			params		= null;
			paramTypes	= null;
			query		= null;
		}

		return result;
	}

	public ArrayList getMobileCountryCode(String sendCountryCode,String groupId)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();

		try
		{	  
			selectQry.append("SELECT									");
			selectQry.append("		countryPhoneCode					");//0
			selectQry.append("FROM	Country								");
			selectQry.append("WHERE	countryCode = ?						");

			params.add(sendCountryCode);
			paramTypes.add(0);
			
			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch (Throwable t)
			{
				Logger.log("Error in getMobileCountryCode() execute query", "Country.java", "Country", t, Logger.CRITICAL);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getMobileCountryCode() ", "Country.java", "Country", t, Logger.CRITICAL);
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}
		return result;
	}

}
