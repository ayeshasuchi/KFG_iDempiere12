package org.sysnova.model;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.util.Properties;

import org.compiere.model.MInOut;
import org.compiere.model.MInOutLine;
import org.compiere.model.MOrderLine;
import org.compiere.util.DB;
import org.compiere.util.Env;

/*
 * *  
 *  
 *  			//##################### Start: T20 ##################
 		* In beforeSave():Added by Shyamal on 24-06-15
 		* Same PO Line should not allow to receive multiple time in same MR 	

			//##################### End: T20 #################### 
 
 */
public class MInOutLineExt extends MInOutLine {

	public MInOutLineExt(Properties ctx, int M_InOutLine_ID, String trxName) {
		super(ctx, M_InOutLine_ID, trxName);
		// TODO Auto-generated constructor stub
	}

	public MInOutLineExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}

	public MInOutLineExt(MInOut inout) {
		super(inout);
		// TODO Auto-generated constructor stub
	}

	@Override
	protected boolean beforeSave(boolean newRecord) {
		/**
		 * Added by Shyamal on 24-06-15 Same PO Line should not allow to receive
		 * multiple time in same MR
		 */
		if (getC_OrderLine_ID() != 0 && newRecord) {
			if (!getParent().isSOTrx()) {
				/*
				 * by ayesha for feedShipmentform @24mar22 (shipment/MR have multiple line with
				 * different attribute with same C_OrderLine_ID)
				 */

				if (get_TrxName() != null && get_TrxName().contains("ShipRif")) {
				} else {
					// end ayesha
					String sql = "SELECT C_OrderLine_ID FROM M_InOutLine WHERE M_InOut_ID=? and C_OrderLine_ID="
							+ getC_OrderLine_ID() + "";
					int ii = DB.getSQLValueEx(get_TrxName(), sql, getM_InOut_ID());
					if (ii > 0) {
						log.saveError("Line not found", "");
						return false;
					}
				}
			}
		}

		// end Added by Shyamal on 24-06-15

		/*
		 * by ayesha@10oct2023@ to check with PO Org
		 */
		if (getC_OrderLine_ID() > 0 && getRef_InOutLine_ID() <= 0) {
			MOrderLine oLine = new MOrderLine(getCtx(), getC_OrderLine_ID(), get_TrxName());
			if (oLine.getAD_Org_ID() != getAD_Org_ID()) {
				log.saveError("OrgConflict with PO", "");
				return false;
			}
		}
		// end

		return super.beforeSave(newRecord);

	}
	//
	/**
	 * Landed cost calculation for Average Invoice Costing Method
	 * @Mail: Landed cost calculation_Draft (Revised)
	 * @Date: 14 May 2019
	 * @author Rifat
	 * 
	 */
	 /** Column name excessqty */
    public static final String COLUMNNAME_excessqty = "excessqty";

 	// Landed cost calculation
	//##################### End: T20 ####################
	
	
	//=================Start Ayesha @23/07/2020 for std cost
	
	//****Added********SL-0001******Added********* 
	
	 /** Column name IsActive */
    public static final String COLUMNNAME_isBatchclosing = "isBatchclosing";
	/**
	 * Landed cost calculation for Average Invoice Costing Method
	 * @Mail: Landed cost calculation_Draft (Revised)
	 * @Date: 14 May 2019
	 * @author Rifat
	 * 
	 */
	public void setexcessqty (BigDecimal excessqty)
	{
		set_Value (COLUMNNAME_excessqty, excessqty);
	}
	
	/** Get Target Quantity.
		@return Target Movement Quantity
	  */
	public BigDecimal getexcessqty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_excessqty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	// Landed cost calculation 
	//##################### End: T20 ####################
	
	
	//=================Start Ayesha @23/07/2020 for std cost
	
	/** Set isBatchclosing.
	@param isBatchclosing 
	Optional short description of the record
  */
	/*
	public void setisBatchclosing (String isBatchclosing)
	{
		set_Value (COLUMNNAME_isBatchclosing, isBatchclosing);
	}
	public String getisBatchclosing () 
	{
		return (String)get_Value(COLUMNNAME_isBatchclosing);
	}
	*/
	/** Set Description Only.
		@param IsDescription 
		if true, the line is just description and no transaction
	  */
	public void setisBatchclosing (boolean isBatchclosing)
	{
		set_Value (COLUMNNAME_isBatchclosing, Boolean.valueOf(isBatchclosing));
	}
	
	/** Get Description Only.
		@return if true, the line is just description and no transaction
	  */
	public boolean isBatchclosing () 
	{
		Object oo = get_Value(COLUMNNAME_isBatchclosing);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}
	//=================End Ayesha @23/07/2020 for std cost

}
