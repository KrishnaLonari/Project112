/*
 * @(#)City.java	07-June-2012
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
*  Class Name:			City

*  Class Description:	This class use to manage City details.

*  Methods List:         
 
    public int addCity(ArrayList cityInfo);
	
	public int checkCityExists(String countryCode,String state,String city);
	
	public ArrayList getCityDetails(String countryCode,String state);
	
	public int modifyCity(ArrayList formData);
   
	 						
*  Method Description:	

*  List of JSPs associated with this class:	 transfer/secure/addCity.jsp

*  Version:				1.00, 07-June-2012

*  Author:				Shankar
*/

public class City implements Serializable{
	
	/**
	 * This represents a referance of DataAccessLayer class.
	 */

	SQLRepository repository;
	
	/**
	 *	Default no parameter constructor
	 */

	public City(){

		repository = new SQLRepository();
	}
	
	public int addCity(ArrayList cityInfo)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;

		try
		{
			int result = checkCityExists((String)cityInfo.get(0),(String)cityInfo.get(1),(String)cityInfo.get(3), (String)cityInfo.get(5));

			if (result != -9)
			{
				insQry.append(" INSERT INTO City(			");
				insQry.append("		countryCode,			"); //0
				insQry.append("		state,					"); //1
				insQry.append("		stateCode,				"); //2
				insQry.append("		city,					"); //3
				insQry.append("		cityCode,				"); //4
				insQry.append("		isActive ) VALUES (		");
				insQry.append("		? , ? , ? ,?,?,?)		");

				params.add((String)cityInfo.get(0));
				paramTypes.add(0);
				params.add((String)cityInfo.get(1));
				paramTypes.add(0);
				params.add((String)cityInfo.get(2));
				paramTypes.add(0);
				params.add((String)cityInfo.get(3));
				paramTypes.add(0);
				params.add((String)cityInfo.get(4));
				paramTypes.add(0);
				params.add("Y");
				paramTypes.add(0);
			
				try 
				{
					//Logger.log("addCity : "+insQry.toString(), "City.java", "City", null, Logger.INFO);
					insertResult = repository.executeQuery(insQry, params, paramTypes, (String)cityInfo.get(5));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in addCity", "City.java", "City", t, Logger.CRITICAL);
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
			Logger.log("Error in addCity", "City.java", "City", t, Logger.CRITICAL);
			insertResult = -1;
		}

		return insertResult;
	}
	
	public int checkCityExists(String countryCode,String state,String city,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData            = new ArrayList();
		int result 						= 1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT countryCode , state ,city FROM City WHERE upper(countryCode) = upper( ? ) and upper(state) = upper( ? ) and upper(city) = upper( ? )");

		params.add(countryCode);
		paramTypes.add(0);
		params.add(state);
		paramTypes.add(0);
		params.add(city);
		paramTypes.add(0);

		
		try
		{
			//Logger.log("checkCityExists : "+selectRecordQry.toString(), "City.java", "City", null, Logger.INFO);
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);		
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkCityExists", "City.java", "City", t, Logger.CRITICAL);
			recordData = null;
		}

		if(recordData != null && recordData.size() > 0)
		{	
			result = -9;
		}

		return result;
	} 
	
	public ArrayList getCityDetails(String countryCode,String state,String groupId)

	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		query.append(" SELECT                       ");	
		query.append("		countryCode,			");
		query.append("		state,					");
		query.append("		city,					");
		query.append("		cityCode,				");
		query.append("		isActive				");
		query.append(" FROM							");
		query.append("		City					");
		query.append(" WHERE					    ");
		query.append("		countryCode = ?			");
		query.append("	AND	state		= ?			");
		
		params.add(countryCode);
		paramTypes.add(0);
		params.add(state);
		paramTypes.add(0);

 
		try
		{
			//Logger.log("getCityDetails"+query, "City.java", "City", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCityDetails", "City.java", "City", t, Logger.CRITICAL);
		}
		
		finally
		{
			query 		= null;
			params 		= null;
			paramTypes 	= null;
		}

		return result;
	}
	
	public int modifyCity(ArrayList formData)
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
			for(int x=1; x < formData.size()-1; x = x+4)
			{
				Logger.log(" formData "+formData, "City.java", "City", null, Logger.WARNING); //  formData [Y, DD, goa]

				updQry		= new StringBuffer();

				updQry.append(" UPDATE	City  SET			");
				updQry.append("		isActive		= ?	    ");	 //2
				updQry.append(" WHERE	countryCode	= ?		");  //0
				updQry.append(" AND		state	= ?			"); //1
				updQry.append(" AND		city	= ?			"); //1
 
		
				quries.add(updQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
			
				params.add((String)formData.get(x+2));
				paramTypes.add(0);
				params.add((String)formData.get(0));
				paramTypes.add(0);
				params.add((String)formData.get(x));
				paramTypes.add(0);
				params.add((String)formData.get(x+1));
				paramTypes.add(0);
				

				paramsList.add(params);
				paramTypesList.add(paramTypes);
			}	

			try 
			{
				//Logger.log("modifyCityAction: "+updQry.toString(), "City.java", "City", null, Logger.INFO);
				updateResult = repository.executeBatch(quries, paramsList, paramTypesList, groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in modifyCityAction", "City.java", "City", t, Logger.CRITICAL);
				updateResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyCityAction", "City.java", "City", t, Logger.CRITICAL);
			updateResult = -1;
		}
		
		return updateResult;
	}
	
	public ArrayList getActiveCityDetails(String countryCode, String state,String groupId)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{
			
			selectQry.append(" SELECT	DISTINCT		    "); 
			selectQry.append("  		a.city,		        "); // 0 
			selectQry.append("  		a.cityCode	        "); // 1 
			selectQry.append(" FROM						    ");
			selectQry.append("  		City a			    ");
			selectQry.append(" WHERE						");
			selectQry.append("  	a.countryCode=?			");
			selectQry.append(" AND	a.state	 = ?			");
			selectQry.append(" AND 	a.isActive ='Y'			");
			
			params.add(countryCode); // 0  
			paramTypes.add(0);
			params.add(state); // 0  
			paramTypes.add(0);

						
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
				//result = repository.getRepositoryItems(selectQry);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getNearestCity", "receiverAdd.java", "receiverAdd", t, Logger.CRITICAL);
				
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in getNearestCity", "receiverAdd.java", "receiverAdd", t, Logger.CRITICAL);
			
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		
		return result;
	}
	
}
