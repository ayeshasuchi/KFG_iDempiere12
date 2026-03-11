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
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.logging.Level;

import org.compiere.model.MAcctSchema;
import org.compiere.model.MDocType;
import org.compiere.model.MInOut;
import org.compiere.model.MInOutLine;
import org.compiere.model.MInventoryLine;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MProject;
import org.compiere.model.MProjectIssue;
import org.compiere.model.MProjectLine;
import org.compiere.model.MStorageOnHand;
import org.compiere.model.MTimeExpense;
import org.compiere.model.MTimeExpenseLine;
import org.compiere.model.X_T_Gas_Cylinder;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.compiere.util.Env;

/**
 *  Issue to Project.
 *
 *	@author Jorg Janke
 *	@version $Id: ProjectIssue.java,v 1.2 2006/07/30 00:51:02 jjanke Exp $
 */
public class ProjectIssue extends SvrProcess
{
	private int 		m_AD_Org_ID = 0;
	private int 		m_C_ParentProject_ID = 0;
	/**	Project - Mandatory Parameter		*/
	private int 		m_C_Project_ID = 0;
	/**	Receipt - Option 1					*/
	private int 		m_M_InOut_ID = 0;
	/**	Expenses - Option 2					*/
	private int 		m_S_TimeExpense_ID = 0;
	/** Locator - Option 3,4				*/
	private int			m_M_Locator_ID = 0;
	/** Project Line - Option 3				*/
	private int 		m_C_ProjectLine_ID = 0;
	/** Product - Option 4					*/
	private int 		m_M_Product_ID = 0;
	
	
	/** Attribute - Option 4				*/
	@SuppressWarnings("unused")
	private int 		m_M_AttributeSetInstance_ID = 0;
	/** Qty - Option 4						*/
	private BigDecimal	m_MovementQty = null;
	/** Date - Option						*/
	private Timestamp	m_MovementDate = null;
	/** Description - Option				*/
	private String		m_Description = null;

	/**	The Project to be received			*/
	private MProject		m_project = null;
	/**	The Project to be received			*/
	private MProjectIssue[]	m_projectIssues = null;
	/*
	 * Rifat added for new 2 parameter 251113
	 */
	private int 		C_ProjectPhase_ID = 0;
	
	private int 		C_ProjectTask_ID = 0;
	//end Rifat


	/**
	 *  Prepare - e.g., get Parameters.
	 */
	protected void prepare()
	{
		ProcessInfoParameter[] para = getParameter();
		for (int i = 0; i < para.length; i++)
		{
			String name = para[i].getParameterName();
			if (para[i].getParameter() == null)
				;
			else if (name.equals("AD_Org_ID"))
				m_AD_Org_ID = ((BigDecimal)para[i].getParameter()).intValue();
			else if (name.equals("T_ParentProject_ID"))
				m_C_ParentProject_ID = ((BigDecimal)para[i].getParameter()).intValue();
			else if (name.equals("C_Project_ID"))
				m_C_Project_ID = ((BigDecimal)para[i].getParameter()).intValue();
			else if (name.equals("C_ProjectPhase_ID"))
				C_ProjectPhase_ID = ((BigDecimal)para[i].getParameter()).intValue();
			else if (name.equals("C_ProjectTask_ID"))
				C_ProjectTask_ID = ((BigDecimal)para[i].getParameter()).intValue();
			else if (name.equals("M_InOut_ID"))
				m_M_InOut_ID = ((BigDecimal)para[i].getParameter()).intValue();
			else if (name.equals("S_TimeExpense_ID"))
				m_S_TimeExpense_ID = ((BigDecimal)para[i].getParameter()).intValue();
			else if (name.equals("M_Locator_ID"))
				m_M_Locator_ID = ((BigDecimal)para[i].getParameter()).intValue();
			else if (name.equals("C_ProjectLine_ID"))
				m_C_ProjectLine_ID = ((BigDecimal)para[i].getParameter()).intValue();
			///else if (name.equals("M_Product_ID"))
			///	m_M_Product_ID = ((BigDecimal)para[i].getParameter()).intValue();
			else if (name.equals("M_AttributeSetInstance_ID"))
				m_M_AttributeSetInstance_ID = ((BigDecimal)para[i].getParameter()).intValue();
			else if (name.equals("MovementQty"))
				m_MovementQty = (BigDecimal)para[i].getParameter();
			else if (name.equals("MovementDate"))
				m_MovementDate = (Timestamp)para[i].getParameter();
			else if (name.equals("Description"))
				m_Description = (String)para[i].getParameter();
			else
				log.log(Level.SEVERE, "Unknown Parameter: " + name);
		  }
	}	//	prepare

	/**
	 *  Perform process.
	 *  @return Message (clear text)
	 *  @throws Exception if not successful
	 */
	protected String doIt() throws Exception
	{
		//	Check Parameter
		
		if (m_C_Project_ID == 0) 		//Added by Shusmita on 10-09-2014
			throw new IllegalArgumentException("Project missing"); 		//Added by Shusmita on 10-09-2014
		
		m_project = new MProject (getCtx(), m_C_Project_ID, get_TrxName());
		
		MPeriod.testPeriodOpen(getCtx(), m_MovementDate, MDocType.DOCBASETYPE_ProjectIssue, m_project.getAD_Org_ID());

		//=======================Ayesha 20/06/2020
		if(m_project.isProcessed())
		{
			return "Project is Close";
		}
		//=======================Ayesha 20/06/2020
		/*if (!(MProject.PROJECTCATEGORY_WorkOrderJob.equals(m_project.getProjectCategory())
		|| MProject.PROJECTCATEGORY_AssetProject.equals(m_project.getProjectCategory())))*/ //2022-06-29 stop by shanzida
		if (!(MProject.PROJECTCATEGORY_WorkOrderJob.equals(m_project.getProjectCategory())
			|| MProject.PROJECTCATEGORY_AssetProject.equals(m_project.getProjectCategory())
			|| MProject.PROJECTCATEGORY_ServiceChargeProject.equals(m_project.getProjectCategory()))) //PROJECTCATEGORY_ServiceChargeProject added by shanzida 2022-06-29
			throw new IllegalArgumentException("Project not Work Order or Asset =" + m_project.getProjectCategory());
		log.info(m_project.toString());
		//
		if (m_M_InOut_ID != 0)
			return issueReceipt();
		if (m_S_TimeExpense_ID != 0)
			return issueExpense();
		if (m_M_Locator_ID == 0)
			throw new IllegalArgumentException("Locator missing");
		
		//=========Added by Shusmita on 10-09-2014============
				if (C_ProjectPhase_ID == 0)
					throw new IllegalArgumentException("Project Phase missing");
				if (C_ProjectTask_ID == 0)
					throw new IllegalArgumentException("Project Task missing");
				if (m_C_ProjectLine_ID == 0)
					throw new IllegalArgumentException("Project Line missing");
				///if (m_M_Product_ID == 0)
				///	throw new IllegalArgumentException("Product missing");
				//====End=======

		//shyamal on 05-02-2018
		
    	String sqlProduct="select m_product_id from c_projectline where c_projectline_id="+m_C_ProjectLine_ID+"";		
    	m_M_Product_ID = DB.getSQLValue(get_TrxName(), sqlProduct);
    	    	
    	//============by ayesha for std product @22 jul 22    	
    	if(m_MovementQty == null || m_MovementQty.compareTo(Env.ZERO)  <= 0) { 
    		throw new IllegalArgumentException("Movement Qty should be greater than Zero");
    	}
    	
    	
    	Boolean isStdProduct = false;
    	MAcctSchema[] acctschemas = MAcctSchema.getClientAcctSchema(getCtx(), getAD_Client_ID());
		MAcctSchema as = acctschemas[0];
		MProduct product = null ;
		if(m_M_Product_ID > 0) {
			
			product = new MProduct(Env.getCtx(),m_M_Product_ID, get_TrxName());
			/**
			 * Rifat Added 11 June 2023
			 * Mail: Unexpected actual rate appeared in parent project report
			 * Stop std costing product to issue in Project
			//rifat blocked
			if (MAcctSchema.COSTINGMETHOD_StandardCosting.equals(product.getCostingMethod(as)) ) {
				throw new IllegalArgumentException ("No standard cost product can be issued to project, "
						+ " create new product and name will be 'construction-(product)'.");
			}
			*/
			//rifat end
			if (product != null && product.get_ID() > 1) {
				String costingMethod = product.getCostingMethod(as);
				if (costingMethod == null) {
					throw new IllegalArgumentException ("No Costing Method For Product: " + product.getValue() + "-" + product.getName());
		    		//return "";
				}
				if (MAcctSchema.COSTINGMETHOD_StandardCosting.equals(costingMethod)) {
					isStdProduct = true;
					int M_AttributeSet_ID = product.getM_AttributeSet_ID();
					if (M_AttributeSet_ID < 1) {
						throw new IllegalArgumentException ("M_AttributeSet_ID setup Not Found For Product: " + product.getValue() + "-"
								+ product.getName() + " <br> Please contact with IT dept.");
						//return "";
					}
					if(m_M_AttributeSetInstance_ID<1){
						addLog ("Select Attribute Set Instance For Product: "+product.getValue()+"-"+product.getName());
						return "";
					}
				}
			}
		}
		//end
    	
    	//=======================Ayesha 20/06/2020
    	//String sqlProductAvail="select sum(qtyonhand) as qtyonhand from m_storageonhand where M_Locator_ID="+m_M_Locator_ID+" and M_Product_ID="+m_M_Product_ID+"";
    	String sqlProductAvail="select coalesce(sum(qtyonhand),0) as qtyonhand from m_storageonhand where M_Locator_ID="+m_M_Locator_ID+" and M_Product_ID="+m_M_Product_ID+"";
    	//=======================Ayesha 20/06/2020
    	if(isStdProduct && m_M_Product_ID > 0 ) {
    		if(product.getM_AttributeSet_ID() > 0) {
    			sqlProductAvail=sqlProductAvail+" and m_attributesetinstance_ID > 0 ";
    		}
    	}
    	
    	BigDecimal availableQty=DB.getSQLValueBD(get_TrxName(), sqlProductAvail);
    	if(availableQty==null) availableQty=Env.ZERO;
    	if(availableQty.compareTo(Env.ZERO)==1){
    		if(m_MovementQty.compareTo(availableQty)==1)
    		{
    			String msg="<font color=red> Entered Qty: "+m_MovementQty+" is more than Available Inventory Qty: "+availableQty+"</font>";
    			return msg;
    		}
    	}
    	else 
    	{
    		addLog ("<font color=red>Inventory not Available</font>");
    		return "";
    	}
    	//end shyamal
    	
    	
    	//============by ayesha for std product @22 jul 22
		if(!isStdProduct) {
			//end
			
    	//// shyamal 21-12-2021:when issue qty is > mcost qty
   		String sqlmcostCurrentQty="select coalesce(sum(currentqty),0) from m_cost where m_costelement_id=1000001 and m_product_id="+m_M_Product_ID+" and ad_org_id="+m_project.getAD_Org_ID()+"";
   		BigDecimal mcostCurrentQty=DB.getSQLValueBD(get_TrxName(), sqlmcostCurrentQty);
   		if(mcostCurrentQty==null) mcostCurrentQty=Env.ZERO;
   		
   		if(m_MovementQty.compareTo(mcostCurrentQty)==1)
   		{
   			return "<font color=red>Current cost qty will become -ve</font>";
   		}
   		////end shyamal
		}
		if (m_C_ProjectLine_ID != 0)
			return issueProjectLine();
		return issueInventory();
	}	//	doIt

	/**
	 *	Issue Receipt
	 *	@return Message (clear text)
	 */
	private String issueReceipt()
	{
		MInOut inOut = new MInOut (getCtx(), m_M_InOut_ID, null);
		if (inOut.isSOTrx() || !inOut.isProcessed()
			|| !(MInOut.DOCSTATUS_Completed.equals(inOut.getDocStatus()) || MInOut.DOCSTATUS_Closed.equals(inOut.getDocStatus())))
			throw new IllegalArgumentException ("Receipt not valid - " + inOut);
		log.info(inOut.toString());
		//	Set Project of Receipt
		if (inOut.getC_Project_ID() == 0)
		{
			inOut.setC_Project_ID(m_project.getC_Project_ID());
			inOut.save();
		}
		else if (inOut.getC_Project_ID() != m_project.getC_Project_ID())
			throw new IllegalArgumentException ("Receipt for other Project (" 
				+ inOut.getC_Project_ID() + ")");

		MInOutLine[] inOutLines = inOut.getLines(false);
		int counter = 0;
		for (int i = 0; i < inOutLines.length; i++)
		{
			//	Need to have a Product
			if (inOutLines[i].getM_Product_ID() == 0)
				continue;
			//	Need to have Quantity
			if (inOutLines[i].getMovementQty() == null || inOutLines[i].getMovementQty().signum() == 0)
				continue;
			//	not issued yet
			if (projectIssueHasReceipt(inOutLines[i].getM_InOutLine_ID()))
				continue;
			//	Create Issue
			MProjectIssue pi = new MProjectIssue (m_project);
			pi.setMandatory (inOutLines[i].getM_Locator_ID(), inOutLines[i].getM_Product_ID(), inOutLines[i].getMovementQty());
			if (m_MovementDate != null)		//	default today
				pi.setMovementDate(m_MovementDate);
			if (m_Description != null && m_Description.length() > 0)
				pi.setDescription(m_Description);
			else if (inOutLines[i].getDescription() != null)
				pi.setDescription(inOutLines[i].getDescription());
			else if (inOut.getDescription() != null)
				pi.setDescription(inOut.getDescription());
			pi.setM_InOutLine_ID(inOutLines[i].getM_InOutLine_ID());
			pi.process();

			//	Find/Create Project Line
			MProjectLine pl = null;
			MProjectLine[] pls = m_project.getLines();
			for (int ii = 0; ii < pls.length; ii++)
			{
				//	The Order we generated is the same as the Order of the receipt
				if (pls[ii].getC_OrderPO_ID() == inOut.getC_Order_ID()
					&& pls[ii].getM_Product_ID() == inOutLines[i].getM_Product_ID()
					&& pls[ii].getC_ProjectIssue_ID() == 0)		//	not issued
				{
					pl = pls[ii];
					break;
				}
			}
			if (pl == null)
				pl = new MProjectLine(m_project);
			pl.setMProjectIssue(pi);		//	setIssue
			pl.save();
			addLog(pi.getLine(), pi.getMovementDate(), pi.getMovementQty(), null);
			counter++;
		}	//	all InOutLines

		return "@Created@ " + counter;
	}	//	issueReceipt


	/**
	 *	Issue Expense Report
	 *	@return Message (clear text)
	 */
	private String issueExpense()
	{
		//	Get Expense Report
		MTimeExpense expense = new MTimeExpense (getCtx(), m_S_TimeExpense_ID, get_TrxName());
		if (!expense.isProcessed())
		  throw new IllegalArgumentException ("Time+Expense not processed - " + expense);

		//	for all expense lines
		MTimeExpenseLine[] expenseLines = expense.getLines(false);
		int counter = 0;
		for (int i = 0; i < expenseLines.length; i++)
		{
			//	Need to have a Product
			if (expenseLines[i].getM_Product_ID() == 0)
				continue;
			//	Need to have Quantity
			if (expenseLines[i].getQty() == null || expenseLines[i].getQty().signum() == 0)
				continue;
			//	Need to the same project
			if (expenseLines[i].getC_Project_ID() != m_project.getC_Project_ID())
				continue;
			//	not issued yet
			if (projectIssueHasExpense(expenseLines[i].getS_TimeExpenseLine_ID()))
				continue;

			//	Find Location
			int M_Locator_ID = 0;
		//	MProduct product = new MProduct (getCtx(), expenseLines[i].getM_Product_ID());
		//	if (product.isStocked())
				M_Locator_ID = MStorageOnHand.getM_Locator_ID(expense.getM_Warehouse_ID(), 
					expenseLines[i].getM_Product_ID(), 0, 	//	no ASI
					expenseLines[i].getQty(), null);
			if (M_Locator_ID == 0)	//	Service/Expense - get default (and fallback)
				M_Locator_ID = expense.getM_Locator_ID();

			//	Create Issue
			MProjectIssue pi = new MProjectIssue (m_project);
			pi.setMandatory (M_Locator_ID, expenseLines[i].getM_Product_ID(), expenseLines[i].getQty());
			if (m_MovementDate != null)		//	default today
				pi.setMovementDate(m_MovementDate);
			if (m_Description != null && m_Description.length() > 0)
				pi.setDescription(m_Description);
			else if (expenseLines[i].getDescription() != null)
				pi.setDescription(expenseLines[i].getDescription());
			pi.setS_TimeExpenseLine_ID(expenseLines[i].getS_TimeExpenseLine_ID());
			pi.process();
			//	Find/Create Project Line
			MProjectLine pl = new MProjectLine(m_project);
			pl.setMProjectIssue(pi);		//	setIssue
			pl.save();
			addLog(pi.getLine(), pi.getMovementDate(), pi.getMovementQty(), null);
			counter++;
		}	//	allExpenseLines
		
		return "@Created@ " + counter;
	}	//	issueExpense


	/**
	 *	Issue Project Line
	 *	@return Message (clear text)
	 */
	private String issueProjectLine()
	{
		MProjectLine pl = new MProjectLine(getCtx(), m_C_ProjectLine_ID, get_TrxName());
		if (pl.getM_Product_ID() == 0)
			throw new IllegalArgumentException("Projet Line has no Product");
		
		//============== blocked by Shusmita to issue material to a projectline more than once ===================
		/*if (pl.getC_ProjectIssue_ID() != 0)
			throw new IllegalArgumentException("Project Line already been issued");*/
		if (m_M_Locator_ID == 0)
			throw new IllegalArgumentException("No Locator");
		//	Set to Qty 1
		if (pl.getPlannedQty() == null || pl.getPlannedQty().signum() == 0)
			pl.setPlannedQty(Env.ONE);
		/** 
		 * Rifat Added for Empty Gas Cylinder Calculation
		 * Date 01 Jan 2024
		 * Mail: Empty Gas Cylinder Calculation -modify ToOrganization field
		 */
		MProduct product = MProduct.get(getCtx(), m_M_Product_ID);
		if(product.get_ID()>1) {
			//if(product.get_ID()==1034771 || product.get_ID()==1034770 || product.get_ID()==1017271
			//		||product.get_ID()==1042192||product.get_ID()==1047910)
			if(getGasCylinderProduct(product)) {
				X_T_Gas_Cylinder GasCylinder=new X_T_Gas_Cylinder(Env.getCtx(),0,get_TrxName());
		    	GasCylinder.setAD_Org_ID(m_project.getAD_Org_ID());
		    	GasCylinder.setM_Product_ID(product.get_ID());
			    GasCylinder.setDate1(m_MovementDate);
			    GasCylinder.setMovementType("Using");
			    GasCylinder.setQty(m_MovementQty);
			    GasCylinder.setNote(m_Description);
			    
				if(!GasCylinder.save()){
					throw new IllegalArgumentException( "@ERROR@ Gas_Cylinder : "+product.getValue()+"-"+product.getName()+" can not be saved.");
				}  
			}
		}//rifat end
		//
		MProjectIssue pi = new MProjectIssue (m_project);
		pi.setMandatory (m_M_Locator_ID, pl.getM_Product_ID(), pl.getPlannedQty());
		if (m_MovementDate != null)		//	default today
			pi.setMovementDate(m_MovementDate);
		if (m_MovementQty != null)		//	added on 21-01-14 by Shusmita
			pi.setMovementQty(m_MovementQty);
		if (m_Description != null && m_Description.length() > 0)
			pi.setDescription(m_Description);
		else if (pl.getDescription() != null)
			pi.setDescription(pl.getDescription());
		pi.set_ValueOfColumn("C_ProjectLine_ID",m_C_ProjectLine_ID); 		//Added by Shusmita 
		//pi.setC_ProjectLine_ID(m_C_ProjectLine_ID); 		//Added by Shusmita 
		pi.setM_AttributeSetInstance_ID(m_M_AttributeSetInstance_ID);//Rifat added For std cost
		//pi.process();
		//=====Added by Shanzida on 2022-06-20 to   rollback if issue not processed
		if(!pi.process())
		{
			return "<font color=red>@Error@ Project Issue Can Not Be Processed"+". <br>"+pi.getProcessMsg()+"</font>"; //getProcessMsg by ayesha
		}
		//===End by Shanzida

		//	Update Line
		pl.setMProjectIssue(pi);
		pl.save();
		addLog(pi.getLine(), pi.getMovementDate(), pi.getMovementQty(), null);
		return "@Created@ 1";
	}	//	issueProjectLine


	/**
	 *	Issue from Inventory
	 *	@return Message (clear text)
	 */
	private String issueInventory()
	{
		if (m_M_Locator_ID == 0)
			throw new IllegalArgumentException("No Locator");
		if (m_M_Product_ID == 0)
			throw new IllegalArgumentException("No Product");
		//	Set to Qty 1
		if (m_MovementQty == null || m_MovementQty.signum() == 0)
			m_MovementQty = Env.ONE;
		
		/** 
		 * Rifat Added for Empty Gas Cylinder Calculation
		 * Date 01 Jan 2024
		 * Mail: Empty Gas Cylinder Calculation -modify ToOrganization field
		 */
		MProduct product = MProduct.get(getCtx(), m_M_Product_ID);
		if(product.get_ID()>1) {
			//if(product.get_ID()==1034771 || product.get_ID()==1034770 || product.get_ID()==1017271
			//		||product.get_ID()==1042192||product.get_ID()==1047910)
			if(getGasCylinderProduct(product)) {
				X_T_Gas_Cylinder GasCylinder=new X_T_Gas_Cylinder(Env.getCtx(),0,get_TrxName());
		    	GasCylinder.setAD_Org_ID(m_project.getAD_Org_ID());
		    	GasCylinder.setM_Product_ID(product.get_ID());
			    GasCylinder.setDate1(m_MovementDate);
			    GasCylinder.setMovementType("Using");
			    GasCylinder.setQty(m_MovementQty);
			    GasCylinder.setNote(m_Description);
			    
				if(!GasCylinder.save()){
					throw new IllegalArgumentException( "@ERROR@ Gas_Cylinder : "+product.getValue()+"-"+product.getName()+" can not be saved.");
				}  
			}
		}//rifat end
	
		//
		MProjectIssue pi = new MProjectIssue (m_project);
		pi.setMandatory (m_M_Locator_ID, m_M_Product_ID, m_MovementQty);
		if (m_MovementDate != null)		//	default today
			pi.setMovementDate(m_MovementDate);
		if (m_Description != null && m_Description.length() > 0)
			pi.setDescription(m_Description);
		pi.process();

		//	Create Project Line
		MProjectLine pl = new MProjectLine(m_project);
		pl.setMProjectIssue(pi);
		/*
		 * Rifat added
		 */
		if(C_ProjectPhase_ID>0){
			pl.setC_ProjectPhase_ID(C_ProjectPhase_ID);
		}
		if(C_ProjectTask_ID>0){
			pl.setC_ProjectTask_ID(C_ProjectTask_ID);
		}//rifat end
		pl.save();
		addLog(pi.getLine(), pi.getMovementDate(), pi.getMovementQty(), null);
		return "@Created@ 1";
	}	//	issueInventory

	/**
	 * 	Check if Project Issue already has Expense
	 *	@param S_TimeExpenseLine_ID line
	 *	@return true if exists
	 */
	private boolean projectIssueHasExpense (int S_TimeExpenseLine_ID)
	{
		if (m_projectIssues == null)
			m_projectIssues = m_project.getIssues();
		for (int i = 0; i < m_projectIssues.length; i++)
		{
			if (m_projectIssues[i].getS_TimeExpenseLine_ID() == S_TimeExpenseLine_ID)
				return true;
		}
		return false;
	}	//	projectIssueHasExpense

	/**
	 * 	Check if Project Issue already has Receipt
	 *	@param M_InOutLine_ID line
	 *	@return true if exists
	 */
	private boolean projectIssueHasReceipt (int M_InOutLine_ID)
	{
		if (m_projectIssues == null)
			m_projectIssues = m_project.getIssues();
		for (int i = 0; i < m_projectIssues.length; i++)
		{
			if (m_projectIssues[i].getM_InOutLine_ID() == M_InOutLine_ID)
				return true;
		}
		return false;
	}	//	projectIssueHasReceipt
	
	private boolean getGasCylinderProduct(MProduct line) {
		StringBuffer sql = new StringBuffer("");
		sql = new StringBuffer("");
		int m_product_ID=0;
		sql.append(" select m_product_ID from m_product p"
				+ " where p.versionno ='Gas Cylinder' and isactive='Y' and m_product_ID="+line.get_ID());
				
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			rs = pstmt.executeQuery();
			if (rs.next()) {
				m_product_ID=rs.getInt(1);
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		if(m_product_ID>1) {
			return true;
		}
		return false;
	} // end Rifat

}	//	ProjectIssue
