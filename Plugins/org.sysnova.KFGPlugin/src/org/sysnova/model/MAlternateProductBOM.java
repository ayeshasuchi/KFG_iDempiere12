package org.sysnova.model;

import java.sql.ResultSet;
import java.util.Properties;

import org.compiere.model.MProduct;
import org.compiere.util.DB;
import org.compiere.util.Env;

public class MAlternateProductBOM extends X_T_AlternateProduct_BOM{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	public MAlternateProductBOM(Properties ctx, int T_AlternateProduct_BOM_ID, String trxName) {
		super(ctx, T_AlternateProduct_BOM_ID, trxName);
		// TODO Auto-generated constructor stub
	}
	
	public MAlternateProductBOM(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}

	/**
	 * [OPTIONAL] Called before Save for Pre-Save Operation.
	 * @param newRecord new record
	 * @return true if record can be saved
	 */
	protected boolean beforeSave(boolean newRecord)
	{
		
		int count;
		String sql = "SELECT COUNT(*) FROM T_AlternateProduct_BOM"
				+ " where M_Product_ID="+getM_Product_ID();
		count =DB.getSQLValue(get_TrxName(), sql);
		
		if(count>0){
			log.saveError("Error"," Record Already Exist.");
			return false;
		}
   
		return true;
	}
	
	/**
	 * Get PP_Product_BOM_ID for given M_Product_ID
	 * @param M_Product_ID
	 * @return PP_Product_BOM_ID
	 */
	public static int getBOMSearchKey(MProduct product)
	{
		int AD_Client_ID = Env.getAD_Client_ID(product.getCtx());
		String sql = "SELECT T_AlternateProduct_BOM_ID FROM T_AlternateProduct_BOM"
						+" WHERE  M_Product_ID=? AND AD_Client_ID=?";
		return DB.getSQLValueEx(null, sql,  product.get_ID(), AD_Client_ID);
	}

}
