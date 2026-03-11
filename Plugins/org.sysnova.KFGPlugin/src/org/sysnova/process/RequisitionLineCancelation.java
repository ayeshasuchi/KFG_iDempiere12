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
package org.sysnova.process;
import java.math.BigDecimal;
import java.util.logging.Level;

import org.compiere.model.X_AD_User;
import org.compiere.model.X_C_OrderLine;
import org.compiere.model.X_M_RequisitionLine;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.compiere.util.Env;

/**
 *  @author shyamal on: 16-02-2021
 */
public class RequisitionLineCancelation extends SvrProcess
{
	
	/**
	 *  Prepare - e.g., get Parameters.
	 */
	
	int RL_ID=0;
	protected void prepare()
	{
		ProcessInfoParameter[] para = getParameter();
		for (int i = 0; i < para.length; i++)
		{
			log.fine("prepare - " + para[i]);
			String name = para[i].getParameterName();
			if (para[i].getParameter() == null);
			else
				log.log(Level.SEVERE, "Unknown Parameter: " + name);
		}
		
			RL_ID = getRecord_ID();
	}	//	prepare
	

	protected String doIt() throws Exception
	{
		X_M_RequisitionLine rl = new X_M_RequisitionLine(getCtx(), RL_ID, get_TrxName());
		X_AD_User user = new X_AD_User(getCtx(), rl.getCreatedBy(), get_TrxName());
		
		int loginuser_ID=Env.getAD_User_ID(getCtx());
		if(user.getAD_User_ID()!=loginuser_ID)
		{
			return "The user who has created the requisition can only cancel this requisition line.";
		}
		X_C_OrderLine ol=null;
		BigDecimal remainingQty=Env.ZERO;
		BigDecimal updateQty=Env.ZERO;
		String sql="select sum(coalesce(qtyordered,0)) as qty  from C_OrderLine where  M_RequisitionLine_ID="+RL_ID+"";
		BigDecimal ordQty=DB.getSQLValueBD(get_TrxName(), sql);
		if(ordQty==null) ordQty=Env.ZERO;
		if(ordQty.compareTo(Env.ZERO)==1)
		{
			remainingQty=rl.getQty().subtract(ordQty);
		}
				
		if(remainingQty.compareTo(Env.ZERO)==1)
		{
			updateQty=ordQty;
		}
			
		String des=rl.getDescription();
		if(des!=null && des.contains("Line Canceled by"))
		{
			return "Line Already Canceled";
		}
		if(des==null)
		{
			des="";
		}
		des=des.concat(" Line Canceled by:"+user.getName());
		if(remainingQty.compareTo(Env.ZERO)==1)
		{
			des=des.concat(" RequisitionQty:"+rl.getQty());
		}
		rl.setQty(updateQty);
		///rl.setPriceActual(Env.ZERO);
		///rl.setLineNetAmt(Env.ZERO);
		rl.setDescription(des);
		rl.save();
		return "Line Canceled";
	}	//	doIt

}	//	AllocationReset