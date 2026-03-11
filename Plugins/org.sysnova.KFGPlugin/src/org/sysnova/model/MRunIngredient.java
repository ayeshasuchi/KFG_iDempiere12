
package org.sysnova.model;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Properties;
import java.util.logging.Level;
import java.sql.ResultSet;

import org.compiere.model.MRun;
import org.compiere.model.X_T_Run;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;

public class MRunIngredient extends X_T_RunIngredient{
	
	/**	Static Logger	*/
	private static CLogger	s_log	= CLogger.getCLogger (MRun.class);
	/** Parent					*/
	private MRun			m_parent = null;
	/**
	 *  Create & Load existing Persistent Object
	 *  @param ctx context
	 *  @param XX_Material_ID  The unique ID of the object
	 *  @param trxName transaction name
	 */
	public MRunIngredient(Properties ctx, int T_RunIngredient_ID, String trxName) {
		super(ctx, T_RunIngredient_ID, trxName);
		if (T_RunIngredient_ID == 0)
		{	
			setProcessed (false);
			//setLine (0);
		}
		
	}

	/**
	 *  Create & Load existing Persistent Object.
	 *  @param ctx context
	 *  @param rs optional - load from current result set position (no navigation, not closed)
	 *  	if null, a new record is created.
	 *  @param trxName transaction name
	 */
	public MRunIngredient(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// other initializations here
	}
	
	/**
	 *  Parent Constructor.
	 		ol.setM_Product_ID(wbl.getM_Product_ID());
			ol.setQtyOrdered(wbl.getQuantity());
			ol.setPrice();
			ol.setPriceActual(wbl.getPrice());
			ol.setTax();
			ol.save();
	 *  @param  order parent order
	 */
//	public MOrderLine (MOrder order)
//	{
//		this (order.getCtx(), 0, order.get_TrxName());
//		if (order.get_ID() == 0)
//			throw new IllegalArgumentException("Header not saved");
//		setC_Order_ID (order.getC_Order_ID());	//	parent
//		setOrder(order);
//	}	//	MOrderLine


	public MRunIngredient (MRun run)
	{
		this (run.getCtx(), 0, run.get_TrxName());
		if(run.get_ID() == 0)
			throw new IllegalArgumentException("Header not saved");
		setT_Run_ID(run.getT_Run_ID());
		setRun(run);
	}
	
	/**
	 * 	Set Defaults from Order.
	 * 	Does not set Parent !!
	 * 	@param order order
	 */
	public void setRun (MRun run)
	{
		setClientOrg(run);	
		setHeaderInfo(run);
	}	//	setOrder
	
	/**
	 * 	Set Header Info
	 *	@param order order
	 */
	public void setHeaderInfo (MRun run)
	{
		m_parent = run;
	}	//	setHeaderInfo
	
	/**
	 *  [OPTIONAL] Called when the object load is complete
	 *  @param success success
	 */
	protected void loadComplete (boolean success)
	{
	}

	/**
	 * [OPTIONAL] Called before Save for Pre-Save Operation.
	 * @param newRecord new record
	 * @return true if record can be saved
	 */
	protected boolean beforeSave(boolean newRecord)
	{
		return true;
	}

	/**
	 * [OPTIONAL] Called after Save for Post-Save Operation
	 * @param newRecord new record
	 * @param success true if save operation was success
	 * @return if save was a success
	 */
	protected boolean afterSave (boolean newRecord, boolean success)
	{
		return success;
	}

	/**
	 * [OPTIONAL] Executed before Delete operation.
	 * @return true if record can be deleted
	 */
	protected boolean beforeDelete ()
	{
		return true;
	}
	
	/**
	 * [OPTIONAL] Executed after Delete operation.
	 * @param success true if record deleted
	 * @return true if delete is a success
	 */
	protected boolean afterDelete (boolean success)
	{
		return success;
	}
	
	/**
	 *  [OPTIONAL] A nice string representation for your object
	 *  @return String representation
	 */
	public String toString()
	{
		return super.toString();
	}
	
}




