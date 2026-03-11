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

/**
 * shyamal@sysnova.com
 * created on 19-04-2017
 */

package org.sysnova.process;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.logging.Level;

import org.compiere.model.X_GL_Distribution;
import org.compiere.model.X_GL_DistributionLine;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.compiere.util.Env;

public class GLDistributionCopy extends SvrProcess
{
	private int			p_AD_Org_ID = 0;
	private int			F_C_ElementValue_ID = 0;
	private int			T_C_ElementValue_ID = 0;
	
	/**
	 *  Prepare - e.g., get Parameters.
	 */
	protected void prepare()
	{
		ProcessInfoParameter[] para = getParameter();
		for (int i = 0; i < para.length; i++)
		{
			log.fine("prepare - " + para[i]);
			String name = para[i].getParameterName();
			if (para[i].getParameter() == null)
				;
			else if (name.equals("AD_Org_ID"))
				p_AD_Org_ID = para[i].getParameterAsInt();
			else if (name.equals("C_ElementValue_ID"))
				F_C_ElementValue_ID = para[i].getParameterAsInt();
			else if (name.equals("C_ElementValueTo_ID"))
				T_C_ElementValue_ID = para[i].getParameterAsInt();
			else
				log.log(Level.SEVERE, "Unknown Parameter: " + name);
		}
	}	//	prepare
	
	/**
	 * 	Process
	 *	@return message
	 *	@throws Exception
	 */
	int counter=0;
	protected String doIt() throws Exception
	{
		String sqla="select count(*) from GL_Distribution where isactive='Y' and org_id="+p_AD_Org_ID+" and account_id="+F_C_ElementValue_ID+""
				+ " and ad_client_id="+Env.getAD_Client_ID(getCtx())+"";
		int multipleRecord = DB.getSQLValue(get_TrxName(), sqla);
		if(multipleRecord>1)
			return "More than one record found";
		
		String sqlb="select count(*) from GL_Distribution where isactive='Y' and org_id="+p_AD_Org_ID+" and account_id="+T_C_ElementValue_ID+""
				+ " and ad_client_id="+Env.getAD_Client_ID(getCtx())+"";
		int RecordExist = DB.getSQLValue(get_TrxName(), sqlb);
		if(RecordExist>0)
			return "Desired record already exist";
		
		String sql="select * from GL_Distribution where isactive='Y' and org_id="+p_AD_Org_ID+" and account_id="+F_C_ElementValue_ID+""
				+ " and ad_client_id="+Env.getAD_Client_ID(getCtx())+"";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try
		{
			pstmt = DB.prepareStatement (sql, get_TrxName());
			rs = pstmt.executeQuery ();
			if (rs.next ())
			{
				int GL_Distribution_ID= rs.getInt(1);
			//	int AD_Client_ID= rs.getInt(2);
				int AD_Org_ID= rs.getInt(3);
				String name= rs.getString(9);
				String description= rs.getString(10);
				String postingType= rs.getString(12);
				int C_Doctype_ID= rs.getInt(13);
				int c_acctSchema_id= rs.getInt(14);
				String anyOrg = rs.getString(15);
				int org_id= rs.getInt(16);
				String anyAcct= rs.getString(17);
			//	int account_id= rs.getInt(18);
				String anyProduct= rs.getString(19);
				int M_Product_ID= rs.getInt(20);
				String anyBP= rs.getString(21);
				int bp_id= rs.getInt(22);
				String anyProject= rs.getString(23);
				int project_id= rs.getInt(24);
				String anyActivity= rs.getString(27);
				int activity_id= rs.getInt(28);
				String anysalesRegion= rs.getString(29);
				int salesRegion_id= rs.getInt(30);
			//	boolean anyOrgtrx= rs.getBoolean(31);
			//	int OrgTrx_id= rs.getInt(32);
				BigDecimal percenttot= rs.getBigDecimal(41);
				String isvalid= rs.getString(42);
				
			X_GL_Distribution gd = new 	X_GL_Distribution(getCtx(), 0, get_TrxName());
			
			String sqlorg="Select name from ad_org where ad_org_id="+org_id+"";
			String orgName = DB.getSQLValueString(get_TrxName(), sqlorg);
			
			String sqle="Select value||'|'||name from c_elementvalue where c_elementvalue_id="+T_C_ElementValue_ID+"";
			String eleName = DB.getSQLValueString(get_TrxName(), sqle);
			
			String Name=orgName.concat("|").concat(eleName);
			
				gd.setAD_Org_ID(AD_Org_ID);
				gd.setName(Name);
				gd.setDescription(Name);
				gd.setPostingType(postingType);
				if(C_Doctype_ID>0) 
					gd.setC_DocType_ID(C_Doctype_ID);
				gd.setC_AcctSchema_ID(c_acctSchema_id);
				if(anyOrg.equals("Y"))
					gd.setAnyOrg(true);
				else 
					gd.setAnyOrg(false);
				if(org_id>0)
					gd.setOrg_ID(org_id);
				if(anyAcct.equals("Y"))
					gd.setAnyAcct(true);
				else
					gd.setAnyAcct(false);
				gd.setAccount_ID(T_C_ElementValue_ID);
				if(anyProduct.equals("Y"))
					gd.setAnyProduct(true);
				else
					gd.setAnyProduct(false);
				if(M_Product_ID>0)
					gd.setM_Product_ID(M_Product_ID);
				if(anyBP.equals("Y"))
					gd.setAnyBPartner(true);
				if(bp_id>0)
					gd.setC_BPartner_ID(bp_id);
				if(anyProject.equals("Y"))
					gd.setAnyProject(true);	
				if(project_id>0)
					gd.setC_Project_ID(project_id);
				if(anyActivity.equals("Y"))
					gd.setAnyActivity(true);
				else
					gd.setAnyActivity(false);
				if(activity_id>0)
					gd.setC_Activity_ID(activity_id);
				if(anysalesRegion.equals("Y"))
					gd.setAnySalesRegion(true);
				else
					gd.setAnySalesRegion(false);
				if(salesRegion_id>0)
					gd.setC_SalesRegion_ID(salesRegion_id);
				
				gd.setPercentTotal(percenttot);
				if(isvalid.equals("Y"))
					gd.setIsValid(true);
				else
					gd.setIsValid(false);
				gd.save();
				int distrib_id=gd.getGL_Distribution_ID();
				
		String sql1="select * from GL_DistributionLine where isactive='Y' and GL_Distribution_ID="+GL_Distribution_ID+" order by line";
			pstmt = DB.prepareStatement (sql1, get_TrxName());
			rs = pstmt.executeQuery ();
			while (rs.next ())
			{
				int line_Org_ID = rs.getInt(3);
				int line = rs.getInt(10);
				BigDecimal percent = rs.getBigDecimal(11);
				String desc = rs.getString(12);
				String overrideOrg = rs.getString(13);
				int orgID = rs.getInt(14);
				String overrideAcct = rs.getString(15);
				int acctID = rs.getInt(16);
				String overrideProduct = rs.getString(17);
				int productID = rs.getInt(18);
				String overrideBP = rs.getString(19);
				int BPID = rs.getInt(20);
				String overrideProject = rs.getString(21);
				int projectID = rs.getInt(22);
				String overrideActivity = rs.getString(25);
				int activityID = rs.getInt(26);
				String overrideSaleReg = rs.getString(27);
				int salesRegID = rs.getInt(28);
				
				X_GL_DistributionLine gdl = new X_GL_DistributionLine(getCtx(), 0, get_TrxName());
					
					gdl.setAD_Org_ID(line_Org_ID);
					gdl.setGL_Distribution_ID(distrib_id);
					gdl.setLine(line);
					gdl.setPercent(percent);
					gdl.setDescription(desc);
					if(overrideOrg.equals("Y"))
						gdl.setOverwriteOrg(true);
					else
						gdl.setOverwriteOrg(false);
					gdl.setOrg_ID(orgID);
					if(overrideAcct.equals("Y"))
						gdl.setOverwriteAcct(true);
					else
						gdl.setOverwriteAcct(false);
					gdl.setAccount_ID(acctID);
					if(overrideProduct.equals("Y"))
						gdl.setOverwriteProduct(true);
					else
						gdl.setOverwriteProduct(false);
					gdl.setM_Product_ID(productID);
					if(overrideBP.equals("Y"))
						gdl.setOverwriteBPartner(true);
					else
						gdl.setOverwriteBPartner(false);
					gdl.setC_BPartner_ID(BPID);
					if(overrideProject.equals("Y"))	
						gdl.setOverwriteProject(true);
					else
						gdl.setOverwriteProject(false);
					gdl.setC_Project_ID(projectID);
					if(overrideActivity.equals("Y"))
						gdl.setOverwriteActivity(true);
					else
						gdl.setOverwriteActivity(false);
					gdl.setC_Activity_ID(activityID);
					if(overrideSaleReg.equals("Y"))
						gdl.setOverwriteSalesRegion(true);
					else
						gdl.setOverwriteSalesRegion(false);
					gdl.setC_SalesRegion_ID(salesRegID);
					gdl.save();	
					counter++;
			}
					
		}
 		}
		catch (Exception e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally
		{
			DB.close(rs, pstmt);
			rs = null; pstmt = null;
		}
	return counter+" Lines Inserted";	
	}	//	doIt



}	//	AllocationReset
