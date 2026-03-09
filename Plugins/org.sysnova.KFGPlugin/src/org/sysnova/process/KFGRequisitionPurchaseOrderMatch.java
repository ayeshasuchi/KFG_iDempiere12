package org.eevolution.process;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.logging.Level;

import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.compiere.util.Trx;

import java.sql.PreparedStatement;

/**
 * 
 * @author Asad
 * Requisition purchase order match.
 * Match the purchase order with the related requisition.
 * Requisition and Purchase Order both document must be completed.
 * 
 *
 */
public class KFGRequisitionPurchaseOrderMatch  extends SvrProcess
{
        /**
         *      Prepare
         */
        int p_M_Requisition_ID = 0;
        int p_M_RequisitionLine_ID = 0;
        int p_C_Order_ID = 0;
        int p_C_OrderLine_ID = 0;
        
        protected void prepare ()
        {
        }
        
        /**
         *      Process
         *      @return info
         *      @throws Exception
         */
        //prepare of doIt  @Error@ is returned than it is a failure
        protected String doIt ()
                throws Exception
        {
                 PreparedStatement pstmt = null;
                 ResultSet rs = null;
                 int p_Match_ID = getRecord_ID();
            
                 //T_POL_RL_Match = Temporary - Purchase Order Line - Requisition Line Match
         String sql = "SELECT M_Requisition_ID,M_RequisitionLine_ID,C_Order_ID,C_OrderLine_ID FROM T_POL_RL_Match WHERE T_POL_RL_Match_ID = "+p_Match_ID;
                
         try
         {
                pstmt = DB.prepareStatement(sql, get_TrxName());
            rs = pstmt.executeQuery();
            if(rs.next())
            {
                p_M_Requisition_ID = rs.getInt(1);
                p_M_RequisitionLine_ID = rs.getInt(2);
                p_C_Order_ID = rs.getInt(3);
                p_C_OrderLine_ID = rs.getInt(4);

                /*
                 * Remaining qty
                 */
                sql = "SELECT SUM(Qty) FROM T_POL_RL_Match WHERE Qty>=0 AND M_Requisition_ID="+p_M_Requisition_ID+" AND M_RequisitionLine_ID="+p_M_RequisitionLine_ID+
                          " GROUP BY M_Requisition_ID,M_RequisitionLine_ID";
                int BoughtQty = DB.getSQLValue(get_TrxName(), sql);
                        
                sql = "SELECT Qty FROM M_RequisitionLine WHERE M_Requisition_ID="+p_M_Requisition_ID+" AND M_RequisitionLine_ID="+p_M_RequisitionLine_ID;
                int RequisitionQty = DB.getSQLValue(get_TrxName(), sql);
                        
                if(BoughtQty >= RequisitionQty)
                {
                    log.saveError("PayrollError", "You have already purchase the full amount against this requisition.Requisition="
                                +p_M_Requisition_ID+", RequisitionLine="+p_M_RequisitionLine_ID);
                                
                    sql = "UPDATE T_POL_RL_Match SET Qty = -1,Processed='Y' WHERE T_POL_RL_Match_ID = "+p_Match_ID;
                    pstmt = DB.prepareStatement(sql, get_TrxName());
                    int no = pstmt.executeUpdate();
                            
//                    Trx trx = Trx.get(get_TrxName(), false);
//                    trx.commit();
//                              
                                
                    return "You have already purchase the full amount against this requisition.Requisition="
                                        +p_M_Requisition_ID+", RequisitionLine="+p_M_RequisitionLine_ID;
                }
                        
                pstmt = DB.prepareStatement(sql, get_TrxName());
                        
                sql = "UPDATE T_POL_RL_Match SET Processed='Y',Qty = (SELECT QtyOrdered FROM C_OrderLine WHERE C_Order_ID = "+p_C_Order_ID+
                                " AND C_OrderLine_ID="+p_C_OrderLine_ID+") WHERE T_POL_RL_Match_ID = "+p_Match_ID;
                        
                pstmt = DB.prepareStatement(sql, get_TrxName());
                int no = pstmt.executeUpdate();
                        
            }
         }
                
         catch(Exception e)
         {
                log.log(Level.SEVERE, sql, e);
         }
            
         finally
         {
            rs.close();
            pstmt.close();
            rs= null;
            pstmt = null;
         }
        
//              Trx trx = Trx.get(get_TrxName(), false);
//              trx.commit();
//              
                return "@OK@";
        }       //      doIt
        
}
