/**
 * Licensed under the KARMA v.1 Law of Sharing. As others have shared freely to you, so shall you share freely back to us.
 * If you shall try to cheat and find a loophole in this license, then KARMA will exact your share.
 * and your worldly gain shall come to naught and those who share shall gain eventually above you.
 * In compliance with previous GPLv2.0 works of ComPiere USA, eEvolution MEXICO, iDempiere contributors and Mutlimage SLOVAKIA
 */
package org.libero.model;

import java.io.File;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Properties;
import java.util.StringTokenizer;
import java.util.TreeSet;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.exceptions.AdempiereException;
import org.adempiere.exceptions.DocTypeNotFoundException;
import org.adempiere.model.engines.CostDimension;
import org.compiere.model.MAcctSchema;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MAttributeSet;
import org.compiere.model.MAttributeSetInstance;
import org.compiere.model.MClient;
import org.compiere.model.MCost;
import org.compiere.model.MDocType;
import org.compiere.model.MLocator;
import org.compiere.model.MOrder;
import org.compiere.model.MOrderLine;
import org.compiere.model.MProduct;
import org.compiere.model.MProject;
import org.compiere.model.MResource;
import org.compiere.model.MStorageOnHand;
import org.compiere.model.MStorageReservation;
import org.compiere.model.MTable;
import org.compiere.model.MUOM;
import org.compiere.model.MWarehouse;
import org.compiere.model.ModelValidationEngine;
import org.compiere.model.ModelValidator;
import org.compiere.model.PO;
import org.compiere.model.POResultSet;
import org.compiere.model.Query;
import org.compiere.print.ReportEngine;
import org.compiere.process.DocAction;
import org.compiere.process.DocumentEngine;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.wf.MWFNode;
import org.compiere.wf.MWFNodeNext;
import org.compiere.wf.MWorkflow;
//import org.eevolution.model.I_PP_Order;
import org.libero.tables.I_PP_Order;
import org.eevolution.model.MPPProductBOM;
import org.eevolution.model.MPPProductBOMLine;
//import org.eevolution.model.X_PP_Order;
import org.libero.tables.X_PP_Order;
import org.libero.exceptions.BOMExpiredException;
import org.libero.exceptions.RoutingExpiredException; 
import org.libero.tables.I_PP_Order_BOMLine;
import org.libero.tables.I_PP_Order_Node; 
import org.libero.tables.X_PP_Order_Node_Asset;
import org.libero.tables.X_PP_Order_Node_Product;
import org.libero.model.MRequisition;
/**
 *  PP Order Model.
 *
 *  @author Victor Perez www.e-evolution.com     
 *  @author Teo Sarca, www.arhipac.ro
 */
//Start Ayesha@10/08/2020 for std cost
/****************SL-0001****************************
 *  Change MFG issue/recive Documents for Kazi food Standard Costing
 *  @Date 09 JuL 2017
 *  Rifat
 *  Reason: Add Cost element Std value during ISSUE/RECIEVE posing 
 *  Request From KFI consultant
 */
//end Ayesha@10/08/2020 for std cost
public class MPPOrder extends X_PP_Order implements DocAction
{
	private static final long serialVersionUID = 1L;
	private static CLogger log = CLogger.getCLogger(MPPOrder.class);
	/**
	 * get Manufacturing Order based in Sales Order ID
	 * @param ctx Context
	 * @param C_OrderLine_ID Sales Order Line
	 * @param trxName Transaction 
	 * @return Manufacturing Order
	 */
	public static MPPOrder forC_OrderLine_ID(Properties ctx, int C_OrderLine_ID, String trxName)
	{
		MOrderLine line = new MOrderLine(ctx,  C_OrderLine_ID, trxName);	
		return new Query(ctx, MPPOrder.Table_Name, COLUMNNAME_C_OrderLine_ID+"=? AND "+ COLUMNNAME_M_Product_ID+"=?", trxName)
								.setParameters(new Object[]{C_OrderLine_ID,line.getM_Product_ID()})
								.firstOnly();
	}
	
	/**
	 * Set QtyBatchSize and QtyBatchs using Workflow and QtyEntered
	 * @param ctx context
	 * @param order MO
	 * @param override if false, will set QtyBatchSize even if is already set (QtyBatchSize!=0)
	 */
	public static void updateQtyBatchs(Properties ctx, I_PP_Order order, boolean override)
	{
		BigDecimal qtyBatchSize = order.getQtyBatchSize();
		if (qtyBatchSize.signum() == 0 || override)
		{
			int AD_Workflow_ID = order.getAD_Workflow_ID();
			// No workflow entered, or is just a new record:
			if (AD_Workflow_ID <= 0)
				return;
	
			MWorkflow wf = MWorkflow.get(ctx, AD_Workflow_ID);
			qtyBatchSize = wf.getQtyBatchSize().setScale(0, RoundingMode.UP); 
			order.setQtyBatchSize(qtyBatchSize);
		}
		
		BigDecimal QtyBatchs;
		if (qtyBatchSize.signum() == 0)
			QtyBatchs = Env.ONE;
		else
			QtyBatchs = order.getQtyOrdered().divide(qtyBatchSize , 0, BigDecimal.ROUND_UP); 
		order.setQtyBatchs(QtyBatchs);
	}
	
	/**
	 * get if Component is Available
	 * @param MPPOrdrt Manufacturing order
	 * @param ArrayList Issues
	 * @param minGuaranteeDate Guarantee Date
	 * @return true when the qty available is enough
	 */
	public static boolean isQtyAvailable(MPPOrder order ,ArrayList[][] issue, Timestamp minGuaranteeDate)
	{
		boolean isCompleteQtyDeliver = false;
		for(int i = 0; i < issue.length; i++ )
		{
			KeyNamePair key = (KeyNamePair) issue[i][0].get(0);
			boolean isSelected = key.getName().equals("Y"); 
			if (key == null || !isSelected)
			{
				continue;
			}
			
			String value = (String)issue[i][0].get(2);
			KeyNamePair productkey = (KeyNamePair) issue[i][0].get(3);			
			int M_Product_ID = productkey.getKey();
			BigDecimal qtyToDeliver = (BigDecimal)issue[i][0].get(4);	
			BigDecimal qtyScrapComponent = (BigDecimal) issue[i][0].get(5);	
		
			MProduct product = MProduct.get(order.getCtx(), M_Product_ID);
			if (product != null && product.isStocked()) 
			{
				int M_AttributeSetInstance_ID = 0;
				if (value == null && isSelected)
				{
					M_AttributeSetInstance_ID = (Integer)key.getKey();
				}
				else if (value != null && isSelected) 
				{
					int PP_Order_BOMLine_ID =  (Integer)key.getKey();
					if(PP_Order_BOMLine_ID > 0)
					{
						MPPOrderBOMLine orderBOMLine  = new MPPOrderBOMLine(order.getCtx(), PP_Order_BOMLine_ID, order.get_TrxName());
						//Validate if AttributeSet generate instance
						M_AttributeSetInstance_ID = orderBOMLine.getM_AttributeSetInstance_ID();
					}
				}
				
				MStorageOnHand[] storages = MPPOrder.getStorages(order.getCtx(),
						M_Product_ID,
						order.getM_Warehouse_ID(),
						 M_AttributeSetInstance_ID,
						//minGuaranteeDate, order.get_TrxName());
						minGuaranteeDate, order.get_TrxName(),0); //Std cost
				
				if (M_AttributeSetInstance_ID == 0)
				{					
					BigDecimal toIssue = qtyToDeliver.add(qtyScrapComponent);
					for (MStorageOnHand storage : storages) 
					{
						//	TODO Selection of ASI
						if (storage.getQtyOnHand().signum() == 0)
							continue;
						BigDecimal issueActual = toIssue.min(storage.getQtyOnHand());
						toIssue = toIssue.subtract(issueActual);
						if (toIssue.signum() <= 0)
							break;
					}
				}
				else
				{
					BigDecimal qtydelivered = qtyToDeliver;
					qtydelivered.setScale(4, BigDecimal.ROUND_HALF_UP);
					qtydelivered = Env.ZERO;
				}
		
				BigDecimal onHand = Env.ZERO;
				for (MStorageOnHand storage : storages)
				{
					onHand = onHand.add(storage.getQtyOnHand());
				}
		
				isCompleteQtyDeliver = onHand.compareTo(qtyToDeliver.add(qtyScrapComponent)) >= 0;
				if (!isCompleteQtyDeliver)
					break;
				
			}
		} // for each line
	
		return isCompleteQtyDeliver;
	}
	
	public static MStorageOnHand[] getStorages(
			Properties ctx,
			int M_Product_ID,
			int M_Warehouse_ID,
			int M_ASI_ID,
			//Timestamp minGuaranteeDate, String trxName)
			Timestamp minGuaranteeDate, String trxName,int M_Locator_ID)//std cost
	{
		minGuaranteeDate=null;//std cost
		MProduct product = MProduct.get(ctx, M_Product_ID);
		if (product != null && product.isStocked())
		{
			//Validate if AttributeSet of product generated instance
			if(product.getM_AttributeSetInstance_ID() == 0)
			{	
				String MMPolicy = product.getMMPolicy();
				return MStorageOnHand.getWarehouse(ctx,
						M_Warehouse_ID,
						M_Product_ID,
						M_ASI_ID ,
						minGuaranteeDate,
						MClient.MMPOLICY_FiFo.equals(MMPolicy), // FiFo
						true, // positiveOnly
						//Start Ayesha@10/08/2020 for std cost
						//0, // M_Locator_ID Rifat Blocked for issue and recevie e in Specific locator
						M_Locator_ID, // M_Locator_ID
						//end Ayesha@10/08/2020 for std cost
						trxName
				);
			}
			else
			{
				//TODO: vpj-cd Create logic to get storage that matched with attribute set that not create instances
				String MMPolicy = product.getMMPolicy();
				return MStorageOnHand.getWarehouse(ctx,
						M_Warehouse_ID,
						M_Product_ID,
						0 ,
						minGuaranteeDate,
						MClient.MMPOLICY_FiFo.equals(MMPolicy), // FiFo
						true, // positiveOnly
						//Start Ayesha@10/08/2020 for std cost
						//0, // M_Locator_IDRifat Blocked for issue and recevie e in Specific locator
						M_Locator_ID, // M_Locator_ID
						//end Ayesha@10/08/2020 for std cost
						trxName
				);
			}

		}
		else
		{
			return new MStorageOnHand[0];
		}
	}


	/**************************************************************************
	 *  Default Constructor
	 *  @param ctx context
	 *  @param  PP_Order_ID    order to load, (0 create new order)
	 */
	public MPPOrder(Properties ctx, int PP_Order_ID, String trxName)
	{
		super(ctx, PP_Order_ID, trxName);
		//  New
		if (PP_Order_ID == 0)
		{
			setDefault();
		}
	} //	PP_Order

	/**************************************************************************
	 *  Project Constructor
	 *  @param  project Project to create Order from
	 * 	@param	DocSubTypeSO if SO DocType Target (default DocSubTypeSO_OnCredit)
	 */
	public MPPOrder(MProject project, int PP_Product_BOM_ID, int AD_Workflow_ID)
	{
		this(project.getCtx(), 0, project.get_TrxName());
		setAD_Client_ID(project.getAD_Client_ID());
		setAD_Org_ID(project.getAD_Org_ID());
		setC_Campaign_ID(project.getC_Campaign_ID());
		setC_Project_ID(project.getC_Project_ID());
		setDescription(project.getName());
		setLine(10);
		setPriorityRule(MPPOrder.PRIORITYRULE_Medium);
		if (project.getDateContract() == null)
			throw new IllegalStateException("Date Contract is mandatory for Manufacturing Order.");
		if (project.getDateFinish() == null)
			throw new IllegalStateException("Date Finish is mandatory for Manufacturing Order.");
		
		Timestamp ts = project.getDateContract();
		Timestamp df= project.getDateContract();
		
		if (ts != null) setDateOrdered(ts);
		if (ts != null) this.setDateStartSchedule(ts);
		ts = project.getDateFinish();
		if (df != null) setDatePromised(df);
		setM_Warehouse_ID(project.getM_Warehouse_ID());
		setPP_Product_BOM_ID(PP_Product_BOM_ID);
		setAD_Workflow_ID(AD_Workflow_ID);
		setQtyEntered(Env.ONE);
		setQtyOrdered(Env.ONE);
		MPPProductBOM bom = new MPPProductBOM(project.getCtx(), PP_Product_BOM_ID, project.get_TrxName());
		MProduct product = MProduct.get(project.getCtx(), bom.getM_Product_ID());
		setC_UOM_ID(product.getC_UOM_ID());
		
		setM_Product_ID(bom.getM_Product_ID());
		
		String where = MResource.COLUMNNAME_IsManufacturingResource   +" = 'Y' AND "+ 
					   MResource.COLUMNNAME_ManufacturingResourceType +" = '" + MResource.MANUFACTURINGRESOURCETYPE_Plant + "' AND " +
					   MResource.COLUMNNAME_M_Warehouse_ID + " = " + project.getM_Warehouse_ID();
		MResource resoruce = (MResource) MTable.get(project.getCtx(), MResource.Table_ID).getPO( where , project.get_TrxName());
		if (resoruce == null)
			throw new IllegalStateException("Resource is mandatory.");
		setS_Resource_ID(resoruce.getS_Resource_ID());
	} //	MOrder

	/**
	 *  Load Constructor
	 *  @param ctx context
	 *  @param rs result set record
	 */
	public MPPOrder(Properties ctx, ResultSet rs, String trxName)
	{
		super(ctx, rs, trxName);
	} //	MOrder

	/**
	 * @return Open Qty (Ordered - Delivered - Scrap)
	 */
	public BigDecimal getQtyOpen()
	{
		return getQtyOrdered().subtract(getQtyDelivered()).subtract(getQtyScrap());
	}

	/**
	 * Get BOM Lines of PP Order
	 * @param requery
	 * @return Order BOM Lines
	 */
	public MPPOrderBOMLine[] getLines(boolean requery)
	{
		if (m_lines != null && !requery)
		{
			set_TrxName(m_lines, get_TrxName());
			return m_lines;
		}
		String whereClause = MPPOrderBOMLine.COLUMNNAME_PP_Order_ID+"=?";
		List<MPPOrderBOMLine> list = new Query(getCtx(), MPPOrderBOMLine.Table_Name, whereClause, get_TrxName())
										.setParameters(new Object[]{getPP_Order_ID()})
										.setOrderBy(MPPOrderBOMLine.COLUMNNAME_Line)
										.list();
		m_lines = list.toArray(new MPPOrderBOMLine[list.size()]);
		return m_lines;
	}
	private MPPOrderBOMLine[] m_lines = null;

	/**
	 * Get Order BOM Lines
	 * @return Order BOM Lines
	 */
	public MPPOrderBOMLine[] getLines()
	{
		return getLines(true);
	}
	
	public void setC_DocTypeTarget_ID(String docBaseType)
	{
		if(getC_DocTypeTarget_ID() > 0)
			return;
					
		MDocType[] doc = MDocType.getOfDocBaseType(getCtx(), docBaseType);	
		if(doc == null)
		{
			throw new DocTypeNotFoundException(docBaseType, "");
		}
		else
		{	
			setC_DocTypeTarget_ID(doc[0].get_ID());
		}
	}

	@Override
	public void setProcessed(boolean processed)
	{
		super.setProcessed(processed);
		
		// Update DB:
		if (get_ID() <= 0)
			return;
		final String sql = "UPDATE PP_Order SET Processed=? WHERE PP_Order_ID=?";
		DB.executeUpdateEx(sql, new Object[]{processed, get_ID()}, get_TrxName());
	} //	setProcessed

	@Override
	protected boolean beforeSave(boolean newRecord)
	{
		if (getAD_Client_ID() == 0)
		{
			m_processMsg = "AD_Client_ID = 0";
			return false;
		}
		if (getAD_Org_ID() == 0)
		{
			int context_AD_Org_ID = Env.getAD_Org_ID(getCtx());
			if (context_AD_Org_ID == 0) {
				m_processMsg = "AD_Org_ID = 0";
				return false;
			}
			setAD_Org_ID(context_AD_Org_ID);
			log.warning("beforeSave - Changed Org to Context=" + context_AD_Org_ID);
		}
		if (getM_Warehouse_ID() == 0)
		{
			int ii = Env.getContextAsInt(getCtx(), "#M_Warehouse_ID");
			if (ii != 0)
			{
				setM_Warehouse_ID(ii);
			}
		}
		// If UOM not filled, get it from Product
		if (getC_UOM_ID() <= 0 && getM_Product_ID() > 0)
		{
			setC_UOM_ID(getM_Product().getC_UOM_ID());
		}
		// If DateFinishSchedule is not filled, use DatePromised
		if (getDateFinishSchedule() == null)
		{
			setDateFinishSchedule(getDatePromised());
		}
		
		// Order Stock
		
		//Start Ayesha@10/08/2020 for std cost		
		/**
		 * Rifat Stop for not added qty in m_storageonhand when save MO
		if( is_ValueChanged(MPPOrder.COLUMNNAME_QtyDelivered)
				|| is_ValueChanged(MPPOrder.COLUMNNAME_QtyOrdered))
		{	
			orderStock();
		}
		//Rifat End*/
		//end Ayesha@10/08/2020 for std cost
		
		updateQtyBatchs(getCtx(), this, false);

		return true;
	}

	@Override
	protected boolean afterSave(boolean newRecord, boolean success)
	{
		if (!success)
		{
			return false;
		}
		
		if(MPPOrder.DOCACTION_Close.equals(getDocAction())
				|| MPPOrder.DOCACTION_Void.equals(getDocAction()))
		{
			return true;
		}
		
		if( is_ValueChanged(MPPOrder.COLUMNNAME_QtyEntered) && !isDelivered())
		{	
				deleteWorkflowAndBOM();
				explosion();
		}
		if( is_ValueChanged(MPPOrder.COLUMNNAME_QtyEntered) && isDelivered())
		{
			throw new AdempiereException("Cannot Change Quantity, Only for Draft or In-Progess Status"); // 
		}
		
		if (!newRecord)
		{
			return success;
		}
		
		explosion();
		return true;
	} //	beforeSave

	@Override
	protected boolean beforeDelete()
	{
		// OrderBOMLine
		if (getDocStatus().equals(DOCSTATUS_Drafted) || getDocStatus().equals(DOCSTATUS_InProgress))
		{
			String whereClause = "PP_Order_ID=? AND AD_Client_ID=?";
			Object[] params = new Object[]{get_ID(), getAD_Client_ID()};
			//
			deletePO(MPPOrderCost.Table_Name, whereClause, params);
			deleteWorkflowAndBOM();
		}
		
		// Un-Order Stock
		setQtyOrdered(Env.ZERO);
		orderStock();

		return true;
	} //	beforeDelete
	
	private void deleteWorkflowAndBOM()
	{
		// New record, nothing to do
		if (get_ID() <= 0)
		{
			return;
		}
		//
		String whereClause = "PP_Order_ID=? AND AD_Client_ID=?";
		Object[] params = new Object[]{get_ID(), getAD_Client_ID()};
		// Reset workflow start node
		DB.executeUpdateEx("UPDATE PP_Order_Workflow SET PP_Order_Node_ID=NULL WHERE "+whereClause, params, get_TrxName());
		// Delete workflow:
		deletePO(X_PP_Order_Node_Asset.Table_Name, whereClause, params);
		deletePO(X_PP_Order_Node_Product.Table_Name, whereClause, params);
		deletePO(MPPOrderNodeNext.Table_Name, whereClause, params);
		deletePO(MPPOrderNode.Table_Name, whereClause, params);
		deletePO(MPPOrderWorkflow.Table_Name, whereClause, params);
		// Delete BOM:
		deletePO(MPPOrderBOMLine.Table_Name, whereClause, params);
		deletePO(MPPOrderBOM.Table_Name, whereClause, params);
		
	}

	public boolean processIt(String processAction)
	{
		m_processMsg = null;
		DocumentEngine engine = new DocumentEngine(this, getDocStatus());
		return engine.processIt(processAction, getDocAction());
	} //	processIt

	/**	Process Message 			*/
	private String m_processMsg = null;
	/**	Just Prepared Flag			*/
	private boolean m_justPrepared = false;

	public boolean unlockIt()
	{
		log.info(toString());
		setProcessing(false);
		return true;
	} //	unlockIt

	public boolean invalidateIt()
	{
		log.info(toString());
		setDocAction(DOCACTION_Prepare);
		return true;
	} //	invalidateIt

	public String prepareIt()
	{
		log.info(toString());
		
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_BEFORE_PREPARE);
		if (m_processMsg != null)
			return DocAction.STATUS_Invalid;

		//	Lines
		MPPOrderBOMLine[] lines = getLines(true);
		if (lines.length == 0)
		{
			m_processMsg = "@NoLines@";
			return DocAction.STATUS_Invalid;
		}

		//	Cannot change Std to anything else if different warehouses
		if (getC_DocType_ID() != 0)
		{
			for (int i = 0; i < lines.length; i++)
			{
				if (lines[i].getM_Warehouse_ID() != getM_Warehouse_ID())
				{
					log.warning("different Warehouse " + lines[i]);
					m_processMsg = "@CannotChangeDocType@";
					return DocAction.STATUS_Invalid;
				}
			}
		}

		//	New or in Progress/Invalid
		if (DOCSTATUS_Drafted.equals(getDocStatus())
				|| DOCSTATUS_InProgress.equals(getDocStatus())
				|| DOCSTATUS_Invalid.equals(getDocStatus())
				|| getC_DocType_ID() == 0)
		{
			setC_DocType_ID(getC_DocTypeTarget_ID());
		}

		String docBaseType = MDocType.get(getCtx(), getC_DocType_ID()).getDocBaseType();
		if (MDocType.DOCBASETYPE_QualityOrder.equals(docBaseType))
		{
			; // nothing
		}
		// ManufacturingOrder, MaintenanceOrder
		else
		{
			reserveStock(lines);
			orderStock();
		}
		
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_AFTER_PREPARE);
		if (m_processMsg != null)
			return DocAction.STATUS_Invalid;

		m_justPrepared = true;
		return DocAction.STATUS_InProgress;
	} //	prepareIt

	private void orderStock()
	{
		MProduct product = getM_Product();
		if (!product.isStocked())
		{
			return;
		}
		//Start Ayesha@10/08/2020 for std cost	
		/**
		 * Rifat write to stop update m_storageonhand to disscuss with Moin sir
		 * it creates inventory (-)ve
		 * 
		 */
		if (product.isStocked())
		{
			return;// nothing do for items and non-items product
		}// end rifat
		
		//end Ayesha@10/08/2020 for std cost	
		
		BigDecimal target = getQtyOrdered();
		BigDecimal difference = target.subtract(getQtyReserved()).subtract(getQtyDelivered());
		if (difference.signum() == 0)
		{
			return ;
		}
		BigDecimal ordered = difference;
		
		//Start Ayesha@10/08/2020 for std cost	
		//int M_Locator_ID = getM_Locator_ID(ordered);
		/********Rifat Added********SL-0001****************************/
		//int M_Locator_ID = getM_Locator_ID(ordered);
		MPPOrder order = new MPPOrder(Env.getCtx(), getPP_Order_ID(), get_TrxName());
		int M_Locator_ID = getM_Locator_ID(ordered,order);
		/********Rifat END********SL-0001****************************/
		//end Ayesha@10/08/2020 for std cost	
		
		// Necessary to clear order quantities when called from closeIt - 4Layers
		if (DOCACTION_Close.equals(getDocAction()))
		{
			if (!MStorageOnHand.add(getCtx(), getM_Warehouse_ID(), M_Locator_ID,
					getM_Product_ID(), getM_AttributeSetInstance_ID(), ordered, get_TrxName()))
			{
				throw new AdempiereException();
			}
		}
		else
		{
			//	Update Storage
			if (!MStorageOnHand.add(getCtx(), getM_Warehouse_ID(), M_Locator_ID,
					getM_Product_ID(), getM_AttributeSetInstance_ID(), ordered, get_TrxName()))
			{
				throw new AdempiereException();
			}
		}

		setQtyReserved(getQtyReserved().add(difference));
	}

	/**
	 * Reserve Inventory.
	 * @param lines order lines (ordered by M_Product_ID for deadlock prevention)
	 * @return true if (un) reserved
	 */
	private void reserveStock(MPPOrderBOMLine[] lines)
	{
		//	Always check and (un) Reserve Inventory		
		for (MPPOrderBOMLine line : lines)
		{
			line.reserveStock();
			line.saveEx(get_TrxName());
		}
	} //	reserveStock

	public boolean approveIt()
	{
		log.info("approveIt - " + toString());
		MDocType doc = MDocType.get(getCtx(), getC_DocType_ID());
		if (doc.getDocBaseType().equals(MDocType.DOCBASETYPE_QualityOrder))
		{
			String whereClause = COLUMNNAME_PP_Product_BOM_ID+"=? AND "+COLUMNNAME_AD_Workflow_ID+"=?";
			MQMSpecification qms = new Query(getCtx(), MQMSpecification.Table_Name, whereClause, get_TrxName())
										.setParameters(new Object[]{getPP_Product_BOM_ID(), getAD_Workflow_ID()})
										.firstOnly();
			return qms != null ? qms.isValid(getM_AttributeSetInstance_ID()) : true;
		}
		else
		{
			setIsApproved(true);
		}

		return true;
	} //	approveIt

	public boolean rejectIt()
	{
		log.info("rejectIt - " + toString());
		setIsApproved(false);
		return true;
	} //	rejectIt

	public String completeIt()
	{
		//	Just prepare
		if (DOCACTION_Prepare.equals(getDocAction()))
		{
			setProcessed(false);
			return DocAction.STATUS_InProgress;
		}

		//	Re-Check
		if (!m_justPrepared)
		{
			String status = prepareIt();
			if (!DocAction.STATUS_InProgress.equals(status))
				return status;
		}

		m_processMsg = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_BEFORE_COMPLETE);
		if (m_processMsg != null)
		{
			return DocAction.STATUS_Invalid;
		}
		
		//	Implicit Approval
		if (!isApproved())
		{
			approveIt();
		}
		
		//createStandardCosts(); rifat block 24 jan 2022 discuss with moin Sir and Shohorab bhai
				
		//Create the Activity Control
		autoReportActivities();

		//setProcessed(true);
		setDocAction(DOCACTION_Close);

		String valid = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_AFTER_COMPLETE);
		if (valid != null)
		{
			m_processMsg = valid;
			return DocAction.STATUS_Invalid;
		}
		return DocAction.STATUS_Completed;
	} //	completeIt

	/**
	 * Check if the Quantity from all BOM Lines is available (QtyOnHand >= QtyRequired)
	 * @return true if entire Qty is available for this Order 
	 */
	public boolean isAvailable()
	{
		String whereClause = "QtyOnHand >= QtyRequired AND PP_Order_ID=?";
		boolean available = new Query(getCtx(), "RV_PP_Order_Storage", whereClause, get_TrxName())
										.setParameters(new Object[]{get_ID()})
										.match();
		return available;
	}

	public boolean voidIt()
	{
		log.info(toString());
		// Before Void
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this,ModelValidator.TIMING_BEFORE_VOID);
		if (m_processMsg != null)
			return false;
		
		if(isDelivered())
		{
			throw new AdempiereException("Cannot void this document because exist transactions"); //  
		}
		
		for(MPPOrderBOMLine line : getLines())
		{
			BigDecimal old = line.getQtyRequired();
			if (old.signum() != 0)
			{
				line.addDescription(Msg.parseTranslation(getCtx(), "@Voided@ @QtyRequired@ : (" + old + ")"));
				line.setQtyRequired(Env.ZERO);
				line.saveEx(get_TrxName());
			}
		}
		
		getMPPOrderWorkflow().voidActivities();
		
		BigDecimal old = getQtyOrdered();
		if (old.signum() != 0)
		{	
			addDescription(Msg.parseTranslation(getCtx(),"@Voided@ @QtyOrdered@ : (" + old + ")"));
			setQtyOrdered(Env.ZERO);
			setQtyEntered(Env.ZERO);
			saveEx(get_TrxName());
		}	
		
		orderStock(); // Clear Ordered Quantities
		reserveStock(getLines()); //	Clear Reservations
		
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this,ModelValidator.TIMING_AFTER_VOID);
		if (m_processMsg != null)
			return false;
		
		//setProcessed(true);
		setDocAction(DOCACTION_None);
		return true;
	} //	voidIt

	public boolean closeIt()
	{
		log.info(toString());
		// Before Close
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this,ModelValidator.TIMING_BEFORE_CLOSE);
		if (m_processMsg != null)
			return false;
				
		if(MPPOrder.DOCSTATUS_Closed.equals(getDocStatus()))
			return true;
		
		if(!MPPOrder.DOCSTATUS_Completed.equals(getDocStatus()))
		{
			String DocStatus = completeIt();
			setDocStatus(DocStatus);
			setDocAction(MPPOrder.ACTION_None);
		}
		
		if(!isDelivered())
		{
			throw new AdempiereException("Cannot close this document because do not exist transactions"); // 
		}
			
		createVariances();
		
		for(MPPOrderBOMLine line : getLines())
		{
			BigDecimal old = line.getQtyRequired();
			if (old.compareTo(line.getQtyDelivered()) != 0)
			{	
				line.setQtyRequired(line.getQtyDelivered());
				line.addDescription(Msg.parseTranslation(getCtx(), "@closed@ @QtyRequired@ (" + old + ")"));
				line.saveEx(get_TrxName());
			}	
		}
		
		//Close all the activity do not reported
		/**rifat block 24 jan 2022 discuss with moin Sir and Shohorab bhai
		MPPOrderWorkflow m_order_wf = getMPPOrderWorkflow(); 
		m_order_wf.closeActivities(m_order_wf.getLastNode(getAD_Client_ID()), getDateFinish(),false);
		*/
		BigDecimal old = getQtyOrdered();
		if (old.signum() != 0)
		{	
			addDescription(Msg.parseTranslation(getCtx(),"@closed@ @QtyOrdered@ : (" + old + ")"));
			setQtyOrdered(getQtyDelivered());
			saveEx(get_TrxName());
		}	
	
		orderStock(); // Clear Ordered Quantities
		reserveStock(getLines()); //	Clear Reservations
		
		setDocStatus(DOCSTATUS_Closed);
		//setProcessed(true);
		setDocAction(DOCACTION_None);
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this,ModelValidator.TIMING_AFTER_CLOSE);
		if (m_processMsg != null)
			return false;
		return true;
	} //	closeIt

	public boolean reverseCorrectIt()
	{
		log.info("reverseCorrectIt - " + toString());
		return voidIt();
	} //	reverseCorrectionIt

	public boolean reverseAccrualIt()
	{
		log.info("reverseAccrualIt - " + toString());
		return false;
	} //	reverseAccrualIt

	public boolean reActivateIt()
	{
		// After reActivate
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this,ModelValidator.TIMING_AFTER_REACTIVATE);
		if (m_processMsg != null)
			return false;
		if(isDelivered())
			throw new AdempiereException("Cannot re activate this document because exist transactions"); // 
		
		setDocAction(DOCACTION_Complete);
		setProcessed(false);
		return true;
	} //	reActivateIt

	public int getDoc_User_ID()
	{
		return getPlanner_ID();
	} //	getDoc_User_ID

	public BigDecimal getApprovalAmt()
	{
		return Env.ZERO;
	} //	getApprovalAmt

	public int getC_Currency_ID()
	{
		return 0;
	}

	public String getProcessMsg()
	{
		return m_processMsg;
	}

	public String getSummary()
	{
		return "" + getDocumentNo() + "/" + getDatePromised();
	}

	public File createPDF()
	{
		try {
			File temp = File.createTempFile(get_TableName() + get_ID() + "_", ".pdf");
			return createPDF(temp);
		}
		catch (Exception e) {
			log.severe("Could not create PDF - " + e.getMessage());
		}
		return null;
	} //	getPDF

	/**
	 * 	Create PDF file
	 *	@param file output file
	 *	@return file if success
	 */
	public File createPDF(File file)
	{
		ReportEngine re = ReportEngine.get(getCtx(), ReportEngine.MANUFACTURING_ORDER, getPP_Order_ID());
		if (re == null)
			return null;
		return re.getPDF(file);
	} //	createPDF

	/**
	 * 	Get Document Info
	 *	@return document info (untranslated)
	 */
	public String getDocumentInfo()
	{
		MDocType dt = MDocType.get(getCtx(), getC_DocType_ID());
		return dt.getName() + " " + getDocumentNo();
	} //	getDocumentInfo
	
	private void deletePO(String tableName, String whereClause, Object[] params)
	{
		POResultSet<PO> rs = new Query(getCtx(), tableName, whereClause, get_TrxName())
									.setParameters(params)
									.scroll();
		try
		{
			while(rs.hasNext())
			{
				rs.next().deleteEx(true);
			}
		}
		finally
		{
			rs.close();
		}
	}
	
	/**
	 * 	Set Qty Entered/Ordered.
	 * 	Use this Method if the Line UOM is the Product UOM 
	 *	@param Qty QtyOrdered/Entered
	 */
	public void setQty (BigDecimal Qty)
	{
		super.setQtyEntered (Qty);
		super.setQtyOrdered (getQtyEntered());
	}	//	setQty
	
	/**
	 * 	Set Qty Entered - enforce entered UOM 
	 *	@param QtyEntered
	 */
	public void setQtyEntered (BigDecimal QtyEntered)
	{
		if (QtyEntered != null && getC_UOM_ID() != 0)
		{
			int precision = MUOM.getPrecision(getCtx(), getC_UOM_ID());
			QtyEntered = QtyEntered.setScale(precision, BigDecimal.ROUND_HALF_UP);
		}
		super.setQtyEntered (QtyEntered);
	}	//	setQtyEntered

	/**
	 * 	Set Qty Ordered - enforce Product UOM 
	 *	@param QtyOrdered
	 */
	public void setQtyOrdered (BigDecimal QtyOrdered)
	{
		if (QtyOrdered != null)
		{
			int precision = getM_Product().getUOMPrecision();
			QtyOrdered = QtyOrdered.setScale(precision, BigDecimal.ROUND_HALF_UP);
		}
		super.setQtyOrdered(QtyOrdered);
	}	//	setQtyOrdered
	
//	@Override
	public MProduct getM_Product()
	{
		return MProduct.get (getCtx(), getM_Product_ID());
	}	//	getProduct
	
	public MPPOrderBOM getMPPOrderBOM()
	{
		final String whereClause = MPPOrderBOM.COLUMNNAME_PP_Order_ID+"=?";
		return new Query(getCtx(), MPPOrderBOM.Table_Name, whereClause, get_TrxName())
				.setParameters(new Object[]{getPP_Order_ID()})
				.firstOnly();
	}
	
	private MPPOrderWorkflow m_PP_Order_Workflow = null;
	public static int count_MR;
	public MPPOrderWorkflow getMPPOrderWorkflow()
	{
		if (m_PP_Order_Workflow != null)
		{
			return m_PP_Order_Workflow;
		}
		final String whereClause = MPPOrderWorkflow.COLUMNNAME_PP_Order_ID+"=?";
		m_PP_Order_Workflow = new Query(getCtx(), MPPOrderWorkflow.Table_Name, whereClause, get_TrxName())
				.setParameters(new Object[]{getPP_Order_ID()})
				.firstOnly();
		return m_PP_Order_Workflow;
	}
	
	/**
	 * Create PP_Order_BOM from PP_Product_BOM.
	 * Create PP_Order_Workflow from AD_Workflow.
	 */
	private void explosion()
	{
		// Create BOM Head
		final MPPProductBOM PP_Product_BOM = MPPProductBOM.get(getCtx(), getPP_Product_BOM_ID());
		//iterate Product BOM components as more Parent tab records
		
		// Product from Order should be same as product from BOM - teo_sarca [ 2817870 ] 
		if (getM_Product_ID() != PP_Product_BOM.getM_Product_ID())
		{
			throw new AdempiereException("@NotMatch@ @PP_Product_BOM_ID@ , @M_Product_ID@");
		}
		// Product BOM Configuration should be verified - teo_sarca [ 2817870 ]
		final MProduct product = MProduct.get(getCtx(), PP_Product_BOM.getM_Product_ID());
		if (!product.isVerified())
		{
			throw new AdempiereException("Product BOM Configuration not verified. Please verify the product first - "+product.getValue()); // 
		}
		if (PP_Product_BOM.isValidFromTo(getDateStartSchedule()))
		{
			MPPOrderBOM PP_Order_BOM = new MPPOrderBOM(PP_Product_BOM, getPP_Order_ID(), get_TrxName());
			PP_Order_BOM.setAD_Org_ID(getAD_Org_ID());
			PP_Order_BOM.saveEx(get_TrxName());

			expandBOM(PP_Product_BOM, PP_Order_BOM, getQtyOrdered());
		} // end if From / To parent
		else
		{
			throw new BOMExpiredException(PP_Product_BOM, getDateStartSchedule());
		}

		// Create Workflow (Routing & Process)
		final MWorkflow AD_Workflow = MWorkflow.get(getCtx(), getAD_Workflow_ID());
		// Workflow should be validated first - teo_sarca [ 2817870 ]
		if (!AD_Workflow.isValid())
		{
			throw new AdempiereException("Routing is not valid. Please validate it first - "+AD_Workflow.getValue()); // 
		}
		if (AD_Workflow.isValidFromTo(getDateStartSchedule()))
		{
			MPPOrderWorkflow PP_Order_Workflow = new MPPOrderWorkflow(AD_Workflow, get_ID(), get_TrxName());
			PP_Order_Workflow.setAD_Org_ID(getAD_Org_ID());
			PP_Order_Workflow.saveEx(get_TrxName());
			for (MWFNode AD_WF_Node : AD_Workflow.getNodes(false, getAD_Client_ID()))
			{
				if (AD_WF_Node.isValidFromTo(getDateStartSchedule()))
				{
					MPPOrderNode PP_Order_Node = new MPPOrderNode(AD_WF_Node, PP_Order_Workflow,
															getQtyOrdered(),
															get_TrxName());
					PP_Order_Node.setAD_Org_ID(getAD_Org_ID());
					PP_Order_Node.saveEx(get_TrxName());
					
					for (MWFNodeNext AD_WF_NodeNext : AD_WF_Node.getTransitions(getAD_Client_ID()))
					{
						MPPOrderNodeNext nodenext = new MPPOrderNodeNext(AD_WF_NodeNext, PP_Order_Node);
						nodenext.setAD_Org_ID(getAD_Org_ID());
						nodenext.saveEx(get_TrxName());
					}// for NodeNext
					
					for (MPPWFNodeProduct wfnp : MPPWFNodeProduct.forAD_WF_Node_ID(getCtx(), AD_WF_Node.get_ID()))
					{
						MPPOrderNodeProduct nodeOrderProduct = new MPPOrderNodeProduct(wfnp, PP_Order_Node);
						nodeOrderProduct.setAD_Org_ID(getAD_Org_ID());
						nodeOrderProduct.saveEx(get_TrxName());
					}
					
					for (MPPWFNodeAsset wfna : MPPWFNodeAsset.forAD_WF_Node_ID(getCtx(), AD_WF_Node.get_ID()))
					{
						MPPOrderNodeAsset nodeorderasset = new MPPOrderNodeAsset(wfna, PP_Order_Node);
						nodeorderasset.setAD_Org_ID(getAD_Org_ID());
						nodeorderasset.saveEx(get_TrxName());
					}					
				}// for node 

			}
			// Update transitions nexts and set first node
			PP_Order_Workflow.getNodes(true); // requery
			for (MPPOrderNode orderNode : PP_Order_Workflow.getNodes(false, getAD_Client_ID()))
			{
				// set workflow start node
				if (PP_Order_Workflow.getAD_WF_Node_ID() == orderNode.getAD_WF_Node_ID())
				{
					PP_Order_Workflow.setPP_Order_Node_ID(orderNode.getPP_Order_Node_ID());
				}
				// set node next
				for (MPPOrderNodeNext next : orderNode.getTransitions(getAD_Client_ID()))
				{
					next.setPP_Order_Next_ID();
					next.saveEx(get_TrxName());
				}
			}
			PP_Order_Workflow.saveEx(get_TrxName());
		} // workflow valid from/to
		else
		{
			throw new RoutingExpiredException(AD_Workflow, getDateStartSchedule());
		}
	}
	/**
	 * Expand BOM and make requisition if any component is purchased.
	 * @param PP_Product_BOM
	 * @param PP_Order_BOM
	 */
	private void expandBOM(final MPPProductBOM PP_Product_BOM, MPPOrderBOM PP_Order_BOM, BigDecimal parentQty) {
		for (MPPProductBOMLine PP_Product_BOMline : PP_Product_BOM.getLines(true))
		{				
			MProduct product = (MProduct) PP_Product_BOMline.getM_Product();
			if (PP_Product_BOMline.isValidFromTo(getDateStartSchedule()))
			{
				//creating new children for PPOrderBOM
				MPPOrderBOMLine obl = new MPPOrderBOMLine(PP_Product_BOMline,
						getPP_Order_ID(), PP_Order_BOM.get_ID(),
						getM_Warehouse_ID(),
						get_TrxName());
				obl.setAD_Org_ID(getAD_Org_ID());
				obl.setM_Warehouse_ID(getM_Warehouse_ID());
				//Start Ayesha@10/08/2020 for std cost
				//obl.setM_Locator_ID(getM_Locator_ID());
				/********Rifat Added********SL-0001****************************/
				//PP_Order_BOMLine.setM_Locator_ID(getM_Locator_ID());//Original
				MPPOrder order = new MPPOrder(Env.getCtx(), getPP_Order_ID(), get_TrxName());
				int M_Locator_ID = getM_Locator_ID(Env.ZERO,order);
				obl.setM_Locator_ID(M_Locator_ID);
				/********Rifat END********SL-0001****************************/
				//end Ayesha@10/08/2020 for std cost
				
				obl.setQtyPlusScrap(parentQty);
				obl.saveEx(get_TrxName()); 
		 /*	DO NOT DO. LOW LEVEL requires each PP_Order to be handled separaete LEVEL to expand.
				//iterate BOM children -- relegate to multiple PPOrder parent product tabs
				MPPProductBOM bom = MPPProductBOM.getDefault(product, get_TrxName());
				if (bom!=null) {
					MPPOrderBOM moBOM = new MPPOrderBOM(bom, getPP_Order_ID(), get_TrxName());
					moBOM.setAD_Org_ID(getAD_Org_ID());
					moBOM.saveEx(get_TrxName());
					expandBOM(bom, moBOM, obl.getQtyRequired());
				}			*/	
				//createRequisitionIFpurchased(product, obl.getQtyRequired());// PShepetko - Issue #16
				
			} // end if valid From / To    
			else
			{
				log.fine("BOM Line skiped - "+PP_Product_BOMline);
			}
		} // end Create Order BOM
	}
	/**
	 * If product is purchased
	 * Passed to Create Requisition Model class
	 *  there QtyReserved.Availability is checked.
	 * @param product
	 */
	private void createRequisitionIFpurchased(MProduct product, BigDecimal qtyRequired) {
 		if (product.isPurchased()){
			log.finer("CLASS PPOrder.explosion product is purchased, check stock/creating requisition");
			
			MPPMRP mrp = new Query(Env.getCtx(),MPPMRP.Table_Name,MPPMRP.COLUMNNAME_PP_Order_ID+"=?",get_TrxName())
			.setParameters(getPP_Order_ID())
			.first();

			MRequisition req = new MRequisition(Env.getCtx(),0,get_TrxName());		
			//TODO getBPartner should be vendor not Order's
			req.create(mrp.get_ID(),qtyRequired, product.getM_Product_ID(), getC_OrderLine().getC_BPartner_ID(), getAD_Org_ID(), getPlanner_ID(), getDatePromised(), 
					getDescription()+"!!!", getM_Warehouse_ID(), getC_DocType_ID());
			//update PP_Order
			
			//counter to send back to CalculateMaterialPlan count_MR
			count_MR ++;
		}
	}
	
	/**
	 * Create Receipt Finish Good
	 * @param order
	 * @param movementDate
	 * @param qtyDelivered
	 * @param qtyToDeliver
	 * @param qtyScrap
	 * @param qtyReject
	 * @param M_Locator_ID
	 * @param M_AttributeSetInstance_ID
	 * @param IsCloseDocument
	 * @param trxName
	 */
	static public void createReceipt(MPPOrder order,
			Timestamp movementDate,
			BigDecimal qtyDelivered,
			BigDecimal qtyToDeliver, 
			BigDecimal qtyScrap,
			BigDecimal qtyReject,
			int M_Locator_ID,
			int M_AttributeSetInstance_ID)
	{
		
		if (qtyToDeliver.signum() != 0 || qtyScrap.signum() != 0 || qtyReject.signum() != 0)
		{
			MPPCostCollector.createCollector(
					order,															//MPPOrder
					order.getM_Product_ID(),										//M_Product_ID
					M_Locator_ID,													//M_Locator_ID
					M_AttributeSetInstance_ID,										//M_AttributeSetInstance_ID
					order.getS_Resource_ID(),										//S_Resource_ID
					0, 																//PP_Order_BOMLine_ID
					0,																//PP_Order_Node_ID
					MDocType.getDocType(MDocType.DOCBASETYPE_ManufacturingCostCollector), 	//C_DocType_ID
					MPPCostCollector.COSTCOLLECTORTYPE_MaterialReceipt,				//Production "+"
					movementDate,													//MovementDate
					qtyToDeliver, qtyScrap, qtyReject,								//qty,scrap,reject
					//Start Ayesha@10/08/2020 for std cost
					//0,Env.ZERO,0,Env.ZERO);											//durationSetup,duration
					0,Env.ZERO,false,													//durationSetup,duration, IsAddProduct 
					Env.ZERO,0 //Create MFGMove Documents for KFG Standard Costing Date 05 Nov 2019 Sysnova @ Rifat 
					);	
					//end Ayesha@10/08/2020 for std cost
		}

		order.setDateDelivered(movementDate);
		if (order.getDateStart() == null)
		{
			order.setDateStart(movementDate);
		}

		BigDecimal DQ = qtyDelivered;
		BigDecimal SQ = qtyScrap;
		BigDecimal OQ = qtyToDeliver;
		if (DQ.add(SQ).compareTo(OQ) >= 0)
		{
			order.setDateFinish(movementDate);
		}
		order.saveEx(order.get_TrxName());
	}
	
	//Start Ayesha@10/08/2020 for std cost
	/****************MV-0001************START****************
	 *  Create MFGMove Documents for KFG Standard Costing
	 *  @Date 05 Nov 2019
	 *  Sysnova @ Rifat 
	 *  Request From KFG consultant
	 */
	public static void createMove(MPPOrder order, int M_Product_ID,int M_Locator_ID,int PP_OrderBOMLine_ID,
			Timestamp movementdate,BigDecimal qtyMove,BigDecimal Availqty, MPPOrder ToOrder,int To_M_Locator_ID, int TO_PP_OrderBOMLine_ID,BigDecimal Day)
	{
		if (qtyMove.signum() <1)
			throw new AdempiereException("Should not happen Negative Or Zero MoveQty="+qtyMove);
		if (Availqty.signum() <1)
			throw new AdempiereException("Should not happen Negative Or Zero Availqty="+Availqty);
		String CostCollectorType = MPPCostCollector.COSTCOLLECTORTYPE_MaterialMove_Issue;
		String CostCollectorTypeR = MPPCostCollector.COSTCOLLECTORTYPE_MaterialMove_Receive;
		
		/*String sql = "SELECT M_Product_ID FROM M_Product "
				+ "WHERE AD_Client_ID=? AND Value='DOC Movement'";
		M_Product_ID = DB.getSQLValue(order.get_TrxName(), sql, order.getAD_Client_ID());
		if (M_Product_ID <1)
			throw new AdempiereException("Service Product 'DOC Movement' Not Found");
			*/
		//-----------------Move From----------------------
		MPPCostCollector Move_From = MPPCostCollector.createCollector (
				order, 															//MPPOrder
				M_Product_ID,													//M_Product_ID
				M_Locator_ID,													//M_Locator_ID
				0,																//M_AttributeSetInstance_ID
				order.getS_Resource_ID(),										//S_Resource_ID
				0,																//PP_Order_BOMLine_ID
				0,																//PP_Order_Node_ID
				MDocType.getDocType(MDocType.DOCBASETYPE_ManufacturingCostCollector),//C_DocType_ID,
				CostCollectorType, 												//Production "-"
				movementdate,													//MovementDate
				qtyMove, Env.ZERO, Env.ZERO,									//qty,scrap,reject
				0,Day,false,												//durationSetup,duration=totalProductioncompleteDays
				Availqty,0 //Create MFGMove Documents for KFG Standard Costing Date 05 Nov 2019 Sysnova @ Rifat 
		);
		//-----------------Move TO----------------------
		CostCollectorType = MPPCostCollector.COSTCOLLECTORTYPE_MaterialMove_Receive;
		MPPCostCollector Move_TO = MPPCostCollector.createCollector (
				ToOrder, 															//MPPOrder
				M_Product_ID,													//M_Product_ID
				To_M_Locator_ID,													//M_Locator_ID
				0,																//M_AttributeSetInstance_ID
				ToOrder.getS_Resource_ID(),										//S_Resource_ID
				0,																//PP_Order_BOMLine_ID
				0,																//PP_Order_Node_ID
				MDocType.getDocType(MDocType.DOCBASETYPE_ManufacturingCostCollector), 	//C_DocType_ID,
				CostCollectorTypeR, 												//Production "-"
				movementdate,													//MovementDate
				qtyMove, Env.ZERO, Availqty,										//qty,scrap,reject
				0,Day,false													//durationSetup,duration=totalProductioncompleteDays
				,Env.ZERO,Move_From.get_ID() //Create MFGMove Documents for KFG Standard Costing Date 05 Nov 2019 Sysnova @ Rifat 
				
		);
		
		Move_From.setPP_Cost_CollectorFrom_ID(Move_TO.get_ID());
		Move_From.saveEx();
		
		
	}
	//Rifat end Create MFGMove Documents for KFG Standard Costing
	
	/****************MV-0001************START****************
	 *  Create Daily Factory Overhead for KFG Standard Costing
	 *  @Date 05 Nov 2019
	 *  Sysnova @ Rifat 
	 *  Request From KFG consultant
	 */
	public static void createDailyFOB(MPPOrder order,int M_Locator_ID,Timestamp movementdate)
	{
		String CostCollectorType = MPPCostCollector.COSTCOLLECTORTYPE_FOB;
		MPPCostCollector Move_From = MPPCostCollector.createCollector (
				order, 															//MPPOrder
				order.getM_Product_ID(),													//M_Product_ID
				M_Locator_ID,													//M_Locator_ID
				0,																//M_AttributeSetInstance_ID
				order.getS_Resource_ID(),										//S_Resource_ID
				0,																//PP_Order_BOMLine_ID
				0,																//PP_Order_Node_ID
				MDocType.getDocType(MDocType.DOCBASETYPE_ManufacturingCostCollector), 	//C_DocType_ID,
				CostCollectorType, 												//Production "-"
				movementdate,													//MovementDate
				order.getQtyOrdered(), Env.ZERO, Env.ZERO,						//qty,scrap,reject
				0,Env.ZERO,true,												//durationSetup,duration
				Env.ZERO,0 //Create MFGMove Documents for KFG Standard Costing Date 05 Nov 2019 Sysnova @ Rifat 
		);
	}
	//Rifat end Create Daily Factory Overhead for KFG Standard Costing
	
	//end Ayesha@10/08/2020 for std cost
	
	/**
	 * Create Issue
	 * @param PP_OrderBOMLine_ID
	 * @param movementdate
	 * @param qty
	 * @param qtyScrap
	 * @param qtyReject
	 * @param storages
	 * @param force Issue
	 */
	public static void createIssue(MPPOrder order, int PP_OrderBOMLine_ID,
			Timestamp movementdate,
			BigDecimal qty, BigDecimal qtyScrap, BigDecimal qtyReject,
			MStorageOnHand[] storages, boolean forceIssue)
	{
		if (qty.signum() == 0)
			return;
		MPPOrderBOMLine PP_orderbomLine = new MPPOrderBOMLine(order.getCtx(), PP_OrderBOMLine_ID, order.get_TrxName());
		BigDecimal toIssue = qty.add(qtyScrap);
		
		BigDecimal availableQty = Env.ZERO; //by ayesha
		String prod="";
		
		//Start Ayesha@10/08/2020 for std cost
		/****************KFG_SC-001************START****************
		  *  Added for co-products
		  *  @Date 12 Dec 2019
		  *  Sysnova @ Ayesha
		  *  Discussed with Shusmita Apu
		  */
		if(PP_OrderBOMLine_ID>0 && PP_orderbomLine.isCoProduct())
		{
			if( PP_orderbomLine!=null)
			{
				forceIssue=true;
				MProduct bproduct=new MProduct(Env.getCtx(),PP_orderbomLine.getM_Product_ID(), order.get_TrxName());
				
				/**
				 * Rifat 05 March 2021
				 * Added to check Product Material Cost
				 */
				MAcctSchema[] acctschemas = MAcctSchema.getClientAcctSchema(Env.getCtx(), PP_orderbomLine.getAD_Client_ID());
				MAcctSchema as = acctschemas[0];
				if(bproduct.get_ID()>1) {
					String costingMethod = bproduct.getCostingMethod(as);
					if (costingMethod == null)
					{
						throw new AdempiereException("No Costing Method For Product: "+bproduct.getValue()+"-"+bproduct.getName());
					}
					if (!MAcctSchema.COSTINGMETHOD_StandardCosting.equals(costingMethod)){
						throw new AdempiereException("COSTINGMETHOD_StandardCosting Mandatory For Product: "+bproduct.getValue()+"-"+bproduct.getName());
					}
					int M_AttributeSet_ID=bproduct.getM_AttributeSet_ID();
					if(M_AttributeSet_ID<1) {
						throw new AdempiereException("M_AttributeSet_ID setup Not Found For Product: "+bproduct.getValue()+"-"+bproduct.getName()+" <br> Please contact with IT dept.");
					}
					if(bproduct != null && bproduct.get_ID()>1 && bproduct.isItem()){
						BigDecimal cost=getCurrentcost(PP_orderbomLine,order.get_TrxName());
						if(cost.signum()!=1 ){
							throw new AdempiereException("Product Standard Cost (Cost Element=Material) Not found. Product: " + bproduct.getValue() + "-"+bproduct.getName());
						}
					}
				}
				//Rifat End
				//MAttributeSet mAttributeSet1=bproduct.getAttributeSet();
				//int  MAttributeSetInstance_ID= createAttributeset(bproduct,mAttributeSet1, order.get_TrxName(),PP_orderbomLine.getM_AttributeSetInstance_ID());

				
				//PP_orderbomLine.setM_AttributeSetInstance_ID(MAttributeSetInstance_ID);
				//PP_orderbomLine.setM_AttributeSetInstance_ID(order.getM_AttributeSetInstance_ID());//change---
				//PP_orderbomLine.save();
				
			}
		}
		else
		{//end 	Shusmita Added for co-products			
		//end Ayesha@10/08/2020 for std cost
			for (MStorageOnHand storage : storages)
			{
				//	TODO Selection of ASI
	
				if (storage.getQtyOnHand().signum() == 0)
					continue;
	
				BigDecimal qtyIssue = toIssue.min(storage.getQtyOnHand());
				//log.fine("ToIssue: " + issue);			
				//create record for negative and positive transaction
				if (qtyIssue.signum() != 0 || qtyScrap.signum() != 0 || qtyReject.signum() != 0)
				{
					String CostCollectorType = MPPCostCollector.COSTCOLLECTORTYPE_ComponentIssue;
					// Method Variance
					
					//start Ayesha@10/08/2020 for std cost
					
					/*if (PP_orderbomLine.getQtyBatch().signum() == 0
							&& PP_orderbomLine.getQtyBOM().signum() == 0)
					{
						CostCollectorType = MPPCostCollector.COSTCOLLECTORTYPE_MethodChangeVariance;
					}
					else if (PP_orderbomLine.isComponentType(MPPOrderBOMLine.COMPONENTTYPE_Co_Product))
					{
						CostCollectorType = MPPCostCollector.COSTCOLLECTORTYPE_MixVariance;
					}*/
					/**
					 * Rifat adde for additional Products
					 */
					if (PP_OrderBOMLine_ID==0 && PP_orderbomLine.getM_Product_ID()==0)
					{
						CostCollectorType = MPPCostCollector.COSTCOLLECTORTYPE_ComponentIssue;
					}
					else{
						//end Rifat
						if (PP_orderbomLine.getQtyBatch().signum() == 0
								&& PP_orderbomLine.getQtyBOM().signum() == 0 && PP_OrderBOMLine_ID!=0)
						{
							CostCollectorType = MPPCostCollector.COSTCOLLECTORTYPE_MethodChangeVariance;
						}
						else if (PP_orderbomLine.isComponentType(MPPOrderBOMLine.COMPONENTTYPE_Co_Product))
						{
							CostCollectorType = MPPCostCollector.COSTCOLLECTORTYPE_MixVariance;
						}
					}
					//rifat added for additional product in Bom
					
					//rifat added for additional product in Bom
					if(PP_orderbomLine.getM_Product_ID()==0){
						MPPCostCollector.createCollector (
								order, 															//MPPOrder
								storage.getM_Product_ID(),								//M_Product_ID
								storage.getM_Locator_ID(),										//M_Locator_ID
								storage.getM_AttributeSetInstance_ID(),							//M_AttributeSetInstance_ID
								order.getS_Resource_ID(),										//S_Resource_ID
								PP_OrderBOMLine_ID,												//PP_Order_BOMLine_ID
								0,																//PP_Order_Node_ID
								MDocType.getDocType(MDocType.DOCBASETYPE_ManufacturingCostCollector), 	//C_DocType_ID,
								CostCollectorType, 												//Production "-"
								movementdate,													//MovementDate
								qtyIssue, qtyScrap, qtyReject,									//qty,scrap,reject
								0,Env.ZERO,true												  //durationSetup,duration
								,Env.ZERO,0 //Create MFGMove Documents for KFG Standard Costing Date 05 Nov 2019 Sysnova @ Rifat 
						); 
					}
					else{
					//Rifat end
					//end Ayesha@10/08/2020 for std cost
						//
						MPPCostCollector.createCollector (
								order, 															//MPPOrder
								PP_orderbomLine.getM_Product_ID(),								//M_Product_ID
								storage.getM_Locator_ID(),										//M_Locator_ID
								storage.getM_AttributeSetInstance_ID(),							//M_AttributeSetInstance_ID
								order.getS_Resource_ID(),										//S_Resource_ID
								PP_OrderBOMLine_ID,												//PP_Order_BOMLine_ID
								0,																//PP_Order_Node_ID
								MDocType.getDocType(MDocType.DOCBASETYPE_ManufacturingCostCollector), 	//C_DocType_ID,
								CostCollectorType, 												//Production "-"
								movementdate,													//MovementDate
								qtyIssue, qtyScrap, qtyReject,									//qty,scrap,reject
								//start Ayesha@10/08/2020 for std cost
								//0,Env.ZERO,false																//durationSetup,duration
								0,Env.ZERO,false																//durationSetup,duration
								,Env.ZERO,0 //Create MFGMove Documents for KFG Standard Costing Date 05 Nov 2019 Sysnova @ Rifat 
								//end Ayesha@10/08/2020 for std cost
						);
					}
	
				}			
				toIssue = toIssue.subtract(qtyIssue);
				//by ayesha
				availableQty= availableQty.add(qtyIssue); 
				prod= storage.getM_Product().getValue();
				//end by ayesha
				if (toIssue.signum() == 0)
					break; 
			}
		}
		if(forceIssue && toIssue.signum() != 0)
		{
			MPPCostCollector.createCollector (
					order, 																	//MPPOrder
					PP_orderbomLine.getM_Product_ID(),										//M_Product_ID
					PP_orderbomLine.getM_Locator_ID(),										//M_Locator_ID
					PP_orderbomLine.getM_AttributeSetInstance_ID(),							//M_AttributeSetInstance_ID
					order.getS_Resource_ID(),												//S_Resource_ID
					PP_OrderBOMLine_ID,														//PP_Order_BOMLine_ID
					0,																		//PP_Order_Node_ID
					MDocType.getDocType(MDocType.DOCBASETYPE_ManufacturingCostCollector), 	//C_DocType_ID,
					MPPCostCollector.COSTCOLLECTORTYPE_ComponentIssue, 						//Production "-"
					movementdate,															//MovementDate
					toIssue, Env.ZERO, Env.ZERO,											//qty,scrap,reject
					//start Ayesha@10/08/2020 for std cost
					//0,Env.ZERO																//durationSetup,duration
					0,Env.ZERO,false																//durationSetup,duration ,IsAddProduct idempire4.1
					,Env.ZERO,0 //Create MFGMove Documents for KFG Standard Costing Date 05 Nov 2019 Sysnova @ Rifat
					//end Ayesha@10/08/2020 for std cost
					);
					return;
		}

		//
		if (toIssue.signum() != 0)
		{
			// should not happen because we validate Qty On Hand on start of this process
			//throw new AdempiereException("Should not happen toIssue="+toIssue);
			//=============by ayesha
			//MProduct bproduct=new MProduct(Env.getCtx(),PP_orderbomLine.getM_Product_ID(), order.get_TrxName());
			throw new AdempiereException("Insufficient inventory,Can not continue."
					+ "\n Product: "+prod
					+ "\n AvailQty: "+availableQty
					+ "\n Required Issue Qty: "+qty
					+ "\nShould not happen toIssue="+toIssue);
			
			//end
		}
	}
		
	public static boolean isQtyAvailable(MPPOrder order, I_PP_Order_BOMLine line)
	{
		MProduct product = MProduct.get(order.getCtx(), line.getM_Product_ID());
		if (product == null || !product.isStocked())
		{
			return true;
		}
		
		BigDecimal qtyToDeliver = line.getQtyRequired();
		BigDecimal qtyScrap = line.getQtyScrap();
		BigDecimal qtyRequired = qtyToDeliver.add(qtyScrap);
		BigDecimal qtyAvailable = MStorageOnHand.getQtyOnHand(line.getM_Product_ID(),order.getM_Warehouse_ID(),
												 line.getM_AttributeSetInstance_ID(),
												order.get_TrxName());
		return qtyAvailable.compareTo(qtyRequired) >= 0;
	}
	
	/**
	 * @return Default Locator for current Warehouse
	 */
	//start Ayesha@10/08/2020 for std cost
	/****Added********SL-0001******Added*********
	public int getM_Locator_ID()
	{
		MWarehouse wh = MWarehouse.get(getCtx(), getM_Warehouse_ID());
		return wh.getDefaultLocator().getM_Locator_ID();
	}
	/****End********SL-0001******END*********/
	//end Ayesha@10/08/2020 for std cost
	/**
	 * @param qty
	 * @return Storage locator for current product/asi/warehouse and qty
	 * @see MStorage#getM_Locator_ID(int, int, int, BigDecimal, String)
	 */
	//Start Ayesha@10/08/2020 for std cost
	/****Added********SL-0001******Added*********/
	//private int getM_Locator_ID(BigDecimal qty)
	private int getM_Locator_ID(BigDecimal qty,MPPOrder order)
	{
		int OrderM_Locator_ID = order.getM_Locator_ID();
		if(OrderM_Locator_ID>1){
			return OrderM_Locator_ID;
		}
		/****End********SL-0001******END*********/
		//end Ayesha@10/08/2020 for std cost
		int M_Locator_ID = 0;
		int M_ASI_ID = getM_AttributeSetInstance_ID();
		// Get existing Locator
		//Start Ayesha@10/08/2020 for std cost
		//if (M_ASI_ID != 0)
		/****Added********SL-0001******Added*********/
		//if (M_ASI_ID != 0)//block original
		if (M_ASI_ID != 0 && qty.signum()!=0)
		/****End********SL-0001******END*********/
		//end Ayesha@10/08/2020 for std cost
		{
			M_Locator_ID = MStorageOnHand.getM_Locator_ID(getM_Warehouse_ID(), getM_Product_ID(), M_ASI_ID, qty, get_TrxName());
		}
		// Get Default
		if (M_Locator_ID == 0)
		{
			M_Locator_ID = getM_Locator_ID();
		}
		return M_Locator_ID;
	}
	
	/**
	 * @return true if work was delivered for this MO (i.e. Stock Issue, Stock Receipt, Activity Control Report)
	 */
	public boolean isDelivered()
	{
		if(getQtyDelivered().signum() > 0 || getQtyScrap().signum() > 0 ||  getQtyReject().signum() > 0)
		{
			return true;
		}
		
		for (MPPOrderBOMLine line : getLines())
		{
			if(line.getQtyDelivered().signum() > 0)
			{
				return true;
			}
		}
		
		for(MPPOrderNode node : this.getMPPOrderWorkflow().getNodes(true, getAD_Client_ID()))
		{
			if(node.getQtyDelivered().signum() > 0)
			{
				return true;
			}
			if(node.getDurationReal() > 0)
			{
				return true;
			}
		}
		return false;		
	}
	
	/**
	 * Set default value and reset values whe copy record
	 */
	public void setDefault()
	{
		setLine(10);
		setPriorityRule(PRIORITYRULE_Medium);
		setDescription("");
		setQtyDelivered(Env.ZERO);
		setQtyReject(Env.ZERO);
		setQtyScrap(Env.ZERO);                                                        
		setIsSelected(false);
		setIsSOTrx(false);
		setIsApproved(false);
		setIsPrinted(false);
		setProcessed(false);
		setProcessing(false);
		setPosted(false);
		setC_DocTypeTarget_ID(MDocType.DOCBASETYPE_ManufacturingOrder);
		setC_DocType_ID(getC_DocTypeTarget_ID());
		setDocStatus(DOCSTATUS_Drafted);
		setDocAction(DOCACTION_Prepare);	
		setC_OrderLine_ID(MPPMRP.C_OrderLine_ID);//red1 harmless DNA for other MRPs from this MO
	}
	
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
	
	@Override
	public String toString()
	{
		StringBuffer sb = new StringBuffer("MPPOrder[").append(get_ID())
								.append("-").append(getDocumentNo())
								.append(",IsSOTrx=").append(isSOTrx())
								.append(",C_DocType_ID=").append(getC_DocType_ID())
								.append("]");
		return sb.toString();
	}
	
	/*
	 * Auto report the first Activity and Sub contracting  if are Milestone Activity
	 */
	public void autoReportActivities()
	{
		for(MPPOrderNode activity : getMPPOrderWorkflow().getNodes())
		{
		
			if(activity.isMilestone())
			{
				if(activity.isSubcontracting() || activity.get_ID() == getMPPOrderWorkflow().getPP_Order_Node_ID())
				{
					//Start Ayesha@10/08/2020 for std cost
					/********Rifat Added********SL-0001****************************/
					//int M_Locator_ID = getM_Locator_ID(reserved);//original
					MPPOrder order = new MPPOrder(Env.getCtx(), getPP_Order_ID(), get_TrxName());
					int M_Locator_ID = getM_Locator_ID(Env.ZERO,order);
					/********Rifat END********SL-0001****************************/
					
					//end Ayesha@10/08/2020 for std cost
				MPPCostCollector cc = MPPCostCollector.createCollector(
						this, 
						getM_Product_ID(), 
						//Start Ayesha@10/08/2020 for std cost
						//getM_Locator_ID(), 
						/********Rifat Added********SL-0001****************************/
						//getM_Locator_ID(),//blocked original
						M_Locator_ID,
						/********Rifat END********SL-0001****************************/
						//end Ayesha@10/08/2020 for std cost
						getM_AttributeSetInstance_ID(), 
						getS_Resource_ID(), 
						0, 
						activity.getPP_Order_Node_ID(),
						MDocType.getDocType(MDocType.DOCBASETYPE_ManufacturingCostCollector),
						MPPCostCollector.COSTCOLLECTORTYPE_ActivityControl,
						//getUpdated(),
						order.getDateFinish(),
						activity.getQtyToDeliver(),
						Env.ZERO, 
						Env.ZERO, 
						0, 
						//Start Ayesha@10/08/2020 for std cost
						//Env.ZERO);
						Env.ZERO,false	//added false for isAddedProduct
						,Env.ZERO,0 //Create MFGMove Documents for KFG Standard Costing Date 05 Nov 2019 Sysnova @ Rifat 
						); 
						//end Ayesha@10/08/2020 for std cost
				}
			}
		}	
	}

	/**
	 * Save standard costs records into PP_Order_Cost.
	 * This will be useful for calculating standard costs variances
	 */
	private final void createStandardCosts()
	{
		MAcctSchema as = MClient.get(getCtx(), getAD_Client_ID()).getAcctSchema();
		log.info("Cost_Group_ID" + as.getM_CostType_ID());

		final TreeSet<Integer> productsAdded = new TreeSet<Integer>();
		
		//
		// Create Standard Costs for Order Header (resulting product)
		{
			final MProduct product = getM_Product();
			productsAdded.add(product.getM_Product_ID());
			//
			final CostDimension d = new CostDimension(product, as, as.getM_CostType_ID(),
												getAD_Org_ID(), getM_AttributeSetInstance_ID(),
												CostDimension.ANY);
			Collection<MCost> costs = d.toQuery(MCost.class, get_TrxName()).list();
			for (MCost cost : costs)
			{
				MPPOrderCost PP_Order_Cost = new MPPOrderCost(cost, get_ID(), get_TrxName());
				PP_Order_Cost.saveEx(get_TrxName());
			}
		}
		//
		// Create Standard Costs for Order BOM Line
		for (MPPOrderBOMLine line : getLines())
		{
			final MProduct product = line.getM_Product();
			//
			// Check if we already added this product
			if (productsAdded.contains(product.getM_Product_ID()))
			{
				continue;
			}
			productsAdded.add(product.getM_Product_ID());
			//
			//
			CostDimension d = new CostDimension(line.getM_Product(), as, as.getM_CostType_ID(),
												line.getAD_Org_ID(), line.getM_AttributeSetInstance_ID(),
												CostDimension.ANY);
			Collection<MCost> costs = d.toQuery(MCost.class, get_TrxName()).list();
			for (MCost cost : costs)
			{
				MPPOrderCost PP_Order_Cost = new MPPOrderCost(cost, get_ID(), get_TrxName());
				PP_Order_Cost.saveEx(get_TrxName());
			}
		}
		//
		// Create Standard Costs from Activity Resources
		for (MPPOrderNode node : getMPPOrderWorkflow().getNodes(true))
		{
			final int S_Resource_ID = node.getS_Resource_ID();
			if (S_Resource_ID <= 0)
				continue;
			//
			final MProduct resourceProduct = MProduct.forS_Resource_ID(getCtx(), S_Resource_ID, null);
			//
			// Check if we already added this product
			if (productsAdded.contains(resourceProduct.getM_Product_ID()))
			{
				continue;
			}
			productsAdded.add(resourceProduct.getM_Product_ID());
			//
			//
			CostDimension d = new CostDimension(resourceProduct, as, as.getM_CostType_ID(),
					node.getAD_Org_ID(),
					0, // ASI
					CostDimension.ANY);
			Collection<MCost> costs = d.toQuery(MCost.class, get_TrxName()).list();
			for (MCost cost : costs)
			{
				MPPOrderCost orderCost = new MPPOrderCost(cost, getPP_Order_ID(), get_TrxName());
				orderCost.saveEx(get_TrxName());
			}
			
		}
	}
	
	public void createVariances()
	{
		for (MPPOrderBOMLine line : getLines(true))
		{
			createUsageVariance(line);
		}
		m_lines = null; // needs to be required
		//
		MPPOrderWorkflow orderWorkflow = getMPPOrderWorkflow();
		if (orderWorkflow != null)
		{
			for (MPPOrderNode node : orderWorkflow.getNodes(true))
			{
				createUsageVariance(node);
			}
		}
		//orderWorkflow.m_nodes = null;  // TODO: reset nodes cache
		
		//Start Ayesha@10/08/2020 for std cost
		//****Added********SL-0001******Added*********
		createVarianceAdjustment();
		createYeildVariance();
		checkWIPBalance();
		//****end********SL-0001******end*********
		//end Ayesha@10/08/2020 for std cost
		
	}
	private void checkWIPBalance(){

		MPPOrder ppOrder = this;
		int M_CostElement_ID = DB.getSQLValue(get_TrxName(),
				"SELECT M_CostElement_ID FROM M_CostElement WHERE Name='Factory Overhead Absorption' and AD_Client_ID="+ppOrder.getAD_Client_ID());
		if(M_CostElement_ID<1) {
			throw new AdempiereException(Msg.getMsg(get_TrxName(), "Cost Element Factory Overhead Absorption Not Found") );
		}
		BigDecimal cost=Env.ZERO;
		Boolean isFound=false;
		BigDecimal positiveTargete=new BigDecimal(".05");
		BigDecimal nagetiveTargete=new BigDecimal("-.05");
		String sql = " select round (COALESCE(sum(cd.amt),0)+ "
				+ "    COALESCE((select sum(amt*qty) from t_costvariancedetail where pp_cost_collector_ID in( select pp_cost_collector_ID from pp_cost_collector where  PP_Order_ID="+ppOrder.get_ID()
				+ " and costcollectortype !='120')),0) "
				+ "    -(select COALESCE(sum(cd.amt),0) from m_costdetail cd where cd.PP_Cost_Collector_ID in (select PP_Cost_Collector_ID from PP_Cost_Collector where PP_Order_ID="+ppOrder.get_ID()+" and costcollectortype='100') and amt!=0 and m_costelement_id="+M_CostElement_ID+")"
				+ " - (select COALESCE(sum(cd.amt),0) from m_costdetail cd where cd.PP_Cost_Collector_ID in (select PP_Cost_Collector_ID from PP_Cost_Collector where PP_Order_ID="+ppOrder.get_ID()+" and movementqty<0 and costcollectortype='110') and amt!=0  and m_costelement_id="+M_CostElement_ID+")"
				+ ",2) "
				+ " from "
				+ "    m_costdetail cd "
				+ " where "
				+ "    cd.PP_Cost_Collector_ID in (select PP_Cost_Collector_ID from PP_Cost_Collector "
				+ " where "
				+ "    PP_Order_ID="+ppOrder.get_ID()+" and costcollectortype !='120') and amt!=0 ";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			if (rs.next()) 
			{
				cost=rs.getBigDecimal(1);
				isFound=true;
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql, e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		if(!isFound) {
			throw new AdempiereException("Batch Total cost not found. m_costdetail+t_costvariancedetail Total cost Not found . ");
		}
		if (cost.compareTo(Env.ZERO) != 0) {
			if (cost.compareTo(positiveTargete) == 1 || cost.compareTo(nagetiveTargete) == -1) {
				throw new AdempiereException(
						"Work in Progress balance Not Zero. Please check Finish Product: "+ppOrder.getM_Product().getValue()+" Standerd cost sheet for this org. Remaining Balance: "
								+ cost);
			}
		}
	}
	//Start Ayesha@10/08/2020 for std cost
	//****Added********SL-0001******Added*********
	static int m__AttributeSetInstance_ID=0;
	public static void setAttributeSetInstance (int m__AttributeSetInstance)
	{
		m__AttributeSetInstance_ID=m__AttributeSetInstance;
	}
	private void createVarianceAdjustment(){
		
		MPPOrder ppOrder = this;
		BigDecimal qtyOpen=ppOrder.getQtyDelivered();
		if (qtyOpen.signum() == 0)
		{
			return;
		}
		int M_Locator_ID = ppOrder.getM_Locator_ID();
		if (M_Locator_ID <= 0)
		{
			MLocator locator = MLocator.getDefault(MWarehouse.get(ppOrder.getCtx(), ppOrder.getM_Warehouse_ID()));
			if (locator != null)
			{
				M_Locator_ID = locator.getM_Locator_ID();
			}
		}
		if(ppOrder.getM_AttributeSetInstance_ID()<1){
			throw new AdempiereException("Produce Product m__AttributeSetInstance_ID not found During Variance Adjustment");
		}
		MPPCostCollector.createCollector(
				ppOrder,															//MPPOrder
				ppOrder.getM_Product_ID(),										//M_Product_ID
				M_Locator_ID,													//M_Locator_ID
				//m__AttributeSetInstance_ID,										//M_AttributeSetInstance_ID
				ppOrder.getM_AttributeSetInstance_ID(),										//M_AttributeSetInstance_ID
				ppOrder.getS_Resource_ID(),										//S_Resource_ID
				0, 																//PP_Order_BOMLine_ID
				0,																//PP_Order_Node_ID
				MDocType.getDocType(MDocType.DOCBASETYPE_ManufacturingCostCollector), 	//C_DocType_ID
				MPPCostCollector.COSTCOLLECTORTYPE_VarianceAdjustment,				//Production "+"
				//ppOrder.getUpdated(),													//MovementDate blocked rifat
				ppOrder.getDateFinish(),													//rifat change 03 jul 2021
				qtyOpen, Env.ZERO, Env.ZERO,								//qty,scrap,reject
				0,Env.ZERO,false
				,Env.ZERO,0 //Create MFGMove Documents for KFG Standard Costing Date 05 Nov 2019 Sysnova @ Rifat 
				);
		//System.out.println("");
	}
	private void createYeildVariance(){
		
		MPPOrder ppOrder = this;
		BigDecimal qtyOpen=ppOrder.getQtyOpen();
		if (qtyOpen.signum() == 0)
		{
			return;
		}
		int M_Locator_ID = ppOrder.getM_Locator_ID();
		if (M_Locator_ID <= 0)
		{
			MLocator locator = MLocator.getDefault(MWarehouse.get(ppOrder.getCtx(), ppOrder.getM_Warehouse_ID()));
			if (locator != null)
			{
				M_Locator_ID = locator.getM_Locator_ID();
			}
		}
		if(ppOrder.getM_AttributeSetInstance_ID()<1){
			throw new AdempiereException("Produce Product m_AttributeSetInstance_ID not found During Yeild Variance");
		}
		MPPCostCollector.createCollector(
				ppOrder,															//MPPOrder
				ppOrder.getM_Product_ID(),										//M_Product_ID
				M_Locator_ID,													//M_Locator_ID
				//m__AttributeSetInstance_ID,							//M_AttributeSetInstance_ID
				ppOrder.getM_AttributeSetInstance_ID(),	
				ppOrder.getS_Resource_ID(),										//S_Resource_ID
				0, 																//PP_Order_BOMLine_ID
				0,																//PP_Order_Node_ID
				MDocType.getDocType(MDocType.DOCBASETYPE_ManufacturingCostCollector), 	//C_DocType_ID
				MPPCostCollector.COSTCOLLECTORTYPE_YeildVariance,				//Production "+"
				//ppOrder.getUpdated(),													//rifat blocked 03 jul 2021
				ppOrder.getDateFinish(),													//MovementDate
				qtyOpen, Env.ZERO, Env.ZERO,								//qty,scrap,reject
				0,Env.ZERO,false
				,Env.ZERO,0 //Create MFGMove Documents for KFG Standard Costing Date 05 Nov 2019 Sysnova @ Rifat 
				);
		//System.out.println("");
	}
	//****end********SL-0001******end*********
	
	//end Ayesha@10/08/2020 for std cost
	
	private void createUsageVariance(I_PP_Order_BOMLine bomLine)
	{
		MPPOrder order = this;
		Timestamp movementDate = order.getDateFinish(); // getUpdated // rifat changed 02jul 2021
		MPPOrderBOMLine line = (MPPOrderBOMLine)bomLine;

		// If QtyBatch and QtyBOM is zero, than this is a method variance
		// (a product that "was not" in BOM was used)
		if (line.getQtyBatch().signum() == 0 && line.getQtyBOM().signum() == 0)
		{
			return;
		}
		
		final BigDecimal qtyUsageVariancePrev = line.getQtyVariance();	// Previous booked usage variance
		final BigDecimal qtyOpen = line.getQtyOpen();
		// Current usage variance = QtyOpen - Previous Usage Variance 
		final BigDecimal qtyUsageVariance = qtyOpen.subtract(qtyUsageVariancePrev);
		//
		if (qtyUsageVariance.signum() == 0)
		{
			return;
		}
		// Get Locator
		int M_Locator_ID = line.getM_Locator_ID();
		if (M_Locator_ID <= 0)
		{
			MLocator locator = MLocator.getDefault(MWarehouse.get(order.getCtx(), order.getM_Warehouse_ID()));
			if (locator != null)
			{
				M_Locator_ID = locator.getM_Locator_ID();
			}
		}
		//
		MPPCostCollector.createCollector(
				order,
				line.getM_Product_ID(),
				M_Locator_ID,
				line.getM_AttributeSetInstance_ID(),
				order.getS_Resource_ID(),
				line.getPP_Order_BOMLine_ID(),
				0, //PP_Order_Node_ID,
				MDocType.getDocType(MDocType.DOCBASETYPE_ManufacturingCostCollector), // C_DocType_ID,
				MPPCostCollector.COSTCOLLECTORTYPE_UsegeVariance,
				movementDate,
				qtyUsageVariance, // Qty
				Env.ZERO, // scrap,
				Env.ZERO, // reject,
				0, //durationSetup,
				Env.ZERO // duration
				//start Ayesha@10/08/2020 for std cost
				,false  // isAddedProduct
				,Env.ZERO,0 //Create MFGMove Documents for KFG Standard Costing Date 05 Nov 2019 Sysnova @ Rifat
				//end Ayesha@10/08/2020 for std cost
		);
	}
	
	private void createUsageVariance(I_PP_Order_Node orderNode)
	{
		MPPOrder order = this;
		//final Timestamp movementDate = order.getUpdated();
		final Timestamp movementDate = order.getDateFinish(); // getUpdated // rifat changed 02jul 2021
		final MPPOrderNode node = (MPPOrderNode)orderNode;
		//
		final BigDecimal setupTimeReal = BigDecimal.valueOf(node.getSetupTimeReal());
		final BigDecimal durationReal = BigDecimal.valueOf(node.getDurationReal());
		if (setupTimeReal.signum() == 0 && durationReal.signum() == 0)
		{
			// nothing reported on this activity => it's not a variance, this will be auto-reported on close
			return;
		}
		//
		final BigDecimal setupTimeVariancePrev = node.getSetupTimeUsageVariance();
		final BigDecimal durationVariancePrev = node.getDurationUsageVariance();
		final BigDecimal setupTimeRequired = BigDecimal.valueOf(node.getSetupTimeRequired());
		final BigDecimal durationRequired = BigDecimal.valueOf(node.getDurationRequired());
		final BigDecimal qtyOpen = node.getQtyToDeliver();
		//
		final BigDecimal setupTimeVariance = setupTimeRequired.subtract(setupTimeReal).subtract(setupTimeVariancePrev);
		final BigDecimal durationVariance = durationRequired.subtract(durationReal).subtract(durationVariancePrev);
		//
		if (qtyOpen.signum() == 0 && setupTimeVariance.signum() == 0 && durationVariance.signum() == 0)
		{
			return;
		}
		//
		MPPCostCollector.createCollector(
				order,
				order.getM_Product_ID(),
				order.getM_Locator_ID(),
				order.getM_AttributeSetInstance_ID(),
				node.getS_Resource_ID(),
				0, //PP_Order_BOMLine_ID
				node.getPP_Order_Node_ID(),
				MDocType.getDocType(MDocType.DOCBASETYPE_ManufacturingCostCollector), // C_DocType_ID
				MPPCostCollector.COSTCOLLECTORTYPE_UsegeVariance,
				movementDate,
				qtyOpen, // Qty
				Env.ZERO, // scrap,
				Env.ZERO, // reject,
				setupTimeVariance.intValueExact(), //durationSetup,
				durationVariance // duration
				//start Ayesha@10/08/2020 for std cost
				,false  // isAddedProduct
				,Env.ZERO,0 //Create MFGMove Documents for KFG Standard Costing Date 05 Nov 2019 Sysnova @ Rifat
				//end Ayesha@10/08/2020 for std cost
		);
	}
	
	/**
	 * Get Quantity to Deliver
	 * @return Quantity to Deliver
	 */
	public BigDecimal getQtyToDeliver()
	{
		return getQtyOrdered().subtract(getQtyDelivered());
	}
	
	/**
	 * Create Auto Receipt and Issue based on Quantity
	 * @param qtyShipment
	 */
	public void updateMakeToKit(BigDecimal qtyShipment)
	{
		MPPOrderBOM obom = (MPPOrderBOM)getMPPOrderBOM();
		getLines(true);
		// Auto receipt and issue for kit
		if (MPPOrderBOM.BOMTYPE_Make_To_Kit.equals(obom.getBOMType()) && MPPOrderBOM.BOMUSE_Manufacturing.equals(obom.getBOMUse()))
		{				
			Timestamp today = new Timestamp(System.currentTimeMillis());
			ArrayList[][] issue = new ArrayList[m_lines.length][1];
			
			for (int i = 0; i < getLines().length ; i++)
			{
				MPPOrderBOMLine line =  m_lines[i];
				
				KeyNamePair id = null;
				
				if(MPPOrderBOMLine.ISSUEMETHOD_Backflush.equals(line.getIssueMethod()))
				{
					id = new KeyNamePair(line.get_ID(),"Y");
				}
				else
					id = new KeyNamePair(line.get_ID(),"N");
					
					ArrayList<Object> data = new ArrayList<Object>();
					BigDecimal qtyToDeliver = qtyShipment.multiply(line.getQtyMultiplier());
					data.add(id); 				  		//0 - MPPOrderBOMLine ID
					data.add(line.isCritical());  		//1 - Critical
					MProduct product = (MProduct) line.getM_Product();
					data.add(product.getValue()); 		//2 - Value
					KeyNamePair productKey = new KeyNamePair(product.get_ID(),product.getName());
					data.add(productKey); 				//3 - KeyNamePair Product
					data.add(qtyToDeliver); 	//4 - QtyToDeliver			
					data.add(Env.ZERO); 				//5 - QtyScrapComponent
					issue[i][0] = data;	
				
			}
			
			boolean forceIssue = false;
			MOrderLine oline = (MOrderLine)getC_OrderLine();				
			if(MOrder.DELIVERYRULE_CompleteLine.equals(oline.getParent().getDeliveryRule()) ||
			   MOrder.DELIVERYRULE_CompleteOrder.equals(oline.getParent().getDeliveryRule()))
			{	
				boolean isCompleteQtyDeliver = MPPOrder.isQtyAvailable(this, issue ,today);	
				if (!isCompleteQtyDeliver)
				{
						throw new AdempiereException("@NoQtyAvailable@");
				}
			}
			else if(MOrder.DELIVERYRULE_Availability.equals(oline.getParent().getDeliveryRule()) ||
					MOrder.DELIVERYRULE_AfterReceipt.equals(oline.getParent().getDeliveryRule()) ||
					MOrder.DELIVERYRULE_Manual.equals(oline.getParent().getDeliveryRule()))
			{
				throw new AdempiereException("@ActionNotSupported@");
			}
			else if(MOrder.DELIVERYRULE_Force.equals(oline.getParent().getDeliveryRule()))
			{
				forceIssue = true;
			}
			
			
			for(int i = 0; i < issue.length; i++ )
			{
				int M_AttributeSetInstance_ID = 0;
				KeyNamePair key = (KeyNamePair) issue[i][0].get(0);
				Boolean isCritical = (Boolean) issue[i][0].get(1);
				String value = (String)issue[i][0].get(2);
				KeyNamePair productkey = (KeyNamePair) issue[i][0].get(3);			
				int M_Product_ID = productkey.getKey();
				MProduct product = MProduct.get(getCtx(),  M_Product_ID);
				BigDecimal qtyToDeliver = (BigDecimal)issue[i][0].get(4);	
				BigDecimal qtyScrapComponent = (BigDecimal) issue[i][0].get(5);	
				
				int PP_Order_BOMLine_ID =  (Integer)key.getKey();
				if(PP_Order_BOMLine_ID > 0)
				{
					MPPOrderBOMLine  orderBOMLine = new MPPOrderBOMLine(getCtx(), PP_Order_BOMLine_ID, get_TrxName());
					//Validate if AttributeSet generate instance
					M_AttributeSetInstance_ID = orderBOMLine.getM_AttributeSetInstance_ID();
				}
				
				MStorageOnHand[] storages = MPPOrder.getStorages(getCtx(),
						M_Product_ID,
						getM_Warehouse_ID(),
						M_AttributeSetInstance_ID
						//, today, get_TrxName());
						, today, get_TrxName(),0);//std cost
				
				MPPOrder.createIssue(
						this, 
						key.getKey(), 
						today, qtyToDeliver,
						qtyScrapComponent, 
						Env.ZERO, 
						storages, forceIssue);
			}
			//Start Ayesha@10/08/2020 for std cost
			/********Rifat Added********SL-0001****************************/
			//PP_Order_BOMLine.setM_Locator_ID(getM_Locator_ID());//Original
			MPPOrder order = new MPPOrder(Env.getCtx(), getPP_Order_ID(), get_TrxName());
			int M_Locator_ID = getM_Locator_ID(Env.ZERO,order);
			/********Rifat END********SL-0001****************************/
			//end Ayesha@10/08/2020 for std cost
			
			MPPOrder.createReceipt(
					this, 
					today , 
					getQtyDelivered(), 
					qtyShipment, 
					getQtyScrap(), 
					getQtyReject(), 
					//Start Ayesha@10/08/2020 for std cost
					//getM_Locator_ID(), 
					/********Rifat Added********SL-0001****************************/
					M_Locator_ID,
					//getM_Locator_ID(), 
					/********Rifat END********SL-0001****************************/
					//end Ayesha@10/08/2020 for std cost
					getM_AttributeSetInstance_ID());
			//setQtyDelivered(getQtyOpen());
			//return DOCSTATUS_Closed;
		}
	}
	
	//Start Ayesha@10/08/2020 for std cost
	/**
	 * Rifat added for GetStorageOnHand product from specific Locator
	 * Date 03 April 2019
	 */
	public static MStorageOnHand[] getStorages(
			Properties ctx,
			int M_Product_ID,
			int M_Warehouse_ID,
			int M_Locator_ID,
			int M_ASI_ID,
			Timestamp minGuaranteeDate, String trxName)
	{
		MProduct product = MProduct.get(ctx, M_Product_ID);
		if (product != null && product.isStocked())
		{
			//Validate if AttributeSet of product generated instance
			if(product.getM_AttributeSetInstance_ID() == 0)
			{	
				String MMPolicy = product.getMMPolicy();
				return MStorageOnHand.getWarehouse(ctx,
						M_Warehouse_ID,
						M_Product_ID,
						M_ASI_ID ,
						minGuaranteeDate,
						MClient.MMPOLICY_FiFo.equals(MMPolicy), // FiFo
						true, // positiveOnly
						M_Locator_ID, // M_Locator_ID
						trxName
				);
			}
			else
			{
				//TODO: vpj-cd Create logic to get storage that matched with attribute set that not create instances
				String MMPolicy = product.getMMPolicy();
				return MStorageOnHand.getWarehouse(ctx,
						M_Warehouse_ID,
						M_Product_ID,
						0 ,
						minGuaranteeDate,
						MClient.MMPOLICY_FiFo.equals(MMPolicy), // FiFo
						true, // positiveOnly
						M_Locator_ID, // M_Locator_ID
						trxName
				);
			}

		}
		else
		{
			return new MStorageOnHand[0];
		}
	}
	

	//--------Ayesha for co_product
	private static int  createAttributeset(MProduct bproduct, MAttributeSet mAttributeSet1, String trxName, int M_AttributeSetInstance_ID2) {
		
		
		//==================================================
		MAttributeSetInstance mAttributeSetInstance=new MAttributeSetInstance(Env.getCtx(),M_AttributeSetInstance_ID2,trxName);
		int count=0;
		//flock number of 000
		String flock="";
		if(mAttributeSetInstance.getDescription() !=null && !mAttributeSetInstance.getDescription().isEmpty()) {
			StringTokenizer st = new StringTokenizer(mAttributeSetInstance.getDescription(),"_");
			
			while(st.hasMoreTokens()) 
			{
				if(count==0)
				{
					flock = st.nextToken();
					count++;
					break; 
				}
			}
		}
		
		MAttributeSet mAttributeSet=bproduct.getAttributeSet();
		MAttributeInstance mAttributeInstance=null;
		int M_AttributeSetInstance_ID=0;
		MAttributeSetInstance new_mAttributeSetInstance=new MAttributeSetInstance(Env.getCtx(),M_AttributeSetInstance_ID,trxName);
		boolean m_changed=false;
		Timestamp DateTrx = new Timestamp(System.currentTimeMillis());
		
		String desc=flock;
		
	/*	if(bproduct.getM_Product_Category().getM_Product_Category_Parent().getName().equals("Egg")) {
			
			desc=desc+"_"+bproduct.getValue().charAt(6);
		}
		*/
		
		if(M_AttributeSetInstance_ID==0 && mAttributeSet != null) {
			
			//batchNo
			if(mAttributeSet.isGuaranteeDate())
			{
				if(bproduct.getM_Product_Category().getM_Product_Category_Parent().getName().equals("Egg")) {
					
					desc=desc+"_"+bproduct.getValue().charAt(6);
				}
				desc=desc+"_"+DateTrx.toString().substring(0, 11);
				
				MAttributeSetInstance mAttributeSetInstance1=new MAttributeSetInstance(Env.getCtx(),0,null);
				mAttributeSetInstance1.setDescription(desc);				
				mAttributeSetInstance1.setMAttributeSet(mAttributeSet);
				mAttributeSetInstance1.save();
				M_AttributeSetInstance_ID=mAttributeSetInstance1.getM_AttributeSetInstance_ID();
								
			}else {
				
				Vector v=asiList(mAttributeSet.getM_AttributeSet_ID(),bproduct.getM_AttributeSetInstance_ID(),null);
				 //System.out.println("v:::"+v);
				// String desc2=(String)v.get(0);
				// ArrayList vList=(ArrayList)v.get(1);
				desc=desc+"_"+(String)v.get(0);
				
				
				//for egg
				if(bproduct.getM_Product_Category().getM_Product_Category_Parent().getName().equals("Egg")) {
					
					//desc=desc+"_"+bproduct.getValue().charAt(6);
					
					StringTokenizer st = new StringTokenizer(desc,"_");
					count =0;
					String newDesc="";
					String token="";
					while(st.hasMoreTokens()) 
					{
						token = st.nextToken();
						
						if(count==0) {
							newDesc=newDesc+token;
						}
						else if(count==2) {
							newDesc=newDesc+"_"+bproduct.getValue().charAt(6);
						}else {
							newDesc=newDesc+"_"+token;
						}
						count++;
											
					}
					desc = newDesc;
				}
				
				
				////
				 										 
				 MAttributeSetInstance mAttributeSetInstance1=new MAttributeSetInstance(Env.getCtx(),0,null);
				 mAttributeSetInstance1.setDescription(desc);				
				 mAttributeSetInstance1.setMAttributeSet(mAttributeSet);
				 mAttributeSetInstance1.save();
				 M_AttributeSetInstance_ID=mAttributeSetInstance1.getM_AttributeSetInstance_ID();
			}				
		}
		
		//===========================================
		
		/*
		
		MAttributeSet mAttributeSet=bproduct.getAttributeSet();
		MAttributeInstance mAttributeInstance=null;
		int M_AttributeSetInstance_ID=0;
		 if(mAttributeSet !=null)
		 {	 
			mAttributeInstance=new MAttributeInstance(Env.getCtx(),0,trxName);
			mAttributeInstance.setM_AttributeSetInstance_ID(bproduct.getM_AttributeSetInstance_ID());
		 }
		 	 
		 
		 if(mAttributeInstance !=null) {
			 Vector v=asiList(mAttributeSet.getM_AttributeSet_ID(),mAttributeInstance.getM_AttributeSetInstance_ID(),trxName);
			 //System.out.println("v:::"+v);
			 String desc=(String)v.get(0);
			 ArrayList vList=(ArrayList)v.get(1);
			 
			 MAttributeSetInstance mAttributeSetInstance=new MAttributeSetInstance(Env.getCtx(),0,trxName);
			 mAttributeSetInstance.setDescription(desc);
			 mAttributeSetInstance.setMAttributeSet(mAttributeSet1);
			 mAttributeSetInstance.save();
			 M_AttributeSetInstance_ID=mAttributeSetInstance.getM_AttributeSetInstance_ID();
		 }
		 */
		return M_AttributeSetInstance_ID;
		
	}
	public static Vector asiList(int M_AttributeSet_ID,int MAttributeSetInstanceID, String trxName)
	{
		Vector v=null;
		Vector v1=null;
		String desc="";
		ArrayList vList=new ArrayList();
		 String sql="" +
		 		"SELECT " 
		 + " mai.m_attribute_id,mai.isactive,mai.m_attributevalue_id,mai.value,mai.valuenumber " 
				//,mau.M_Attribute_ID,mau.SeqNo  
		 + " 	FROM  "
		 + " 	m_attributeinstance  mai "
		 + " 	,M_AttributeUse mau "
		 + " 	WHERE "
		 +"     m_attributesetinstance_id="+MAttributeSetInstanceID+""
		 + " 	and " 
		 + "    mau.M_AttributeSet_ID="+M_AttributeSet_ID+" "
		 + " 	and mai.m_attribute_id=mau.m_attribute_id "
		 + " 	ORDER BY mau.SeqNo";
		 //System.out.println("asiList::::sql::"+sql);
		    PreparedStatement pstmt = null;
			ResultSet rs = null;
	 		try
			{
				pstmt = DB.prepareStatement(sql.toString(), trxName);
				rs = pstmt.executeQuery();
				int index=0;
				while (rs.next())
				{
					String m_attribute_id_str=rs.getString(1);
					String isActive=rs.getString(2);
					String m_attributevalue_id=rs.getString(3);
					String value=rs.getString(4);
					String value_number=rs.getString(5);
					if(value == null)
					{
						value="0";
					}
					if(value !=null && value.equals("null"))
					{
						value="0";
					}
					v1=new Vector();
					v1.add(0, ""+m_attribute_id_str);
					v1.add(1, ""+isActive);
					v1.add(2, ""+m_attributevalue_id);
					v1.add(3, ""+value);
					v1.add(4, ""+value_number);
					int m_attribute_id=Integer.parseInt(m_attribute_id_str);
					vList.add(index,v1);
					
					if(index!=0) {
						desc=desc+"_"+value;
					}
					index++;
				}
				if(desc.startsWith("_"))
				{
					desc=desc.substring(1);
				}
				
				v=new Vector();
				v.add(0, desc);
				v.add(1, vList);
			}
			catch (Exception e)
			{
				
			}
	 		finally {
				DB.close(rs, pstmt);
				rs = null;
				pstmt = null;
			}
		return v;
	}
	public static BigDecimal getCurrentcost(MPPOrderBOMLine line, String trxName) {
		//
		int M_CostElement_ID = DB.getSQLValue(trxName,
				"SELECT M_CostElement_ID FROM M_CostElement WHERE Name='Material' and AD_Client_ID="+line.getAD_Client_ID());
		if(M_CostElement_ID<1) {
			throw new AdempiereException(Msg.getMsg(trxName, "Cost Element Material Not Found") );
		}
		BigDecimal cost=Env.ZERO;
		String sql = "select  coalesce((currentcostprice+currentcostpricell),0) from M_cost"
				+ " where  ad_client_id = "+line.getAD_Client_ID()
				+ " and ad_org_id="+line.getAD_Org_ID()
				+ " and m_product_id= "+line.getM_Product_ID()
				+ " and M_CostElement_ID="+M_CostElement_ID;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, line.get_TrxName());
			rs = pstmt.executeQuery();
			if (rs.next()) 
			{
				cost=rs.getBigDecimal(1);
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql, e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return cost;
	}
	//end Ayesha@10/08/2020 for std cost
} // MPPOrder
