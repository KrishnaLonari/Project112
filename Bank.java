/*
 * @(#)Bank.java	23-April-2012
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
*  Class Name:			Bank

*  Class Description:	This class use to manage Bank details.

*  Methods List:        

    public int addBank(ArrayList bankInfo);
	
	public int checkBankExists(String bankId );
	
	public ArrayList getBankList();
	
	public ArrayList getBankDetails(String bankId, String groupId);
	
	public int modifyBank(ArrayList bankData);
	
	public int addBankBranch(ArrayList bankBranchInfo);
	
	public ArrayList getBankName(String groupId);
	
	public ArrayList getBankCityDetails(String groupId, String bankName, String state);
	
	public ArrayList getBankDetailsforIFSC(String groupId, String ifscCodeEntered);
	
	public ArrayList bankDetails(String bankName, String city);
	
    public ArrayList getGroupCountryCurrencyBankList(String groupId);
    
    public ArrayList getBankBranchDetails(String bankId, String countryCode);
    
    public int modifyBankBranch(ArrayList branchData);
    
    public ArrayList getBankDetails(String countryCode,String state, String groupId);
    
    public ArrayList getCountryStateCityBanks(String groupId, String countryCode, String stateCode, String city);
    
    public ArrayList getCorrespondenceBankId(ArrayList fileData);
    
    public ArrayList checkGroupCorrespondenceBankAccDetails(ArrayList recordList);

	public ArrayList checkGroupCorrespondenceBankAccDetailsModify(ArrayList recordList);
    
    public int addGroupCorrespondenceBankAccDetails(ArrayList recordList);
    
    public ArrayList getCorrespondenceBankName(String groupId);
    
    public ArrayList getGroupCorrespondenceBankAccDetails(ArrayList getCorrespondenceBankDetails);
    
    public int modifyGroupCorrespondenceBankAccDetails(ArrayList recordList);

	public ArrayList checkIfscExists(String ifsc);
    
   
*  Method Description:	

*  List of JSPs associated with this class:	 secure/admin/addBankAction.jsp

*  Version:				1.00, 23-April-2012

*  Author:				Shankar
*/


public class Bank implements Serializable{
	
	/**
	 * This represents a referance of DataAccessLayer class.
	 */

	SQLRepository repository;
	
	/**
	 *	Default no parameter constructor
	 */
	
	public Bank(){

		repository = new SQLRepository();
	}
	
	public int addBank(ArrayList bankInfo)
	{  
		ArrayList quries	            = new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;

		try
		{
			int result = checkBankExists((String)bankInfo.get(0),(String)bankInfo.get(12));

			if (result != -9)
			{
				insQry.append(" INSERT INTO	Bank (						");
				insQry.append("		bankId,								");  
				insQry.append("		bankName,							");  
				insQry.append("		branchName,							");  
				insQry.append("		bankMICR,							");  
				insQry.append("		registrationDate,					");  
				insQry.append("		bankcontactName,					");  
				insQry.append("		designation,						");  
				insQry.append("		emailOfficial,						");  
				insQry.append("		emailPersonal,						"); 
				insQry.append("		bankAddress,						");  
				insQry.append("		telNo,								");                      
				insQry.append("		mobile,								"); 
				insQry.append("		fax ) VALUES (						"); 							                                                   
				insQry.append("		 ?, ?, ?, ?,GETDATE(), ?, ?, ?,?,?,?,?,?)");								     
																												    
				quries.add(insQry.toString());																 																												  																	 
																												                                                   
				params.add(((String)bankInfo.get(0)).toUpperCase()); 
				paramTypes.add(0);																								                                                   
				params.add((String)bankInfo.get(1)); 
				paramTypes.add(0);
				params.add((String)bankInfo.get(2)); 
				paramTypes.add(0);
				params.add((String)bankInfo.get(3));
				paramTypes.add(0);
				params.add((String)bankInfo.get(4));
				paramTypes.add(0);
				params.add((String)bankInfo.get(5));
				paramTypes.add(0);
				params.add((String)bankInfo.get(6));
				paramTypes.add(0);
				params.add((String)bankInfo.get(7));
				paramTypes.add(0);
				params.add((String)bankInfo.get(8));
				paramTypes.add(0);
				params.add((String)bankInfo.get(9));
				paramTypes.add(0);
				params.add((String)bankInfo.get(10));
				paramTypes.add(0);
				params.add((String)bankInfo.get(11));
				paramTypes.add(0);
				
				try 
				{
					//Logger.log("addBank : " + insQry.toString(), "Bank.java", "addBank", null, Logger.INFO);
					insertResult = repository.executeQuery(insQry, params, paramTypes, (String)bankInfo.get(12));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in addBank", "Bank.java", "Bank", t, Logger.CRITICAL);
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
			Logger.log("Error in addBank", "Bank.java", "Bank", t, Logger.CRITICAL);
			insertResult = -1;
		}
		finally
		{
			insQry      = null;
			params      = null;
			paramTypes  = null;			
		}
		
		return insertResult;
	}
	
	public int checkBankExists(String bankId ,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result 						= 1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT bankId FROM Bank WHERE upper(bankId) = upper( ? )");

		params.add(bankId);
		paramTypes.add(0);
		
		try
		{
			//Logger.log("checkBankExists : "+selectRecordQry.toString(), "Bank.java", "addBank", null, Logger.INFO);
			recordData = repository.getRepositoryItems(selectRecordQry,params, paramTypes, groupId);		

			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkBankExists", "Bank.java", "addBank", t, Logger.CRITICAL);
			recordData = null;
		}
		finally
		{
			params     = null;
			paramTypes = null;			
		}

		return result;
	}
	
	public ArrayList getBankList(String groupId)
	{
		ArrayList result = new ArrayList();
		StringBuffer query = new StringBuffer();

		query.append(" SELECT				");
		query.append("		bankId,			");
		query.append("		bankName		");
		query.append(" FROM					");
		query.append("		Bank	 		");
		query.append(" ORDER BY				");
		query.append("		bankId			");

		try
		{
			//Logger.log("getActiveBankList"+query, "Bank.java", "Bank", null, Logger.INFO);
			result = repository.getRepositoryItems(query, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getBankList", "Bank.java", "Bank", t, Logger.CRITICAL);
		}
		finally
		{
			query  = null;
		}

		return result;
	}
	
	public ArrayList getBankDetails(String bankId,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		query.append(" SELECT                   ");
		query.append("		bankId,			    ");  
		query.append("		bankName,			"); 
		query.append("		ltrim(rtrim(branchName)),	");  
		query.append("		bankMICR,			"); 
		query.append("		bankcontactName,	"); 
		query.append("		designation,		"); 
		query.append("		emailOfficial,		"); 
		query.append("		emailPersonal,		"); 
		query.append("		bankAddress,		"); 
		query.append("		telNo,			    "); 
		query.append("		mobile,				");
		query.append("		fax					");
		query.append(" FROM						");
		query.append("		Bank				");
		query.append(" WHERE					");
		query.append("		bankId = ?			");
		
		params.add(bankId);
		paramTypes.add(0);

		try
		{
			//Logger.log("getBankDetails"+query, "Bank.java", "Bank", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getBankDetails", "Bank.java", "Bank", t, Logger.CRITICAL);
		}
		finally
		{
			query       = null;
			params      = null;
			paramTypes  = null;
		}

		return result;
	}
	
	public int modifyBank(ArrayList bankData)
	{    
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;

		try
		{				
			updQry.append(" UPDATE	Bank  SET			");
			updQry.append("		branchName		= ?,	");  
			updQry.append("		bankMICR		= ?,	");	 
			updQry.append("		bankcontactName	= ?,	"); 
			updQry.append("		designation		= ?,	"); 
			updQry.append("		emailOfficial	= ?,	"); 
			updQry.append("		emailPersonal	= ?,	"); 
			updQry.append("		bankAddress		= ?,	"); 
			updQry.append("		telNo			= ?,	");
			updQry.append("		mobile			= ?,	"); 
			updQry.append("		fax				= ?		"); 
			updQry.append(" WHERE	bankId		= ?		"); 

			params.add((String)bankData.get(1));
			paramTypes.add(0);
			params.add((String)bankData.get(2));
			paramTypes.add(0);
			params.add((String)bankData.get(3));
			paramTypes.add(0);
			params.add((String)bankData.get(4));
			paramTypes.add(0);
			params.add((String)bankData.get(5));
			paramTypes.add(0);
			params.add((String)bankData.get(6));
			paramTypes.add(0);
			params.add((String)bankData.get(7));
			paramTypes.add(0);
			params.add((String)bankData.get(8));
			paramTypes.add(0);
			params.add((String)bankData.get(9));
			paramTypes.add(0);
			params.add((String)bankData.get(10));
			paramTypes.add(0);
			
			params.add((String)bankData.get(0));
			paramTypes.add(0);

			updateResult = repository.executeQuery(updQry, params, paramTypes, (String)bankData.get(11));					
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyBank", "Bank.java", "Bank", t, Logger.CRITICAL);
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
	
	public int addBankBranch(ArrayList bankBranchInfo)
	{  
		ArrayList quries		        = new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;
		
		try
		{		
			insQry.append(" INSERT INTO	BankBranch (				");
			insQry.append("		bankId,								");  //0
			insQry.append("		bankName,							");  //1
			insQry.append("		countryCode,						");  //2
			insQry.append("		state,								");  //3
			insQry.append("		stateCode,							");  
			insQry.append("		city,								");  //4
			insQry.append("		cityCode,							");  //5
			insQry.append("		district,							");  //6
			insQry.append("		ifscCode,							");  //7
			insQry.append("		micrCode,							");  //8
			insQry.append("		branchName,							");  //9                     
			insQry.append("		branchAddress,						"); //10
			insQry.append("		contact ) VALUES (				    "); //11						                                                   
			insQry.append("		 ?, ?, ?, ?, ?, ?, ?, ?, ?,?,?,?,?)	");								     
																												
			quries.add(insQry.toString());																 																												  																																										                                                   
			params.add((String)bankBranchInfo.get(0)); 
			paramTypes.add(0);																								                                                   
			params.add((String)bankBranchInfo.get(1)); 
			paramTypes.add(0);
			params.add((String)bankBranchInfo.get(2)); 
			paramTypes.add(0);
			params.add((String)bankBranchInfo.get(3));
			paramTypes.add(0);
			params.add((String)bankBranchInfo.get(4));
			paramTypes.add(0);
			params.add((String)bankBranchInfo.get(5));
			paramTypes.add(0);
			params.add((String)bankBranchInfo.get(6));
			paramTypes.add(0);
			params.add((String)bankBranchInfo.get(7));
			paramTypes.add(0);
			params.add((String)bankBranchInfo.get(8));
			paramTypes.add(0);
			params.add((String)bankBranchInfo.get(9));
			paramTypes.add(0);
			params.add((String)bankBranchInfo.get(10));
			paramTypes.add(0);
			params.add((String)bankBranchInfo.get(11));
			paramTypes.add(0);
			params.add((String)bankBranchInfo.get(12));
			paramTypes.add(0);
				
			try 
			{
				//Logger.log("addBankBranch : " + insQry.toString(), "BankBranch.java", "BankBranch", null, Logger.INFO);
				insertResult = repository.executeQuery(insQry, params, paramTypes, (String)bankBranchInfo.get(13));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in addBankBranch", "Bank.java", "Bank", t, Logger.CRITICAL);
				insertResult = -1;
			}
			
		}
		catch(Throwable t)
		{
			Logger.log("Error in addBankBranch", "Bank.java", "Bank", t, Logger.CRITICAL);
			insertResult = -1;
		}
		finally
		{
			insQry      = null;
			params      = null;
			paramTypes  = null;
		}

		return insertResult;
	}
	
	public ArrayList getBankName(String groupId)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{
			selectQry.append("	SELECT  DISTINCT			"); 
			selectQry.append("			a.bankId ,			"); 
			selectQry.append("			a.bankName			"); 
			selectQry.append("	FROM						"); 
			selectQry.append("			Bank a,				"); 
			selectQry.append("			GroupBanks b		"); 
			selectQry.append("	WHERE						"); 
			selectQry.append("			a.bankId = b.bankId	"); 
			selectQry.append("	AND		b.groupId = ?		");
			selectQry.append("	AND 	b.isActive ='Y'		");
			selectQry.append("	AND		b.bankType ='D'		");
			selectQry.append("	ORDER BY bankName			"); 
		
			params.add(groupId);
			paramTypes.add(0);
			
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getBankName", "Bank.java", "Bank", t, Logger.CRITICAL);				
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in getBankName", "Bank.java", "Bank", t, Logger.CRITICAL);
			
		}
		finally
		{
			params      = null;
			paramTypes  = null;
			selectQry   = null;
		}
		
		return result;
	}

	/**
	 * This method provides functionality to get bankName city from bank branch table
	 * 
	 */
	public ArrayList getBankCityDetails(String groupId, String bankName, String state)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{
			
			selectQry.append(" SELECT	DISTINCT	    		"); 
			selectQry.append("  	RTRIM(LTRIM(a.city))		"); // 0 
			selectQry.append(" FROM					    		");
			selectQry.append("  	BankBranch	a,      		");
			selectQry.append("  	GroupBanks	b       		");
			selectQry.append(" WHERE				    		");
			selectQry.append("  	a.bankName 	= ?      		");
			selectQry.append(" AND 	a.state	 	= ?        		");
			selectQry.append(" AND 	b.groupId 	= ?       		");
			selectQry.append(" AND 	a.bankId 	= b.bankId 		");
			selectQry.append(" AND 	a.countryCode = b.countryCode ");
			selectQry.append(" AND 	b.isActive ='Y'     		");
			selectQry.append(" AND 	b.bankType ='D'     		");
			
			params.add(bankName); // 0  
			paramTypes.add(0);
			params.add(state); // 1  
			paramTypes.add(0);
			params.add(groupId); // 2  
			paramTypes.add(0);
						
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getBankCityDetails", "Bank.java", "Bank", t, Logger.CRITICAL);
				
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in getBankCityDetails", "Bank.java", "Bank", t, Logger.CRITICAL);
			
		}
		finally
		{
			params      = null;
			paramTypes  = null;
			selectQry   = null;
		}
		
		return result;
	}

	/**
	 * This method provides functionality to get bankName, city, branchName, ifscCode from bank branch table
	 * 
	 */
	public ArrayList getBankDetailsforIFSC(String groupId, String ifscCodeEntered)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{
			
			selectQry.append("  SELECT					"); 
			selectQry.append("		  a.bankName,		");// 0 
			selectQry.append("		  a.city,			");// 1 
			selectQry.append("		  ltrim(rtrim(a.branchName)),		");// 2
			selectQry.append("		  a.ifscCode,		");// 3 
			selectQry.append("		  a.micrCode,		");// 4 
			selectQry.append("		  a.state,			");// 5 
			selectQry.append("		  a.branchAddress,	");// 6 
			selectQry.append("		  a.bankId			");// 7
			selectQry.append("  FROM					");
			selectQry.append("		  BankBranch a,		");
			selectQry.append("		  GroupBanks b		");
			selectQry.append("  WHERE					");
			selectQry.append("		  b.groupId = ? 	");
			selectQry.append("	AND	  a.ifscCode = ? 	");
			selectQry.append("	AND	  a.bankId = b.bankId ");
			selectQry.append("	AND	  a.countryCode = b.countryCode ");
			selectQry.append("	AND   b.isActive ='Y'  ");
			selectQry.append("	AND	  b.bankType ='D'  ");
			
			params.add(groupId); // 0 
			paramTypes.add(0);
			params.add(ifscCodeEntered); // 1
			paramTypes.add(0);
						
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
				//result = repository.getRepositoryItems(selectQry);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getBankDetailsforIFSC", "Bank.java", "Bank", t, Logger.CRITICAL);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getBankDetailsforIFSC", "Bank.java", "Bank", t, Logger.CRITICAL);			
		}
		finally
		{
			params     = null;
			paramTypes = null;
			selectQry  = null;
		}
		
		return result;
	}
	
	/**
	 * This method provides functionality to get bank city from bank branch table
	 * 
	 */
	public ArrayList bankDetails(String bankName, String city,String state,String groupId)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{
			
			selectQry.append(" SELECT							"); 
			selectQry.append("  	ltrim(rtrim(branchName)),   "); // 0 
			selectQry.append("  	ifscCode					"); // 1
			selectQry.append(" FROM								");
			selectQry.append("  	BankBranch	   				");
			selectQry.append(" WHERE							");
			selectQry.append("  	bankName = ?    			");
			selectQry.append(" AND	city = ?					");
			selectQry.append(" AND	state = ?					");

			params.add(bankName); // 0 BankName
			paramTypes.add(0);
			params.add(city); // 1  city
			paramTypes.add(0);
			params.add(state); // 2  state
			paramTypes.add(0);
						
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
				//result = repository.getRepositoryItems(selectQry);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in bankDetails", "Bank.java", "Bank", t, Logger.CRITICAL);
				
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in bankDetails", "Bank.java", "Bank", t, Logger.CRITICAL);
			
		}
		finally
		{
			params     = null;
			paramTypes = null;
			selectQry  = null;
		}
		
		return result;
	}
	
	public ArrayList getGroupCountryCurrencyBankList(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		

		query.append(" SELECT								"); 
		query.append("		a.countryCode,					"); 
		query.append("		c.country,						"); 
		query.append("		a.currencyCode,  				"); 
		query.append("		d.currency,						"); 
		query.append("		a.bankId,						"); 
		query.append("		b.bankName    					"); 
		query.append(" FROM									"); 
		query.append("		GroupBanks a,					");  
		query.append("		Bank b,							"); 
		query.append("		Country c,						"); 
		query.append("		Currency d						"); 
		query.append(" WHERE 								"); 
		query.append("		a.bankId = b.bankId 			"); 
		query.append(" AND	a.countryCode = c.countryCode 	"); 
		query.append(" AND a.currencyCode = d.currencyCode 	"); 
		query.append(" AND a.bankType = 'D'					"); 
		query.append(" AND a.isSponserBank	= 'Y'			");
		query.append(" AND a.groupId  = ?					"); 

		params.add(groupId);
		paramTypes.add(0);


		try
		{
			//Logger.log("getGroupCountryCurrencyBankList query : "+query + " \n params : " +params , "Bank.java", "Bank", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupCountryCurrencyBankList", "Bank.java", "Bank", t, Logger.CRITICAL);
		}
		finally
		{
			query 		= null;
			params 		= null;
			paramTypes 	= null;	
		}

		return result;
	}
	
	public ArrayList getGroupCountryCurrencyCollectionBankList(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();		

		query.append(" SELECT								"); 
		query.append("		a.countryCode,					"); 
		query.append("		c.country,						"); 
		query.append("		a.currencyCode,  				"); 
		query.append("		d.currency,						"); 
		query.append("		a.bankId,						"); 
		query.append("		b.bankName    					"); 
		query.append(" FROM									"); 
		query.append("		GroupBanks a,					");  
		query.append("		Bank b,							"); 
		query.append("		Country c,						"); 
		query.append("		Currency d						"); 
		query.append(" WHERE 								"); 
		query.append("		a.bankId = b.bankId 			"); 
		query.append(" AND	a.countryCode = c.countryCode 	"); 
		query.append(" AND a.currencyCode = d.currencyCode 	"); 
		query.append(" AND a.bankType = 'C'					"); 
		query.append(" AND a.isSponserBank	= 'Y'			");
		query.append(" AND a.groupId  = ?					"); 

		params.add(groupId);
		paramTypes.add(0);

		try
		{
			//Logger.log("getGroupCountryCurrencyCollectionBankList query : "+query + " \n params : " +params , "Bank.java", "Bank", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupCountryCurrencyCollectionBankList", "Bank.java", "Bank", t, Logger.CRITICAL);
		}

		return result;
	}
	
	public ArrayList getBankBranchDetails(String bankId, String countryCode,String groupId)
	{
		
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		query.append(" SELECT									");
		query.append(" 		state,								"); //0
		query.append(" 		stateCode,							"); //1
		query.append(" 		city,								"); //2
		query.append(" 		cityCode,							"); //3
		query.append(" 		district,							"); //4
		query.append(" 		ifscCode,							"); //5
		query.append(" 		micrCode,							"); //6
		query.append(" 		ltrim(rtrim(branchName)), 			"); //7
		query.append("		branchAddress,						"); //8
		query.append("		contact								"); //9
		query.append(" FROM 									"); 
		query.append(" 		BankBranch 							"); 
		query.append(" WHERE									");
		query.append("		bankId = ?							");
		query.append("	AND	countryCode = ?						");
	
		
		params.add(bankId);
		paramTypes.add(0);
		params.add(countryCode);
		paramTypes.add(0);

		try
		{
			Logger.log("getBankBranchDetails"+query, "Bank.java", "Bank", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getBankBranchDetails", "Bank.java", "Bank", t, Logger.CRITICAL);
		}
		finally
		{
			query 		= null;
			params 		= null;
			paramTypes 	= null;
		}

		return result;
	}
	
	public int modifyBankBranch(ArrayList branchData)
	{  
		ArrayList quries								= new ArrayList();
		ArrayList<ArrayList<Object>> paramsList 		= new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList 	= new ArrayList<ArrayList<Integer>>();
		StringBuffer updQry								= new StringBuffer();
		ArrayList<Object> params						= null;
		ArrayList<Integer> paramTypes					= null;
		int updateResult								= -1;		

		String groupId = ""; 
		if(branchData.size() > 0)
		{
			int index = branchData.size()-1;
			groupId = (String)branchData.get(index);
		}
		
		try
		{
			for(int x=1; x < branchData.size()-1; x = x+8) 
			{
				updQry		= new StringBuffer();

				updQry.append(" UPDATE	BankBranch  SET		");
				updQry.append("		district		= ?,	");  
				updQry.append("		ifscCode		= ?,	");	  
				updQry.append("		micrCode		= ?,	");  
				updQry.append("		branchName		= ?,	");  
				updQry.append("		branchAddress	= ?,	"); 
				updQry.append("		contact			= ?		");  		
				updQry.append(" WHERE	bankId		= ?		");
				updQry.append(" AND	countryCode	= ?			");
				updQry.append(" AND	ifscCode	= ?			");

			
				quries.add(updQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
				
				params.add((String)branchData.get(x+1));
				paramTypes.add(0);
				params.add((String)branchData.get(x+2));
				paramTypes.add(0);
				params.add((String)branchData.get(x+3));
				paramTypes.add(0);
				params.add((String)branchData.get(x+4));
				paramTypes.add(0);
				params.add((String)branchData.get(x+5));
				paramTypes.add(0);
				params.add((String)branchData.get(x+6));
				paramTypes.add(0);
				params.add((String)branchData.get(0));
				paramTypes.add(0);
				params.add((String)branchData.get(x));
				paramTypes.add(0);
				params.add((String)branchData.get(x+7));
				paramTypes.add(0);

				paramsList.add(params);
				paramTypesList.add(paramTypes);
			}	

			try 
			{
				Logger.log("modifyBankBranch: "+updQry.toString()+"\t pramas>>"+params, "Bank.java", "Bank", null, Logger.INFO);
				updateResult = repository.executeBatch(quries, paramsList, paramTypesList, groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in modifyBankBranch", "Bank.java", "Bank", t, Logger.CRITICAL);
				updateResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyBankBranch", "Bank.java", "Bank", t, Logger.CRITICAL);
			updateResult = -1;
		}
		finally
		{
			updQry 			= null;
			params 			= null;
			paramTypes 		=  null;
			paramsList 		= null;
			paramTypesList 	= null;	
		}
		return updateResult;
	}

	public ArrayList getCorrespondenceBankAccDetails(String groupId, String countryCode, String currencyCode, String sendModeCode, String bankId)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{			
			selectQry.append(" SELECT											"); 
			selectQry.append("      labelCode,									"); // 0 
			selectQry.append("      captionCode,								"); // 1 
			selectQry.append("      valueCode									"); // 2
			selectQry.append(" FROM												");
			selectQry.append("		GroupCorrespondenceBankAccDetails			");
			selectQry.append(" WHERE											");
			selectQry.append(" 		   groupId		= ?            				");
			selectQry.append(" AND	   countryCode	= ?            				");
			selectQry.append(" AND	   currencyCode = ?		  					");
			selectQry.append(" AND	   sendModeCode = ?	          				");
			selectQry.append(" AND	   bankId		= ?	  						");
			selectQry.append(" AND	   status		= 'Y'  						");
			
			params.add(groupId);
			paramTypes.add(0);
			params.add(countryCode); 
			paramTypes.add(0);
			params.add(currencyCode); 
			paramTypes.add(0);
			params.add(sendModeCode); 
			paramTypes.add(0);
			params.add(bankId); 
			paramTypes.add(0);
						
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getCorrespondenceBankAccDetails", "Bank.java", "Bank", t, Logger.CRITICAL);
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in getCorrespondenceBankAccDetails", "Bank.java", "Bank", t, Logger.CRITICAL);			
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}
		
		return result;
	}
	public ArrayList getBankBranchDetails(String bankId, String countryCode,String state,String city,String groupId)
	{
		
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		query.append(" SELECT									");
		query.append(" 		state,								"); 
		query.append(" 		stateCode,							"); 
		query.append(" 		city,								"); 
		query.append(" 		cityCode,							"); 
		query.append(" 		district,							"); 
		query.append(" 		ifscCode,							"); 
		query.append(" 		micrCode,							"); 
		query.append(" 		branchName , 						"); 
		query.append("		branchAddress,						"); 
		query.append("		contact								"); 
		query.append(" FROM 									"); 
		query.append(" 		BankBranch 							"); 
		query.append(" WHERE									");
		query.append("		bankId 		= ?						");
		query.append("	AND	countryCode = ?						");
		query.append("	AND	state 		= ?						");
		query.append("	AND	city 		= ?						");	
		
		params.add(bankId);
		paramTypes.add(0);
		params.add(countryCode);
		paramTypes.add(0);
		params.add(state);
		paramTypes.add(0);
		params.add(city);
		paramTypes.add(0);

		try
		{
			//Logger.log("getBankBranchDetails"+query, "BankBranch.java", "BankBranch", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getBankBranchDetails", "Bank.java", "Bank", t, Logger.CRITICAL);
		}
		finally
		{
			params = null;
			paramTypes = null;
			query = null;
		}

		return result;
	}
	
	public ArrayList getBankDetails(String countryCode,String state,String groupId)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{			
			selectQry.append(" SELECT DISTINCT		"); 
			selectQry.append("  	bankId,			");  
			selectQry.append("  	bankName		");  
			selectQry.append(" FROM					");
			selectQry.append("  	BankBranch		");
			selectQry.append(" WHERE				");
			selectQry.append("  	countryCode = ? ");
			selectQry.append(" AND 	state = ?		");
			
			params.add(countryCode); 
			paramTypes.add(0);
			params.add(state); 
			paramTypes.add(0);
			
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getBankCityDetails", "Bank.java", "Bank", t, Logger.CRITICAL);
				
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in getBankCityDetails", "Bank.java", "Bank", t, Logger.CRITICAL);
			
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		
		return result;
	}
	
	public ArrayList getCountryStateCityBanks(String groupId, String countryCode,String stateCode,String city)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		query.append(" SELECT	DISTINCT			 ");
		query.append("		a.bankId,				 "); //0 
		query.append("		a.bankName				 "); //1
		query.append(" FROM							 "); 
		query.append(" 		BankBranch a, GroupBanks b"); 
		query.append(" WHERE						 "); 
		query.append(" 		a.bankId	= b.bankId	 "); 
		query.append("  AND	b.groupId	= ?			 "); 
		query.append("	AND	a.countryCode=?			 "); 
		query.append("	AND	a.stateCode = ?			 "); 
		query.append("	AND	a.cityCode 	= ?			 "); 

		params.add(groupId);
		paramTypes.add(0);
		params.add(countryCode);
		paramTypes.add(0);
		params.add(stateCode);
		paramTypes.add(0);
		params.add(city);
		paramTypes.add(0);

		try
		{
			//Logger.log("getBankNameDetails"+query, "Bank.java", "Bank", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCountryStateCityBanks", "Bank.java", "Bank", t, Logger.CRITICAL);
		}
		finally
		{
			params = null;
			paramTypes = null;
			query = null;
		}

		return result;
	}
	
	public ArrayList getCorrespondenceBankId(ArrayList fileData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();

		query.append(" SELECT									");
		query.append(" 		bankId								");
		query.append(" FROM 									");
		query.append(" 		GroupCorrespondenceBankAccDetails	");
		query.append(" WHERE 									");
		query.append(" 		groupId = ? 						");
		query.append(" AND	countryCode = ?						");
		query.append(" AND	currencyCode = ?					");
		query.append(" AND  status='Y'							");

		params.add((String)fileData.get(0));
		paramTypes.add(0);
		params.add((String)fileData.get(1));
		paramTypes.add(0);
		params.add((String)fileData.get(2));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)fileData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCorrespondenceBankId()", "Bank.java", "Bank", t, Logger.CRITICAL);
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}

		return result;
	}
	
	public ArrayList checkGroupCorrespondenceBankAccDetails(ArrayList recordList)
	{
		
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selQry		        = new StringBuffer();
		ArrayList   selectResult		= new  ArrayList();

		try
		{
			
			selQry.append("	SELECT											");     
			selQry.append("		countryCode,                                ");     
			selQry.append("		sendModeCode,                               ");     
			selQry.append("		groupId,									");     
			selQry.append("		recvCurrencyCode							");     
			selQry.append(" FROM                                            ");     
			selQry.append("		GroupCorrespondenceBankAccDetails          	");     
			selQry.append(" WHERE                                           "); 
			selQry.append("		  bankId =  ?                          		");
			selQry.append("	 AND countryCode =  ?                           ");
			selQry.append("	 AND currencyCode =  ?                          ");
			selQry.append("	 AND sendModeCode =  ?                          ");
			selQry.append("	 AND recvCountryCode =  ?                       ");
			selQry.append("	 AND recvCurrencyCode =  ?                      ");
			selQry.append("  AND groupId =  ?	                     		");
			selQry.append("  AND status =  ?                     			");						
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)recordList.get(3));
			paramTypes.add(0);
			params.add((String)recordList.get(0));
			paramTypes.add(0);		
			params.add((String)recordList.get(1));
			paramTypes.add(0);
			params.add((String)recordList.get(2));
			paramTypes.add(0);
			params.add((String)recordList.get(4));
			paramTypes.add(0);
			params.add((String)recordList.get(5));
			paramTypes.add(0);
			params.add((String)recordList.get(6));
			paramTypes.add(0);
			params.add((String)recordList.get(7));
			paramTypes.add(0);		
										
			try 
			{
				selectResult = repository.getRepositoryItems(selQry, params, paramTypes,(String)recordList.get(6));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in checkGroupCorrespondenceBankAccDetails inner catch", "Bank.java", "Bank", t, Logger.CRITICAL);
			}
		}
		catch(Exception e)
		{
			Logger.log("Error in checkGroupCorrespondenceBankAccDetails outer catch", "Bank.java", "Bank",e, Logger.CRITICAL);
		}
		return selectResult;
	}
	
	public ArrayList checkGroupCorrespondenceBankAccDetailsModify(ArrayList recordList)
	{
		
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selQry		        = new StringBuffer();
		ArrayList   selectResult		= new  ArrayList();

		try
		{
				
			selQry.append("	SELECT											");     
			selQry.append("		countryCode,                                ");     
			selQry.append("		sendModeCode,                               ");     
			selQry.append("		groupId,									");     
			selQry.append("		recvCurrencyCode							");     
			selQry.append(" FROM                                            ");     
			selQry.append("		GroupCorrespondenceBankAccDetails          	");     
			selQry.append(" WHERE                                           "); 
			selQry.append("		  bankId =  ?                          		");
			selQry.append("	 AND countryCode =  ?                           ");
			selQry.append("	 AND currencyCode =  ?                          ");
			selQry.append("	 AND sendModeCode =  ?                          ");
			selQry.append("	 AND recvCountryCode =  ?                       ");
			selQry.append("	 AND recvCurrencyCode =  ?                      ");
			selQry.append("	 AND  groupId =  ?                         		");
			selQry.append("	 AND  status =  ?                         		");	
			selQry.append("	 AND labelCode =  ?							    ");
			selQry.append("	 AND captionCode =  ?							");
			selQry.append("	 AND valueCode =  ?								");
			
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)recordList.get(3));
			paramTypes.add(0);
			params.add((String)recordList.get(0));
			paramTypes.add(0);		
			params.add((String)recordList.get(1));
			paramTypes.add(0);
			params.add((String)recordList.get(2));
			paramTypes.add(0);
			params.add((String)recordList.get(4));
			paramTypes.add(0);
			params.add((String)recordList.get(5));
			paramTypes.add(0);
			params.add((String)recordList.get(6));
			paramTypes.add(0);
			params.add((String)recordList.get(7));
			paramTypes.add(0);
			params.add((String)recordList.get(8));
			paramTypes.add(0);
			params.add((String)recordList.get(9));
			paramTypes.add(0);
			params.add((String)recordList.get(10));
			paramTypes.add(0);
				
			try 
			{
				selectResult = repository.getRepositoryItems(selQry, params, paramTypes,(String)recordList.get(6));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in checkGroupCorrespondenceBankAccDetails inner catch", "Bank.java", "Bank", t, Logger.CRITICAL);
			}
		}
		catch(Exception e)
		{
			Logger.log("Error in checkGroupCorrespondenceBankAccDetails outer catch", "Bank.java", "Bank",e, Logger.CRITICAL);
		}
		return selectResult;
	}

	public int addGroupCorrespondenceBankAccDetails(ArrayList recordList)
	{
		
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;

		try
		{
			insQry.append(" INSERT INTO GroupCorrespondenceBankAccDetails (		");
			insQry.append("			 groupId,									");
			insQry.append("			countryCode,								");
			insQry.append("			currencyCode,								");
			insQry.append("			sendModeCode,								");
			insQry.append("			bankId,										");
			insQry.append("			labelCode,									");
			insQry.append("			captionCode,								");
			insQry.append("			valueCode,									");
			insQry.append("			status,										");
			insQry.append("			recvCountryCode,							");
			insQry.append("			recvCurrencyCode )	VALUES	(				");
			insQry.append("		      ?,										");
			insQry.append("		      ?,			    						");
			insQry.append("		      ?,			    						");
			insQry.append("		      ?,			    						");
			insQry.append("		      ?,			    						");
			insQry.append("		      ?,										");
			insQry.append("		      ?,										");
			insQry.append("		      ?,										");
			insQry.append("		      ?,										");
			insQry.append("		      ?,										");
			insQry.append("		      ?	)										");
			

			params.add((String)recordList.get(0));
			paramTypes.add(0);
			params.add((String)recordList.get(1));
			paramTypes.add(0);
			params.add((String)recordList.get(2));
			paramTypes.add(0);
			params.add((String)recordList.get(3));
			paramTypes.add(0);
			params.add((String)recordList.get(4));
			paramTypes.add(0);
			params.add((String)recordList.get(5));
			paramTypes.add(0);
			params.add((String)recordList.get(6));
			paramTypes.add(0);
			params.add((String)recordList.get(7));
			paramTypes.add(0);
			params.add((String)recordList.get(8));
			paramTypes.add(0);
			params.add((String)recordList.get(9));
			paramTypes.add(0);
			params.add((String)recordList.get(10));
			paramTypes.add(0);


			try 
			{
				insertResult = repository.executeQuery(insQry, params, paramTypes,(String)recordList.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in addGroupCorrespondenceBankAccDetails inner catch", "Bank.java", "Bank", t, Logger.CRITICAL);
			}
		}
		catch(Exception e)
		{
			Logger.log("Error in addGroupCorrespondenceBankAccDetails inner catch", "Bank.java", "Bank", e, Logger.CRITICAL);
		}
		return insertResult;

	}
	
	public ArrayList getCorrespondenceBankName(String groupId)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{
			selectQry.append("	SELECT DISTINCT				"); 
			selectQry.append("			a.bankId,			"); 
			selectQry.append("			a.bankName			");
			selectQry.append("	FROM						"); 
			selectQry.append("			Bank a,				"); 
			selectQry.append("			GroupBanks b		"); 
			selectQry.append("	WHERE						"); 
			selectQry.append("			a.bankId = b.bankId	"); 
			selectQry.append("	AND		b.groupId = ?		");
			selectQry.append("	AND 	b.isActive ='Y'		");
			selectQry.append("	AND		b.bankType ='D'		");
			selectQry.append("	AND     b.isSponserBank='Y' ");
			selectQry.append("	ORDER BY bankName			"); 
		
			params.add(groupId);
			paramTypes.add(0);
			
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getCorrespondenceBankName", "Bank.java", "Bank", t, Logger.CRITICAL);				
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in getCorrespondenceBankName", "Bank.java", "Bank", t, Logger.CRITICAL);
			
		}
		finally
		{
			params      = null;
			paramTypes  = null;
			selectQry   = null;
		}
		
		return result;
	}
	
	public ArrayList getGroupCorrespondenceBankAccDetails(ArrayList getCorrespondenceBankDetails)
	{
		ArrayList result				=	new ArrayList();
		StringBuffer query				=   new StringBuffer();
		ArrayList<Object> params		= 	new ArrayList<Object>();
		ArrayList<Integer> paramTypes	=   new ArrayList<Integer>();

		query.append(" SELECT									");
		query.append("		labelCode,							");
		query.append("		captionCode,						");
		query.append("		valueCode							");
		query.append(" FROM										");
		query.append("		GroupCorrespondenceBankAccDetails	");
		query.append(" WHERE									");
		query.append("		groupId = ? 						");
		query.append(" AND	countryCode = ? 					");
		query.append(" AND	currencyCode= ? 					");
		query.append(" AND	sendModeCode= ? 					");
		query.append(" AND	bankId = ?							");
		query.append(" AND	status = ?							");
		query.append(" AND	recvCountryCode = ?					");
		query.append(" AND	recvCurrencyCode = ?				");

		params.add((String)getCorrespondenceBankDetails.get(0));
		paramTypes.add(0);
		params.add((String)getCorrespondenceBankDetails.get(1));
		paramTypes.add(0);
		params.add((String)getCorrespondenceBankDetails.get(2));
		paramTypes.add(0);
		params.add((String)getCorrespondenceBankDetails.get(3));
		paramTypes.add(0);
		params.add((String)getCorrespondenceBankDetails.get(4));
		paramTypes.add(0);
		params.add((String)getCorrespondenceBankDetails.get(5));
		paramTypes.add(0);
		params.add((String)getCorrespondenceBankDetails.get(6));
		paramTypes.add(0);
		params.add((String)getCorrespondenceBankDetails.get(7));
		paramTypes.add(0);
		try
		{
			result = repository.getRepositoryItems(query,params,paramTypes,(String)getCorrespondenceBankDetails.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupCorrespondenceBankAccDetails", "Bank.java", "Bank", t, Logger.CRITICAL);
		}
		finally
		{
			query = null;
		}
		return result;
	}
	
	public int modifyGroupCorrespondenceBankAccDetails(ArrayList recordList)
	{
		ArrayList queries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer insQry		                     = new StringBuffer();
		int insertResult		                     = -1;
		
		try
		{
			insQry.append("	UPDATE GroupCorrespondenceBankAccDetails SET ");
			insQry.append("			labelCode=	?,						 "); //6
			insQry.append("			captionCode=?,						 "); //7
			insQry.append("			valueCode=?,						 "); //8
			insQry.append("			status=? 	                         "); //9
			insQry.append(" WHERE										 "); 
			insQry.append("		  	groupId=	?						 "); //0  
			insQry.append("	AND 	countryCode=	?	 				 "); //1  
			insQry.append("	AND		currencyCode=	?					 "); //2  
			insQry.append("	AND		sendModeCode=	?					 "); //3  
			insQry.append("	AND		bankId = ?							 "); //4
			insQry.append("	AND		status = ?							 "); //5
			insQry.append("	AND		recvCountryCode = ?					 "); //10
			insQry.append("	AND		recvCurrencyCode = ?				 "); //11

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)recordList.get(6));
			paramTypes.add(0);
			params.add((String)recordList.get(7));
			paramTypes.add(0);
			params.add((String)recordList.get(8));
			paramTypes.add(0);
			params.add((String)recordList.get(9));
			paramTypes.add(0);
			params.add((String)recordList.get(0));
			paramTypes.add(0);
			params.add((String)recordList.get(1));
			paramTypes.add(0);
			params.add((String)recordList.get(2));
			paramTypes.add(0);
			params.add((String)recordList.get(3));
			paramTypes.add(0);
			params.add((String)recordList.get(4));
			paramTypes.add(0);
			params.add((String)recordList.get(5));
			paramTypes.add(0);
			params.add((String)recordList.get(10));
			paramTypes.add(0);
			params.add((String)recordList.get(11));
			paramTypes.add(0);

			try 
			{
				insertResult = repository.executeQuery(insQry, params, paramTypes,(String)recordList.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in modifyGroupCorrespondenceBankAccDetails inner catch", "Bank.java", "Bank", t, Logger.CRITICAL);
			}
		}
		catch(Exception e)
		{
			Logger.log("Error in modifyGroupCorrespondenceBankAccDetails outer catch", "Bank.jsp", "Bank",e, Logger.CRITICAL);
		}

		return insertResult;
	}
	
	public ArrayList checkIfscExists(String ifsc,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append(" SELECT 								");
		query.append("		countryCode,					");
		query.append("		state,							");//1
		query.append("		city,							");//2
		query.append("		bankName,						");//3
		query.append("		district,						");//4
		query.append("		ifscCode,						");//5
		query.append("		micrCode,						");//6
		query.append("		branchName,						");//7
		query.append("		branchAddress,					");//8
		query.append("		contact,						");//9
		query.append("		bankId,							");//10
		query.append("		stateCode,						");//11
		query.append("		cityCode						");//12
		query.append(" FROM									");
		query.append("		BankBranch						");
		query.append(" WHERE								");
		query.append(" 		ifscCode = ?					");//16
		query.append(" ORDER BY								");
		query.append("		countryCode						");//18

		params.add(ifsc);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkIfscExists", "bank.java", "bank", t, Logger.CRITICAL);
		}
		finally
		{
			query			= null;
			params          = null;
			paramTypes      = null;
		}

		return result;
	}
	
	public ArrayList getBankDetails(ArrayList fileGenerateInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result				= new ArrayList();		
			
		query.append(" 	SELECT						");
		query.append(" 		a.bankId,				");
		query.append(" 		b.bankName,				");
		query.append(" 		a.bankCode, 			");
		query.append(" 		a.accountHolder,		");
		query.append(" 	    a.routingNumber,		");
		query.append(" 	    a.accountNo,			");
		query.append(" 	    a.accountType			");
		query.append(" 	FROM						");
		query.append(" 		GroupBanks a,			");
		query.append(" 		Bank b					");
		query.append(" 	WHERE 						");
		query.append(" 		a.bankId = b.bankId 	");
		query.append(" 	AND a.bankType		= 'C'	");
		query.append(" 	AND a.groupId		= ?		");
		query.append(" 	AND a.countryCode	= ?		");
		query.append(" 	AND a.currencyCode	= ?		");
		query.append(" 	AND a.bankId		= ?		");
		
		params.add((String)fileGenerateInfo.get(0)); //GroupId
		paramTypes.add(0);
		params.add((String)fileGenerateInfo.get(1)); //Country Code
		paramTypes.add(0);
		params.add((String)fileGenerateInfo.get(2)); //Currency Code
		paramTypes.add(0);
		params.add((String)fileGenerateInfo.get(6)); //Bank Id
		paramTypes.add(0);

		try
		{
			Logger.log("getBankDetails query : "+query + " \n params : " +params , "Bank.java", "Bank", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)fileGenerateInfo.get(0));
		}
		catch(Throwable t)
		{
			result = null;
			Logger.log("Error in getBankDetails", "Bank.java", "Bank", t, Logger.CRITICAL);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;		
			query 		= null;			
		}
		return result;
	}
}
