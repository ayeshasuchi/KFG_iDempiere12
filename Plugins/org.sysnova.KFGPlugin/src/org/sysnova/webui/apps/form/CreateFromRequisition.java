/******************************************************************************
 * Copyright (C) 2009 Low Heng Sin                                            *
 * Copyright (C) 2009 Idalica Corporation                                     *
 * This program is free software; you can redistribute it and/or modify it    *
 * under the terms version 2 of the GNU General Public License as published   *
 * by the Free Software Foundation. This program is distributed in the hope   *
 * that it will be useful, but WITHOUT ANY WARRANTY; without even the implied *
 * warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.           *
 * See the GNU General Public License for more details.                       *
 * You should have received a copy of the GNU General Public License along    *
 * with this program; if not, write to the Free Software Foundation, Inc.,    *
 * 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA.                     *
 *****************************************************************************/

package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Vector;
import java.util.logging.Level;

import org.compiere.apps.IStatusBar;
import org.compiere.grid.CreateFrom;
import org.compiere.minigrid.IMiniTable;
import org.compiere.model.GridTab;
import org.compiere.model.MRfQ;
import org.compiere.model.X_C_RfQLine;
import org.compiere.model.X_C_RfQLineQty;
import org.compiere.model.X_M_RequisitionLine;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.sysnova.model.MRfQLineExt;

/**
 *  @author shyamal@sysnova.com
 *  
 */
public class CreateFromRequisition extends CreateFrom 
{
	/**
	 *  Protected Constructor
	 *  @param mTab MTab
	 */
	public CreateFromRequisition(GridTab mTab)
	{
		super(mTab);
		log.info(mTab.toString());
	}

	/**
	 *  Dynamic Init
	 *  @return true if initialized
	 */
	public boolean dynInit() throws Exception
	{
		log.config("");
		setTitle(Msg.getElement(Env.getCtx(), "M_Requisition_ID", false) + " .. " + Msg.translate(Env.getCtx(), "CreateFrom"));
		
		return true;
	}   //  dynInit

	
	protected Vector<Vector<Object>> getRequisitionData(String RequisitionNoField, int M_Product_ID, Timestamp dateFrom, Timestamp dateTo)
	{
		Vector<Vector<Object>> data = new Vector<Vector<Object>>();
		StringBuffer sql = new StringBuffer("select distinct (coalesce(reqqty,0)-sum(coalesce(rfqqty,0))) as qty,C_Uom_ID,uom,M_Product_ID,product,"
				+" documentno,M_Requisition_ID,M_RequisitionLine_ID,rfql"
				+" from (" 
					+" select distinct coalesce(rl.qty,0)reqqty,coalesce(rfqlqty.qty,0)rfqqty,u.C_Uom_ID,u.name as uom,p.M_Product_ID, p.Name as product,"
					+" r.documentno,r.M_Requisition_ID,rl.M_RequisitionLine_ID,coalesce(rfql.m_requisitionLine_ID,0) rfql ,r.datedoc,r.docstatus"
					+ " from m_requisition r "
					+" join m_requisitionline rl on(r.m_requisition_ID=rl.m_requisition_ID)"
					+" join m_product p on(rl.m_product_ID=p.m_product_ID)"
					+" join c_uom u on(p.c_Uom_ID=u.c_Uom_ID)"
					+" left join c_rfqline rfql on(rl.m_requisitionLine_ID=rfql.m_requisitionLine_ID)"
					+" left join c_rfqlineqty rfqlqty on(rfql.c_rfqline_id=rfqlqty.c_rfqline_id)"
					+" left join T_Match_PO_ReqLine tmpr on(rl.m_requisitionLine_ID=tmpr.m_requisitionLine_ID)"
					+" left join c_orderline ordl on(tmpr.c_orderline_id=ordl.c_orderline_id )"
					+" left join c_order ord on(r.documentno=ord.poreference and issotrx='N' and ord.c_order_id=ordl.c_order_id)"
					+" where r.docstatus in('CO')"
					+" and (rl.c_orderline_id is null or (coalesce(rl.c_orderline_id,0)>0 and (rl.qty-coalesce(ordl.qtyordered,0))>0))"
					+" and (coalesce(rfql.m_requisitionLine_ID,0) = 0  or (coalesce(rfql.m_requisitionLine_ID,0)>0 and (rl.qty-rfqlqty.qty)>0))"
					+" ) as p where docstatus='CO'");
		if (!RequisitionNoField.equals(""))
			sql.append(" AND documentno='"+RequisitionNoField+"'");
		if (dateFrom!=null && dateTo!=null)
			sql.append(" and datedoc between '"+dateFrom+"' and '"+dateTo+"'");
		if (M_Product_ID> 0)
			sql.append(" AND m_product_id="+M_Product_ID);
			sql.append(" group by reqqty,C_Uom_ID,uom,M_Product_ID,product,documentno,M_Requisition_ID,M_RequisitionLine_ID,rfql");
			sql.append(" order by documentno,M_RequisitionLine_ID");
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try
		{
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next())
			{
				Vector<Object> line = new Vector<Object>(7);
				line.add(new Boolean(false)); // 0-Selection
				BigDecimal qty = rs.getBigDecimal(1);
				line.add(qty);
				KeyNamePair pp = new KeyNamePair(rs.getInt(2), rs.getString(3));
				line.add(pp); // UOM
				pp = new KeyNamePair(rs.getInt(4), rs.getString(5));
				line.add(pp); // Product
				String documentno = rs.getString(6);
				line.add(documentno);
				int M_Requisition_ID = rs.getInt(7);
				line.add(M_Requisition_ID);
				int M_RequisitionLine_ID = rs.getInt(8);
				line.add(M_RequisitionLine_ID);
				data.add(line);
			}
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
	    finally
	    {
	    	DB.close(rs, pstmt);
	    	rs = null; pstmt = null;
	    }
		return data;
	}	

	
	/**
	 *  List number of rows selected
	 */
	public void info()
	{

	}

	protected void configureMiniTable (IMiniTable miniTable)
	{
		miniTable.setColumnClass(0, Boolean.class, false);     //  Selection
		miniTable.setColumnClass(1, BigDecimal.class, false);      //  Qty
		miniTable.setColumnClass(2, String.class, true);          //  UOM
		miniTable.setColumnClass(3, String.class, true);  //  Product
		miniTable.setColumnClass(4, String.class, true);   //  documentno
		miniTable.setColumnClass(5, String.class, true); //  M_Requisition_ID
		miniTable.setColumnClass(6, String.class, true);     //  M_RequisitionLine_ID
		miniTable.autoSize();
		
	}

	/**
	 *  Save - Create Invoice Lines
	 *  @return true if saved
	 */
	public boolean save(IMiniTable miniTable, String trxName)
	{
		boolean status=false;
		int j=1;
		int C_RfQ_ID = ((Integer) getGridTab().getValue("C_RfQ_ID")).intValue();
		MRfQ rfq = new MRfQ(Env.getCtx(), C_RfQ_ID, trxName);

		for (int i = 0; i < miniTable.getRowCount(); i++)
		{
			if (((Boolean)miniTable.getValueAt(i, 0)).booleanValue()) {
				
				int line=j*10;

				BigDecimal QtyEntered = (BigDecimal) miniTable.getValueAt(i, 1); // Qty
				KeyNamePair pp = (KeyNamePair) miniTable.getValueAt(i, 2); // UOM
				int C_UOM_ID = pp.getKey();
				pp = (KeyNamePair) miniTable.getValueAt(i, 3); // Product
				int M_Product_ID = pp.getKey();
				
				String reqno = (String) miniTable.getValueAt(i, 4);
				int req_id = (Integer) miniTable.getValueAt(i, 5);
				int reqline_id = (Integer) miniTable.getValueAt(i, 6);
				
				X_M_RequisitionLine rlDes=new  X_M_RequisitionLine(Env.getCtx(),reqline_id, trxName);
				String description = rlDes.getDescription();

				MRfQLineExt rfql = new MRfQLineExt(Env.getCtx(), 0, trxName);
				rfql.setC_RfQ_ID(C_RfQ_ID);
				rfql.setLine(line);
				rfql.setAD_Org_ID(rfq.getAD_Org_ID());
				rfql.setM_Product_ID(M_Product_ID);
				rfql.set_ValueOfColumn("M_RequisitionLine_ID", reqline_id);
				//rfql.setM_RequisitionLine_ID(reqline_id);
				rfql.setDescription(description);
				rfql.save();
				
				X_C_RfQLineQty rfqlqty = new X_C_RfQLineQty(Env.getCtx(), 0, trxName);
				rfqlqty.setC_RfQLine_ID(rfql.getC_RfQLine_ID());
				rfqlqty.setAD_Org_ID(rfq.getAD_Org_ID());
				rfqlqty.setC_UOM_ID(C_UOM_ID);
				rfqlqty.setQty(QtyEntered);
				rfqlqty.save();
				status=true;
				j++;
			}
		}
		return status;		
	}

	protected Vector<String> getOISColumnNames()
	{
		//  Header Info
	    Vector<String> columnNames = new Vector<String>(7);
	    columnNames.add(Msg.getMsg(Env.getCtx(), "Select"));
	    columnNames.add(Msg.translate(Env.getCtx(), "Quantity"));
	    columnNames.add(Msg.translate(Env.getCtx(), "C_UOM_ID"));
	    columnNames.add(Msg.translate(Env.getCtx(), "M_Product_ID"));
	    columnNames.add(Msg.getElement(Env.getCtx(), "DocumentNo", false));
	    columnNames.add(Msg.getElement(Env.getCtx(), "M_Requisition_ID", false));
	    columnNames.add(Msg.getElement(Env.getCtx(), "M_RequisitionLine_ID", false));
	    
	    return columnNames;
	}

	/* ################## added for avoid error #################*/
	/* ################## added for transfer adempiere to idempiere #################*/
	@Override
	public Object getWindow() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void info(IMiniTable miniTable, IStatusBar statusBar) {
		// TODO Auto-generated method stub
		
	}
}
