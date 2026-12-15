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
package org.compiere.model;

import java.io.File;
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.exceptions.AdempiereException;
import org.adempiere.exceptions.BackDateTrxNotAllowedException;
import org.adempiere.exceptions.NegativeInventoryDisallowedException;
import org.adempiere.exceptions.PeriodClosedException;
import org.compiere.process.DocAction;
import org.compiere.process.DocumentEngine;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Msg;
import org.compiere.util.TimeUtil;
import org.compiere.util.Util;

/**
 *	Inventory Movement Model
 *	
 *  @author Jorg Janke
 *  @author victor.perez@e-evolution.com, e-Evolution http://www.e-evolution.com
 * 			<li>FR [ 1948157  ]  Is necessary the reference for document reverse
 *  		@see https://sourceforge.net/p/adempiere/feature-requests/412/
 * 			<li> FR [ 2520591 ] Support multiples calendar for Org 
 *			@see https://sourceforge.net/p/adempiere/feature-requests/631/
 *  @author Armen Rizal, Goodwill Consulting
 * 			<li>BF [ 1745154 ] Cost in Reversing Material Related Docs  
 *  @author Teo Sarca, www.arhipac.ro
 *  		<li>FR [ 2214883 ] Remove SQL code and Replace for Query
 *  @version $Id: MMovement.java,v 1.3 2006/07/30 00:51:03 jjanke Exp $
 *  //##################### Start: T20 ##################


 *   by sysnova
 *  
 *  shyamal
 *  At the time of complete to check available inventory  when user try to use with 2 separate window
 *  Muntasim
 *  isProductAvailable,ifNotPossiblemove,isAdminKFG methods are use to check inventory availability and role access
 * 
 * 	//##################### End: T20 ####################
 * 
 */

//=================End Ayesha @24/07/2020 for std cost
/****************SCC-0001****************************
*  Add Code for Standard costing Variance to Idempiere4.1
*  a) Add a record in T_CostVariancedetail table like as MCostdetail and during posting time pick data from 
*  T_CostVariancedetail table
*  b)update/insert amt and qty at T_CostVariance table
*  @ Date 26 June 2018
*  @ Rifat
*/

//=================End Ayesha @24s/07/2020 for std cost

public class MMovement extends X_M_Movement implements DocAction
{
	/**
	 * generated serial id
	 */
	private static final long serialVersionUID = 7719628612559214932L;

    /**
     * UUID based Constructor
     * @param ctx  Context
     * @param M_Movement_UU  UUID key
     * @param trxName Transaction
     */
    public MMovement(Properties ctx, String M_Movement_UU, String trxName) {
        super(ctx, M_Movement_UU, trxName);
		if (Util.isEmpty(M_Movement_UU))
			setInitialDefaults();
    }

	/**
	 * 	Standard Constructor
	 *	@param ctx context
	 *	@param M_Movement_ID id
	 *	@param trxName transaction
	 */
	public MMovement (Properties ctx, int M_Movement_ID, String trxName)
	{
		super (ctx, M_Movement_ID, trxName);
		if (M_Movement_ID == 0)
			setInitialDefaults();
	}	//	MMovement

	/**
	 * Set the initial defaults for a new record
	 */
	private void setInitialDefaults() {
		setDocAction (DOCACTION_Complete);	// CO
		setDocStatus (DOCSTATUS_Drafted);	// DR
		setIsApproved (false);
		setIsInTransit (false);
		setMovementDate (new Timestamp(System.currentTimeMillis()));	// @#Date@
		setPosted (false);
		super.setProcessed (false);
	}

	/**
	 * 	Load Constructor
	 *	@param ctx context
	 *	@param rs result set
	 *	@param trxName transaction
	 */
	public MMovement (Properties ctx, ResultSet rs, String trxName)
	{
		super(ctx, rs, trxName);
	}	//	MMovement

	/**	Lines						*/
	protected MMovementLine[]		m_lines = null;
	/** Confirmations				*/
	protected MMovementConfirm[]	m_confirms = null;
	/** Reversal Indicator			*/
	public static String	REVERSE_INDICATOR = "^";
	
	/**
	 * 	Get Lines
	 *	@param requery requery
	 *	@return array of lines
	 */
	public MMovementLine[] getLines (boolean requery)
	{
		if (m_lines != null && !requery) {
			set_TrxName(m_lines, get_TrxName());
			return m_lines;
		}
		//
		final String whereClause = "M_Movement_ID=?";
		List<MMovementLine> list = new Query(getCtx(), I_M_MovementLine.Table_Name, whereClause, get_TrxName())
		 										.setParameters(getM_Movement_ID())
		 										.setOrderBy(MMovementLine.COLUMNNAME_Line+","+MMovementLine.COLUMNNAME_M_MovementLine_ID)
		 										.list();
		m_lines = new MMovementLine[list.size ()];
		list.toArray (m_lines);
		return m_lines;
	}	//	getLines

	/**
	 * 	Get Confirmations
	 * 	@param requery requery
	 *	@return array of Confirmations
	 */
	public MMovementConfirm[] getConfirmations(boolean requery)
	{
		if (m_confirms != null && !requery)
			return m_confirms;

		List<MMovementConfirm> list = new Query(getCtx(), I_M_MovementConfirm.Table_Name, "M_Movement_ID=?", get_TrxName())
										.setParameters(get_ID())
										.list();
		m_confirms = list.toArray(new MMovementConfirm[list.size()]);
		return m_confirms;
	}	//	getConfirmations

	/**
	 * 	Add to Description
	 *	@param description text
	 */
	public void addDescription (String description)
	{
		String desc = getDescription();
		if (desc == null)
			setDescription(description);
		else
			setDescription(desc + " | " + description);
	}	//	addDescription
	
	/**
	 * 	Get Document Info
	 *	@return document info (untranslated)
	 */
	@Override
	public String getDocumentInfo()
	{
		MDocType dt = MDocType.get(getCtx(), getC_DocType_ID());
		return dt.getNameTrl() + " " + getDocumentNo();
	}	//	getDocumentInfo

	/**
	 * 	Create PDF
	 *	@return File or null
	 */
	@Override
	public File createPDF ()
	{
		try
		{
			File temp = File.createTempFile(get_TableName()+get_ID()+"_", ".pdf");
			return createPDF (temp);
		}
		catch (Exception e)
		{
			log.severe("Could not create PDF - " + e.getMessage());
		}
		return null;
	}	//	getPDF

	/**
	 * 	Create PDF file
	 *	@param file output file
	 *	@return not implemented, always return null
	 */
	public File createPDF (File file)
	{
		return null;
	}	//	createPDF
	
	@Override
	protected boolean beforeSave (boolean newRecord)
	{
		if (getC_DocType_ID() == 0)
		{
			MDocType types[] = MDocType.getOfDocBaseType(getCtx(), MDocType.DOCBASETYPE_MaterialMovement);
			if (types.length > 0)	//	get first
				setC_DocType_ID(types[0].getC_DocType_ID());
			else
			{
				log.saveError("Error", Msg.parseTranslation(getCtx(), "@NotFound@ @C_DocType_ID@"));
				return false;
			}
		}
		return true;
	}	//	beforeSave
	
	/**
	 * 	Set Processed.
	 * 	Propagate to Lines.
	 *	@param processed processed
	 */
	@Override
	public void setProcessed (boolean processed)
	{
		super.setProcessed (processed);
		if (get_ID() == 0)
			return;
		final String sql = "UPDATE M_MovementLine SET Processed=? WHERE M_Movement_ID=?";
		int noLine = DB.executeUpdateEx(sql, new Object[]{processed, get_ID()}, get_TrxName());
		m_lines = null;
		if (log.isLoggable(Level.FINE)) log.fine("Processed=" + processed + " - Lines=" + noLine);
	}	//	setProcessed
		
	/**
	 * 	Process document
	 *	@param processAction document action
	 *	@return true if success
	 */
	@Override
	public boolean processIt (String processAction)
	{
		m_processMsg = null;
		DocumentEngine engine = new DocumentEngine (this, getDocStatus());
		return engine.processIt (processAction, getDocAction());
	}	//	processIt
	
	/**	Process Message 			*/
	protected String		m_processMsg = null;
	/**	Just Prepared Flag			*/
	protected boolean		m_justPrepared = false;

	/**
	 * 	Unlock Document.
	 * 	@return true if success 
	 */
	@Override
	public boolean unlockIt()
	{
		if (log.isLoggable(Level.INFO)) log.info(toString());
		setProcessing(false);
		return true;
	}	//	unlockIt
	
	/**
	 * 	Invalidate Document
	 * 	@return true if success 
	 */
	@Override
	public boolean invalidateIt()
	{
		if (log.isLoggable(Level.INFO)) log.info(toString());
		setDocAction(DOCACTION_Prepare);
		return true;
	}	//	invalidateIt
	
	/**
	 *	Prepare Document
	 * 	@return new status (In Progress or Invalid) 
	 */
	@Override
	public String prepareIt()
	{
		if (log.isLoggable(Level.INFO)) log.info(toString());
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_BEFORE_PREPARE);
		if (m_processMsg != null)
			return DocAction.STATUS_Invalid;
		MDocType dt = MDocType.get(getCtx(), getC_DocType_ID());

		//	Std Period open?
		if (!MPeriod.isOpen(getCtx(), getMovementDate(), dt.getDocBaseType(), getAD_Org_ID()))
		{
			m_processMsg = "@PeriodClosed@";
			return DocAction.STATUS_Invalid;
		}
		
		if (!MAcctSchema.isBackDateTrxAllowed(getCtx(), getMovementDate(), get_TrxName()))
		{
			m_processMsg = "@BackDateTrxNotAllowed@";
			return DocAction.STATUS_Invalid;
		}
		
		MMovementLine[] lines = getLines(false);
		if (lines.length == 0)
		{
			m_processMsg = "@NoLines@";
			return DocAction.STATUS_Invalid;
		}

		// Validate mandatory ASI on lines - IDEMPIERE-1770 - ASI validation must be moved to MMovement.prepareIt
		for (MMovementLine line : lines) {
			//      Mandatory Instance
			MProduct product = line.getProduct();
			if (line.getM_AttributeSetInstance_ID() == 0) {
				if (product != null && product.isASIMandatoryFor(null, true)) {
					if (product.getAttributeSet() != null && !product.getAttributeSet().excludeTableEntry(MMovementLine.Table_ID, true)) {  // outgoing
						BigDecimal qtyDiff = line.getMovementQty();
						// verify if the ASIs are captured on lineMA
						MMovementLineMA mas[] = MMovementLineMA.get(getCtx(),
								line.getM_MovementLine_ID(), get_TrxName());
						BigDecimal qtyma = Env.ZERO;
						for (MMovementLineMA ma : mas) {
							if (! ma.isAutoGenerated()) {
								qtyma = qtyma.add(ma.getMovementQty());
							}
						}
						if (qtyma.subtract(qtyDiff).signum() != 0) {
							m_processMsg = "@Line@ " + line.getLine() + ": @FillMandatory@ @M_AttributeSetInstance_ID@";
							return DocAction.STATUS_Invalid;
						}
					}
				}
			}
			if (line.getM_AttributeSetInstanceTo_ID() == 0)
			{
				if (product != null && product.isASIMandatoryFor(null, false) && line.getM_AttributeSetInstanceTo_ID() == 0)
				{
					if (product.getAttributeSet() != null && !product.getAttributeSet().excludeTableEntry(MMovementLine.Table_ID, false)) { // incoming
						m_processMsg = "@Line@ " + line.getLine() + ": @FillMandatory@ @M_AttributeSetInstanceTo_ID@";
						return DocAction.STATUS_Invalid;
					}
				}
			}       //      ASI
		}

		//	Confirmation
		if (dt.isInTransit() && !isReversal())
			createConfirmation();

		m_processMsg = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_AFTER_PREPARE);
		if (m_processMsg != null)
			return DocAction.STATUS_Invalid;
		
		m_justPrepared = true;
		if (!DOCACTION_Complete.equals(getDocAction()))
			setDocAction(DOCACTION_Complete);
		return DocAction.STATUS_InProgress;
	}	//	prepareIt
	
	/**
	 * 	Create Movement Confirmation
	 */
	protected void createConfirmation()
	{
		MMovementConfirm[] confirmations = getConfirmations(false);
		if (confirmations.length > 0)
			return;
		
		MMovementConfirm.create (this, false);
	}	//	createConfirmation
	
	/**
	 * 	Approve Document
	 * 	@return true if success 
	 */
	@Override
	public boolean  approveIt()
	{
		if (log.isLoggable(Level.INFO)) log.info(toString());
		setIsApproved(true);
		return true;
	}	//	approveIt
	
	/**
	 * 	Reject Approval
	 * 	@return true if success 
	 */
	@Override
	public boolean rejectIt()
	{
		if (log.isLoggable(Level.INFO)) log.info(toString());
		setIsApproved(false);
		return true;
	}	//	rejectIt
	
	/**
	 * 	Complete Document
	 * 	@return new status (Complete, In Progress, Invalid, Waiting ..)
	 */
	@Override
	public String completeIt()
	{
		//	Re-Check
		if (!m_justPrepared)
		{
			String status = prepareIt();
			m_justPrepared = false;
			if (!DocAction.STATUS_InProgress.equals(status))
				return status;
		}

		// Set the definite document number after completed (if needed)
		setDefiniteDocumentNo();

		m_processMsg = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_BEFORE_COMPLETE);
		if (m_processMsg != null)
			return DocAction.STATUS_Invalid;

		if (pendingConfirmations()) {
			m_processMsg = "@Open@: @M_MovementConfirm_ID@";
			return DocAction.STATUS_InProgress;
		}

		//	Implicit Approval
		if (!isApproved())
			approveIt();
		if (log.isLoggable(Level.INFO)) log.info(toString());
		
		if (!isReversal())
		{
			try {
				periodClosedCheckForBackDateTrx(null);
			} catch (PeriodClosedException e) {
				m_processMsg = e.getLocalizedMessage();
				return DocAction.STATUS_Invalid;
			}
		}
		
		StringBuilder errors = new StringBuilder();
		//
		MMovementLine[] lines = getLines(false);
		for (int i = 0; i < lines.length; i++)
		{
			MMovementLine line = lines[i];
			MTransaction trxFrom = null; 
			
			//Stock Movement - Counterpart MOrder.reserveStock
			MProduct product = line.getProduct();
			try
			{
				if (product != null 
					&& product.isStocked() )
				{
					//Ignore the Material Policy when is Reverse Correction
					if(!isReversal()){
						BigDecimal qtyOnLineMA = MMovementLineMA.getManualQty(line.getM_MovementLine_ID(), get_TrxName());
						BigDecimal movementQty = line.getMovementQty();
	
						//======by ayesha for (-ve) qty
						if(!isPhysicalInventoryAdjustmentRole()) {
						//===========end
							if(qtyOnLineMA.compareTo(movementQty)>0)
							{
								// More then line qty on attribute tab for line 10
								m_processMsg = "@Over_Qty_On_Attribute_Tab@ " + line.getLine();
								return DOCSTATUS_Invalid;
							}
						}
						
						
						checkMaterialPolicy(line,movementQty.subtract(qtyOnLineMA));
					}
						
	
					if (line.getM_AttributeSetInstance_ID() == 0)
					{
						MMovementLineMA mas[] = MMovementLineMA.get(getCtx(),
								line.getM_MovementLine_ID(), get_TrxName());
						for (int j = 0; j < mas.length; j++)
						{
							MMovementLineMA ma = mas[j];
							//
							//Update Storage 
							if (!MStorageOnHand.add(getCtx(),
									line.getM_Locator_ID(),
									line.getM_Product_ID(), 
									ma.getM_AttributeSetInstance_ID(),
									ma.getMovementQty().negate(),ma.getDateMaterialPolicy(), get_TrxName()))
							{
								String lastError = CLogger.retrieveErrorString("");
								//m_processMsg = "Cannot correct Inventory OnHand (MA) [" + product.getValue() + "] - " + lastError;
								m_processMsg = "Inentory is Negetive or will be Negetive for Product_id=" +line.getProduct().getValue()+ " and Locator_id="+line.getM_Locator().getValue()+ ", AD_Org_ID="+ line.getAD_Org_ID() +" after this transaction complete, Please contact with Accounts";
								return DocAction.STATUS_Invalid;
							}
	
							int M_AttributeSetInstanceTo_ID = line.getM_AttributeSetInstanceTo_ID();
							//only can be same asi if locator is different
							if (M_AttributeSetInstanceTo_ID == 0 && line.getM_Locator_ID() != line.getM_LocatorTo_ID())
							{
								M_AttributeSetInstanceTo_ID = ma.getM_AttributeSetInstance_ID();
							}
							//Update Storage 
							if (!MStorageOnHand.add(getCtx(),
									line.getM_LocatorTo_ID(),
									line.getM_Product_ID(), 
									M_AttributeSetInstanceTo_ID,
									ma.getMovementQty(),ma.getDateMaterialPolicy(), get_TrxName()))
							{
								String lastError = CLogger.retrieveErrorString("");
								//m_processMsg = "Cannot correct Inventory OnHand (MA) [" + product.getValue() + "] - " + lastError;
								m_processMsg = "Inentory is Negetive or will be Negetive for Product_id=" +line.getProduct().getValue()+ " and Locator_id="+line.getM_Locator().getValue()+ ", AD_Org_ID="+ line.getAD_Org_ID() +" after this transaction complete, Please contact with Accounts";
								return DocAction.STATUS_Invalid;
							}
	
							//
							trxFrom = new MTransaction (getCtx(), line.getAD_Org_ID(), 
									MTransaction.MOVEMENTTYPE_MovementFrom,
									line.getM_Locator_ID(), line.getM_Product_ID(), ma.getM_AttributeSetInstance_ID(),
									ma.getMovementQty().negate(), getMovementDate(), get_TrxName());
							trxFrom.setM_MovementLine_ID(line.getM_MovementLine_ID());
							if (!trxFrom.save())
							{
								m_processMsg = "Transaction From not inserted (MA) [" + product.getValue() + "] - ";
								return DocAction.STATUS_Invalid;
							}
							//
							MTransaction trxTo = new MTransaction (getCtx(), line.getAD_Org_ID(), 
									MTransaction.MOVEMENTTYPE_MovementTo,
									line.getM_LocatorTo_ID(), line.getM_Product_ID(), M_AttributeSetInstanceTo_ID,
									ma.getMovementQty(), getMovementDate(), get_TrxName());
							trxTo.setM_MovementLine_ID(line.getM_MovementLine_ID());
							if (!trxTo.save())
							{
								m_processMsg = "Transaction To not inserted (MA) [" + product.getValue() + "] - ";
								return DocAction.STATUS_Invalid;
							}
						}
					}
					//	Fallback - We have ASI
					if (trxFrom == null)
					{
						Timestamp dateMPolicy= null;
						MStorageOnHand[] storages = null;
						if (line.getMovementQty().compareTo(Env.ZERO) > 0) {
							// Find Date Material Policy bases on ASI
							storages = MStorageOnHand.getWarehouse(getCtx(), 0,
									line.getM_Product_ID(), line.getM_AttributeSetInstance_ID(), null,
									MClient.MMPOLICY_FiFo.equals(product.getMMPolicy()), false,
									line.getM_Locator_ID(), get_TrxName());
						} else {
							//Case of reversal
							storages = MStorageOnHand.getWarehouse(getCtx(), 0,
									line.getM_Product_ID(), line.getM_AttributeSetInstanceTo_ID(), null,
									MClient.MMPOLICY_FiFo.equals(product.getMMPolicy()), false,
									line.getM_LocatorTo_ID(), get_TrxName());
						}
						for (MStorageOnHand storage : storages) {
							if (storage.getQtyOnHand().compareTo(line.getMovementQty()) >= 0) {
								dateMPolicy = storage.getDateMaterialPolicy();
								break;
							}
						}
	
						if (dateMPolicy == null && storages.length > 0)
							dateMPolicy = storages[0].getDateMaterialPolicy();
						
						//Update Storage 
						Timestamp effDateMPolicy = dateMPolicy;
						if (dateMPolicy == null && line.getMovementQty().negate().signum() > 0)
							effDateMPolicy = getMovementDate();
						if (!MStorageOnHand.add(getCtx(),
								line.getM_Locator_ID(),
								line.getM_Product_ID(), 
								line.getM_AttributeSetInstance_ID(),
								line.getMovementQty().negate(),effDateMPolicy, get_TrxName()))
						{
							String lastError = CLogger.retrieveErrorString("");
							//m_processMsg = "Cannot correct Inventory OnHand (MA) [" + product.getValue() + "] - " + lastError;
							m_processMsg = "Inentory is Negetive or will be Negetive for Product_id=" +line.getProduct().getValue()+ " and Locator_id="+line.getM_Locator().getValue()+ ", AD_Org_ID="+ line.getAD_Org_ID() +" after this transaction complete, Please contact with Accounts";
							return DocAction.STATUS_Invalid;
						}
	
						//Update Storage
						effDateMPolicy = dateMPolicy;
						if (dateMPolicy == null && line.getMovementQty().signum() > 0)
							effDateMPolicy = getMovementDate();
						if (!MStorageOnHand.add(getCtx(),
								line.getM_LocatorTo_ID(),
								line.getM_Product_ID(), 
								line.getM_AttributeSetInstanceTo_ID(),
								line.getMovementQty(),effDateMPolicy, get_TrxName()))
						{
							String lastError = CLogger.retrieveErrorString("");
							//m_processMsg = "Cannot correct Inventory OnHand (MA) [" + product.getValue() + "] - " + lastError;
							m_processMsg = "Inentory is Negetive or will be Negetive for Product_id=" +line.getProduct().getValue()+ " and Locator_id="+line.getM_Locator().getValue()+ ", AD_Org_ID="+ line.getAD_Org_ID() +" after this transaction complete, Please contact with Accounts";
							return DocAction.STATUS_Invalid;
						}
	
						//
						trxFrom = new MTransaction (getCtx(), line.getAD_Org_ID(), 
								MTransaction.MOVEMENTTYPE_MovementFrom,
								line.getM_Locator_ID(), line.getM_Product_ID(), line.getM_AttributeSetInstance_ID(),
								line.getMovementQty().negate(), getMovementDate(), get_TrxName());
						trxFrom.setM_MovementLine_ID(line.getM_MovementLine_ID());
						if (!trxFrom.save())
						{
							m_processMsg = "Transaction From not inserted (MA) [" + product.getValue() + "] - ";
							return DocAction.STATUS_Invalid;
						}
						//
						MTransaction trxTo = new MTransaction (getCtx(), line.getAD_Org_ID(), 
								MTransaction.MOVEMENTTYPE_MovementTo,
								line.getM_LocatorTo_ID(), line.getM_Product_ID(), line.getM_AttributeSetInstanceTo_ID(),
								line.getMovementQty(), getMovementDate(), get_TrxName());
						trxTo.setM_MovementLine_ID(line.getM_MovementLine_ID());
						if (!trxTo.save())
						{
							m_processMsg = "Transaction To not inserted [" + product.getValue() + "] - ";
							return DocAction.STATUS_Invalid;
						}
					}	//	Fallback
					
					//##################### Start: T20 ##################
					/**
					 * added by shyamal on 23-12-15: create costdetail and update MCost when complete.
					 */
//					Only for between-org movements
					
					MLocator locator = new MLocator (getCtx(), line.getM_Locator_ID(), get_TrxName());
					MLocator locatorTo = new MLocator (getCtx(), line.getM_LocatorTo_ID(), get_TrxName());
					MAcctSchema[] acctschemas = MAcctSchema.getClientAcctSchema(getCtx(), getAD_Client_ID());
					for(int asn = 0; asn < acctschemas.length; asn++)
					{
						MAcctSchema as = acctschemas[asn];
						
						if (as.isSkipOrg(getAD_Org_ID()) || as.isSkipOrg(line.getAD_Org_ID()))
						{
							continue;
						}
					if (locator.getAD_Org_ID() != locatorTo.getAD_Org_ID())
					{
						BigDecimal costs = Env.ZERO;
						// Added by Shyamal on 28Apr2016 to pick original/previous document price for during reverse.
						MCostDetail cd=null;
						if(isReversal() && line.getReversalLine_ID()>0){
							cd = MCostDetail.get (Env.getCtx(), "M_MovementLine_ID=?",
									line.getReversalLine_ID(), line.getM_AttributeSetInstanceTo_ID(),
									as.getC_AcctSchema_ID(), line.get_TrxName());
						}


						if (cd != null)
							costs = (cd.getAmt().abs()).negate();//cd.getAmt().negate();  ////---Ayesha for reverse issue --- 19 oct 2020
						
						if(costs==null || costs.signum()==0){
						// End Shyamal
						ProductCost pc = new ProductCost (getCtx(), 
								line.getM_Product_ID(), line.getM_AttributeSetInstance_ID(), line.get_TrxName());
						pc.setQty(line.getMovementQty());
						//costs = pc.getProductCosts(as, line.getAD_Org_ID(), as.getCostingMethod(), 0,true); // blocked by ayesha
						//=============by ayesha for std cost @22 feb 22
						Boolean isStdProduct=false;
						String costingMethod ="";
						if(product.get_ID()>1) {
							costingMethod = product.getCostingMethod(as);					
							if ( costingMethod != null && MAcctSchema.COSTINGMETHOD_StandardCosting.equals(costingMethod)){
								isStdProduct=true;						
							}
						}
						if(!isStdProduct) {
							costs = pc.getProductCosts(as, line.getAD_Org_ID(), costingMethod, 0,true);	
						}else {
							//end
							costs = pc.getProductCosts(as, line.getAD_Org_ID(), as.getCostingMethod(), 0,true);
						}// ayesha end
						
						}
						if(costs==null || costs.signum()==0){
							m_processMsg = "No Cost or Negative current Qty for Product = "+line.getM_Product().getValue()+ ", AD_Org_ID = "+ line.getAD_Org_ID() +", Please Contact With Accounts";
							return "No Cost or Negative current Qty for Product = "+line.getM_Product().getValue()+ ", AD_Org_ID = "+ line.getAD_Org_ID() +", Please Contact With Accounts";
						}
						//
						String description = line.getDescription();
						if (description == null)
							description = "";
						//	Cost Detail From
						if(!MCostDetail.createMovement(as, locator.getAD_Org_ID(), 	//	locator org
							line.getM_Product_ID(), line.getM_AttributeSetInstance_ID(),
							line.get_ID(), 0,
							costs.negate(), line.getMovementQty().negate(), true,
							description + "(|->)", line.getParent().getMovementDate(),0,get_TrxName()))
						{
							//m_processMsg = "Current cost Qty/Rate is already -ve or will become -ve after this transaction for product: " + line.getProduct().getValue()+", AD_Org_ID: " +line.getAD_Org_ID()+ ". Please check product cost.";
							m_processMsg = "Current cost Qty/Rate is already -ve or will become -ve after this transaction for product: " + line.getProduct().getValue()+", AD_Org_ID: " +locator.getAD_Org_ID()+ ". Please check product cost.";   //by ayesha

							return DocAction.STATUS_Invalid;
						}
						//	Cost Detail To
							if(!MCostDetail.createMovement(as, locatorTo.getAD_Org_ID(),	//	locator org 
							line.getM_Product_ID(), line.getM_AttributeSetInstance_ID(),
							line.get_ID(), 0,
							costs, line.getMovementQty(), false,
							description + "(|<-)", line.getParent().getMovementDate(),0,get_TrxName()))
						{
								//m_processMsg = "Current cost Qty/Rate is already -ve or will become -ve after this transaction for product: " + line.getProduct().getValue()+", AD_Org_ID:"+line.getAD_Org_ID()+". Please check product cost.";
								m_processMsg = "Current cost Qty/Rate is already -ve or will become -ve after this transaction for product: " + line.getProduct().getValue()+", AD_Org_ID:"+locatorTo.getAD_Org_ID()+". Please check product cost.";  //by ayesha for fixing showing wrong msg

								return DocAction.STATUS_Invalid;
						}
						}
					} //end by shyamal
					//##################### End: T20 ####################
				} // product stock	
			}
			catch (NegativeInventoryDisallowedException e)
			{
				log.severe(e.getMessage());
				errors.append(Msg.getElement(getCtx(), "Line")).append(" ").append(line.getLine()).append(": ");
				errors.append(e.getMessage()).append("\n");
			}
			
			//=================End Ayesha @26/07/2020 for std cost
			/****Rifat********SCC-0001******Add*********/
			MAcctSchema[] acctschemas = MAcctSchema.getClientAcctSchema(getCtx(), getAD_Client_ID());
			MAcctSchema as = acctschemas[0];
			Boolean isStdProduct=false;
			MLocator locator = new MLocator (getCtx(), line.getM_Locator_ID(), get_TrxName());
			MLocator locatorTo = new MLocator (getCtx(), line.getM_LocatorTo_ID(), get_TrxName());
			if(product.get_ID()>1) {
				String costingMethod = product.getCostingMethod(as);
				if (costingMethod == null)
				{
					m_processMsg = "No Costing Method For Product: "+product.getValue()+"-"+product.getName();
					return DocAction.STATUS_Invalid;
				}
				if (MAcctSchema.COSTINGMETHOD_StandardCosting.equals(costingMethod)){
					isStdProduct=true;
					int M_AttributeSet_ID=product.getM_AttributeSet_ID();
					if(M_AttributeSet_ID<1) {
						m_processMsg = "M_AttributeSet_ID setup Not Found For Product: "+product.getValue()+"-"+product.getName()+" <br> Please contact with IT dept.";
						return DocAction.STATUS_Invalid;
					}
				}
				if(product != null && product.get_ID()>1 && product.isItem() && isStdProduct){
					BigDecimal cost=getCurrentcost(line);
					if(cost.signum()!=1 ){
						m_processMsg = "Product Standard Cost (Cost Element=Material) Not found. PO Line No: "+ line.getLine()+" " + product.getValue() + "-"+product.getName();
						return DocAction.STATUS_Invalid;
					}
				}
			}
			/**
			 * Rifat Added 30 Aug 2023
			 * Mail: Wrong M_Cost record is being created by inventory move transaction
			 */
			if (isStdProduct) {
				if(product != null && product.get_ID()>1 && product.isItem() && isStdProduct){
					BigDecimal cost=getCurrentcostOrg(line,locator.getAD_Org_ID());
					if(cost.signum()!=1 ){
						m_processMsg = "Product Standard Cost (Cost Element=Material) Not found. PO Line No: "+ line.getLine()+" " + product.getValue() + "-"+product.getName()+"<br>locator AD_Org_ID"+locator.getAD_Org_ID();
						return DocAction.STATUS_Invalid;
					}
					cost=getCurrentcostOrg(line,locatorTo.getAD_Org_ID());
					if(cost.signum()!=1 ){
						m_processMsg = "Product Standard Cost (Cost Element=Material) Not found. PO Line No: "+ line.getLine()+" " + product.getValue() + "-"+product.getName()+"<br>locatorTo AD_Org_ID"+locatorTo.getAD_Org_ID();
						return DocAction.STATUS_Invalid;
					}
				}
			}
			//rifat End 30 Aug 2023
			
			if (isStdProduct && (locator.getAD_Org_ID()!=locatorTo.getAD_Org_ID() || line.getM_AttributeSetInstance_ID()!=line.getM_AttributeSetInstanceTo_ID())){
				/**
				MCostVariance mCostVariance=new MCostVariance (getCtx(), 0, get_TrxName());	
				ArrayList VarianceData=mCostVariance.findVariance(locator.getAD_Org_ID(), line.getM_Product_ID(),line.getM_AttributeSetInstance_ID(),get_TrxName());
				for (int ii = 0; ii < VarianceData.size(); ii++){
					Vector vLine=(Vector)VarianceData.get(ii);
					int T_costVariance_ID  = ((Integer)vLine.get(0)).intValue();
					if(T_costVariance_ID<1){
						continue;
					}
					int M_CostElement_ID  = ((Integer)vLine.get(1)).intValue();
					BigDecimal currentqty=(BigDecimal)vLine.get(2);
					if(currentqty.signum()==0){
						continue;
					}
					BigDecimal currentcostprice=(BigDecimal)vLine.get(3);
					BigDecimal balance=currentqty.add(line.getMovementQty().negate());//here line.getMovementQty()= + Value
					if(balance.signum()==-1)
					{
						BigDecimal totalCost=currentqty.multiply(currentcostprice);
						currentcostprice=totalCost.divide(line.getMovementQty().abs(), 12, BigDecimal.ROUND_HALF_UP);
					}
					//Rifat End 
					String retValue=mCostVariance.createCostVariancedetail (locator.getAD_Org_ID(),line.getM_Product_ID(),line.getM_AttributeSetInstance_ID(),
							line.get_ID(),M_CostElement_ID,currentcostprice,line.getMovementQty(),"M_MovementLine_ID",line.get_TrxName(),"N","");
					if(retValue.compareTo("@OK@")!=0)
					{
						MCostElement cl=new MCostElement(Env.getCtx(), M_CostElement_ID, get_TrxName());
						m_processMsg = cl.getName()+" not Saved <br>"+retValue+
								"<br>Variance currentqty= "+currentqty;
						return DocAction.STATUS_Invalid;
					}
					if(locator.getAD_Org_ID()!=locatorTo.getAD_Org_ID() || line.getM_AttributeSetInstance_ID()!=line.getM_AttributeSetInstanceTo_ID()){
						retValue="";
						//locator
						retValue=mCostVariance.Savecostvariance_average(get_TrxName(), locator.getAD_Org_ID(),
								currentcostprice,line.getMovementQty().negate(), line.getM_AttributeSetInstance_ID(),
								M_CostElement_ID, line.getM_Product_ID());
						if(retValue.compareTo("@OK@")!=0){
							MCostElement cl=new MCostElement(Env.getCtx(), M_CostElement_ID, get_TrxName());
							m_processMsg = cl.getName()+" not Saved for Org_ID="+locator.getAD_Org_ID()
									+ "<br>"+retValue+
									"<br>Variance currentqty= "+currentqty;
							return DocAction.STATUS_Invalid;
						}
						//locator To
						retValue=mCostVariance.Savecostvariance_average(get_TrxName(), locatorTo.getAD_Org_ID(),
								currentcostprice,line.getMovementQty(), line.getM_AttributeSetInstanceTo_ID(),
								M_CostElement_ID, line.getM_Product_ID());
						if(retValue.compareTo("@OK@")!=0){
							MCostElement cl=new MCostElement(Env.getCtx(), M_CostElement_ID, get_TrxName());
							m_processMsg = cl.getName()+" not Saved for Org_ID="+locator.getAD_Org_ID()
									+ "<br>"+retValue+
									"<br>Variance currentqty= "+currentqty;
							return DocAction.STATUS_Invalid;
						}
					}
				}*/

				MCostVariance mCostVariance=new MCostVariance (getCtx(), 0, get_TrxName());	
				//rifat blocked 25 sep 2022 to correct variance qty during reverse.
				// when inventory is zero then no reverse happends in 
				//ArrayList VarianceData=mCostVariance.findVariance(locator.getAD_Org_ID(), line.getM_Product_ID(),line.getM_AttributeSetInstance_ID(),get_TrxName());
				ArrayList VarianceData = null;
				if (!isReversal()) {
					VarianceData=mCostVariance.findVariance(locator.getAD_Org_ID(), line.getM_Product_ID(),line.getM_AttributeSetInstance_ID(),get_TrxName());
				}
				else {
					VarianceData = mCostVariance.findVarianceForMovement(line,locator.getAD_Org_ID(),
							line.getM_Product_ID(), line.getM_AttributeSetInstance_ID(), get_TrxName());
				}
				//rifat end
				for (int ii = 0; ii < VarianceData.size(); ii++){
					Vector vLine=(Vector)VarianceData.get(ii);
					int T_costVariance_ID  = ((Integer)vLine.get(0)).intValue();
					if(T_costVariance_ID<1){
						continue;
					}
					int M_CostElement_ID  = ((Integer)vLine.get(1)).intValue();
					BigDecimal currentqty=(BigDecimal)vLine.get(2);
					if(currentqty.signum()==0){
						continue;
					}
					BigDecimal currentcostprice=(BigDecimal)vLine.get(3);
					BigDecimal updatedcurrentcostprice=(BigDecimal)vLine.get(3);
					BigDecimal costvarianceQty=Env.ZERO;
					BigDecimal balance=currentqty.add(line.getMovementQty().negate());//here line.getMovementQty()= + Value
					if(balance.signum()==-1)
					{
						BigDecimal totalCost=currentqty.multiply(currentcostprice);
						currentcostprice=totalCost.divide(line.getMovementQty().abs(), 12, BigDecimal.ROUND_HALF_UP);
						costvarianceQty=currentqty.negate();
					}
					else{
						costvarianceQty=line.getMovementQty().negate();
					}
					//Rifat End 
					String retValue=mCostVariance.createCostVariancedetail (locator.getAD_Org_ID(),line.getM_Product_ID(),line.getM_AttributeSetInstance_ID(),
							line.get_ID(),M_CostElement_ID,currentcostprice,line.getMovementQty(),"M_MovementLine_ID",line.get_TrxName(),"N","");
					if(retValue.compareTo("@OK@")!=0)
					{
						MCostElement cl=new MCostElement(Env.getCtx(), M_CostElement_ID, get_TrxName());
						m_processMsg = cl.getName()+" not Saved <br>"+retValue+
								"<br>Variance currentqty= "+currentqty;
						return DocAction.STATUS_Invalid;
					}
					//if(locator.getAD_Org_ID()!=locatorTo.getAD_Org_ID()){ // Rifat blocked 12 jan 2023 
					if(locator.getAD_Org_ID()!=locatorTo.getAD_Org_ID() || line.getM_AttributeSetInstance_ID()!=line.getM_AttributeSetInstanceTo_ID()){ // Rifat change 12 jan 2023 
						retValue="";
						//locator
						retValue=mCostVariance.Savecostvariance_average(get_TrxName(), locator.getAD_Org_ID(),
								updatedcurrentcostprice,costvarianceQty, line.getM_AttributeSetInstance_ID(),
								M_CostElement_ID, line.getM_Product_ID());
						if(retValue.compareTo("@OK@")!=0){
							MCostElement cl=new MCostElement(Env.getCtx(), M_CostElement_ID, get_TrxName());
							m_processMsg = cl.getName()+" not Saved for Org_ID="+locator.getAD_Org_ID()
									+ "<br>"+retValue+
									"<br>Variance currentqty= "+currentqty;
							return DocAction.STATUS_Invalid;
						}
						//locator To
						retValue=mCostVariance.Savecostvariance_average(get_TrxName(), locatorTo.getAD_Org_ID(),
								//currentcostprice,line.getMovementQty(), line.getM_AttributeSetInstance_ID(),// Rifat change 12 jan 2023 
								currentcostprice,line.getMovementQty(), line.getM_AttributeSetInstanceTo_ID(),
								M_CostElement_ID, line.getM_Product_ID());
						if(retValue.compareTo("@OK@")!=0){
							MCostElement cl=new MCostElement(Env.getCtx(), M_CostElement_ID, get_TrxName());
							m_processMsg = cl.getName()+" not Saved for Org_ID="+locator.getAD_Org_ID()
									+ "<br>"+retValue+
									"<br>Variance currentqty= "+currentqty;
							return DocAction.STATUS_Invalid;
						}
					}
				}
			
			}
			
			/****Rifat********SCC-0001******End*********/
			
			//=================End Ayesha @26/07/2020 for std cost
		}	//	for all lines
		
		if (errors.toString().length() > 0)
		{
			m_processMsg = errors.toString();
			return DocAction.STATUS_Invalid;
		}
		
		//	User Validation
		String valid = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_AFTER_COMPLETE);
		if (valid != null)
		{
			m_processMsg = valid;
			return DocAction.STATUS_Invalid;
		}

		//
		setProcessed(true);
		setDocAction(DOCACTION_Close);
		return DocAction.STATUS_Completed;
	}	//	completeIt

	/**
	 * Outstanding (not processed) movement Confirmations ?
	 * @return true if there are pending Confirmations
	 */
	public boolean pendingConfirmations() {
		MMovementConfirm[] confirmations = getConfirmations(true);
		for (int i = 0; i < confirmations.length; i++) {
			MMovementConfirm confirm = confirmations[i];
			if (!confirm.isProcessed())
				return true;
		}
		return false;
	}

	/**
	 * 	Set the definite document number after completed
	 */
	protected void setDefiniteDocumentNo() {
		MDocType dt = MDocType.get(getCtx(), getC_DocType_ID());
		if (dt.isOverwriteDateOnComplete()) {
			setMovementDate(TimeUtil.getDay(0));
			MPeriod.testPeriodOpen(getCtx(), getMovementDate(), getC_DocType_ID(), getAD_Org_ID());
			MAcctSchema.testBackDateTrxAllowed(getCtx(), getMovementDate(), get_TrxName());
		}
		if (dt.isOverwriteSeqOnComplete()) {
			String value = DB.getDocumentNo(getC_DocType_ID(), get_TrxName(), true, this);
			if (value != null)
				setDocumentNo(value);
		}
	}

	/**
	 * 	Check Material Policy. Create MMovementLineMA records (if line M_AttributeSetInstance_ID is 0).
	 *  @param line
	 *  @param qtyToDeliver
	 */
	protected void checkMaterialPolicy(MMovementLine line,BigDecimal qtyToDeliver)
	{
		
		int no = MMovementLineMA.deleteMovementLineMA(line.getM_MovementLine_ID(), get_TrxName());
		if (no > 0)
			if (log.isLoggable(Level.CONFIG)) log.config("Delete old #" + no);

		if(Env.ZERO.compareTo(qtyToDeliver)==0)
			return;
		
		boolean needSave = false;

		//	Attribute Set Instance
		if (line.getM_AttributeSetInstance_ID() == 0)
		{
						
			MProduct product = MProduct.get(getCtx(), line.getM_Product_ID());
			String MMPolicy = product.getMMPolicy();
			MStorageOnHand[] storages = MStorageOnHand.getWarehouse(getCtx(), 0, line.getM_Product_ID(), 0, 
					null, MClient.MMPOLICY_FiFo.equals(MMPolicy), true, line.getM_Locator_ID(), get_TrxName());


			for (MStorageOnHand storage: storages)
			{
				if (storage.getQtyOnHand().compareTo(qtyToDeliver) >= 0)
				{
					MMovementLineMA ma = new MMovementLineMA (line, 
							storage.getM_AttributeSetInstance_ID(),
							qtyToDeliver,storage.getDateMaterialPolicy(),true);
					ma.saveEx();		
					qtyToDeliver = Env.ZERO;
					if (log.isLoggable(Level.FINE)) log.fine( ma + ", QtyToDeliver=" + qtyToDeliver);		
				}
				else
				{	
					MMovementLineMA ma = new MMovementLineMA (line, 
								storage.getM_AttributeSetInstance_ID(),
								storage.getQtyOnHand(),storage.getDateMaterialPolicy(),true);
					ma.saveEx();	
					qtyToDeliver = qtyToDeliver.subtract(storage.getQtyOnHand());
					if (log.isLoggable(Level.FINE)) log.fine( ma + ", QtyToDeliver=" + qtyToDeliver);		
				}
				if (qtyToDeliver.signum() == 0)
					break;
			}
							
			//	No AttributeSetInstance found for remainder
			if (qtyToDeliver.signum() != 0)
			{
				MMovementLineMA ma = MMovementLineMA.addOrCreate(line, 0, qtyToDeliver, getMovementDate(),true) ;
				ma.saveEx();
				if (log.isLoggable(Level.FINE)) log.fine("##: " + ma);
				
			}
		}	//	attributeSetInstance
		
		if (needSave)
		{
			line.saveEx();
		}
	}	//	checkMaterialPolicy

	/**
	 * 	Void Document.
	 * 	@return true if success 
	 */
	@Override
	public boolean voidIt()
	{
		if (log.isLoggable(Level.INFO)) log.info(toString());
				
		if (DOCSTATUS_Closed.equals(getDocStatus())
			|| DOCSTATUS_Reversed.equals(getDocStatus())
			|| DOCSTATUS_Voided.equals(getDocStatus()))
		{
			m_processMsg = "Document Closed: " + getDocStatus();
			return false;
		}

		//	Not Processed
		if (DOCSTATUS_Drafted.equals(getDocStatus())
			|| DOCSTATUS_Invalid.equals(getDocStatus())
			|| DOCSTATUS_InProgress.equals(getDocStatus())
			|| DOCSTATUS_Approved.equals(getDocStatus())
			|| DOCSTATUS_NotApproved.equals(getDocStatus()) )
		{
			// Before Void
			m_processMsg = ModelValidationEngine.get().fireDocValidate(this,ModelValidator.TIMING_BEFORE_VOID);
			if (m_processMsg != null)
				return false;
			
			//	Set lines to 0
			MMovementLine[] lines = getLines(false);
			for (int i = 0; i < lines.length; i++)
			{
				MMovementLine line = lines[i];
				BigDecimal old = line.getMovementQty();
				if (old.compareTo(Env.ZERO) != 0)
				{
					line.setMovementQty(Env.ZERO);
					line.addDescription("Void (" + old + ")");
					line.saveEx(get_TrxName());
				}
			}
		}
		else
		{
			boolean accrual = false;
			try 
			{
				MPeriod.testPeriodOpen(getCtx(), getMovementDate(), getC_DocType_ID(), getAD_Org_ID());
			}
			catch (PeriodClosedException e) 
			{
				accrual = true;
			}
			
			try
			{
				MAcctSchema.testBackDateTrxAllowed(getCtx(), getMovementDate(), get_TrxName());
			}
			catch (BackDateTrxNotAllowedException e)
			{
				accrual = true;
			}
			
			if (accrual)
				return reverseAccrualIt();
			else
				return reverseCorrectIt();
		}
		// After Void
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this,ModelValidator.TIMING_AFTER_VOID);
		if (m_processMsg != null)
			return false;
			
		setProcessed(true);
		setDocAction(DOCACTION_None);
		return true;
	}	//	voidIt
	
	/**
	 * 	Close Document.
	 * 	@return true if success 
	 */
	@Override
	public boolean closeIt()
	{
		if (log.isLoggable(Level.INFO)) log.info(toString());
		// Before Close
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this,ModelValidator.TIMING_BEFORE_CLOSE);
		if (m_processMsg != null)
			return false;

		//	Close Not delivered Qty
		setDocAction(DOCACTION_None);

		// After Close
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this,ModelValidator.TIMING_AFTER_CLOSE);
		if (m_processMsg != null)
			return false;
		return true;
	}	//	closeIt
	
	/**
	 * 	Reverse Correction
	 * 	@return false 
	 */
	@Override
	public boolean reverseCorrectIt()
	{
		if (log.isLoggable(Level.INFO)) log.info(toString());
		// Before reverseCorrect
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this,ModelValidator.TIMING_BEFORE_REVERSECORRECT);
		if (m_processMsg != null)
			return false;
		
		MMovement reversal = reverse(false);
		if (reversal == null)
			return false;
		
		m_processMsg = reversal.getDocumentNo();
		
		// After reverseCorrect
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this,ModelValidator.TIMING_AFTER_REVERSECORRECT);
		if (m_processMsg != null)
			return false;
		
		return true;
	}	//	reverseCorrectionIt
	
	/**
	 * Reverse this movement document 
	 * @param accrual true to use current date, false to use movement date of this document
	 * @return reversal movement document
	 */
	protected MMovement reverse(boolean accrual)
	{
		Timestamp reversalDate = accrual ? Env.getContextAsDate(getCtx(), Env.DATE) : getMovementDate();
		if (reversalDate == null) {
			reversalDate = new Timestamp(System.currentTimeMillis());
		}
		
		MDocType dt = MDocType.get(getCtx(), getC_DocType_ID());
		if (!MPeriod.isOpen(getCtx(), reversalDate, dt.getDocBaseType(), getAD_Org_ID()))
		{
			m_processMsg = "@PeriodClosed@";
			return null;
		}
		if (!MAcctSchema.isBackDateTrxAllowed(getCtx(), reversalDate, get_TrxName()))
		{
			m_processMsg = "@BackDateTrxNotAllowed@";
			return null;
		}
		
		try {
			periodClosedCheckForBackDateTrx(reversalDate);
		} catch (PeriodClosedException e) {
			m_processMsg = e.getLocalizedMessage();
			return null;
		}


		//====Ayesha for reference move checking before reverse(merger/CBF)@25apr2021
		MMovement mv =  this;
		boolean isFirst= false;
		if(mv.get_ValueAsInt("Ref_M_Movement_ID")  >0) {
			int Ref_M_Movement_ID = mv.get_ValueAsInt("Ref_M_Movement_ID");
			if(Ref_M_Movement_ID > mv.getM_Movement_ID() ) {
				isFirst= true;
			}
			
			if(isFirst) {
				MMovement refDoc = new MMovement(getCtx(),Ref_M_Movement_ID, get_TrxName());
				if(refDoc.getDocStatus().equals("CO")) {
					m_processMsg = "Reference Move Document is in complete status. ";
					return null;
				}
				if(refDoc.getDocStatus().equals("DR")) {
					m_processMsg = "Reference Move Document is in draft status. ";
					return null;
				}				
			}						
		}		
		//end Ayesha
		
		//	Deep Copy
		MMovement reversal = new MMovement(getCtx(), 0, get_TrxName());
		copyValues(this, reversal, getAD_Client_ID(), getAD_Org_ID());
		reversal.setDocStatus(DOCSTATUS_Drafted);
		reversal.setDocAction(DOCACTION_Complete);
		reversal.setIsApproved (false);
		reversal.setIsInTransit (false);
		reversal.setPosted(false);
		reversal.setProcessed(false);
		reversal.setMovementDate(reversalDate);
		reversal.setDocumentNo(getDocumentNo() + REVERSE_INDICATOR);	//	indicate reversals
		reversal.addDescription("{->" + getDocumentNo() + ")");
		//FR [ 1948157  ]
		reversal.setReversal_ID(getM_Movement_ID());
		if (!reversal.save())
		{
			m_processMsg = "Could not create Movement Reversal";
			return null;
		}
		reversal.setReversal(true);
		//	Reverse Line Qty
		MMovementLine[] oLines = getLines(true);
		for (int i = 0; i < oLines.length; i++)
		{
			MMovementLine oLine = oLines[i];
			MMovementLine rLine = new MMovementLine(getCtx(), 0, get_TrxName());
			copyValues(oLine, rLine, oLine.getAD_Client_ID(), oLine.getAD_Org_ID());
			rLine.setM_Movement_ID(reversal.getM_Movement_ID());
			// store original (voided/reversed) document line
			rLine.setReversalLine_ID(oLine.getM_MovementLine_ID());
			//
			rLine.setC_UOM_ID(oLine.getC_UOM_ID());
			rLine.setMovementQty(rLine.getMovementQty().negate());
			rLine.setQtyEntered(rLine.getQtyEntered().negate());
			rLine.setTargetQty(Env.ZERO);
			rLine.setScrappedQty(Env.ZERO);
			rLine.setConfirmedQty(Env.ZERO);
			rLine.setProcessed(false);
			if (!rLine.save())
			{
				m_processMsg = "Could not create Movement Reversal Line for @Line@ " + rLine.getLine() + ", @M_Product_ID@=" + rLine.getProduct().getValue();
				return null;
			}
			
			//We need to copy MA
			if (rLine.getM_AttributeSetInstance_ID() == 0)
			{
				MMovementLineMA mas[] = MMovementLineMA.get(getCtx(),
						oLine.getM_MovementLine_ID(), get_TrxName());
				for (int j = 0; j < mas.length; j++)
				{
					MMovementLineMA ma = new MMovementLineMA (rLine, 
							mas[j].getM_AttributeSetInstance_ID(),
							mas[j].getMovementQty().negate(),mas[j].getDateMaterialPolicy(),true);
					ma.saveEx();
				}
			}
			
			//==================reverse M_Batch data by Ayesha(create a new line for reverse in M_BatchLine table)
			
			if( mv.get_ValueAsInt("M_Batch_ID")>0 && mv.getPOReference()!= null && mv.getPOReference().length()>0) {
				if(!isFirst) {
					int M_batch_ID = mv.get_ValueAsInt("M_Batch_ID");
					X_M_Batch batch = new X_M_Batch(getCtx(), M_batch_ID, get_TrxName());
					
					if(!batch.isClosed()) {
					
						int M_Product_ID = oLine.getM_Product_ID();
						MProduct prod = new MProduct(Env.getCtx(), M_Product_ID, get_TrxName());
						String category ="";
						
						if(prod.getM_Product_Category().getName().equals("Vaccine") || prod.getM_Product_Category().getName().equals("Medicine") 
								|| prod.getM_Product_Category().getName().equals("Chemical") 
								|| prod.getM_Product_Category().getName().equals("Antibiotic") 
								 || prod.getM_Product_Category().getName().equals("Disinfectant") ) {
							category=prod.getM_Product_Category().getName();
						}
						else{
							if(prod.getM_Product_Category().getM_Product_Category_Parent_ID()>0) {
								category=(prod.getM_Product_Category().getM_Product_Category_Parent()).getName();
							}
						}
						BigDecimal movementQty = oLine.getMovementQty();
						
						//=========create reverse line with (-ve qty)
						X_M_BatchLine bline = new X_M_BatchLine(Env.getCtx(), 0, get_TrxName());
						bline.setM_Batch_ID(M_batch_ID);
						bline.setAD_Org_ID(rLine.getAD_Org_ID());
						bline.setMoveProductType(category);
						bline.setMovementQty(movementQty.negate());
						bline.setQtyOnHand(movementQty.negate());
						bline.setM_Product_ID(M_Product_ID);
						bline.setMovementDate(reversalDate);
						bline.setM_MovementLine_ID(rLine.getM_MovementLine_ID());
						bline.setM_AttributeSetInstance_ID(rLine.getM_AttributeSetInstance_ID());
						bline.setpcode(prod.getValue());
						bline.setDescription("ReverseLine of Movement");
						//bline.setM_Locator_ID(rLine.getM_LocatorTo_ID());
						
						if(!bline.save()) {
							m_processMsg = "Could not create Batch Reversal Line for @Line@ " + rLine.getLine() + ", @M_Product_ID@=" + rLine.getProduct().getValue();
							return null;
						}
					
					}else{
						m_processMsg = "Could not create Batch Reversal Line for @Line@ " + rLine.getLine() + ", @M_Product_ID@=" + rLine.getProduct().getValue()
								+" . Batch["+batch.getValue()+"] already closed. ";
						return null;
					}					
				}
			}
			//end ayesha for cbf
			
			//============ayesha for new loc (if move created in same WH) @26apr22
			else if(mv.get_ValueAsInt("M_Batch_ID")>0 && mv.get_ValueAsInt("Ref_M_Movement_ID")  <= 0 ) {
				
				int M_batch_ID = mv.get_ValueAsInt("M_Batch_ID");
				X_M_Batch batch = new X_M_Batch(getCtx(), M_batch_ID, get_TrxName());
				
				if(!batch.isClosed()) {
				
					int M_Product_ID = oLine.getM_Product_ID();
					MProduct prod = new MProduct(Env.getCtx(), M_Product_ID, get_TrxName());
					String category ="";
					
					if(prod.getM_Product_Category().getName().equals("Vaccine") || prod.getM_Product_Category().getName().equals("Medicine") 
							|| prod.getM_Product_Category().getName().equals("Chemical") 
							|| prod.getM_Product_Category().getName().equals("Antibiotic") 
							 || prod.getM_Product_Category().getName().equals("Disinfectant") ) {
						category=prod.getM_Product_Category().getName();
					}
					else{
						if(prod.getM_Product_Category().getM_Product_Category_Parent_ID()>0) {
							category=(prod.getM_Product_Category().getM_Product_Category_Parent()).getName();
						}
					}
					BigDecimal movementQty = oLine.getMovementQty();
					
					//=========create reverse line with (-ve qty)
					X_M_BatchLine bline = new X_M_BatchLine(Env.getCtx(), 0, get_TrxName());
					bline.setM_Batch_ID(M_batch_ID);
					bline.setAD_Org_ID(rLine.getAD_Org_ID());
					bline.setMoveProductType(category);
					bline.setMovementQty(movementQty.negate());
					bline.setQtyOnHand(movementQty.negate());
					bline.setM_Product_ID(M_Product_ID);
					bline.setMovementDate(reversalDate);
					bline.setM_MovementLine_ID(rLine.getM_MovementLine_ID());
					bline.setM_AttributeSetInstance_ID(rLine.getM_AttributeSetInstance_ID());
					bline.setpcode(prod.getValue());
					bline.setDescription("ReverseLine of Movement");
					//bline.setM_Locator_ID(rLine.getM_LocatorTo_ID());
					
					if(!bline.save()) {
						m_processMsg = "Could not create Batch Reversal Line for @Line@ " + rLine.getLine() + ", @M_Product_ID@=" + rLine.getProduct().getValue();
						return null;
					}
				
				}else{
					m_processMsg = "Could not create Batch Reversal Line for @Line@ " + rLine.getLine() + ", @M_Product_ID@=" + rLine.getProduct().getValue()
							+" . Batch["+batch.getValue()+"] already closed. ";
					return null;
				}	
			}			
			//end
			
		}
		//
		if (!reversal.processIt(DocAction.ACTION_Complete))
		{
			m_processMsg = "Reversal ERROR: " + reversal.getProcessMsg();
			return null;
		}
		reversal.closeIt();
		reversal.setDocStatus(DOCSTATUS_Reversed);
		reversal.setDocAction(DOCACTION_None);
		reversal.saveEx();
		
		//	Update Reversed (this)
		addDescription("(" + reversal.getDocumentNo() + "<-)");
		//FR [ 1948157  ]
		setReversal_ID(reversal.getM_Movement_ID());
		setProcessed(true);
		setDocStatus(DOCSTATUS_Reversed);	//	may come from void
		setDocAction(DOCACTION_None);
			
		return reversal;
	}
	
	/**
	 * 	Reverse Accrual - use current date
	 * 	@return false 
	 */
	@Override
	public boolean reverseAccrualIt()
	{
		if (log.isLoggable(Level.INFO)) log.info(toString());
		// Before reverseAccrual
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this,ModelValidator.TIMING_BEFORE_REVERSEACCRUAL);
		if (m_processMsg != null)
			return false;
		
		MMovement reversal = reverse(true);
		if (reversal == null)
			return false;
		
		m_processMsg = reversal.getDocumentNo();
		
		// After reverseAccrual
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this,ModelValidator.TIMING_AFTER_REVERSEACCRUAL);
		if (m_processMsg != null)
			return false;
		
		return true;
	}	//	reverseAccrualIt
	
	/** 
	 * 	Re-activate
	 * 	@return false 
	 */
	@Override
	public boolean reActivateIt()
	{
		if (log.isLoggable(Level.INFO)) log.info(toString());
		// Before reActivate
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this,ModelValidator.TIMING_BEFORE_REACTIVATE);
		if (m_processMsg != null)
			return false;	
		
		// After reActivate
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this,ModelValidator.TIMING_AFTER_REACTIVATE);
		if (m_processMsg != null)
			return false;
		
		return false;
	}	//	reActivateIt
		
	/**
	 * 	Get Summary
	 *	@return Summary of Document
	 */
	@Override
	public String getSummary()
	{
		StringBuilder sb = new StringBuilder();
		sb.append(getDocumentNo());
		//	: Total Lines = 123.00 (#1)
		sb.append(": ")
			.append(Msg.translate(getCtx(),"ApprovalAmt")).append("=").append(getApprovalAmt())
			.append(" (#").append(getLines(false).length).append(")");
		//	 - Description
		if (getDescription() != null && getDescription().length() > 0)
			sb.append(" - ").append(getDescription());
		return sb.toString();
	}	//	getSummary
	
	/**
	 * 	Get Process Message
	 *	@return clear text error message
	 */
	@Override
	public String getProcessMsg()
	{
		return m_processMsg;
	}	//	getProcessMsg
	
	/**
	 * 	Get Document Owner (Responsible)
	 *	@return AD_User_ID
	 */
	@Override
	public int getDoc_User_ID()
	{
		return getCreatedBy();
	}	//	getDoc_User_ID

	/**
	 * 	Get Document Currency
	 *	@return C_Currency_ID
	 */
	@Override
	public int getC_Currency_ID()
	{
		return 0;
	}	//	getC_Currency_ID
	
	/** Reversal Flag		*/
	protected boolean m_reversal = false;
	
	/**
	 * 	Set Reversal state (in memory flag)
	 *	@param reversal reversal
	 */
	protected void setReversal(boolean reversal)
	{
		m_reversal = reversal;
	}	//	setReversal
	/**
	 * 	Is Reversal
	 *	@return reversal state (in memory flag)
	 */
	protected boolean isReversal()
	{
		return m_reversal;
	}	//	isReversal

	/**
	 * 	Document Status is Complete or Closed
	 *	@return true if CO, CL or RE
	 */
	public boolean isComplete()
	{
		String ds = getDocStatus();
		return DOCSTATUS_Completed.equals(ds) 
			|| DOCSTATUS_Closed.equals(ds)
			|| DOCSTATUS_Reversed.equals(ds);
	}	//	isComplete
	
	/**
	 * Period Closed Check for Back-Date Transaction
	 * @param reversalDate reversal date - null when it is not a reversal
	 * @return false when failed the period closed check
	 */
	private boolean periodClosedCheckForBackDateTrx(Timestamp reversalDate)
	{
		MClientInfo info = MClientInfo.get(getCtx(), getAD_Client_ID(), get_TrxName()); 
		MAcctSchema as = info.getMAcctSchema1();
		if (!MAcctSchema.COSTINGMETHOD_AveragePO.equals(as.getCostingMethod()) 
				&& !MAcctSchema.COSTINGMETHOD_AverageInvoice.equals(as.getCostingMethod()))
			return true;
		
		if (as.getBackDateDay() == 0)
			return true;
		
		Timestamp dateAcct = reversalDate != null ? reversalDate : getMovementDate();
		
		StringBuilder sql = new StringBuilder();
		sql.append("SELECT COUNT(*) FROM M_CostDetail ");
		sql.append("WHERE M_Product_ID IN (SELECT M_Product_ID FROM M_MovementLine WHERE M_Movement_ID=?) ");
		sql.append("AND Processed='Y' ");
		sql.append(reversalDate != null ? "AND DateAcct>=? " : "AND DateAcct>? ");
		int no = DB.getSQLValueEx(get_TrxName(), sql.toString(), get_ID(), dateAcct);
		if (no <= 0)
			return true;
		
		MMovementLine[] mLines = getLines(false);
		for (MMovementLine mLine : mLines) {
			String costingLevel = mLine.getProduct().getCostingLevel(as);
			if (!MAcctSchema.COSTINGLEVEL_Organization.equals(costingLevel))
				continue;
			
			int AD_Org_ID = mLine.getAD_Org_ID();
			int M_AttributeSetInstance_ID = mLine.getM_AttributeSetInstance_ID();
			
			MCostElement ce = MCostElement.getMaterialCostElement(getCtx(), as.getCostingMethod(), AD_Org_ID);
			
			int M_CostDetail_ID = 0;
			int M_MovementLine_ID = mLine.getM_MovementLine_ID();
			if (mLine.getReversalLine_ID() > 0 && mLine.get_ID() > mLine.getReversalLine_ID())
				M_MovementLine_ID = mLine.getReversalLine_ID();
			MCostDetail cd = MCostDetail.getMovement(as, mLine.getM_Product_ID(), M_AttributeSetInstance_ID, 
					M_MovementLine_ID, 0, false, get_TrxName());
			if (cd != null)
				M_CostDetail_ID = cd.getM_CostDetail_ID();
			else {
				MCostHistory history = MCostHistory.get(getCtx(), getAD_Client_ID(), AD_Org_ID, mLine.getM_Product_ID(), 
						as.getM_CostType_ID(), as.getC_AcctSchema_ID(), ce.getCostingMethod(), ce.getM_CostElement_ID(),
						M_AttributeSetInstance_ID, dateAcct, get_TrxName());
				if (history != null)
					M_CostDetail_ID = history.getM_CostDetail_ID();
			} 
			
			if (M_CostDetail_ID > 0) {
				MCostDetail.periodClosedCheckForDocsAfterBackDateTrx(getAD_Client_ID(), as.getC_AcctSchema_ID(), 
						mLine.getM_Product_ID(), M_CostDetail_ID, dateAcct, get_TrxName());
			}
		}
		return true;
	}
	
	
	//##################### Start: T20 ##################
	// added by sysnova
 	MMovementLine line=null; //shyamal
 	/**
	 * Check if the accounting period is opened/closed
	 * 
	 * @author Muntasim
	 * @date 23 May 09
	 */
	private String isPeriodOpen() throws Exception {
		// Muntasim 20 May
		String isPeriodOpen = "";
		Timestamp DateTrx = getMovementDate();
		System.out.println("DateTrx::" + DateTrx);
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_MaterialMovement)) {
			isPeriodOpen = "Error : PeriodClosed ";

		}
		return isPeriodOpen;
	}

	// Code added by shyamal

	/**
	 * isProductAvailable
	 * 
	 * @author Muntasim
	 * @date 30 May 2009
	 * @return true/false
	 */
	public boolean isProductAvailable(MMovementLine line) {
		boolean isProductAvailable = false;

		boolean isASIMandatory = false;
		int M_Product_ID = line.getM_Product_ID();
		int M_Locator_ID = line.getM_Locator_ID();
		int AD_Org_ID = getAD_Org_ID();

		MProduct product = MProduct.get(getCtx(), M_Product_ID);
		if (product != null && product.isASIMandatory(isSOTrx())) {
			isASIMandatory = true;
		}
		// getM_AttributeSetInstance_ID()
		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");
		sql.append("SELECT" +
		// -- Product
				" s.M_Product_ID,p.Value," + // 1,2,3
				// -- Locator
				" s.M_Locator_ID, " + // 4
				// -- Storage
				" coalesce(sum(s.QtyOnHand), 0) AS QtyAvailable" + // 5
				// " FROM M_Storage s"+ //ayesha M_Storage to M_StorageOnHand
				" FROM M_StorageOnHand s" +

				" INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"
				+ " INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"
				+ " LEFT OUTER JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) "
				+
				// get data by organization and location
				" WHERE " + " s.AD_Org_ID=" + AD_Org_ID + " AND " + " s.M_Locator_ID=" + M_Locator_ID + " AND "
				+ " s.M_Product_ID=" + M_Product_ID + " AND " + " s.AD_Client_ID=" + AD_Client_ID + "");
		if (isASIMandatory) {
			sql.append(" AND s.M_AttributeSetInstance_ID=" + line.getM_AttributeSetInstance_ID() + "" + "");
		}
		sql.append(" GROUP BY s.M_Product_ID,p.Value,s.M_Locator_ID" + "");
		String avlQty_str = "";
		System.out.println("sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName()); /// get_TrxName() insteadof
																							/// null
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				avlQty_str = rs.getString(4);
				BigDecimal avlQty = new BigDecimal(avlQty_str);
				if (avlQty.compareTo(line.getMovementQty()) >= 0) {
					isProductAvailable = true;
				}
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		System.out.println("avlQty_str:" + avlQty_str + "isProductAvailable::" + isProductAvailable);
		return isProductAvailable;
	}

	/**
	 * @return true if is an outgoing transaction
	 */
	public boolean isSOTrx() {
		return line.getMovementQty().signum() < 0;
	}

	/**
	 * ifAdminKFG
	 * 
	 * @date 31 May 2009
	 * @return true/false
	 */
	public boolean isAdminKFG() {
		boolean isAdminKFG = false;
		int AD_User_ID = Env.getAD_User_ID(Env.getCtx());
		MUser mUser = new MUser(Env.getCtx(), AD_User_ID, get_TrxName());
		String userName = mUser.getNameOfUser(AD_User_ID);
		if (userName != null && userName.equals("AdminKFG")) {
			isAdminKFG = true;
		}
		return isAdminKFG;
	}

	/**
	 * ifNotPossibleIntUse
	 * 
	 * @date 30 May 2009
	 * @return true/false
	 */
	public boolean ifNotPossiblemove() {
		boolean ifNotPossiblemove = false;
		BigDecimal a = line.getMovementQty();
		if (line.getMovementQty().signum() == 0) // !isAdminKFG() &&
		{
			ifNotPossiblemove = true;
		}
		return ifNotPossiblemove;
	} //
	// ##################### End: T20 ####################

	// kfg-kfi diferent
	public boolean isPhysicalInventoryAdjustmentRole() {
		boolean isPhysicalInventoryAdjustment = false;
		int AD_Role_ID = Env.getAD_Role_ID(Env.getCtx());
		MRole mRole = new MRole(Env.getCtx(), AD_Role_ID, get_TrxName());
		String roleName = mRole.getName();
		/*
		 * Blocked for access from different server and different user 20-04-2014-Rifat
		 * 
		 * if(AD_Role_ID == 1000014) {
		 * System.out.println("Role:Physical Inventory Adjustment");
		 * isPhysicalInventoryAdjustment=true; }
		 */
		if (roleName.startsWith("Physical Inventory Adjustment")) {
			isPhysicalInventoryAdjustment = true;
		}
		return isPhysicalInventoryAdjustment;
	} //

	// ======by ayesha for std cost
	public BigDecimal getCurrentcost(MMovementLine line) {
		//
		int M_CostElement_ID = DB.getSQLValue(get_TrxName(),
				"SELECT M_CostElement_ID FROM M_CostElement WHERE Name='Material' and AD_Client_ID="
						+ getAD_Client_ID());
		if (M_CostElement_ID < 1) {
			throw new AdempiereException(Msg.getMsg(getCtx(), "Cost Element Material Not Found"));
		}
		BigDecimal cost = Env.ZERO;
		String sql = "select  coalesce((currentcostprice+currentcostpricell),0) from M_cost" + " where  ad_client_id = "
				+ line.getAD_Client_ID() + " and ad_org_id=" + line.getAD_Org_ID() + " and m_product_id= "
				+ line.getM_Product_ID() + " and M_CostElement_ID=" + M_CostElement_ID;

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, line.get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				cost = rs.getBigDecimal(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql, e);
		}
		return cost;
	}

	public BigDecimal getCurrentcostOrg(MMovementLine line, int AD_Org_ID) {
		//
		int M_CostElement_ID = DB.getSQLValue(get_TrxName(),
				"SELECT M_CostElement_ID FROM M_CostElement WHERE Name='Material' and AD_Client_ID="
						+ getAD_Client_ID());
		if (M_CostElement_ID < 1) {
			throw new AdempiereException(Msg.getMsg(getCtx(), "Cost Element Material Not Found"));
		}
		BigDecimal cost = Env.ZERO;
		String sql = "Select Coalesce((currentcostprice+currentcostpricell),0) from M_cost" + " where  ad_client_id = "
				+ line.getAD_Client_ID() + " and ad_org_id=" + AD_Org_ID + " and m_product_id= "
				+ line.getM_Product_ID() + " and M_CostElement_ID=" + M_CostElement_ID;

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, line.get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				cost = rs.getBigDecimal(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql, e);
		}
		return cost;
	}

	//end
}	//	MMovement

