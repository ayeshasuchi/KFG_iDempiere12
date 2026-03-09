/******************************************************************************
 * Product: Adempiere ERP & CRM Smart Business Solution                       *
 * Copyright (C) 1999-2006 ComPiere, Inc. All Rights Reserved.                *
 * This program is free software; you can redistribute it and/or modify it    *
 * under the terms version 2 of the GNU General Public License as published   *
 * by the Free Software Foundation. This program is distributed in the hope   *
 * that it will be useful, but WITHOUT ANY WARRANTY; without even the implied *
 * warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.           *
 * See the GNU General Public License for more details.                       *
 * You should have received a copy of the GNU General Public License along    *
 * with this program; if not, write to the Free Software Foundation, Inc.,    *
 * 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA.                     *
 * For the text or an alternative of this public license, you may reach us    *
 * ComPiere, Inc., 2620 Augustine Dr. #245, Santa Clara, CA 95054, USA        *
 * or via info@compiere.org or http://www.compiere.org/license.html           *
 *****************************************************************************/
package org.eevolution.process;

//import java.math.BigDecimal;
//import java.util.Date;
//import java.util.logging.Level;
 
//import org.compiere.apps.ProcessCtl;
import java.util.Date;

import org.compiere.model.MPInstance;
//import org.compiere.model.PO;
import org.compiere.process.ProcessInfo;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.compiere.util.Env;
//import org.compiere.util.KeyNamePair;
//import org.compiere.util.Msg;

/** 
 *  KFG_WeeklyGrowingMaster 
 *
 *  @author     Masud @ Sysnova
 *  @version    $Id: KFG_WeeklyGrowingMaster.java,v 1.0 2011/09/25 01:00:44 Extreme Exp $
 *  
 */

public class KFG_WeeklyGrowingMaster extends SvrProcess {   


	//private boolean boolParam; 
	//private Date dateParam;
	//private String rangeFrom;
	//private String rangeTo;
	//private int intParam;
	//private BigDecimal bigDecParam;
	//private PO record;
	private ProcessInfo m_pi;
	private int KFG_WeeklyGrowingBirdqty_Process_ID = 0;
	private int KFG_WeeklyFeed_Process_ID = 0;
	private int KFG_WeeklyMortality_Process_ID = 0;
	private int KFG_WeeklySold_Process_ID = 0;     
	private String MsgSummery = "";
	
	/**
	 * The prepare function is called first and is used to load parameters
	 * which are passed to the process by the framework. Parameters to be
	 * passed are configured in Report & Process -> Parameter.
	 * 
	 */
	@Override
	protected void prepare() {

		// Each Report & Process parameter name is set by the field DB Column Name
	    //		Prepare Process
		 
		KFG_WeeklyGrowingBirdqty_Process_ID = getAD_Process_ID("KFG_WeeklyGrowingBirdqty");
		KFG_WeeklySold_Process_ID = getAD_Process_ID("KFG_WeeklySold");
		KFG_WeeklyMortality_Process_ID = getAD_Process_ID("KFG_WeeklyMortality"); 
		KFG_WeeklyFeed_Process_ID = getAD_Process_ID("KFG_WeeklyFeed");  	
		 		
 		// you can also retrieve the id of the current record for processes called from a window
		int recordId = getRecord_ID();
	}

	/**
	 * The doIt method is where your process does its work
	 */
	@Override
	protected String doIt() throws Exception {

		this.commitEx();   
		
		if(KFG_WeeklyGrowingBirdqty_Process_ID>1) { // Run process: KFG_WeeklyGrowingBirdqty   
			//runStandAloneProcess(KFG_WeeklyGrowingBirdqty_Process_ID,"KFG_WeeklyGrowingBirdqty",new KFG_WeeklyGrowingBirdqty(Env.getCtx()));
			runStandAloneProcess(KFG_WeeklyGrowingBirdqty_Process_ID,"KFG_WeeklyGrowingBirdqty",new KFG_WeeklyGrowingBirdqty());
		}
		else MsgSummery=MsgSummery+"KFG_WeeklyGrowingBirdqty Process Not Found!<BR>";
		
		if(KFG_WeeklySold_Process_ID>1) { // Run process: KFG_WeeklySold_Process   
			runStandAloneProcess(KFG_WeeklySold_Process_ID,"KFG_WeeklySold",new KFG_WeeklySold());		
		}
		else MsgSummery=MsgSummery+"KFG_WeeklySold Process Not Found!<BR>";
		
		if(KFG_WeeklyMortality_Process_ID>1) { // Run process: KFG_WeeklyMortality   
			runStandAloneProcess(KFG_WeeklyMortality_Process_ID,"KFG_WeeklyMortality",new KFG_WeeklyMortality());		
		}
		else MsgSummery=MsgSummery+"KFG_WeeklyMortality Process Not Found!<BR>";
		
		if(KFG_WeeklyFeed_Process_ID>1) { // Run process: KFG_WeeklyFeed   
			runStandAloneProcess(KFG_WeeklyFeed_Process_ID,"KFG_WeeklyFeed",new KFG_WeeklyFeed());		
		}
		else MsgSummery=MsgSummery+"KFG_WeeklyFeed Process Not Found!<BR>" ;
		
		postProcess(true); 
		//return "A message to the user (indicating success - failures must throw Exceptions)";
		return MsgSummery;
	}


	private int getAD_Process_ID(String ProcessKey) {
		
		String sql = ""; 
		sql = "SELECT AD_Process_ID FROM AD_Process WHERE VALUE = '"+ProcessKey+"' "; 		
		return DB.getSQLValue(get_TrxName(), sql);   
	}
	
	private void runStandAloneProcess(int AD_Process_ID , String className, SvrProcess so) { 
	  
		MPInstance instance = new MPInstance(Env.getCtx(), AD_Process_ID, 0);
		if (!instance.save())
		{
			return;
		} 
		
		m_pi = new ProcessInfo (className, AD_Process_ID); 
		m_pi.setAD_User_ID (Env.getAD_User_ID(Env.getCtx()));
		m_pi.setAD_Client_ID(Env.getAD_Client_ID(Env.getCtx()));
		m_pi.setAD_PInstance_ID (instance.getAD_PInstance_ID()); 				
		so.startProcess(so.getCtx(), m_pi, null); //Process starting.. .. ..
		MsgSummery  = MsgSummery + className+":"+m_pi.getSummary()+"<BR>";
		instance = null;
		m_pi= null;
		so = null;
	}
	
	
	/**
	 * Post process actions (outside trx).
	 * Please note that at this point the transaction is committed so
	 * you can't rollback.
	 * This method is useful if you need to do some custom work when 
	 * the process complete the work (e.g. open some windows).
	 *  
	 * @param success true if the process was success
	 * @since 3.1.4
	 */
		
	@Override
	protected void postProcess(boolean success) {  
		if (success) {
			Date date = new Date();
			  System.out.println(date);
			MsgSummery = MsgSummery+"<BR><BR><BR>"+"<font color='black'>Congratulations "+date+","+Env.getContext(Env.getCtx(), "#AD_User_Name")+"! Process has completed successfully.</font>";
		} else {
              
		}
	}

}