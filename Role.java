/*
 * @(#)Role.java	16-Mar-2012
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
*  Class Name:			Role

*  Class Description:	This class use to manage Role details.

*  Methods List:         
 
    public int addRole(ArrayList roleInfo);
	
	public int checkRoleExists(String roleName);
	
	public int deleteRole(String roleId);
	
	public ArrayList getRolesList();
	
	public ArrayList getActiveRolesList();
	
	public ArrayList getRoleDetails(String roleId);

	public ArrayList getUserRoleDetails(ArrayList roleInfo);

	public int modifyRole(ArrayList formData);

	public int checkRoleExists(String roleName, String roleId);
	
	public ArrayList getActiveRolesForType(String roleType);
	

*  Method Description:	

*  List of JSPs associated with this class:	 secure/admin/addRoleAction.jsp

*  Version:				1.00, 16-Mar-2012

*  Author:				Avenues
*/

public class Role implements Serializable {

	/**
	 * This represents a referance of DataAccessLayer class.
	 */

	SQLRepository repository;


	/**
	 *	Default no parameter constructor
	 */

	public Role(){

		repository = new SQLRepository();
	}

	/**
	 * This method provides functionality to insert the table role_mst
	 * 
	 */
	public int addRole(ArrayList roleInfo)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;	

		try
		{
			int result = checkRoleExists((String)roleInfo.get(0), (String)roleInfo.get(3));

			if (result != -9)
			{
				insQry.append(" INSERT INTO role_mst (	");
				insQry.append("		roleName,			");
				insQry.append("		roleDesc,			");
				insQry.append("		roleType,			");
				insQry.append("		isActive ) VALUES (	");
				insQry.append("		?, ?, ?, ? )		");

				params.add((String)roleInfo.get(0));
				paramTypes.add(0);
				params.add((String)roleInfo.get(1));
				paramTypes.add(0);
				params.add((String)roleInfo.get(2));
				paramTypes.add(0);
				params.add("Y");
				paramTypes.add(0);

				try 
				{
					//Logger.log("addRole : "+insQry.toString(), "Role.java", "Role", null, Logger.INFO);
					insertResult = repository.executeQuery(insQry, params, paramTypes, (String)roleInfo.get(3));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in addRole", "Role.java", "Role", t, Logger.CRITICAL);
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
			Logger.log("Error in addRole", "Role.java", "Role", t, Logger.CRITICAL);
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

	public int checkRoleExists(String roleName, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result 						= -1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT roleName FROM role_mst WHERE upper(roleName) = upper( ? )");

		params.add(roleName);
		paramTypes.add(0);
		
		try
		{
			//Logger.log("checkRoleExists : "+selectRecordQry.toString(), "Role.java", "Role", null, Logger.INFO);
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);
			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkRoleExists", "Role.java", "Role", t, Logger.CRITICAL);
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

	public int deleteRole(String roleId, String groupId)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry				= new StringBuffer(1000);
		int updateResult 				= -1;
		
		try
		{	   
			updQry.append(" UPDATE	role_mst SET		");
			updQry.append("			isActive	= 'N'	");
			updQry.append(" WHERE	roleId		= ?		");

			params.add(roleId);
			paramTypes.add(0);

			//Logger.log("deleteRole : "+updQry.toString(), "Role.java", "Role", null, Logger.INFO);
			updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in deleteRole", "Role.java", "Role", t, Logger.CRITICAL);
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
	
	public ArrayList getRolesList(String groupId)
	{
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();		

		query.append(" SELECT					");
		query.append("		roleId,				");
		query.append("		roleName,			");
		query.append("		isActive			");
		query.append(" FROM						");
		query.append("		role_mst	 		");
		query.append(" ORDER BY					");
		query.append("		roleName			");

		try
		{
			//Logger.log("getActiveRolesList"+query, "Role.java", "Role", null, Logger.INFO);
			result = repository.getRepositoryItems(query, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getActiveRolesList", "Role.java", "Role", t, Logger.CRITICAL);
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	public ArrayList getActiveRolesList(String groupId)
	{
		StringBuffer query 	= new StringBuffer();
		ArrayList result 	= new ArrayList();		

		query.append(" SELECT					");
		query.append("		roleId,				");
		query.append("		roleName			");
		query.append(" FROM						");
		query.append("		role_mst	 		");
		query.append(" WHERE				    ");
		query.append("		isActive = 'Y'		");
		query.append(" ORDER BY					");
		query.append("		roleName			");

		try
		{
			//Logger.log("getActiveRolesList"+query, "Role.java", "Role", null, Logger.INFO);
			result = repository.getRepositoryItems(query, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getActiveRolesList", "Role.java", "Role", t, Logger.CRITICAL);
		}
		finally
		{
			query = null;
		}

		return result;
	}

	public ArrayList getRoleDetails(String roleId, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();

		query.append(" SELECT                       ");
		query.append("		roleName,			    ");
		query.append("		roleDesc,			    ");
		query.append("		roleType,			    ");
		query.append("		isActive				");
		query.append(" FROM							");
		query.append("		role_mst				");
		query.append(" WHERE					    ");
		query.append("		roleId = ?				");
		
		params.add(roleId);
		paramTypes.add(0);

		try
		{
			//Logger.log("getRoleDetails"+query, "Role.java", "Role", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRoleDetails", "Role.java", "Role", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;	
			query      = null;
		}

		return result;
	}

	public ArrayList getUserRoleDetails(ArrayList roleInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		

		query.append(" SELECT						");
		query.append(" 		a.roleId, 				");
		query.append(" 		a.roleName, 				");
		query.append(" 		a.roleType, 				");
		query.append(" 		a.roleDesc, 				");
		query.append(" 		a.isActive 				");
		query.append(" FROM 						");
		query.append(" 		role_mst a, UserMaster b 		");
		query.append(" WHERE 						");
		query.append(" 		a.roleId = b.roleId			");
		query.append(" AND	b.groupId		= ?		");
		query.append(" AND	b.loginId		= ?		");
		
		params.add((String)roleInfo.get(0));
		paramTypes.add(0);
		params.add((String)roleInfo.get(1));
		paramTypes.add(0);		

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)roleInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getUserRoleDetails for bank", "Role.java", "Role", t, Logger.CRITICAL);
			result = null;
		}
		finally
		{
			params      = null;
			paramTypes  = null;
			query       = null;
		}
		
		return result;
	}


	public int modifyRole(ArrayList formData)
	{    
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry             = new StringBuffer();
		int updateResult 				= -1;

		try
		{
			int result = checkRoleExists((String)formData.get(0), (String)formData.get(4),(String)formData.get(5));

			if (result != -9)
			{
				updQry.append(" UPDATE	role_mst  SET		");
				updQry.append("		roleName		= ? ,	");
				updQry.append("		roleDesc		= ? ,	");	
				updQry.append("		roleType		= ? ,	");
				updQry.append("		isActive		= ?		");
				updQry.append(" WHERE	roleId	= ?			");

				params.add((String)formData.get(0));
				paramTypes.add(0);
				params.add((String)formData.get(1));
				paramTypes.add(0);
				params.add((String)formData.get(2));
				paramTypes.add(0);
				params.add((String)formData.get(3));
				paramTypes.add(0);
				params.add((String)formData.get(4));
				paramTypes.add(0);
				
				//Logger.log("modifyRole: "+updQry.toString(), "Role.java", "Role", null, Logger.INFO);
				updateResult = repository.executeQuery(updQry, params, paramTypes, (String)formData.get(5));		
			}
			else
			{
				updateResult = result;
			}	
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyRole", "Role.java", "Role", t, Logger.CRITICAL);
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
	
	public int checkRoleExists(String roleName, String roleId, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result 						= -1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT roleName FROM role_mst WHERE upper(roleName) = upper( ? ) and roleId <> ? ");

		params.add(roleName);
		paramTypes.add(0);
		params.add(roleId);
		paramTypes.add(0);
		
		try
		{
			//Logger.log("checkRoleExists : "+selectRecordQry.toString(), "Role.java", "Role", null, Logger.INFO);
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);	
			
			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkRoleExists", "Role.java", "Role", t, Logger.CRITICAL);
			recordData = null;
		}
		finally
		{
			params 				= null;
			paramTypes 			= null;	
			recordData 			= null;
			selectRecordQry 	= null;
		}		

		return result;
	}
	
	public ArrayList getActiveRolesForType(String roleType, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();

		query.append(" SELECT					");
		query.append("		roleId,				");
		query.append("		roleName,			");
		query.append("		roleType,			");
		query.append("		roleDesc			");
		query.append(" FROM						");
		query.append("		role_mst	 		");
		query.append(" WHERE				    ");
		query.append("		isActive = 'Y'		");
		query.append(" AND	roleType in ( " + roleType + " ) ");
		query.append(" ORDER BY					");
		query.append("		roleType, roleName	");
		
		//params.add(roleType);
		//paramTypes.add(0);

		try
		{
			//Logger.log("getActiveRolesForType"+query + "\n params : " + params, "Role.java", "Role", null, Logger.INFO);
			result = repository.getRepositoryItems(query, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getActiveRolesForType", "Role.java", "Role", t, Logger.CRITICAL);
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

