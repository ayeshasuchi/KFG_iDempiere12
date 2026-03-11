package org.sysnova.process;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Vector;
import java.util.logging.Level;

import org.compiere.model.MBPartner;
import org.compiere.model.MOrder;
import org.compiere.model.MOrderLine;
import org.compiere.model.MRfQ;
import org.compiere.model.MWarehouse;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.sysnova.model.MOrderExt;
import org.sysnova.model.MOrderLineExt;
import org.sysnova.model.X_T_ProformaInvoice;
import org.sysnova.model.X_T_ProformaInvoiceLine;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Msg;

/*
 * @author Ayesha
 */
public class ProformaCreatePO extends SvrProcess 
{
	private int		p_T_ProformaInvoice_ID = 0;
	private int		p_C_DocType_ID = 0;
	private int		p_AD_Client_ID = 0;
	private int		p_AD_User_ID = 0;
	private int 	C_ConversionType_ID=0;

	@Override
	protected void prepare() {
		ProcessInfoParameter[] para = getParameter();
		for (int i = 0; i < para.length; i++)
		{
			String name = para[i].getParameterName();
			if (para[i].getParameter() == null)
				;
			else
				log.log(Level.SEVERE, "Unknown Parameter: " + name);
		}
		p_T_ProformaInvoice_ID=  getRecord_ID();
		p_AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		p_C_DocType_ID = getLCDocTypeID();
		p_AD_User_ID=Env.getAD_User_ID(Env.getCtx());
		C_ConversionType_ID= getC_ConversionType();
	}
	
	@Override
	protected String doIt() throws Exception {
		X_T_ProformaInvoice pi = new X_T_ProformaInvoice (getCtx(),p_T_ProformaInvoice_ID, get_TrxName());
		if (pi.get_ID() == 0)
			throw new IllegalArgumentException("No Proforma Invoice found");
		if (log.isLoggable(Level.INFO)) log.info(pi.toString());
		
		if(pi.isProcessed()==false) {
			throw new IllegalArgumentException("Proforma Invoice Not processed yet. Please complete Proforma Invoice");			
		}		
		boolean isexistinPO = getexistingPOrder(p_T_ProformaInvoice_ID);		
		if(isexistinPO) {
			throw new IllegalArgumentException("Proforma Invoice Already Used in PO");	
		}		
		boolean isexistinLC = getexistingLC(p_T_ProformaInvoice_ID);		
		if(isexistinLC) {
			throw new IllegalArgumentException("Proforma Invoice Already Used in LC");	
		}
		if(p_C_DocType_ID <=0)
			throw new IllegalArgumentException("No L/C Purchase Order Document Type found");
		int M_Warehouse_ID = Env.getContextAsInt(getCtx(), "#M_Warehouse_ID");
		if(M_Warehouse_ID <=0)
			throw new IllegalArgumentException("Login with LC Warehouse.");
		
		if(C_ConversionType_ID<1) {
			throw new IllegalArgumentException("Currency Type 'spot' Not Found");
		}
		
		//========create order from PI
		Timestamp DateAcct= new Timestamp(System.currentTimeMillis());
		MOrderExt order = new MOrderExt (getCtx(), 0, get_TrxName());
		order.setAD_Org_ID(pi.getAD_Org_ID());
		order.setM_Warehouse_ID(M_Warehouse_ID);
		order.setIsSOTrx(false);
		order.setC_DocTypeTarget_ID(p_C_DocType_ID);		
		order.setC_BPartner_ID(pi.getC_BPartner_ID());
		order.setBPartner(new MBPartner(getCtx(), pi.getC_BPartner_ID(), get_TrxName()));
		order.setSalesRep_ID(p_AD_User_ID);
		order.setDateOrdered(DateAcct);
		order.setDatePromised(DateAcct);
		//order.setM_PriceList_ID(pi.getM_PriceList_ID());
		order.setM_PriceList_ID(1000002);//KaziFarmsGroupPurchase
		order.setC_Currency_ID(pi.getC_Currency_ID());
		order.setC_ConversionType_ID(C_ConversionType_ID);
		order.setDescription(pi.getDescription());
		order.set_ValueOfColumn("T_ProformaInvoice_ID",p_T_ProformaInvoice_ID);
		//order.setT_ProformaInvoice_ID(p_T_ProformaInvoice_ID);
		if(!order.save()) {
			throw new IllegalArgumentException("Order Not saved."+order.getProcessMsg()+"\n");

		}else {
			
			//==========line of proforma
			ArrayList proformalinelist = getlinePI(p_T_ProformaInvoice_ID);
			if(proformalinelist.size()<=0) {				
				throw new IllegalArgumentException("No PI Line found");
			}else {
				
				for (int i=0; i<proformalinelist.size();i++) {
					
					int T_ProformaInvoiceLine_ID=  Integer.valueOf(proformalinelist.get(i)+"").intValue();				
					X_T_ProformaInvoiceLine line = new X_T_ProformaInvoiceLine(getCtx(), T_ProformaInvoiceLine_ID, get_TrxName());
					
					MOrderLineExt ol = new MOrderLineExt (order);
					ol.setM_Product_ID(line.getM_Product_ID());
					ol.setDescription(line.getDescription());
					ol.setQty(line.getQtyOrdered());
					ol.setPrice(line.getPrice());
					ol.setIsNoOtherCost(true);//added for std cost by ayesha
					ol.setC_UOM_ID(line.getC_UOM_ID());
					if(!ol.save()) {						
						throw new IllegalArgumentException("OrderLine Not saved."+order.getProcessMsg()+"\n");						
					}
				}							
			}
			
		}
		
		String info ="";
		//=============complete Order
		/*if(order != null) {
			order.setDocAction(order.DOCACTION_Complete);
			boolean isProcessed=false;
			isProcessed=order.processIt(order.DOCACTION_Complete);
			if(isProcessed==false) {
				info=info+"<br>"+"\n<font color=red size=3>Error : Order No :"+order.getDocumentNo()+" Not Saved & Not Completed.\n"+"" +
						"The reason May be:"+Msg.translate(getCtx(),order.getProcessMsg())+"\n Please Contact System Admin\n";
				return info;
					
			}else {			
				if(!order.save())
				{						
					info=info+"<br>"+"\n<font color=red size=3>Error : Order No :"+order.getDocumentNo()+" Not Saved & Not Completed.\n"+"" +
					"The reason May be:"+Msg.translate(getCtx(),order.getProcessMsg())+"\n Please Contact System Admin\n";
					return info;
				}else {
					info = info +"Order Doc: "+order.getDocumentNo()+"\n";
				}
			}
		}
		*/
		return order.getDocumentNo(); //info ;
	}
	
	private boolean getexistingPOrder(int p_T_ProformaInvoice_ID) {
		String sql = " SELECT  coalesce(T_ProformaInvoice_ID,0) "
				+ " from C_Order where AD_Client_ID ="+p_AD_Client_ID
				+ " and T_ProformaInvoice_ID ="+p_T_ProformaInvoice_ID
				+ " and DocStatus not in ('VO', 'RE' ) ";
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			//int i=1;
			while (rs.next())
			{
				return true;
			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
		log.log(Level.SEVERE, sql.toString(), e);
		}
		return false;
	}
	
	private boolean getexistingLC(int p_T_ProformaInvoice_ID) {
		String sql = " SELECT  coalesce(T_ProformaInvoice_ID,0) "
				+ " from T_Lc where AD_Client_ID ="+p_AD_Client_ID
				+ " and T_ProformaInvoice_ID ="+p_T_ProformaInvoice_ID;
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			//int i=1;
			while (rs.next())
			{
				return true;
			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
		log.log(Level.SEVERE, sql.toString(), e);
		}
		return false;
	}

	private ArrayList getlinePI(int p_T_ProformaInvoice_ID) {
		ArrayList data= new ArrayList();
		String sql = " SELECT  T_ProformaInvoiceLine_ID "
				+ " from T_ProformaInvoiceLine where AD_Client_ID ="+p_AD_Client_ID
				+ " and T_ProformaInvoice_ID ="+p_T_ProformaInvoice_ID;
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			int i=1;
			while (rs.next())
			{
				data.add(rs.getInt(1));
			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
		log.log(Level.SEVERE, sql.toString(), e);
		}
		return data;
	}

	private int getLCDocTypeID() {

		int C_DocType_ID=0;
		String sql = " SELECT C_DocType_ID "
				+ " from C_DocType where AD_Client_ID ="+p_AD_Client_ID
				+ " and name ='L/C Purchase Order' ";
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			int i=1;
			while (rs.next())
			{
				C_DocType_ID=rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
		log.log(Level.SEVERE, sql.toString(), e);
		}
		return C_DocType_ID;
	}
	private int getC_ConversionType() {

		int C_ConversionType_ID=0;
		String sql = " select C_ConversionType_ID from C_ConversionType where name='Spot' ";
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			int i=1;
			while (rs.next())
			{
				C_ConversionType_ID=rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
		log.log(Level.SEVERE, sql.toString(), e);
		}
		return C_ConversionType_ID;
	}

}
