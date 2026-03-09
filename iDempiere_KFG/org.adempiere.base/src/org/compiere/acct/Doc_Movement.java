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
package org.compiere.acct;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.exceptions.DBException;
import org.compiere.model.MAccount;
import org.compiere.model.MAcctSchema;
import org.compiere.model.MCostDetail;
import org.compiere.model.MCostVariance;
import org.compiere.model.MMovement;
import org.compiere.model.MMovementLine;
import org.compiere.model.MMovementLineMA;
import org.compiere.model.MProduct;
import org.compiere.model.ProductCost;
import org.compiere.util.DB;
import org.compiere.util.Env;

/**
 *  Post {@link MMovement} Documents. DOCTYPE_MatMovement.
 *  <pre>
 *  Table:              M_Movement (323)
 *  Document Types:     MMM
 *  </pre>
 *  @author Jorg Janke
 *  @author Armen Rizal, Goodwill Consulting
 * 			<li>BF [ 1745154 ] Cost in Reversing Material Related Docs
 *  @version  $Id: Doc_Movement.java,v 1.3 2006/07/30 00:53:33 jjanke Exp $
 *  
 *  //##################### Start: T20 ##################
 *  
 *  	From and toLocator Checking added by shyamal on 06-07-15
 *  
	//##################### End: T20 ####################
 */

//=================Start Ayesha @26/07/2020 for std cost
/****************DM-0001****************************
*  Change Movement Documents for Kazi food Standard Costing
*  @Date 15 Jun 2017
*  Rifat
*  Reason: Calculate all variance during Inventory Move and move all variance  
*  Request From KFI consultant
*/

//=================End Ayesha @26/07/2020 for std cost

public class Doc_Movement extends Doc
{
	private int				m_Reversal_ID = 0;
	@SuppressWarnings("unused")
	private String			m_DocStatus = "";

	/**
	 *  Constructor
	 * 	@param as accounting schema
	 * 	@param rs record
	 * 	@param trxName trx
	 */
	public Doc_Movement (MAcctSchema as, ResultSet rs, String trxName)
	{
		super (as, MMovement.class, rs, DOCTYPE_MatMovement, trxName);
	}   //  Doc_Movement

	/**
	 *  Load Document Details
	 *  @return error message or null
	 */
	@Override
	protected String loadDocumentDetails()
	{
		setC_Currency_ID(NO_CURRENCY);
		MMovement move = (MMovement)getPO();
		setDateDoc (move.getMovementDate());
		setDateAcct(move.getMovementDate());
		m_Reversal_ID = move.getReversal_ID();//store original (voided/reversed) document
		m_DocStatus = move.getDocStatus();
		//	Contained Objects
		p_lines = loadLines(move);
		if (log.isLoggable(Level.FINE)) log.fine("Lines=" + p_lines.length);
		return null;
	}   //  loadDocumentDetails

	/**
	 *	Load inventory movement lines
	 *	@param move move
	 *  @return document lines (DocLine_Material)
	 */
	private DocLine[] loadLines(MMovement move)
	{
		ArrayList<DocLine> list = new ArrayList<DocLine>();
		MMovementLine[] lines = move.getLines(false);
		for (int i = 0; i < lines.length; i++)
		{
			MMovementLine line = lines[i];
			DocLine docLine = new DocLine (line, this);
			docLine.setQty(line.getMovementQty(), false);
			docLine.setReversalLine_ID(line.getReversalLine_ID());
			if (log.isLoggable(Level.FINE)) log.fine(docLine.toString());
			list.add (docLine);
		}

		//	Return Array
		DocLine[] dls = new DocLine[list.size()];
		list.toArray(dls);
		return dls;
	}	//	loadLines

	/**
	 *  Get Balance
	 *  @return balance (ZERO) - always balanced
	 */
	@Override
	public BigDecimal getBalance()
	{
		BigDecimal retValue = Env.ZERO;
		return retValue;
	}   //  getBalance

	/**
	 *  Create Facts (the accounting logic) for
	 *  MMM.
	 *  <pre>
	 *  Movement
	 *      Inventory       DR      CR
	 *      InventoryTo     DR      CR
	 *  </pre>
	 *  @param as account schema
	 *  @return Fact
	 */	
	@Override
	public ArrayList<Fact> createFacts (MAcctSchema as)
	{
		//  create Fact Header
		Fact fact = new Fact(this, as, Fact.POST_Actual);
		setC_Currency_ID(as.getC_Currency_ID());

		//  Line pointers
		FactLine dr = null;
		FactLine cr = null;

		for (int i = 0; i < p_lines.length; i++)
		{
			DocLine line = p_lines[i];
			BigDecimal costs = null;
			
			if (!isReversal(line))
			{
				MProduct product = (MProduct) line.getProduct();
				String costingLevel = product.getCostingLevel(as);
				if (MAcctSchema.COSTINGLEVEL_BatchLot.equals(costingLevel) )
				{
					if (line.getM_AttributeSetInstance_ID() == 0 ) 
					{
						MMovementLine mLine = (MMovementLine) line.getPO();
						MMovementLineMA mas[] = MMovementLineMA.get(getCtx(), mLine.get_ID(), getTrxName());
						if (mas != null && mas.length > 0 )
						{
							costs  = BigDecimal.ZERO;
							for (int j = 0; j < mas.length; j++)
							{
								MMovementLineMA ma = mas[j];
								BigDecimal QtyMA = ma.getMovementQty();
								if (QtyMA.signum() != line.getQty().signum())
									QtyMA = QtyMA.negate();
								ProductCost pc = line.getProductCost();
								pc.setQty(QtyMA);
								pc.setM_M_AttributeSetInstance_ID(ma.getM_AttributeSetInstance_ID());
								BigDecimal maCosts = line.getProductCosts(as, line.getAD_Org_ID(), true, "M_MovementLine_ID=? AND IsSOTrx='N'");
							
								costs = costs.add(maCosts);
							}						
						}
					} 
					else 
					{
						costs = line.getProductCosts(as, line.getAD_Org_ID(), true, "M_MovementLine_ID=? AND IsSOTrx='N'");
					}
				}
				else
				{
					// MZ Goodwill
					// if Inventory Move CostDetail exist then get Cost from Cost Detail
					costs = line.getProductCosts(as, line.getAD_Org_ID(), true, "M_MovementLine_ID=? AND IsSOTrx='N'");
					// end MZ
				}
			}
			else
			{
				costs = BigDecimal.ZERO;
			}

			//  ** Inventory       DR      CR
			dr = fact.createLine(line,
				line.getAccount(ProductCost.ACCTTYPE_P_Asset, as),
				as.getC_Currency_ID(), costs.negate());		//	from (-) CR
			if (dr == null)
				continue;
			dr.setM_Locator_ID(line.getM_Locator_ID());
			dr.setQty(line.getQty().negate());	//	outgoing
			if (isReversal(line))
			{
				
				//	Set AmtAcctDr from Original Movement
				
				/**
				 * From and toLocator Checking added by shyamal on 06-07-15
				 */
				if(line.getM_Locator_ID()==line.getM_LocatorTo_ID()){
					if (!dr.updateReverseLine (MMovement.Table_ID, 
							m_Reversal_ID, line.getReversalLine_ID(),Env.ONE,line.getQty().negate(),"C"))
					{
						p_Error = "Original Inventory Move not posted yet";
						return null;
					}
				}
				else{
					if (!dr.updateReverseLine (MMovement.Table_ID,
							m_Reversal_ID, line.getReversalLine_ID(),Env.ONE))
					{
						p_Error = "Original Inventory Move not posted yet";
						return null;
					}
				}

				//##################### End: T20 ####################
			}

			//  ** InventoryTo     DR      CR
			cr = fact.createLine(line,
				line.getAccount(ProductCost.ACCTTYPE_P_Asset, as),
				as.getC_Currency_ID(), costs);			//	to (+) DR
			if (cr == null)
				continue;
			cr.setM_Locator_ID(line.getM_LocatorTo_ID());
			cr.setQty(line.getQty());
			if (isReversal(line))
			{
				//	Set AmtAcctCr from Original Movement
				/**
				 * From and toLocator Checking added by shyamal on 06-07-15
				 */
				if(line.getM_Locator_ID()==line.getM_LocatorTo_ID()){
					if (!cr.updateReverseLine (MMovement.Table_ID, 
							m_Reversal_ID, line.getReversalLine_ID(),Env.ONE,line.getQty(),"C"))
					{
						p_Error = "Original Inventory Move not posted yet";
						return null;
					}
				}
				else{
					if (!cr.updateReverseLine (MMovement.Table_ID,
							m_Reversal_ID, line.getReversalLine_ID(),Env.ONE, dr))
					{
						p_Error = "Original Inventory Move not posted yet";
						return null;
					}
				}
				//##################### End: T20 ####################
				costs = cr.getAcctBalance(); //get original cost
			}

			//	Only for between-org movements
			if (dr.getAD_Org_ID() != cr.getAD_Org_ID())
			{
				String costingLevel = line.getProduct().getCostingLevel(as);
				if (!MAcctSchema.COSTINGLEVEL_Organization.equals(costingLevel))
					continue;
				//
				String description = line.getDescription();
				if (description == null)
					description = "";
				
				//	Cost Detail From
				int Ref_CostDetail_ID = 0;
				if (line.getReversalLine_ID() > 0 && line.get_ID() > line.getReversalLine_ID())
				{
					MCostDetail cd = MCostDetail.getMovement(as, line.getM_Product_ID(), line.getM_AttributeSetInstance_ID(),
							line.getReversalLine_ID(), 0, true, getTrxName());
					if (cd != null)
						Ref_CostDetail_ID = cd.getM_CostDetail_ID();
				}
				if (!MCostDetail.createMovement(as, dr.getAD_Org_ID(), 	//	locator org
					line.getM_Product_ID(), line.getM_AttributeSetInstance_ID(),
					line.get_ID(), 0,
					costs.negate(), line.getQty().negate(), true,
					description + "(|->)", line.getDateAcct(), Ref_CostDetail_ID, getTrxName()))
				{
					p_Error = "Failed to create cost detail record";
					return null;
				}
				
				//	Cost Detail To
				Ref_CostDetail_ID = 0;
				if (line.getReversalLine_ID() > 0 && line.get_ID() > line.getReversalLine_ID())
				{
					MCostDetail cd = MCostDetail.getMovement(as, line.getM_Product_ID(), line.getM_AttributeSetInstance_ID(),
							line.getReversalLine_ID(), 0, false, getTrxName());
					if (cd != null)
						Ref_CostDetail_ID = cd.getM_CostDetail_ID();
				}
				if (!MCostDetail.createMovement(as, cr.getAD_Org_ID(),	//	locator org
					line.getM_Product_ID(), line.getM_AttributeSetInstance_ID(),
					line.get_ID(), 0,
					costs, line.getQty(), false,
					description + "(|<-)", line.getDateAcct(), Ref_CostDetail_ID, getTrxName()))
				{
					p_Error = "Failed to create cost detail record";
					return null;
				}
			}
			
			//=================Start Ayesha @26/07/2020 for std cost
			/*********Add*******DM-0001************Add****************/
			if (MAcctSchema.COSTINGMETHOD_StandardCosting.equals(as.getCostingMethod()))
			{
				MCostVariance mCostVariance=new MCostVariance (Env.getCtx(), 0, getTrxName());	
				ArrayList VarianceData=mCostVariance.findVarianceDetails(line.getAD_Org_ID(), line.getM_Product_ID(),line.getM_AttributeSetInstance_ID(),
						line.get_ID(),"M_MovementLine_ID", getTrxName());
				for (int ii = 0; ii < VarianceData.size(); ii++){
					Vector vLine=(Vector)VarianceData.get(ii);
					int T_costVariance_ID  = ((Integer)vLine.get(0)).intValue();
					if(T_costVariance_ID<1){
						continue;
					}
					int M_CostElement_ID  = ((Integer)vLine.get(1)).intValue();
					BigDecimal currentqty=(BigDecimal)vLine.get(2);
					BigDecimal currentcostprice=(BigDecimal)vLine.get(3);
					int C_ValidCombination_ID=getC_ValidCombinationVariance_acct(M_CostElement_ID, as, getTrxName());
					if(C_ValidCombination_ID>0){
						BigDecimal postAmt=Env.ZERO;
						MAccount acct = MAccount.get (as.getCtx(), C_ValidCombination_ID);
						FactLine drr =null;
						FactLine crr =null;
						postAmt=currentcostprice.multiply(line.getQty());
						if(postAmt.signum()>0)
							drr = fact.createLine(line, acct,as.getC_Currency_ID(), postAmt, null);
						else{
							drr = fact.createLine(line, acct,as.getC_Currency_ID(),  null,postAmt.abs());
						}
							//
							if (drr == null)
							{
								p_Error = "DR not created: " + line;
								log.log(Level.WARNING, p_Error);
								return null;
							}
							drr.setM_Product_ID(line.getM_Product_ID());
							drr.setM_Locator_ID(line.getM_LocatorTo_ID());
							drr.setLocationFromBPartner(getC_BPartner_Location_ID(), true);   // from Loc
							//drr.setLocationFromLocator(line.getM_Locator_ID(), false);   // to Loc
							drr.setQty(line.getQty());
							if(postAmt.signum()>0)
								crr = fact.createLine(line,acct,as.getC_Currency_ID(), null, postAmt);
							else 
								crr = fact.createLine(line,acct,as.getC_Currency_ID(), postAmt.abs(), null);
							//
							if (crr == null)
							{
								p_Error = "CR not created: " + line;
								log.log(Level.WARNING, p_Error);
								return null;
							}
							crr.setM_Product_ID(line.getM_Product_ID());
							crr.setM_Locator_ID(line.getM_Locator_ID());
							crr.setLocationFromBPartner(getC_BPartner_Location_ID(), true);   //  from Loc
							//crr.setLocationFromLocator(line.getM_Locator_ID(), false);   //  to Loc
							crr.setQty(line.getQty());
					}
					else{
						p_Error = "CostVariance_acct Not Found For M_CostElement_ID "+M_CostElement_ID+" CR not created: " + line;
						log.log(Level.WARNING, p_Error);
						return null;
					}
				}
			}
			
			/**********End******DM-0001*************End***************/
			
			//=================End Ayesha @26/07/2020 for std cost
		}

		//
		ArrayList<Fact> facts = new ArrayList<Fact>();
		facts.add(fact);
		return facts;
	}   //  createFact
	
	/**
	 * @param line
	 * @return true if line is for reversal
	 */
	private boolean isReversal(DocLine line) {
		return m_Reversal_ID !=0 && line.getReversalLine_ID() != 0;
	}

	//
	
	
	//=================Start Ayesha @26/07/2020 for std cost
	
	
	/*********Add*******DM-0001************Add****************/

	public static int getC_ValidCombinationVariance_acct (int costElementData_ID,MAcctSchema as, String trxName )
	{
		int costclearing_acct=0;
		String sql = " SELECT CostVariance_acct FROM  M_CostElement_Acct "+
				" WHERE  m_costelementvariance_id=? AND C_AcctSchema_ID=? AND AD_Client_ID=? and isActive='Y'";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try
		{
			pstmt = DB.prepareStatement (sql, trxName);
			pstmt.setInt (1, costElementData_ID);
			pstmt.setInt (2, as.getC_AcctSchema_ID());
			pstmt.setInt (3, as.getAD_Client_ID());
			rs = pstmt.executeQuery ();
			while (rs.next ())
			{
				costclearing_acct=rs.getInt(1);
			}
		}
		catch (SQLException e)
		{
			throw new DBException(e, sql);
		}
		finally
		{
			DB.close(rs, pstmt);
			rs = null; pstmt = null;
		}

		
		return costclearing_acct;
	}
	
	/**********End******DM-0001*************End***************/
	//=================End Ayesha @26/07/2020 for std cost
}   //  Doc_Movement
