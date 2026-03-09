package org.sysnova.model;

import java.sql.ResultSet;
import java.util.Properties;

import org.compiere.model.MRfQResponseLine;

public class MRfQResponseLineExt extends MRfQResponseLine {

	public MRfQResponseLineExt(Properties ctx, int C_RfQResponseLine_ID, String trxName) {
		super(ctx, C_RfQResponseLine_ID, trxName);
		// TODO Auto-generated constructor stub
	}

	public MRfQResponseLineExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}

	@Override
	protected boolean beforeSave(boolean newRecord) {

		if (getNegotiatedPrice().signum() == 1 || getPrice().signum() == 1) {
			X_C_RfQLine rfql = new X_C_RfQLine(Env.getCtx(), getC_RfQLine_ID(), get_TrxName());
			//
			/**
			 * Rifat added 12 jun 2022 TDS/VDS for Service/ product code Mail: Product,
			 * Fixed asset and service TDS and VDS Automation Process for KFG and KFIL.
			 */
			int TDSCount = 0;
			int VDSCount = 0;
			boolean TDSexempted = getTDSexempted();
			boolean TDSIncluding = getTDSIncluding();
			boolean TDSexcluding = getTDSexcluding();
			if (TDSIncluding) {

				TDSCount++;
			}
			if (TDSexcluding) {

				TDSCount++;
			}
			if (TDSCount == 1) {
				if (rfql.getM_Product_ID() != 0) {
					boolean isTDS = findProductTDS(rfql.getM_Product_ID());
					if (!isTDS) {
						MProduct m_prod = MProduct.get(getCtx(), rfql.getM_Product_ID());
						log.saveError("", Msg.translate(getCtx(), "TDS Not Setup In This Product: " + m_prod.getValue()
								+ "-" + m_prod.getName() + "." + " Line: " + getRfQLine()));
						return false;
					}
				}
			}
			if (TDSexempted) {
				TDSCount++;
			}

			if (TDSCount == 0) {
				log.saveError("", Msg.translate(getCtx(), "TDS Not Selected"));
				return false;
			} else if (TDSCount > 1) {
				log.saveError("", Msg.translate(getCtx(), "Multiple TDS Selection Not Allowed"));
				return false;
			}

			boolean VDSexcluding = getVDSexcluding();
			boolean VDSexempted = getVDSexempted();
			boolean VDSIncluding = getVDSIncluding();
			if (VDSexcluding) {
				VDSCount++;
			}
			if (VDSIncluding) {
				VDSCount++;
			}
			if (VDSCount == 1) {
				if (rfql.getM_Product_ID() != 0) {
					String VatRate = getVATRate();
					BigDecimal vatrate = Env.ZERO;
					try {
						vatrate = new BigDecimal("" + VatRate);
					} catch (Exception e) {
						log.saveError("", Msg.translate(getCtx(), "VAT Rate Not Selected"));
						return false;
					}
				}
			}
			if (VDSexempted) {
				VDSCount++;
			}
			if (VDSCount == 0) {
				log.saveError("", Msg.translate(getCtx(), "VDS Not Selected"));
				return false;
			} else if (VDSCount > 1) {
				log.saveError("", Msg.translate(getCtx(), "Multiple VDS Selection Not Allowed"));
				return false;
			}
		}
		// Rifat end
		
		super.beforeSave(newRecord);

	}
	
	protected boolean findProductTDS(int M_Product_ID){

        boolean found=false;
        StringBuffer sql2 = new StringBuffer("");
        int T_ProductTDS_ID=0;
        sql2.append(
                "select T_TDS_ID from m_Product mp" +
                " where T_TDS_ID>1 and M_Product_ID="+M_Product_ID );
            try
            {
                PreparedStatement pstmt2 = DB.prepareStatement(sql2.toString(), get_TrxName());
                ResultSet rs2 = pstmt2.executeQuery();
                if (rs2.next())
                {
                    T_ProductTDS_ID=rs2.getInt(1);
                }
                rs2.close();
                pstmt2.close();
            }
            catch (SQLException e)
            {
                log.log(Level.SEVERE, sql2.toString(), e);
            }
            if(T_ProductTDS_ID>1){
                return true;
            }
        return found;
    } 

}
