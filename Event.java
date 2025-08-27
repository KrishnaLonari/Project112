/*
 * @(#)Event.java	23-April-2012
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
*  Class Name:			Event

*  Class Description:	This class use to manage Event details.

*  Methods List:         
  
    public int addEventMaster(ArrayList eventMasterInfo);
	
	public ArrayList getEventMasterDetails(String eventId, String groupId);
	
	public int modifyEvent(ArrayList eventMasterData);
	
	public ArrayList getEventMasterList(String groupId);
	
	public int addGroupEventMap(ArrayList groupInfo);
	
	public int checkGroupEventMapExists(String groupId, String eventId);
	
	public int modifyGroupEventMap(ArrayList grpEventInfo);

	public ArrayList getGroupEventDetail(String groupId, String eventId);
	
	public int mapGroupEvent(ArrayList grpEventInfo);
	
	public ArrayList getGroupEventList(String groupId);
	
	public ArrayList getGroupSmsProviderDetail(String groupId,String smsProviderId,String countryCode);
	
	public ArrayList getSmsServiceProviderList();
	
	public int mapGroupSms(ArrayList grpSmsInfo);
	
	public int addSmsServiceProviderData(ArrayList addSmsService);
	
	public ArrayList getGroupSmsProviderList(String groupId);
	
	public int modifyGroupSMSMap(ArrayList grpSmsInfo);
	
	public ArrayList getEventType(String groupId);

	public ArrayList getActiveEventMasterList(ArrayList eventInfo);

	public ArrayList getEventDetails(ArrayList eventInfo);
	
	public ArrayList getActiveGroupEventList(ArrayList eventInfo);

*  Method Description:	

*  List of JSPs associated with this class:	 secure/admin/addEventAction.jsp

*  Version:				1.00, 23-April-2012

*  Author:				Avenues
*/
public class Event implements Serializable{
	
	/**
	 * This represents a referance of DataAccessLayer class.
	 */

	SQLRepository repository;
	
	/**
	 *	Default no parameter constructor
	 */

	public Event(){

		repository = new SQLRepository();
	}
	
	public int addEventMaster(ArrayList eventMasterInfo)
	{  
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;
		try
		{
			int result = checkEventMasterExists((String)eventMasterInfo.get(1), (String)eventMasterInfo.get(11));

			if (result != -9)
			{
				insQry.append(" INSERT INTO	EventMaster(						");
				insQry.append("		eventName,									");  
				insQry.append("		description,								"); 
				insQry.append("		eventType,									"); 
				insQry.append("		eventRaiseTo,								"); 
				insQry.append("		escallationIds,								"); 
				insQry.append("		contentType,								"); 
				insQry.append("		contentFileName,							"); 
				insQry.append("		subject,									"); 
				insQry.append("		content,									"); 
				insQry.append("		methodName,									"); 
				insQry.append("		isActive,									");                        
				insQry.append("		createdBy,									"); 
				insQry.append("		createdDate,								");								
				insQry.append("		updatedBy,									"); 
				insQry.append("		updatedDate) VALUES (						"); 							                                                   
				insQry.append("		 ?, ?, ?, ?, ?, ?, ?,?,?,					");								     
				insQry.append("		?,	?,	?, GETDATE(),	?,					");								      
				insQry.append("		GETDATE())									");								      
																												    
				params.add(((String)eventMasterInfo.get(1)).toUpperCase()); 
				paramTypes.add(0);
				params.add((String)eventMasterInfo.get(2)); 
				paramTypes.add(0);
				params.add((String)eventMasterInfo.get(3));
				paramTypes.add(0);
				params.add((String)eventMasterInfo.get(4));
				paramTypes.add(0);
				params.add((String)eventMasterInfo.get(5));
				paramTypes.add(0);
				params.add((String)eventMasterInfo.get(6));
				paramTypes.add(0);
				params.add(((String)eventMasterInfo.get(7)).toUpperCase());
				paramTypes.add(0);
				params.add((String)eventMasterInfo.get(8));
				paramTypes.add(0);
				params.add((String)eventMasterInfo.get(9));
				paramTypes.add(0);
				params.add((String)eventMasterInfo.get(10));
				paramTypes.add(0);
				params.add("Y");			
				paramTypes.add(0);
				params.add("SYSTEM");
				paramTypes.add(0);
				params.add("SYSTEM");
				paramTypes.add(0);
				
				try 
				{
					insertResult = repository.executeQuery(insQry, params, paramTypes, (String)eventMasterInfo.get(11));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in addEventMaster", "EventMaster.java", "EventMaster", t, Logger.CRITICAL);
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
			Logger.log("Error in addEventMaster", "EventMaster.java", "EventMaster", t, Logger.CRITICAL);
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

	private int checkEventMasterExists(String eventName, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result 						= 1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT eventName FROM EventMaster WHERE upper(eventName) = upper( ? )");

		params.add(eventName);
		paramTypes.add(0);
		
		try
		{
			//Logger.log("checkEventMasterExists : "+selectRecordQry.toString(), "EventMaster.java", "EventMaster", null, Logger.INFO);
			recordData = repository.getRepositoryItems(selectRecordQry,params, paramTypes, groupId);		

			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkEventMasterExists", "EventMaster.java", "EventMaster", t, Logger.CRITICAL);
			recordData = null;
		}
		finally
		{
			selectRecordQry = null;
			params          = null;
			paramTypes      = null;
		}

		return result;
	}
	
	public ArrayList getEventMasterList(String groupId)
	{
		ArrayList result 	= new ArrayList();
		StringBuffer query 	= new StringBuffer();

		query.append(" SELECT					");
		query.append("		eventId,			");
		query.append("		eventName			");
		query.append(" FROM						");
		query.append("		EventMaster	 		");
		//query.append(" WHERE				    ");
		//query.append("		isActive = 'Y'		");
		query.append(" ORDER BY					");
		query.append("		eventName			");

		try
		{
			//Logger.log("getEventMasterList"+query, "Event.java", "Event", null, Logger.INFO);
			result = repository.getRepositoryItems(query, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getEventMasterList", "Event.java", "Event", t, Logger.CRITICAL);
		}
		finally
		{
			query = null;
		}

		return result;
	}

	public ArrayList getEventMasterDetails(String eventId, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		query.append(" SELECT                       ");
		query.append("		eventId,			    ");  
		query.append("		eventName,			    ");  
		query.append("		description,			");  
		query.append("		eventType,			    ");
		query.append("		eventRaiseTo,			"); 
		query.append("		escallationIds,			"); 
		query.append("		contentType,			"); 
		query.append("		contentFileName,		"); 
		query.append("		subject,				"); 
		query.append("		content,				"); 
		query.append("		methodName,			    "); 
		query.append("		isActive				");
		query.append(" FROM							");
		query.append("		EventMaster				");
		query.append(" WHERE					    ");
		query.append("		eventId = ?				");
		
		params.add(eventId);
		paramTypes.add(0);

		try
		{
			//Logger.log("getEventMasterDetails"+query, "Event.java", "Event", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getEventMasterDetails", "Event.java", "Event", t, Logger.CRITICAL);
		}
		finally
		{
			query       = null;
			params      = null;
			paramTypes  = null;
		}

		return result;
	}
	
	public int modifyEvent(ArrayList eventMasterData)
	{    
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;

		try
		{				
			updQry.append(" UPDATE	EventMaster  SET		");
			updQry.append("		eventName		= ?,		");  
			updQry.append("		description		= ?,		");	 
			updQry.append("		eventType		= ?,		"); 
			updQry.append("		eventRaiseTo	= ?,		"); 
			updQry.append("		escallationIds	= ?,		"); 
			updQry.append("		contentType		= ?,		"); 
			updQry.append("		contentFileName	= ?,		"); 
			updQry.append("		subject			= ?,		"); 
			updQry.append("		content			= ?,		"); 
			updQry.append("		methodName		= ?,		"); 
			updQry.append("		isActive		= ?			"); 
			updQry.append(" WHERE	eventId	= ?				"); 

			params.add((String)eventMasterData.get(1));
			paramTypes.add(0);
			params.add((String)eventMasterData.get(2));
			paramTypes.add(0);
			params.add((String)eventMasterData.get(3));
			paramTypes.add(0);
			params.add((String)eventMasterData.get(4));
			paramTypes.add(0);
			params.add((String)eventMasterData.get(5));
			paramTypes.add(0);
			params.add((String)eventMasterData.get(6));
			paramTypes.add(0);
			params.add((String)eventMasterData.get(7));
			paramTypes.add(0);
			params.add((String)eventMasterData.get(8));
			paramTypes.add(0);
			params.add((String)eventMasterData.get(9));
			paramTypes.add(0);
			params.add((String)eventMasterData.get(10));
			paramTypes.add(0);
			params.add((String)eventMasterData.get(11));
			paramTypes.add(0);
			
			params.add((String)eventMasterData.get(0));
			paramTypes.add(0);

			updateResult = repository.executeQuery(updQry, params, paramTypes, (String)eventMasterData.get(12));	
			
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyEventMasterAction", "Event.java", "Event", t, Logger.CRITICAL);
			updateResult = -1;
		}
		finally
		{
			updQry     = null;
			params     = null;
			paramTypes = null;
		}

		return updateResult;
	}		
	
	public int addGroupEventMap(ArrayList groupInfo)
	{  
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;

		try
		{
			int result = checkGroupEventMapExists((String)groupInfo.get(1), (String)groupInfo.get(2));

			if (result != -9)
			{
				insQry.append(" INSERT INTO GroupEventMap (		");
				insQry.append("		groupId,					");
				insQry.append("		eventId,					");
				insQry.append("		isActive,					");
				insQry.append("		createdBy,					");
				insQry.append("		createdDate,				");
				insQry.append("		updatedBy,					");
				insQry.append("		updatedDate)				");	
				insQry.append("	VALUES (?, ?, 'Y', ?, GETDATE(), ?,GETDATE() )	");
			
				params.add(((String)groupInfo.get(1)).toUpperCase());
				paramTypes.add(0);
				params.add(((String)groupInfo.get(2)).toUpperCase());
				paramTypes.add(0);
				params.add(((String)groupInfo.get(0)).toUpperCase());
				paramTypes.add(0);
				params.add(((String)groupInfo.get(0)).toUpperCase());
				paramTypes.add(0);
				try 
				{
					//Logger.log("addGroupEventMap : "+insQry.toString(), "GroupEventMap.java", "GroupEventMap", null, Logger.INFO);
					insertResult = repository.executeQuery(insQry, params, paramTypes,((String)groupInfo.get(1)).toUpperCase());
				}
				catch (Throwable t) 
				{
					Logger.log("Error in addGroupEventMap", "GroupEventMap.java", "GroupEventMap", t, Logger.CRITICAL);
					insertResult = -1;
				}
				finally
				{
					insQry     =  null;
					params     = null;
					paramTypes = null;
				}
			}
			else
			{
				insertResult = result;
			}	
		}
		catch(Throwable t)
		{
			Logger.log("Error in addGroupEventMap", "GroupEventMap.java", "GroupEventMap", t, Logger.CRITICAL);
			insertResult = -1;
		}
		finally
		{
			insQry     =  null;
			params     = null;
			paramTypes = null;
		}

		return insertResult;
	}
	
	public int checkGroupEventMapExists(String groupId, String eventId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result                      = 1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT groupId FROM GroupEventMap WHERE upper(groupId) = upper( ? ) and upper(eventId) = upper( ? )");

		params.add(groupId);
		paramTypes.add(0);
		params.add(eventId);
		paramTypes.add(0);
		
		try
		{
			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}

			//Logger.log("checkGroupEventMapExists : "+selectRecordQry.toString(), "GroupEventMap.java", "GroupEventMap", null, Logger.INFO);
			recordData = repository.getRepositoryItems(selectRecordQry,params, paramTypes,groupId);		
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkGroupEventMapExists", "GroupEventMap.java", "GroupEventMap", t, Logger.CRITICAL);
			recordData = null;
		}
		finally
		{
			params     =  null;
			paramTypes = null;
		}
		
		return result;
	}
	
	public int modifyGroupEventMap(ArrayList grpEventInfo)
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		StringBuffer updQry		       				 = new StringBuffer();
		ArrayList<Object> params					 = null;
		ArrayList<Integer> paramTypes				 = null;
		int insertResult		        			 = -1;

		try
		{
			for(int x=1; x < grpEventInfo.size(); x = x+3)
			{
				updQry		= new StringBuffer();

				updQry.append(" UPDATE  GroupEventMap SET		");
				updQry.append("		isActive	= ? ,			");
				updQry.append("		updatedBy	= ? ,			");
				updQry.append("		updatedDate	= GETDATE()		");	
				updQry.append("	WHERE 							");
				updQry.append("		groupId		= ?				");
				updQry.append("	AND	eventId		= ?				");

				quries.add(updQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
			
				params.add((String)grpEventInfo.get(x+2));
				paramTypes.add(0);
				params.add((String)grpEventInfo.get(0));
				paramTypes.add(0);
				params.add((String)grpEventInfo.get(x));
				paramTypes.add(0);
				params.add((String)grpEventInfo.get(x+1));
				paramTypes.add(0);

				paramsList.add(params);
				paramTypesList.add(paramTypes);
			}	

			try 
			{
				//Logger.log("modifyGroupEventMap : "+updQry.toString(), "Group.java", "Group", null, Logger.INFO);
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)grpEventInfo.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in modifyGroupEventMap", "Group.java", "Group", t, Logger.CRITICAL);
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyGroupEventMap", "Group.java", "Group", t, Logger.CRITICAL);
			insertResult = -1;
		}
		finally
		{
			updQry         = null;
			params         = null;
			paramTypes     = null;
			paramsList     = null;
			paramTypesList = null;	
		}

		return insertResult;
	} 
	
	public ArrayList getGroupEventDetail(String groupId, String eventId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		

		query.append(" SELECT										");
		query.append(" 		a.groupId,								");//0
		query.append(" 		b.eventId,								");
		query.append(" 		b.eventName,							");
		query.append(" 		b.description,							");
		query.append(" 		b.eventType,							");
		query.append(" 		b.eventRaiseTo,							");//5
		query.append(" 		b.escallationIds,						");//6 from EventMaster
		query.append(" 		b.contentType,							");
		query.append(" 		b.contentFileName,						");
		query.append(" 		a.subject,								");
		query.append(" 		a.content,								");//10
		query.append(" 		a.methodName,							");
		query.append(" 		a.isActive,								");
		query.append(" 		b.subject,								");
		query.append(" 		b.content,								");
		query.append(" 		b.methodName,							");//15
		query.append(" 		a.escallationIds						");//16 from GroupEventMap
		query.append(" FROM											");
		query.append(" 		EventMaster b LEFT JOIN 				");
		query.append(" 			(SELECT 							");
		query.append(" 				groupId, 						");
		query.append(" 				eventId, 						");
		query.append(" 				subject, 						");
		query.append(" 				content, 						");
		query.append(" 				methodName, 					");
		query.append(" 				isActive, 						");
		query.append(" 				escallationIds 					");
		query.append(" 			 FROM 								");
		query.append(" 				GroupEventMap 					");
		query.append(" 			 WHERE 								");
		query.append(" 					groupId = ? 				");
		query.append(" 			 AND	eventId = ?					");
		query.append(" 			) a ON 	a.eventId = b.eventId		");
		query.append(" WHERE 										");
		query.append(" 		b.eventId = ?							");

		params.add(groupId);
		paramTypes.add(0);
		params.add(eventId);
		paramTypes.add(0);
		params.add(eventId);
		paramTypes.add(0);

		try
		{
			//Logger.log("getGroupEventDetail Query : " + query + "\n Param : " + params, "Event.java", "Event", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupEventDetail", "Event.java", "Event", t, Logger.CRITICAL);
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}

		return result;
	}	
	
	public int mapGroupEvent(ArrayList grpEventInfo)
	{  
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int result		        		= -1;

		try
		{
			if (((String)grpEventInfo.get(3)).equals("I"))
			{
				insQry.append(" INSERT INTO GroupEventMap (		");
				insQry.append("		groupId,					");
				insQry.append("		eventId,					");
				insQry.append("		subject,					");
				insQry.append("		content,					");
				insQry.append("		methodName,					");
				insQry.append("		isActive,					");
				insQry.append("		createdBy,					");
				insQry.append("		createdDate,				");
				insQry.append("		updatedBy,					");
				insQry.append("		updatedDate,				");	
				insQry.append("		escallationIds)				");	
				insQry.append("	VALUES (?, ?, ? , ? , ? , 'Y', ?, GETDATE(), ?,GETDATE() ,?)	");
			
				params.add(((String)grpEventInfo.get(1)).toUpperCase());
				paramTypes.add(0);
				params.add(((String)grpEventInfo.get(2)));
				paramTypes.add(0);
				params.add(((String)grpEventInfo.get(4)));
				paramTypes.add(0);
				params.add(((String)grpEventInfo.get(5)));
				paramTypes.add(0);
				params.add(((String)grpEventInfo.get(6)));
				paramTypes.add(0);
				params.add(((String)grpEventInfo.get(0)));
				paramTypes.add(0);
				params.add(((String)grpEventInfo.get(0)).toUpperCase());
				paramTypes.add(0);
				params.add(((String)grpEventInfo.get(8)));
				paramTypes.add(0);

				try 
				{
					//Logger.log("mapGroupEvent insert query : "+insQry.toString(), "GroupEventMap.java", "GroupEventMap", null, Logger.INFO);
					result = repository.executeQuery(insQry, params, paramTypes,((String)grpEventInfo.get(1)).toUpperCase());
				}
				catch (Throwable t) 
				{
					Logger.log("Error in mapGroupEvent", "GroupEventMap.java", "GroupEventMap", t, Logger.CRITICAL);
					result = -1;
				}
				finally
				{
					insQry     =  null;
					params     = null;
					paramTypes = null;
				}
			}
			else
			{
				updQry.append(" UPDATE	GroupEventMap  SET		");
				updQry.append("		subject			= ?,		");  
				updQry.append("		content			= ?,		");	 
				updQry.append("		methodName		= ?,		"); 
				updQry.append("		isActive		= ?,		"); 
				updQry.append("		updatedBy		= ?,		"); 
				updQry.append("		updatedDate		= GETDATE(),"); 
				updQry.append("		escallationIds	= ?			"); 
				updQry.append(" WHERE	groupId	= ?				"); 
				updQry.append(" AND		eventId	= ?				"); 
				
				params.add(((String)grpEventInfo.get(4)));
				paramTypes.add(0);
				params.add(((String)grpEventInfo.get(5)));
				paramTypes.add(0);
				params.add(((String)grpEventInfo.get(6)));
				paramTypes.add(0);
				params.add(((String)grpEventInfo.get(7)));
				paramTypes.add(0);
				params.add((String)grpEventInfo.get(0));
				paramTypes.add(0);
				params.add(((String)grpEventInfo.get(8)));
				paramTypes.add(0);//escallationIds
				params.add(((String)grpEventInfo.get(1)).toUpperCase());
				paramTypes.add(0);
				params.add(((String)grpEventInfo.get(2)).toUpperCase());
				paramTypes.add(0);
			
				try 
				{
					//Logger.log("mapGroupEvent update query : "+insQry.toString(), "GroupEventMap.java", "GroupEventMap", null, Logger.INFO);
					result = repository.executeQuery(updQry, params, paramTypes,((String)grpEventInfo.get(1)).toUpperCase());	
				}
				catch(Throwable t)
				{
					Logger.log("Error in modifyEventMasterAction", "Event.java", "Event", t, Logger.CRITICAL);
					result = -1;
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in addGroupEventMap", "GroupEventMap.java", "GroupEventMap", t, Logger.CRITICAL);
			result = -1;
		}
		finally
		{
			updQry	   = null; 
			insQry     = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getGroupEventList(String groupId)
	{
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT									");
		query.append(" 		a.groupId,							");
		query.append(" 		a.groupName,						");
		query.append(" 		b.eventId,							");
		query.append(" 		b.eventName, 						");
		query.append("		c.isActive							");
		query.append(" FROM 									");
		query.append(" 		GroupMaster a, 						");
		query.append(" 		EventMaster b, 						");
		query.append(" 		GroupEventMap c						");
		query.append(" WHERE 									");
		query.append(" 	    a.groupId = c.groupId 				");
		query.append(" AND	b.eventId = c.eventId				");
		query.append(" AND	a.groupId = ?						");
		
		params.add(groupId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupEventList", "Event.java", "Event", t, Logger.CRITICAL);
		}
		finally
		{
			query       = null;
			params      = null;
			paramTypes  = null;
		}

		return result;
	}
	
	public int addSmsServiceProviderData(ArrayList smsServiceProviderData)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer insertQry			= new StringBuffer();
		int insertResult				= -1;
		try
		{
			insertQry.append("	INSERT INTO SMSServiceProvider(	 ");        
			insertQry.append("		smsProviderName,			 ");        
			insertQry.append("		smsProviderDesc,			 ");        
			insertQry.append("		smsUserId,					 ");        
			insertQry.append("		smsUserPassword,			 ");        
			insertQry.append("		smsPostingURL,				 ");        
			insertQry.append("		smsResponseURL,				 ");        
			insertQry.append("		smsTextLength,				 ");        
			insertQry.append("		isActive,					 ");        
			insertQry.append("		createdDate,				 ");        
			insertQry.append("		updatedDate )				 ");        
			insertQry.append("	VALUES(							 ");        
			insertQry.append("		?,							 ");	                            
			insertQry.append("		?,							 ");	                            
			insertQry.append("		?,							 ");	                            
			insertQry.append("		?,							 ");	                            
			insertQry.append("		?,							 ");	                            
			insertQry.append("		?,							 ");	                            
			insertQry.append("		?,							 ");	                            
			insertQry.append("		'Y',						 ");	                            
			insertQry.append("		GETDATE(),					 ");	                            
			insertQry.append("		GETDATE())					 ");	
			
			params.add((String)smsServiceProviderData.get(0));   
			paramTypes.add(0);                                                                    
			params.add((String)smsServiceProviderData.get(1));                   
			paramTypes.add(0);                                        
			params.add((String)smsServiceProviderData.get(2));   
			paramTypes.add(0);                                        
			params.add((String)smsServiceProviderData.get(3));                   
			paramTypes.add(0);                                        
			params.add((String)smsServiceProviderData.get(4));                   
			paramTypes.add(0);                                        
			params.add((String)smsServiceProviderData.get(5));                   
			paramTypes.add(0);
			params.add((String)smsServiceProviderData.get(6));                   
			paramTypes.add(0);
			
			try 
			{
				//Logger.log("addSmsServiceProvider : "+insQry.toString(), "addSmsServiceProvider.java", "addSmsServiceProvider", null, Logger.INFO);
				insertResult = repository.executeQuery(insertQry, params, paramTypes, (String)smsServiceProviderData.get(7));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in addSmsServiceProvider", "Event.java", "Event", t, Logger.CRITICAL);
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in addSmsServiceProvider", "Event.java", "Event", t, Logger.CRITICAL);
			insertResult = -1;
		}
		finally
		{
			params     = null;
			paramTypes = null;
			insertQry  = null;
		}
		return insertResult;

	}
	
	public ArrayList getSmsServiceProviderData(String groupId)
	{

		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();

		try
		{
			selectQry.append("	SELECT					");
			selectQry.append("		smsProviderId,		");
			selectQry.append("		smsProviderName		");
			selectQry.append("	FROM					");
			selectQry.append("		SMSServiceProvider	");

			try
			{
				//Logger.log("getSmsServiceProviderData"+selectQry + " \n  params : " + params, "Event.java", "Event", null, Logger.INFO);
				result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
			}
			catch (Throwable t)
			{
				Logger.log("Error in modifySmsServiceProvider() ", "Event.java", "Event", t, Logger.CRITICAL);
			}
		}		
		catch(Throwable t)
		{
			Logger.log("Error in getSmsServiceProviderData() ", "Event.java", "Event", t, Logger.CRITICAL);
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}
		return result;
	}

	public ArrayList getSmsProviderDetails(String smsProviderId,String groupId)
	{

		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();

		try
		{
			selectQry.append("	SELECT					");
			selectQry.append("		 smsProviderId,		");	
			selectQry.append("		 smsProviderName,	");			
			selectQry.append("		 smsProviderDesc,	");			
			selectQry.append("		 smsUserId,      	");			
			selectQry.append("		 smsUserPassword,	");			
			selectQry.append("		 smsPostingURL,  	");			
			selectQry.append("		 smsTextLength,  	");			
			selectQry.append("		 isActive       	");			
			selectQry.append("	FROM					");			
			selectQry.append("		SMSServiceProvider	");
			selectQry.append("	WHERE					");
			selectQry.append("	smsProviderId=?			");

			params.add(smsProviderId);
			paramTypes.add(0);

			try
			{
				Logger.log("getSmsProviderDetails"+selectQry + " \n  params : " + params, "Event.java", "Event", null, Logger.INFO);
				result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
			}
			catch (Throwable t)
			{
				Logger.log("Error in getSmsProviderDetails() ", "Event.java", "Event", t, Logger.CRITICAL);
			}
		}		
		catch(Throwable t)
		{
			Logger.log("Error in getSmsProviderDetails() ", "Event.java", "Event", t, Logger.CRITICAL);
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}
		return result;
	}
	
	public int modifySmsServiceProvider(ArrayList smsServiceProviderData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult    			= -1;

		try
		{
			updQry.append(" UPDATE	SMSServiceProvider  SET			");
			updQry.append("		smsProviderName		= ?,			");	
			updQry.append("		smsProviderDesc	    = ?,			");	
			updQry.append("		smsUserId			= ?,			");	
			updQry.append("		smsUserPassword		= ?,			");	
			updQry.append("		smsPostingURL	    = ?,			");
			updQry.append("		smsTextLength		= ?,			");
			updQry.append("		isActive	        = ?,			");
			updQry.append("		updatedDate	        = GETDATE()		");
			updQry.append(" WHERE									");
			updQry.append("		smsProviderId       = ?				");

			params.add((String)smsServiceProviderData.get(1));
			paramTypes.add(0);
			params.add((String)smsServiceProviderData.get(2));
			paramTypes.add(0);
			params.add((String)smsServiceProviderData.get(3));
			paramTypes.add(0);
			params.add((String)smsServiceProviderData.get(4));
			paramTypes.add(0);
			params.add((String)smsServiceProviderData.get(5));
			paramTypes.add(0);
			params.add((String)smsServiceProviderData.get(6));
			paramTypes.add(0);
			params.add((String)smsServiceProviderData.get(7));
			paramTypes.add(0);
			params.add((String)smsServiceProviderData.get(0));
			paramTypes.add(0);

			updateResult = repository.executeQuery(updQry, params, paramTypes, (String)smsServiceProviderData.get(8));			
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifySmsServiceProvider", "Event.java", "Event", t, Logger.CRITICAL);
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
	
	public ArrayList getGroupSmsProviderDetail(String groupId,String smsProviderId,String countryCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		

		query.append(" SELECT											");
		query.append("		a.groupId,									");
		query.append(" 		b.smsProviderId,							");
		query.append(" 		b.smsProviderName,							");
		query.append(" 		b.smsUserId,								");
		query.append(" 		b.smsPostingURL,							");
		query.append(" 		b.smsTextLength,							");
		query.append(" 		a.countryCode,								");
		query.append(" 		a.smsFrom,									");
		query.append(" 		a.isActive									");
		query.append(" FROM												");
		query.append(" 		SMSServiceProvider b LEFT JOIN				");
		query.append(" 		( SELECT									");
		query.append(" 		groupId,									");
		query.append(" 		smsProviderId,								");
		query.append(" 		countryCode,								");
		query.append(" 		smsFrom,									");
		query.append(" 		isActive									");
		query.append(" FROM												");
		query.append("		GroupSMSServiceProvider						");
		query.append(" WHERE											");
		query.append("		groupId = ?									");
		query.append("		AND countryCode = ?							");
		query.append("		AND smsProviderId = ?						");
		query.append(" 		) a ON 	a.smsProviderId = b.smsProviderId   ");
		query.append(" WHERE											");
		query.append("      b.smsProviderId = ?							");
		
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(countryCode);
		paramTypes.add(0);		
		params.add(smsProviderId);
		paramTypes.add(0);
		params.add(smsProviderId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupSmsProviderDetail", "Event.java", "Event", t, Logger.CRITICAL);
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}

		return result;
	}
	
	public ArrayList getSmsServiceProviderList(String groupId)
	{
		ArrayList result 	= new ArrayList();
		StringBuffer query 	= new StringBuffer();

		query.append(" SELECT					 ");
		query.append("		smsProviderId,		 ");
		query.append("		smsProviderName		 ");
		query.append(" FROM						 ");
		query.append("		SMSServiceProvider	 ");		

		try
		{
			result = repository.getRepositoryItems(query, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getSmsServiceProviderList", "Sms.java", "Sms", t, Logger.CRITICAL);
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	public int mapGroupSms(ArrayList grpSmsInfo)
	{  
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int result		        		= -1;

		try
		{
			if (((String)grpSmsInfo.get(3)).equals("I"))
			{

				insQry.append(" INSERT INTO GroupSMSServiceProvider (					");
				insQry.append("		groupId,											");
				insQry.append("		smsProviderId,										");
				insQry.append("		countryCode,										");
				insQry.append("		smsFrom,											");
				insQry.append("		isActive,											");
				insQry.append("		createdBy,											");
				insQry.append("		createdDate,										");
				insQry.append("		updatedBy,											");
				insQry.append("		updatedDate)										");	
				insQry.append("	VALUES (?, ?, ? , ? , 'Y', ?, GETDATE(), ?,GETDATE() )	");
			
				params.add(((String)grpSmsInfo.get(1)).toUpperCase());
				paramTypes.add(0);
				params.add(((String)grpSmsInfo.get(2)));
				paramTypes.add(0);
				params.add(((String)grpSmsInfo.get(5)));
				paramTypes.add(0);
				params.add(((String)grpSmsInfo.get(4)));
				paramTypes.add(0);
				params.add(((String)grpSmsInfo.get(0)));
				paramTypes.add(0);
				params.add(((String)grpSmsInfo.get(0)).toUpperCase());
				paramTypes.add(0);

				try 
				{
					result = repository.executeQuery(insQry, params, paramTypes,((String)grpSmsInfo.get(1)).toUpperCase());
				}
				catch (Throwable t) 
				{
					Logger.log("Error in mapGroupSms", "GroupEventMap.java", "GroupEventMap", t, Logger.CRITICAL);
					result = -1;
				}
				finally
				{
					insQry     =  null;
					params     = null;
					paramTypes = null;
				}
			}
			else
			{
			

				updQry.append(" UPDATE	GroupSMSServiceProvider  SET		");
				updQry.append("		smsFrom			= ?,					");	 
				updQry.append("		isActive		= ?,					"); 
				updQry.append("		updatedBy		= ?,					"); 
				updQry.append("		updatedDate		= GETDATE()				"); 
				updQry.append(" WHERE	 groupId	= ?						"); 
				updQry.append(" AND		smsProviderId	= ?					");
				updQry.append(" AND		countryCode =  ?					");				
				
				
				params.add(((String)grpSmsInfo.get(4))); //sms from
				paramTypes.add(0);
				params.add(((String)grpSmsInfo.get(6))); //isActive
				paramTypes.add(0);
				params.add((String)grpSmsInfo.get(0)); //updatedBy
				paramTypes.add(0);
				params.add(((String)grpSmsInfo.get(1)).toUpperCase()); //group id
				paramTypes.add(0);
				params.add(((String)grpSmsInfo.get(2))); //sms provider id
				paramTypes.add(0);
				params.add(((String)grpSmsInfo.get(5)).toUpperCase()); //country code
				paramTypes.add(0);
			
				try 
				{
					result = repository.executeQuery(updQry, params, paramTypes,((String)grpSmsInfo.get(1)).toUpperCase());	
				}
				catch(Throwable t)
				{
					Logger.log("Error in mapGroupSms", "Event.java", "Event", t, Logger.CRITICAL);
					result = -1;
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in addGroupSmsServiceProvider", "Event.java", "Event", t, Logger.CRITICAL);
			result = -1;
		}
		finally
		{
			updQry	   = null; 
			insQry     = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getGroupSmsProviderList(String groupId)
	{
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT									");
		query.append(" 		a.groupId,							");
		query.append(" 		a.groupName,						");
		query.append(" 		c.smsProviderId,					");
		query.append(" 		c.smsProviderName,					");
		query.append(" 		d.countryCode, 						");
		query.append("		d.country,							");
		query.append("		b.smsFrom,							");
		query.append("		b.isActive						    ");
		query.append(" FROM 									");
		query.append(" 		GroupMaster a, 						");
		query.append(" 		GroupSMSServiceProvider b, 			");
		query.append(" 		SMSServiceProvider c, 				");
		query.append(" 		Country d							");
		query.append(" WHERE 									");
		query.append(" 	    a.groupId        = b.groupId 		");
		query.append(" AND	b.smsProviderId  = c.smsProviderId	");
		query.append(" AND	b.countryCode    = d.countryCode	");
		query.append(" AND	a.groupId        = ?				");
		
		params.add(groupId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupSmsProviderList", "Event.java", "Event", t, Logger.CRITICAL);
		}
		finally
		{
			query       = null;
			params      = null;
			paramTypes  = null;
		}

		return result;
	}
	
	public int modifyGroupSMSMap(ArrayList grpSmsInfo)
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		StringBuffer updQry		       				 = new StringBuffer();
		ArrayList<Object> params					 = null;
		ArrayList<Integer> paramTypes				 = null;
		int insertResult		        			 = -1;

		try
		{
			for(int x=1; x < grpSmsInfo.size(); x = x+4)
			{
				updQry		= new StringBuffer();

				updQry.append(" UPDATE  GroupSMSServiceProvider SET		");
				updQry.append("		isActive	= ? ,					");
				updQry.append("		updatedBy	= ? ,					");
				updQry.append("		updatedDate	= GETDATE()				");	
				updQry.append("	WHERE 									");
				updQry.append("		groupId				= ?				");
				updQry.append("	AND	smsProviderId		= ?				");
				updQry.append("	AND	countryCode			= ?				");

				quries.add(updQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
			
				params.add((String)grpSmsInfo.get(x+3));
				paramTypes.add(0);
				params.add((String)grpSmsInfo.get(0));
				paramTypes.add(0);
				params.add((String)grpSmsInfo.get(x));
				paramTypes.add(0);
				params.add((String)grpSmsInfo.get(x+1));
				paramTypes.add(0);
				params.add((String)grpSmsInfo.get(x+2));
				paramTypes.add(0);

				paramsList.add(params);
				paramTypesList.add(paramTypes);
			}	

			try 
			{
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)grpSmsInfo.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in modifyGroupSMSMap", "Event.java", "Event", t, Logger.CRITICAL);
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyGroupSMSMap", "Event.java", "Event", t, Logger.CRITICAL);
			insertResult = -1;
		}
		finally
		{
			updQry         = null;
			params         = null;
			paramTypes     = null;
			paramsList     = null;
			paramTypesList = null;	
		}

		return insertResult;
	} 
	
	public ArrayList getEventType(String groupId)
	{
		ArrayList result 	= new ArrayList();
		StringBuffer query 	= new StringBuffer();

		query.append(" SELECT	DISTINCT		");
		query.append("		eventType			");
		query.append(" FROM						");
		query.append("		EventMaster	 		");
		query.append("	WHERE	 				");
		query.append("		isActive = 'Y'	 	");
		query.append(" ORDER BY					");
		query.append("		eventType			");

		try
		{
			result = repository.getRepositoryItems(query, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getEventType", "Event.java", "Event", t, Logger.CRITICAL);
		}
		finally
		{
			query = null;
		}

		return result;
	}

	public ArrayList getActiveEventMasterList(ArrayList eventInfo)
	{
		ArrayList result 	= new ArrayList();
		StringBuffer query 	= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT					");
		query.append("		eventId,			");
		query.append("		eventName			");
		query.append(" FROM						");
		query.append("		EventMaster	 		");
		query.append(" WHERE				    ");
		query.append("		isActive = ?		");
		query.append(" ORDER BY					");
		query.append("		eventName			");

		params.add((String) eventInfo.get(0));
		paramTypes.add(0);

		try
		{
			//Logger.log("getEventMasterList"+query, "Event.java", "Event", null, Logger.INFO);
			result = repository.getRepositoryItems(query,params,paramTypes, (String) eventInfo.get(1));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getActiveEventMasterList", "Event.java", "Event", t, Logger.CRITICAL);
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;
		}

		return result;
	}

	public ArrayList getEventDetails(ArrayList eventInfo)
	{
		ArrayList result 	= new ArrayList();
		StringBuffer query 	= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT					");
		query.append("		a.eventId,			");
		query.append("		b.eventName,		");
		query.append("		b.description,		");
		query.append("		b.eventRaiseTo RaiseTo,			");
		query.append("		a.subject,			");
		query.append("		replace( a.content, CHAR(13) + CHAR(10), '<BR>' ) content 			");
		query.append(" FROM						");
		query.append("		GroupEventMap a	 ,	");
		query.append("		EventMaster b 		");
		query.append(" WHERE				    ");
		query.append("		a.eventId = b.eventId 	");
		query.append("	AND	a.isActive  = ? 	");
		query.append("	AND a.groupID = ? 		");
		query.append("	AND b.eventType = ? 	");

		if(!((String) eventInfo.get(3)).equals(""))
			query.append("	AND b.eventId = ? 		");

		params.add((String) eventInfo.get(0));
		paramTypes.add(0);
		params.add((String) eventInfo.get(1));
		paramTypes.add(0);
		params.add((String) eventInfo.get(2));
		paramTypes.add(0);

		if(!((String) eventInfo.get(3)).equals(""))
		{
			params.add((String) eventInfo.get(3));
			paramTypes.add(0);
		}

		try
		{
			//Logger.log("getEventMasterList"+query, "Event.java", "Event", null, Logger.INFO);
			result = repository.getRepositoryItems(query , params , paramTypes,(String) eventInfo.get(1));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getEventDetails", "Event.java", "Event", t, Logger.CRITICAL);
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	public ArrayList getActiveGroupEventList(ArrayList eventInfo)
	{
		ArrayList result 	= new ArrayList();
		StringBuffer query 	= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT						");
		query.append("		a.eventId,				");
		query.append("		a.eventName				");
		query.append(" FROM							");
		query.append("		EventMaster	a,			");
		query.append("		GroupEventMap b			");
		query.append(" WHERE						");
		query.append("		a.eventId = b.eventId	");
		query.append(" AND	b.groupId = ?			");
		query.append(" AND	b.isActive = ?			");
		query.append(" ORDER BY						");
		query.append("		eventName				");

		params.add((String) eventInfo.get(0));
		paramTypes.add(0);
		params.add((String) eventInfo.get(1));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query,params,paramTypes,(String) eventInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getActiveGroupEventList", "Event.java", "Event", t, Logger.CRITICAL);
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;
		}
		return result;
	}
}
