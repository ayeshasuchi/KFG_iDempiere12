/******************************************************************************
 * Product: Adempiere ERP & CRM Smart Business Solution                        *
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
package org.sysnova.model;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Properties;
import java.util.StringTokenizer;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.exceptions.AdempiereException;
import org.compiere.model.MBPGroup;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MProduct;
import org.compiere.model.MTax;
import org.compiere.util.*;

/**
 * Rifat added 28 Sep 2021 Mail: TDS/AIT for Service types product code
 */
public class CalculateTDSVDS extends MInvoice {
	public CalculateTDSVDS(Properties ctx, int C_Invoice_ID, String trxName) {
		super(ctx, C_Invoice_ID, trxName);
	}

	private static final long serialVersionUID = 1L;
	private static CLogger log = CLogger.getCLogger(CalculateTDSVDS.class);
	private MTax[] m_childTaxes = null;
	BigDecimal VDSStdRate = new BigDecimal("15");
	Timestamp acctDate = null;
	String Supplier_Status = "";

	public void TDSVDS(boolean isReversal, String DocTypeName) {
		if (isSOTrx()) {
			return;
		}
		Timestamp invd = getDateInvoiced();
		int year = invd.getYear() + 1900;
		int month = invd.getMonth() + 1;
		int year1;
		String finyr = null;
		if (month != ' ') {
			if (month > 6) {
				year1 = invd.getYear() + 1 + 1900;
				finyr = year + "-" + year1;
			} else {
				year1 = invd.getYear() - 1 + 1900;
				finyr = year1 + "-" + year;
			}
		}
		MInvoiceLine[] lines = getLines(false);
		String taxid = getADOrgTaxID(getAD_Org_ID());
		if (taxid.length() < 1) {
			throw new AdempiereException("Organization TaxID not Found");
		}
		Supplier_Status = get_ValueAsString("Supplier_Status");
		if (Supplier_Status == null) {
			Supplier_Status = "N";// Not selected
		}
		for (int i = 0; i < lines.length; i++) {
			MInvoiceLineExt line = new MInvoiceLineExt(getCtx(), lines[i].get_ID(), get_TrxName());
			MInvoice invoice = new MInvoice(getCtx(), line.getC_Invoice_ID(), get_TrxName());
			acctDate = invoice.getDateAcct();
			int M_Product_ID = line.getM_Product_ID();
			if (M_Product_ID < 1) {
				continue; // No TDS-VDS applicable for Charge Item. Should be use Service Product
			}
			if (line.getTDSexempted() && line.getVDSexempted()) {
				continue;
			}
			BigDecimal PriceActual = Env.ZERO;
			if (DocTypeName.compareTo("AP CreditMemo") == 0)
				PriceActual = line.getLineNetAmt().negate();
			else
				PriceActual = line.getLineNetAmt();
			if (M_Product_ID > 1) {
				MProduct m_prod = new MProduct(getCtx(), M_Product_ID, get_TrxName());
				if (m_prod.getProductType().compareTo("I") == 0 || m_prod.getProductType().compareTo("A") == 0) {
					// Only item and (Fixed Asset)
					int T_TDS_ID = getTDS_ID(M_Product_ID);
					if (isReversal) {
						if (!line.getTDSexempted()) {
							itemInvoiceReverse(line, PriceActual, finyr, taxid, T_TDS_ID);
						}
						continue;
					}
					// int T_VDS_ID = getVDS_ID(M_Product_ID);
					int T_VDS_ID = 0;
					if (line.getTDSIncluding()) {
						if (line.getVDSIncluding()) { // done -01
							BigDecimal totalVDS = CalculateItemVDSIncluding(PriceActual, line);
							CalculateItemTDSIncluding(line, PriceActual, finyr, taxid, T_TDS_ID, totalVDS);
						}
						if (line.getVDSexcluding()) { // done -03
							BigDecimal totalVDS = CalculateItemVDSexcluding(PriceActual, line, T_VDS_ID);
							CalculateItemTDSIncluding(line, PriceActual, finyr, taxid, T_TDS_ID, Env.ZERO);
						}
						if (line.getVDSexempted()) { // done -07
							CalculateItemTDSIncluding(line, PriceActual, finyr, taxid, T_TDS_ID, Env.ZERO);
						}
					} else if (line.getTDSexcluding()) {
						if (line.getVDSIncluding()) { // done -02
							BigDecimal DeductVDS = DeductItemVDSIncluding(PriceActual, line);
							CalculateItemTDSexcluding(line, PriceActual, finyr, taxid, T_TDS_ID, DeductVDS);
						}
						if (line.getVDSexcluding()) { // done -04
							CalculateItemTDSexcluding(line, PriceActual, finyr, taxid, T_TDS_ID, Env.ZERO);
						}
						if (line.getVDSexempted()) { // done -08
							CalculateItemTDSexcluding(line, PriceActual, finyr, taxid, T_TDS_ID, Env.ZERO);
						}
					} else if (line.getTDSexempted()) {
						if (line.getVDSIncluding()) { // done -05
							BigDecimal DeductVDS = CalculateItemVDSIncluding(PriceActual, line);
						}
						if (line.getVDSexcluding()) {// done -06
							BigDecimal totalVDS = CalculateItemVDSexcluding(PriceActual, line, T_VDS_ID);
						}
						// if (line.getVDSexempted()) { // done -8
						// CalculateItemTDSexempted(line, PriceActual, finyr, taxid, T_TDS_ID,
						// Env.ZERO);
						// }
					}
				}
				if (m_prod.getProductType().compareTo("S") == 0) {
					// Only Service Product
					if (isReversal) {
						continue;
					}
					int T_TDS_ID = getTDS_ID(M_Product_ID);
					if (line.getTDSIncluding()) {
						if (line.getVDSIncluding()) { // done a
							BigDecimal totalVDS = CalculateServiceVDSIncluding(PriceActual, line);
							CalculateServiceTDSIncluding(line, PriceActual, finyr, taxid, T_TDS_ID, totalVDS);
						}
						if (line.getVDSexcluding()) { // done c
							BigDecimal totalVDS = CalculateServiceVDSexcluding(PriceActual, line);
							CalculateServiceTDSIncluding(line, PriceActual, finyr, taxid, T_TDS_ID, Env.ZERO);
						}
						if (line.getVDSexempted()) {// done f
							CalculateServiceTDSIncluding(line, PriceActual, finyr, taxid, T_TDS_ID, Env.ZERO);
						}
					} else if (line.getTDSexcluding()) {
						if (line.getVDSIncluding()) { // done b
							BigDecimal DeductVDS = DeductItemVDSIncluding(PriceActual, line);
							CalculateServiceTDSexcluding2(line, PriceActual, finyr, taxid, T_TDS_ID, DeductVDS);
						}
						if (line.getVDSexcluding()) { // done 0d
							CalculateServiceTDSexcluding(line, PriceActual, finyr, taxid, T_TDS_ID, Env.ZERO, false);
						}
						if (line.getVDSexempted()) { // done g
							CalculateServiceTDSexcluding(line, PriceActual, finyr, taxid, T_TDS_ID, Env.ZERO, true);
						}
					} else if (line.getTDSexempted()) {
						if (line.getVDSIncluding()) { // done e
							CalculateServiceVDSIncluding(PriceActual, line);
						}
						if (line.getVDSexcluding()) { // done h
							CalculateServiceVDSexcluding(PriceActual, line);
						}
					}
				}
			}
		}
	}// calculateTax

	public void itemInvoiceReverse(MInvoiceLine line1, BigDecimal PriceActual, String finyr, String taxid,
			int T_TDS_ID) {

		MInvoiceLineExt line = new MInvoiceLineExt(Env.getCtx(), line1.get_ID(), get_TrxName());
		// done -1 // done -3 // done -7
		BigDecimal TDSRate = Env.ZERO;
		int c_BPartner_AIT_ID = 0;
		BigDecimal deduction = Env.ZERO;
		BigDecimal purchase_amt = Env.ZERO;
		BigDecimal totalPurchaseAmount = Env.ZERO;
		BigDecimal totalTDS = Env.ZERO;
		StringBuffer sql = new StringBuffer("");
		sql = new StringBuffer("");
		sql.append(" " + " Select c_BPartner_AIT_ID,COALESCE(deduction,0),COALESCE(purchase_amt,0)"
				+ " from c_BPartner_AIT " + " where financial_year ='" + finyr + "'" + " and c_bpartner_id ='"
				+ getC_BPartner_ID() + "'" + " and org_taxid ='" + taxid + "'" + " and T_TDS_ID='" + T_TDS_ID + "'");
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				c_BPartner_AIT_ID = rs.getInt(1);
				deduction = rs.getBigDecimal(2);
				purchase_amt = rs.getBigDecimal(3);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		line.setDescription(" || Pre TDS Amt: " + purchase_amt.setScale(getPrecision(), BigDecimal.ROUND_HALF_UP)
				+ " || Prededuction: " + deduction.setScale(getPrecision(), BigDecimal.ROUND_HALF_UP));
		Boolean is_Save = line.save(get_TrxName());
		if (is_Save == false)
			throw new AdempiereException("TDS amount not updated in C_InvoiceLine.Line: " + line.getLine());
		boolean isTariffRate = false;
		BigDecimal stdrate = VDSStdRate;
		String VatRate = line.getVATRate();
		BigDecimal vatrate = Env.ZERO;
		try {
			if (VatRate == null) {
				vatrate = Env.ZERO;
			} else
				vatrate = new BigDecimal("" + VatRate);
		} catch (Exception e) {
			throw new AdempiereException("VAT Rate Not Selected for C_InvoiceLine.Line: " + line.getLine());
		}
		isTariffRate = line.isTariffRate();
		if (!isTariffRate) {
			if (stdrate.compareTo(vatrate) == 0 || Supplier_Status.compareTo("M") == 0) {// This is reduce Rate
				// PriceActual=PriceActual.subtract(line.getcalculatedVAT_Amt());
				PriceActual = PriceActual.add(line.getcalculatedVAT_Amt());
			}
		}
		totalPurchaseAmount = purchase_amt.add(PriceActual).add(line.getVatAmt());
		totalTDS = deduction.add(line.getTaxAmt().negate());
		;
		updatec_BPartner_AIT(c_BPartner_AIT_ID, line, finyr, totalTDS, totalPurchaseAmount, taxid, T_TDS_ID);

	}

	public void CalculateServiceTDSexcluding(MInvoiceLine line1, BigDecimal PriceActual, String finyr, String taxid,
			int T_TDS_ID, BigDecimal totalVDS, Boolean IsVDSExempted) {
		
		MInvoiceLineExt line = new MInvoiceLineExt(Env.getCtx(), line1.get_ID(), get_TrxName());
		// done 0d //done g
		BigDecimal TDSRate = Env.ZERO;
		int c_BPartner_AIT_ID = 0;
		BigDecimal deduction = Env.ZERO;
		BigDecimal purchase_amt = Env.ZERO;
		BigDecimal totalPurchaseAmount = Env.ZERO;
		StringBuffer sql = new StringBuffer("");
		BigDecimal tdsRate = Env.ZERO;
		BigDecimal invoicefinancingamt = Env.ZERO;
		String isinvoicefinancing = "";
		int T_TDSslab_ID = 0;
		int T_TDSinvoicefinancing_ID = 0;
		sql.append(" select rate,T_TDSslab_ID,isinvoicefinancing,COALESCE(invoicefinancingamt,0) from T_TDS v"
				+ " join T_TDSslab vs on (v.T_TDS_ID=vs.T_TDS_ID)" + " Where v.T_TDS_ID=" + T_TDS_ID
				+ " and rangefrom<=" + PriceActual + " AND v.validFrom<='" + acctDate + "'"
				+ "  and vs.isActive='Y' and v.isActive='Y' order by rangefrom desc");
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				tdsRate = rs.getBigDecimal(1);
				T_TDSslab_ID = rs.getInt(2);
				isinvoicefinancing = rs.getString(3);
				invoicefinancingamt = rs.getBigDecimal(4);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			throw new AdempiereException(sql.toString() + " Error " + e.getMessage());
		}
		if (T_TDSslab_ID < 1)
			throw new AdempiereException(" No TDS Rate/Slab Found for this invoiceline. Line: " + line.getLine());
		BigDecimal lineTDSAmt = PriceActual
				.divide((Env.ONE.subtract(tdsRate.divide(Env.ONEHUNDRED, getPrecision(), BigDecimal.ROUND_HALF_UP))),
						getPrecision(), BigDecimal.ROUND_HALF_UP)
				.multiply(tdsRate.divide(Env.ONEHUNDRED, getPrecision(), BigDecimal.ROUND_HALF_UP));
		lineTDSAmt = lineTDSAmt.setScale(getPrecision(), BigDecimal.ROUND_HALF_UP);
		BigDecimal Purchaseprice = PriceActual.add(lineTDSAmt);
		BigDecimal VDS = Env.ZERO;
		if (!line.getVDSexempted()) {
			VDS = CalculateServiceVDSIncluding2(Purchaseprice, line);
		}
		Purchaseprice = Purchaseprice.add(VDS.negate());
		if (lineTDSAmt.signum() != 0 || VDS.signum() != 0) {
			line.setTaxAmt(lineTDSAmt.negate());
			// if(T_TDSslab_ID>1)
			// line.setT_TDSSlab_ID(T_TDSslab_ID);
			line.setPrice((Purchaseprice).divide(line.getQtyInvoiced(), getPrecision(), BigDecimal.ROUND_HALF_UP)
					.setScale(getPrecision(), BigDecimal.ROUND_HALF_UP));
			line.setPriceList((Purchaseprice).divide(line.getQtyInvoiced(), getPrecision(), BigDecimal.ROUND_HALF_UP)
					.setScale(getPrecision(), BigDecimal.ROUND_HALF_UP));
			// line.setLineNetAmt(Purchaseprice.setScale(getPrecision(),
			// BigDecimal.ROUND_HALF_UP));
			// line.setLineTotalAmt(Purchaseprice.setScale(getPrecision(),
			// BigDecimal.ROUND_HALF_UP));
			line.setLineNetAmt((line.getPriceActual().multiply(line.getQtyInvoiced())).setScale(getPrecision(),
					BigDecimal.ROUND_HALF_UP));
			line.setLineTotalAmt((line.getPriceActual().multiply(line.getQtyInvoiced())).setScale(getPrecision(),
					BigDecimal.ROUND_HALF_UP));
			Boolean is_Save = line.save(get_TrxName());
			if (is_Save == false)
				throw new AdempiereException("TDS amount not updated in C_InvoiceLine.Line: " + line.getLine());
		}
	}

	public BigDecimal CalculateServiceVDSexcluding(BigDecimal PriceActual, MInvoiceLine line1) { // done c //done
																								// hCalculateServiceVDSexcluding(PriceActual,
		MInvoiceLineExt line = new MInvoiceLineExt(Env.getCtx(), line1.get_ID(), get_TrxName());																			// line, T_VDS_ID);
		boolean isTariffRate = false;
		BigDecimal stdrate = VDSStdRate;
		String VatRate = line.getVATRate();
		BigDecimal vatrate = Env.ZERO;
		try {
			vatrate = new BigDecimal("" + VatRate);
		} catch (Exception e) {
			throw new AdempiereException("VAT Rate Not Selected for C_InvoiceLine.Line: " + line.getLine());
		}
		isTariffRate = line.isTariffRate();

		BigDecimal totalVDS = Env.ZERO;
		if (vatrate.signum() == 1) {
			if (!isTariffRate) {
				// =B34*15%
				totalVDS = ((PriceActual.divide(Env.ONEHUNDRED, getPrecision(), BigDecimal.ROUND_HALF_UP))
						.multiply(vatrate));
			} else {
				totalVDS = line.getQtyInvoiced().multiply(vatrate);
			}
			totalVDS = totalVDS.setScale(getPrecision(), BigDecimal.ROUND_HALF_UP);
		}
		if (totalVDS.signum() != 0) {
			line.setVatAmt(totalVDS.negate());
			line.setcalculatedVAT_Amt(totalVDS.negate());
			line.setPrice(
					(PriceActual.add(totalVDS)).divide(line.getQtyInvoiced(), getPrecision(), BigDecimal.ROUND_HALF_UP)
							.setScale(getPrecision(), BigDecimal.ROUND_HALF_UP));
			line.setPriceList(
					(PriceActual.add(totalVDS)).divide(line.getQtyInvoiced(), getPrecision(), BigDecimal.ROUND_HALF_UP)
							.setScale(getPrecision(), BigDecimal.ROUND_HALF_UP));
			// line.setLineNetAmt(PriceActual.add(totalVDS).setScale(getPrecision(),
			// BigDecimal.ROUND_HALF_UP));
			// line.setLineTotalAmt(PriceActual.add(totalVDS).setScale(getPrecision(),
			// BigDecimal.ROUND_HALF_UP));
			line.setLineNetAmt((line.getPriceActual().multiply(line.getQtyInvoiced())).setScale(getPrecision(),
					BigDecimal.ROUND_HALF_UP));
			line.setLineTotalAmt((line.getPriceActual().multiply(line.getQtyInvoiced())).setScale(getPrecision(),
					BigDecimal.ROUND_HALF_UP));
			// line.setT_VDSSlab_ID(T_VDSslab_ID);
			if (line.save(get_TrxName()) == false)
				throw new AdempiereException("Product VDS amount not Saved in C_InvoiceLine. Tax amount: " + totalVDS);
		}
		return totalVDS.negate();
	}

	public void CalculateServiceTDSexcluding2(MInvoiceLine line1, BigDecimal PriceActual, String finyr, String taxid,
			int T_TDS_ID, BigDecimal totalVDS) {
		
		MInvoiceLineExt line = new MInvoiceLineExt(Env.getCtx(), line1.get_ID(), get_TrxName());
		// done b
		BigDecimal TDSRate = Env.ZERO;
		int c_BPartner_AIT_ID = 0;
		BigDecimal purchase_amt = Env.ZERO;
		BigDecimal totalPurchaseAmount = Env.ZERO;
		StringBuffer sql = new StringBuffer("");
		BigDecimal tdsRate = Env.ZERO;
		BigDecimal invoicefinancingamt = Env.ZERO;
		String isinvoicefinancing = "";
		int T_TDSslab_ID = 0;
		BigDecimal totalAmount = PriceActual.add(totalVDS);
		sql.append(" select rate,T_TDSslab_ID,isinvoicefinancing,COALESCE(invoicefinancingamt,0) from T_TDS v"
				+ " join T_TDSslab vs on (v.T_TDS_ID=vs.T_TDS_ID)" + " Where v.T_TDS_ID=" + T_TDS_ID
				+ " and rangefrom<=" + totalAmount + " AND v.validFrom<='" + acctDate + "'"
				+ "  and vs.isActive='Y' and v.isActive='Y' order by rangefrom desc");
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				tdsRate = rs.getBigDecimal(1);
				T_TDSslab_ID = rs.getInt(2);
				isinvoicefinancing = rs.getString(3);
				invoicefinancingamt = rs.getBigDecimal(4);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			throw new AdempiereException(sql.toString() + " Error " + e.getMessage());
		}
		if (T_TDSslab_ID < 1)
			throw new AdempiereException(" No TDS Rate/Slab Found for this invoiceline. Line: " + line.getLine());
		BigDecimal lineTDSAmt = totalAmount
				.divide((Env.ONE.subtract(tdsRate.divide(Env.ONEHUNDRED, getPrecision(), BigDecimal.ROUND_HALF_UP))),
						getPrecision(), BigDecimal.ROUND_HALF_UP)
				.multiply(tdsRate.divide(Env.ONEHUNDRED, getPrecision(), BigDecimal.ROUND_HALF_UP));
		lineTDSAmt = lineTDSAmt.setScale(getPrecision(), BigDecimal.ROUND_HALF_UP);
		BigDecimal VDS = Env.ZERO;
		if (!line.getVDSexempted()) {
			VDS = CalculateServiceVDSIncluding2(totalAmount.add(lineTDSAmt), line);
		}
		BigDecimal Purchaseprice = totalAmount.add(lineTDSAmt).add(VDS.negate());
		if (lineTDSAmt.signum() != 0 || VDS.signum() != 0) {
			line.setTaxAmt(lineTDSAmt.negate());
			// if(T_TDSslab_ID>1)
			// line.setT_TDSSlab_ID(T_TDSslab_ID);
			line.setPrice((Purchaseprice).divide(line.getQtyInvoiced(), getPrecision(), BigDecimal.ROUND_HALF_UP)
					.setScale(getPrecision(), BigDecimal.ROUND_HALF_UP));
			line.setPriceList((Purchaseprice).divide(line.getQtyInvoiced(), getPrecision(), BigDecimal.ROUND_HALF_UP)
					.setScale(getPrecision(), BigDecimal.ROUND_HALF_UP));
			// line.setLineNetAmt(Purchaseprice.setScale(getPrecision(),
			// BigDecimal.ROUND_HALF_UP));
			// line.setLineTotalAmt(Purchaseprice.setScale(getPrecision(),
			// BigDecimal.ROUND_HALF_UP));
			line.setLineNetAmt((line.getPriceActual().multiply(line.getQtyInvoiced())).setScale(getPrecision(),
					BigDecimal.ROUND_HALF_UP));
			line.setLineTotalAmt((line.getPriceActual().multiply(line.getQtyInvoiced())).setScale(getPrecision(),
					BigDecimal.ROUND_HALF_UP));
			Boolean is_Save = line.save(get_TrxName());
			if (is_Save == false)
				throw new AdempiereException("TDS amount not updated in C_InvoiceLine.Line: " + line.getLine());
		}
	}

	public BigDecimal CalculateServiceVDSIncluding(BigDecimal PriceActual, MInvoiceLine line1) { // done a //done b
																								// //done e
		MInvoiceLineExt line = new MInvoiceLineExt(Env.getCtx(), line1.get_ID(), get_TrxName());
		boolean isTariffRate = false;
		BigDecimal stdrate = VDSStdRate;
		String VatRate = line.getVATRate();
		BigDecimal vatrate = Env.ZERO;
		try {
			vatrate = new BigDecimal("" + VatRate);
		} catch (Exception e) {
			throw new AdempiereException("VAT Rate Not Selected for C_InvoiceLine.Line: " + line.getLine());
		}
		isTariffRate = line.isTariffRate();

		BigDecimal totalVDS = Env.ZERO;
		if (vatrate.signum() == 1) {
			if (!isTariffRate) {
				// =B20/115*15
				totalVDS = (PriceActual.divide((Env.ONEHUNDRED.add(vatrate)), getPrecision(), BigDecimal.ROUND_HALF_UP))
						.multiply(vatrate);
			} else {
				totalVDS = line.getQtyInvoiced().multiply(vatrate);
			}
			totalVDS = totalVDS.setScale(getPrecision(), BigDecimal.ROUND_HALF_UP);
		}

		if (totalVDS.signum() != 0) {
			line.setVatAmt(totalVDS.negate());
			line.setcalculatedVAT_Amt(totalVDS.negate());
			// line.setT_VDSSlab_ID(T_VDSslab_ID);
			if (line.save(get_TrxName()) == false)
				throw new AdempiereException("Product VDS amount not Saved in C_InvoiceLine. VDS amount: " + totalVDS
						+ " Line: " + line.getLine());
		}
		return totalVDS.negate();
	}

	public void CalculateServiceTDSIncluding(MInvoiceLine line1, BigDecimal PriceActual, String finyr, String taxid,
			int T_TDS_ID, BigDecimal totalVDS) {
		
		MInvoiceLineExt line = new MInvoiceLineExt(Env.getCtx(), line1.get_ID(), get_TrxName());
		// done a //done c //done f
		BigDecimal TDSRate = Env.ZERO;
		int c_BPartner_AIT_ID = 0;
		BigDecimal Purchaseprice = Env.ZERO;
		StringBuffer sql = new StringBuffer("");
		sql = new StringBuffer("");

		Purchaseprice = PriceActual.add(totalVDS);
		sql = new StringBuffer("");
		BigDecimal tdsRate = Env.ZERO;
		int T_TDSslab_ID = 0;
		sql.append(" select rate,T_TDSslab_ID from T_TDS v" + " join T_TDSslab vs on (v.T_TDS_ID=vs.T_TDS_ID)"
				+ " Where v.T_TDS_ID=" + T_TDS_ID + " and rangefrom<=" + Purchaseprice + " AND v.validFrom<='"
				+ acctDate + "'" + "  and vs.isActive='Y' and v.isActive='Y' order by rangefrom desc");
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				tdsRate = rs.getBigDecimal(1);
				T_TDSslab_ID = rs.getInt(2);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			throw new AdempiereException(sql.toString() + " Error " + e.getMessage());
		}
		if (T_TDSslab_ID < 1)
			throw new AdempiereException(" No TDS Rate/Slab Found for this invoiceline. Line: " + line.getLine());

		BigDecimal totalTDS = Purchaseprice
				.multiply(tdsRate.divide(Env.ONEHUNDRED, getPrecision(), BigDecimal.ROUND_HALF_UP));
		BigDecimal lineTDSAmt = totalTDS.setScale(getPrecision(), BigDecimal.ROUND_HALF_UP);

		line.setTaxAmt(lineTDSAmt.negate());
		line.setT_TDSSlab_ID(T_TDSslab_ID);
		Boolean is_Save = line.save(get_TrxName());
		if (is_Save == false)
			throw new AdempiereException("TDS amount not updated in C_InvoiceLine.Line: " + line.getLine());

	}

	public void CalculateItemTDSexempted(MInvoiceLine line1, BigDecimal PriceActual, String finyr, String taxid,
			int T_TDS_ID, BigDecimal totalVDS) {
		
		MInvoiceLineExt line = new MInvoiceLineExt(Env.getCtx(), line1.get_ID(), get_TrxName());
		// done -8
		BigDecimal TDSRate = Env.ZERO;
		int c_BPartner_AIT_ID = 0;
		BigDecimal deduction = Env.ZERO;
		BigDecimal purchase_amt = Env.ZERO;
		BigDecimal totalPurchaseAmount = Env.ZERO;
		StringBuffer sql = new StringBuffer("");
		sql = new StringBuffer("");
		sql.append(" " + " Select c_BPartner_AIT_ID,COALESCE(deduction,0),COALESCE(purchase_amt,0)"
				+ " from c_BPartner_AIT " + " where financial_year ='" + finyr + "'" + " and c_bpartner_id ='"
				+ getC_BPartner_ID() + "'" + " and org_taxid ='" + taxid + "'" + " and T_TDS_ID='" + T_TDS_ID + "'");
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				c_BPartner_AIT_ID = rs.getInt(1);
				deduction = rs.getBigDecimal(2);
				purchase_amt = rs.getBigDecimal(3);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		MBPGroup bPGroup = new MBPGroup(getCtx(), getC_BPartner().getC_BP_Group_ID(), get_TrxName());
		boolean IsSundryPartners = false;
		if (bPGroup.getName().compareTo("Vendor-SundryPartners") == 0 || bPGroup.getName().compareTo("Employee") == 0) { // no
																															// need
																															// to
																															// check
																															// cumulative
																															// invoice
																															// amt
			totalPurchaseAmount = PriceActual.add(totalVDS);
			IsSundryPartners = true;
			if (totalPurchaseAmount.compareTo(new BigDecimal(5000000)) != -1) {
				throw new AdempiereException("For SundryPartners, Invoice Amt More than 50 lac not allow");
			}
		} else {
			totalPurchaseAmount = PriceActual.add(purchase_amt).add(totalVDS);
		}

		sql = new StringBuffer("");
		BigDecimal tdsRate = Env.ZERO;
		BigDecimal invoicefinancingamt = Env.ZERO;
		String isinvoicefinancing = "";
		int T_TDSslab_ID = 0;
		int T_TDSinvoicefinancing_ID = 0;
		sql.append(" select rate,T_TDSslab_ID,isinvoicefinancing,COALESCE(invoicefinancingamt,0) from T_TDS v"
				+ " join T_TDSslab vs on (v.T_TDS_ID=vs.T_TDS_ID)" + " Where v.T_TDS_ID=" + T_TDS_ID
				+ " and rangefrom<=" + totalPurchaseAmount + " AND v.validFrom<='" + acctDate + "'"
				+ "  and vs.isActive='Y' and v.isActive='Y' order by rangefrom desc");
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				tdsRate = rs.getBigDecimal(1);
				T_TDSslab_ID = rs.getInt(2);
				isinvoicefinancing = rs.getString(3);
				invoicefinancingamt = rs.getBigDecimal(4);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			throw new AdempiereException(sql.toString() + " Error " + e.getMessage());
		}
		if (isinvoicefinancing.compareTo("Y") == 0 && invoicefinancingamt.compareTo(totalPurchaseAmount) != 1
				&& !IsSundryPartners) {
			sql = new StringBuffer("");
			sql.append(" select rate,T_TDSinvoicefinancing_ID from T_TDSinvoicefinancing v" + " Where v.T_TDS_ID="
					+ T_TDS_ID + " and rangefrom<=" + totalPurchaseAmount
					+ "  and v.isActive='Y' order by rangefrom desc");
			try {
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
				ResultSet rs = pstmt.executeQuery();
				if (rs.next()) {
					tdsRate = rs.getBigDecimal(1);
					T_TDSinvoicefinancing_ID = rs.getInt(2);
				}
				rs.close();
				pstmt.close();
			} catch (SQLException e) {
				throw new AdempiereException(sql.toString() + " Error " + e.getMessage());
			}
			MInvoice invoice = new MInvoice(getCtx(), line.getC_Invoice_ID(), get_TrxName());
			invoice.set_ValueOfColumn("Isinvoicefinancing", true);
			if (!invoice.save()) {
				throw new AdempiereException(" Isinvoicefinancing not save For LineNO: " + line.getLine());
			}
		}
		if (T_TDSslab_ID < 1 && T_TDSinvoicefinancing_ID < 1)
			throw new AdempiereException(" No TDS Rate/Slab Found for this invoiceline. Line: " + line.getLine());
		BigDecimal totalTDS = totalPurchaseAmount
				.multiply(tdsRate.divide(Env.ONEHUNDRED, getPrecision(), BigDecimal.ROUND_HALF_UP));
		BigDecimal lineTDSAmt = Env.ZERO;
		if (!IsSundryPartners) { // for SundryPartners cumulative invoice calculation not needed.
			lineTDSAmt = totalTDS.subtract(deduction);
		} else {
			lineTDSAmt = totalTDS;
		}
		lineTDSAmt = lineTDSAmt.setScale(getPrecision(), BigDecimal.ROUND_HALF_UP);
		line.setTaxAmt(lineTDSAmt.negate());
		line.setDescription(line.getDescription() + " || Pre TDS Amt: "
				+ purchase_amt.setScale(getPrecision(), BigDecimal.ROUND_HALF_UP) + " || Prededuction: "
				+ deduction.setScale(getPrecision(), BigDecimal.ROUND_HALF_UP));
		if (T_TDSslab_ID > 1)
			line.setT_TDSSlab_ID(T_TDSslab_ID);
		Boolean is_Save = line.save(get_TrxName());
		if (is_Save == false)
			throw new AdempiereException("TDS amount not updated in C_InvoiceLine.Line: " + line.getLine());
		if (IsSundryPartners) {
			totalPurchaseAmount = totalPurchaseAmount.add(purchase_amt);// add with previous balance
			totalTDS = totalTDS.add(deduction);
		}
		updatec_BPartner_AIT(c_BPartner_AIT_ID, line, finyr, totalTDS, totalPurchaseAmount, taxid, T_TDS_ID);
	}

	public void CalculateItemTDSIncluding(MInvoiceLine line1, BigDecimal PriceActual, String finyr, String taxid,
			int T_TDS_ID, BigDecimal totalVDS) {
		
		MInvoiceLineExt line = new MInvoiceLineExt(Env.getCtx(), line1.get_ID(), get_TrxName());
		// done -01 // done -03 // done -07
		BigDecimal TDSRate = Env.ZERO;
		int c_BPartner_AIT_ID = 0;
		BigDecimal deduction = Env.ZERO;
		BigDecimal purchase_amt = Env.ZERO;
		BigDecimal totalPurchaseAmount = Env.ZERO;
		StringBuffer sql = new StringBuffer("");
		sql = new StringBuffer("");
		sql.append(" " + " Select c_BPartner_AIT_ID,COALESCE(deduction,0),COALESCE(purchase_amt,0)"
				+ " from c_BPartner_AIT " + " where financial_year ='" + finyr + "'" + " and c_bpartner_id ='"
				+ getC_BPartner_ID() + "'" + " and org_taxid ='" + taxid + "'" + " and T_TDS_ID='" + T_TDS_ID + "'");
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				c_BPartner_AIT_ID = rs.getInt(1);
				deduction = rs.getBigDecimal(2);
				purchase_amt = rs.getBigDecimal(3);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		MBPGroup bPGroup = new MBPGroup(getCtx(), getC_BPartner().getC_BP_Group_ID(), get_TrxName());
		boolean IsSundryPartners = false;
		if (bPGroup.getName().compareTo("Vendor-SundryPartners") == 0 || bPGroup.getName().compareTo("Employee") == 0) { // no
																															// need
																															// to
																															// check
																															// cumulative
																															// invoice
																															// amt
			totalPurchaseAmount = PriceActual.add(totalVDS);
			IsSundryPartners = true;
			if (totalPurchaseAmount.compareTo(new BigDecimal(5000000)) != -1) {
				throw new AdempiereException("For SundryPartners, Invoice Amt More than 50 lac not allow");
			}
		} else {
			totalPurchaseAmount = PriceActual.add(purchase_amt).add(totalVDS);
		}
		sql = new StringBuffer("");
		BigDecimal tdsRate = Env.ZERO;
		BigDecimal invoicefinancingamt = Env.ZERO;
		String isinvoicefinancing = "";
		int T_TDSslab_ID = 0;
		int T_TDSinvoicefinancing_ID = 0;
		sql.append(" select rate,T_TDSslab_ID,isinvoicefinancing,COALESCE(invoicefinancingamt,0) from T_TDS v"
				+ " join T_TDSslab vs on (v.T_TDS_ID=vs.T_TDS_ID)" + " Where v.T_TDS_ID=" + T_TDS_ID
				+ " and rangefrom<=" + totalPurchaseAmount + " AND v.validFrom<='" + acctDate + "'"
				+ " and vs.isActive='Y' and v.isActive='Y' order by rangefrom desc");
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				tdsRate = rs.getBigDecimal(1);
				T_TDSslab_ID = rs.getInt(2);
				isinvoicefinancing = rs.getString(3);
				invoicefinancingamt = rs.getBigDecimal(4);
			}
			rs.close();
			pstmt.close();
			;
		} catch (SQLException e) {
			throw new AdempiereException(sql.toString() + " Error " + e.getMessage());
		}
		if (isinvoicefinancing.compareTo("Y") == 0 && invoicefinancingamt.compareTo(totalPurchaseAmount) != 1
				&& !IsSundryPartners) {
			sql = new StringBuffer("");
			sql.append(" select rate,T_TDSinvoicefinancing_ID from T_TDSinvoicefinancing v" + " Where v.T_TDS_ID="
					+ T_TDS_ID + " and rangefrom<=" + totalPurchaseAmount
					+ " and v.isActive='Y' order by rangefrom desc");
			try {
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
				ResultSet rs = pstmt.executeQuery();
				if (rs.next()) {
					tdsRate = rs.getBigDecimal(1);
					T_TDSinvoicefinancing_ID = rs.getInt(2);
				}
				rs.close();
				pstmt.close();
			} catch (SQLException e) {
				throw new AdempiereException(sql.toString() + " Error " + e.getMessage());
			}
			MInvoice invoice = new MInvoice(getCtx(), line.getC_Invoice_ID(), get_TrxName());
			invoice.set_ValueOfColumn("Isinvoicefinancing", true);
			if (!invoice.save()) {
				throw new AdempiereException(" Isinvoicefinancing not save For LineNO: " + line.getLine());
			}
		}
		if (T_TDSslab_ID < 1 && T_TDSinvoicefinancing_ID < 1)
			throw new AdempiereException(" No TDS Rate/Slab Found for this invoiceline. Line: " + line.getLine());
		BigDecimal totalTDS = totalPurchaseAmount
				.multiply(tdsRate.divide(Env.ONEHUNDRED, getPrecision(), BigDecimal.ROUND_HALF_UP));
		BigDecimal lineTDSAmt = Env.ZERO;
		if (!IsSundryPartners) { // for SundryPartners cumulative invoice calculation not needed.
			lineTDSAmt = totalTDS.subtract(deduction);
		} else {
			lineTDSAmt = totalTDS;
		}
		lineTDSAmt = lineTDSAmt.setScale(getPrecision(), BigDecimal.ROUND_HALF_UP);
		line.setTaxAmt(lineTDSAmt.negate());
		line.setDescription(line.getDescription() + " || Pre TDS Amt: "
				+ purchase_amt.setScale(getPrecision(), BigDecimal.ROUND_HALF_UP) + " || Prededuction: "
				+ deduction.setScale(getPrecision(), BigDecimal.ROUND_HALF_UP));
		if (T_TDSslab_ID > 1)
			line.setT_TDSSlab_ID(T_TDSslab_ID);
		Boolean is_Save = line.save(get_TrxName());
		if (is_Save == false)
			throw new AdempiereException("TDS amount not updated in C_InvoiceLine.Line: " + line.getLine());
		if (IsSundryPartners) {
			totalPurchaseAmount = totalPurchaseAmount.add(purchase_amt);// add with previous balance
			totalTDS = totalTDS.add(deduction);
		}
		updatec_BPartner_AIT(c_BPartner_AIT_ID, line, finyr, totalTDS, totalPurchaseAmount, taxid, T_TDS_ID);

	}

	public void CalculateItemTDSexcluding(MInvoiceLine line1, BigDecimal PriceActual, String finyr, String taxid,
			int T_TDS_ID, BigDecimal totalVDS) {
		
		MInvoiceLineExt line = new MInvoiceLineExt(Env.getCtx(), line1.get_ID(), get_TrxName());
		// done -02 // done -04 // done -08
		BigDecimal TDSRate = Env.ZERO;
		int c_BPartner_AIT_ID = 0;
		BigDecimal deduction = Env.ZERO;
		BigDecimal purchase_amt = Env.ZERO;
		BigDecimal totalPurchaseAmount = Env.ZERO;
		StringBuffer sql = new StringBuffer("");
		sql = new StringBuffer("");
		sql.append(" " + " Select c_BPartner_AIT_ID,COALESCE(deduction,0),COALESCE(purchase_amt,0)"
				+ " from c_BPartner_AIT " + " where financial_year ='" + finyr + "'" + " and c_bpartner_id ='"
				+ getC_BPartner_ID() + "'" + " and org_taxid ='" + taxid + "'" + " and T_TDS_ID='" + T_TDS_ID + "'");
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				c_BPartner_AIT_ID = rs.getInt(1);
				deduction = rs.getBigDecimal(2);
				purchase_amt = rs.getBigDecimal(3);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		MBPGroup bPGroup = new MBPGroup(getCtx(), getC_BPartner().getC_BP_Group_ID(), get_TrxName());
		boolean IsSundryPartners = false;
		BigDecimal Prepurchase_amt = Env.ZERO;
		BigDecimal Prededuction = Env.ZERO;
		if (bPGroup.getName().compareTo("Vendor-SundryPartners") == 0 || bPGroup.getName().compareTo("Employee") == 0) { // no
																															// need
																															// to
																															// check
																															// cumulative
																															// invoice
																															// amt
			IsSundryPartners = true;
		} else {
			Prepurchase_amt = purchase_amt;
			Prededuction = deduction;
		}
		sql = new StringBuffer("");
		BigDecimal tdsRate = Env.ZERO;
		BigDecimal invoicefinancingamt = Env.ZERO;
		String isinvoicefinancing = "";
		int T_TDSslab_ID = 0;
		int T_TDSinvoicefinancing_ID = 0;
		sql.append(" select rate,T_TDSslab_ID,isinvoicefinancing,COALESCE(invoicefinancingamt,0) from T_TDS v"
				+ " join T_TDSslab vs on (v.T_TDS_ID=vs.T_TDS_ID)" + " Where v.T_TDS_ID=" + T_TDS_ID
				+ " and rangefrom<=" + Prepurchase_amt + " AND v.validFrom<='" + acctDate + "'"
				+ " and vs.isActive='Y' and v.isActive='Y' order by rangefrom desc");
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				tdsRate = rs.getBigDecimal(1);
				T_TDSslab_ID = rs.getInt(2);
				isinvoicefinancing = rs.getString(3);
				invoicefinancingamt = rs.getBigDecimal(4);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			throw new AdempiereException(sql.toString() + " Error " + e.getMessage());
		}
		if (isinvoicefinancing.compareTo("Y") == 0 && invoicefinancingamt.compareTo(Prepurchase_amt) != 1
				&& !IsSundryPartners) {
			sql = new StringBuffer("");
			sql.append(" select rate,T_TDSinvoicefinancing_ID from T_TDSinvoicefinancing v" + " Where v.T_TDS_ID="
					+ T_TDS_ID + " and rangefrom<=" + Prepurchase_amt + " and v.isActive='Y' order by rangefrom desc");
			try {
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
				ResultSet rs = pstmt.executeQuery();
				if (rs.next()) {
					tdsRate = rs.getBigDecimal(1);
					T_TDSinvoicefinancing_ID = rs.getInt(2);
				}
				rs.close();
				pstmt.close();
			} catch (SQLException e) {
				throw new AdempiereException(sql.toString() + " Error " + e.getMessage());
			}
		}
		BigDecimal totalAmount = Prepurchase_amt.add(PriceActual).add(totalVDS);
		if (IsSundryPartners) {
			if (totalAmount.compareTo(new BigDecimal(5000000)) != -1) {
				throw new AdempiereException("For SundryPartners, Invoice Amt More than 50 lac not allow");
			}
		}
		BigDecimal tdsRate1 = Env.ZERO;
		BigDecimal invoicefinancingamt1 = Env.ZERO;
		String isinvoicefinancing1 = "";
		int T_TDSslab_ID1 = 0;
		int T_TDSinvoicefinancing_ID1 = 0;
		sql = new StringBuffer("");
		sql.append(" select rate,T_TDSslab_ID,isinvoicefinancing,COALESCE(invoicefinancingamt,0) from T_TDS v"
				+ " join T_TDSslab vs on (v.T_TDS_ID=vs.T_TDS_ID)" + " Where v.T_TDS_ID=" + T_TDS_ID
				+ " and rangefrom<=" + totalAmount + " AND v.validFrom<='" + acctDate + "'"
				+ "  and vs.isActive='Y' and v.isActive='Y' order by rangefrom desc");
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				tdsRate1 = rs.getBigDecimal(1);
				T_TDSslab_ID1 = rs.getInt(2);
				isinvoicefinancing1 = rs.getString(3);
				invoicefinancingamt1 = rs.getBigDecimal(4);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			throw new AdempiereException(sql.toString() + " Error " + e.getMessage());
		}
		if (isinvoicefinancing1.compareTo("Y") == 0 && invoicefinancingamt1.compareTo(totalAmount) != 1
				&& !IsSundryPartners) {
			sql = new StringBuffer("");
			sql.append(" select rate,T_TDSinvoicefinancing_ID from T_TDSinvoicefinancing v" + " Where v.T_TDS_ID="
					+ T_TDS_ID + " and rangefrom<=" + totalAmount + " and v.isActive='Y' order by rangefrom desc");
			try {
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
				ResultSet rs = pstmt.executeQuery();
				if (rs.next()) {
					tdsRate1 = rs.getBigDecimal(1);
					T_TDSinvoicefinancing_ID1 = rs.getInt(2);
				}
				rs.close();
				pstmt.close();
			} catch (SQLException e) {
				throw new AdempiereException(sql.toString() + " Error " + e.getMessage());
			}
			MInvoice invoice = new MInvoice(getCtx(), line.getC_Invoice_ID(), get_TrxName());
			invoice.set_ValueOfColumn("Isinvoicefinancing", true);
			if (!invoice.save()) {
				throw new AdempiereException(" Isinvoicefinancing not save For LineNO: " + line.getLine());
			}
		}
		if (T_TDSslab_ID1 < 1 && T_TDSinvoicefinancing_ID1 < 1)
			throw new AdempiereException(" No TDS Rate/Slab Found for this invoiceline. Line: " + line.getLine());
		totalPurchaseAmount = Prepurchase_amt
				.multiply(Env.ONE.subtract(tdsRate.divide(Env.ONEHUNDRED, getPrecision(), BigDecimal.ROUND_HALF_UP)))
				.add(PriceActual.add(totalVDS));
		totalPurchaseAmount = totalPurchaseAmount.divide(
				Env.ONE.subtract(tdsRate1.divide(Env.ONEHUNDRED, getPrecision(), BigDecimal.ROUND_HALF_UP)),
				getPrecision(), BigDecimal.ROUND_HALF_UP);
		BigDecimal totalTDS = totalPurchaseAmount
				.multiply(tdsRate1.divide(Env.ONEHUNDRED, getPrecision(), BigDecimal.ROUND_HALF_UP));
		BigDecimal lineTDSAmt = Env.ZERO;
		if (!IsSundryPartners) { // for SundryPartners cumulative invoice calculation not needed.
			lineTDSAmt = totalTDS.subtract(deduction);
			;
		} else {
			lineTDSAmt = totalTDS;
		}
		lineTDSAmt = lineTDSAmt.setScale(getPrecision(), BigDecimal.ROUND_HALF_UP);
		BigDecimal Purchaseprice = totalPurchaseAmount.subtract(Prepurchase_amt);
		BigDecimal VDS = Env.ZERO;
		if (!line.getVDSexempted()) {
			VDS = CalculateItemVDSIncluding2(Purchaseprice, line);
		}
		Purchaseprice = Purchaseprice.add(VDS.negate());
		if (lineTDSAmt.signum() != 0 || VDS.signum() != 0) {
			line.setTaxAmt(lineTDSAmt.negate());
			line.setDescription(line.getDescription() + " || Pre TDS Amt: "
					+ Prepurchase_amt.setScale(getPrecision(), BigDecimal.ROUND_HALF_UP) + " || Prededuction: "
					+ deduction.setScale(getPrecision(), BigDecimal.ROUND_HALF_UP));
			// if(T_TDSslab_ID1>1)
			// line.setT_TDSSlab_ID(T_TDSslab_ID1);
			line.setPrice((Purchaseprice).divide(line.getQtyInvoiced(), getPrecision(), BigDecimal.ROUND_HALF_UP)
					.setScale(getPrecision(), BigDecimal.ROUND_HALF_UP));
			line.setPriceList((Purchaseprice).divide(line.getQtyInvoiced(), getPrecision(), BigDecimal.ROUND_HALF_UP)
					.setScale(getPrecision(), BigDecimal.ROUND_HALF_UP));
			// line.setLineNetAmt(Purchaseprice.setScale(getPrecision(),
			// BigDecimal.ROUND_HALF_UP));
			// line.setLineTotalAmt(Purchaseprice.setScale(getPrecision(),
			// BigDecimal.ROUND_HALF_UP));
			line.setLineNetAmt((line.getPriceActual().multiply(line.getQtyInvoiced())).setScale(getPrecision(),
					BigDecimal.ROUND_HALF_UP));
			line.setLineTotalAmt((line.getPriceActual().multiply(line.getQtyInvoiced())).setScale(getPrecision(),
					BigDecimal.ROUND_HALF_UP));
			Boolean is_Save = line.save(get_TrxName());
			if (is_Save == false)
				throw new AdempiereException("TDS amount not updated in C_InvoiceLine.Line: " + line.getLine());
		}

		if (IsSundryPartners) {
			totalPurchaseAmount = totalPurchaseAmount.add(Prepurchase_amt);// add with previous balance
			totalTDS = totalTDS.add(deduction);
		}
		updatec_BPartner_AIT(c_BPartner_AIT_ID, line, finyr, totalTDS, totalPurchaseAmount, taxid, T_TDS_ID);
	}

	public BigDecimal CalculateItemVDSexcluding2(BigDecimal PriceActual, MInvoiceLine line, int T_VDS_ID) {
		BigDecimal totalVDS = Env.ZERO;

		return totalVDS.negate();
	}

	public Vector VDSCalculation(BigDecimal PriceActual, MInvoiceLine line1) {
		MInvoiceLineExt line = new MInvoiceLineExt(Env.getCtx(), line1.get_ID(), get_TrxName());
		Vector<Object> VDSline = new Vector<Object>();
		{ // Find Product Reduce Rate OR Product Vat Rate
			boolean isTariffRate = false;
			BigDecimal stdrate = VDSStdRate;
			String VatRate = line.getVATRate();
			BigDecimal vatrate = Env.ZERO;
			try {
				vatrate = new BigDecimal("" + VatRate);
			} catch (Exception e) {
				throw new AdempiereException("VAT Rate Not Selected for C_InvoiceLine.Line: " + line.getLine());
			}
			isTariffRate = line.isTariffRate();
			if (!isTariffRate) {
				if (stdrate.compareTo(vatrate) == 1 || line.getProduct().getProductType().compareTo("S") == 0) {
					// This is reduce Rate
					VDSline = new Vector<Object>();
					VDSline.add(0);
					VDSline.add(vatrate);
					VDSline.add(isTariffRate);
					VDSline.add("Y");// IsReduceRate
				} else {
					// find TarrifRate
					VDSline = new Vector<Object>();
					VDSline.add(0);
					VDSline.add(vatrate);
					VDSline.add(isTariffRate);
					VDSline.add("N");// IsReduceRate
				}
			} else {
				// find TarrifRate
				VDSline = new Vector<Object>();
				VDSline.add(0);
				VDSline.add(vatrate);
				VDSline.add(isTariffRate);
				VDSline.add("Y");// IsReduceRate
			}
		}

		return VDSline;
	}

	public BigDecimal CalculateItemVDSIncluding(BigDecimal PriceActual, MInvoiceLine line1) { // done -01 // done -05
		MInvoiceLineExt line = new MInvoiceLineExt(Env.getCtx(), line1.get_ID(), get_TrxName());
		Vector<Object> VDSline = new Vector<Object>();
		VDSline = VDSCalculation(PriceActual, line);
		if (VDSline.size() < 1) {
			throw new AdempiereException("No VDS setup Found for C_InvoiceLine. LineNo: " + line.getLine());
		}
		// VDSline.add(T_VDSslab_ID);
		// VDSline.add(vatRate);
		// VDSline.add(isTariffRate);
		// VDSline.add("Y");// IsReduceRate

		BigDecimal vatRate = (BigDecimal) VDSline.get(1);
		String isTariffRate = String.valueOf(VDSline.get(2));
		;
		String IsReduceRate = String.valueOf(VDSline.get(3));
		BigDecimal totalVDS = Env.ZERO;
		if (Supplier_Status.compareTo("M") == 0) {
			IsReduceRate = "N";
		}
		if (vatRate.signum() == 1) {
			if (isTariffRate.compareTo("false") == 0) {
				// =B20/115*15
				totalVDS = (PriceActual.divide((Env.ONEHUNDRED.add(vatRate)), getPrecision(), BigDecimal.ROUND_HALF_UP))
						.multiply(vatRate);
			} else {
				totalVDS = line.getQtyInvoiced().multiply(vatRate);
			}
			totalVDS = totalVDS.negate().setScale(getPrecision(), BigDecimal.ROUND_HALF_UP);
		}
		if (IsReduceRate.compareTo("Y") == 0) {
			line.setVatAmt(totalVDS);
		}
		// line.setT_VDSSlab_ID(T_VDSslab_ID);
		line.setcalculatedVAT_Amt(totalVDS);
		if (line.save(get_TrxName()) == false)
			throw new AdempiereException("Product VDS amount not Saved in C_InvoiceLine. VDS amount: " + totalVDS);
		return totalVDS;

	}//

	public BigDecimal CalculateItemVDSIncluding2(BigDecimal PriceActual, MInvoiceLine line1) { // done -02 // done -d
		MInvoiceLineExt line = new MInvoiceLineExt(Env.getCtx(), line1.get_ID(), get_TrxName());
		Vector<Object> VDSline = new Vector<Object>();
		VDSline = VDSCalculation(PriceActual, line);
		if (VDSline.size() < 1) {
			throw new AdempiereException("No VDS setup Found for C_InvoiceLine. LineNo: " + line.getLine());
		}
		// VDSline.add(T_VDSslab_ID);
		// VDSline.add(vatRate);
		// VDSline.add(isTariffRate);
		// VDSline.add("Y");// IsReduceRate

		BigDecimal vatRate = (BigDecimal) VDSline.get(1);
		String isTariffRate = String.valueOf(VDSline.get(2));
		;
		String IsReduceRate = String.valueOf(VDSline.get(3));
		BigDecimal totalVDS = Env.ZERO;
		if (Supplier_Status.compareTo("M") == 0) {
			IsReduceRate = "N";
		}
		if (vatRate.signum() == 1) {
			if (isTariffRate.compareTo("false") == 0) {
				// =B20/100*15
				totalVDS = (PriceActual.divide((Env.ONEHUNDRED), getPrecision(), BigDecimal.ROUND_HALF_UP))
						.multiply(vatRate);
			} else {
				totalVDS = line.getQtyInvoiced().multiply(vatRate);
			}
			totalVDS = totalVDS.negate().setScale(getPrecision(), BigDecimal.ROUND_HALF_UP);
		}
		if (IsReduceRate.compareTo("Y") == 0) {
			line.setVatAmt(totalVDS);
		}
		// line.setT_VDSSlab_ID(T_VDSslab_ID);
		line.setcalculatedVAT_Amt(totalVDS);
		if (line.save(get_TrxName()) == false)
			throw new AdempiereException("Product VDS amount not Saved in C_InvoiceLine. VDS amount: " + totalVDS);
		return totalVDS;

	}//

	public BigDecimal CalculateServiceVDSIncluding2(BigDecimal PriceActual, MInvoiceLine line1) { // done -b // done -d
		MInvoiceLineExt line = new MInvoiceLineExt(Env.getCtx(), line1.get_ID(), get_TrxName());
		Vector<Object> VDSline = new Vector<Object>();
		VDSline = VDSCalculation(PriceActual, line);
		if (VDSline.size() < 1) {
			throw new AdempiereException("No VDS setup Found for C_InvoiceLine. LineNo: " + line.getLine());
		}
		// VDSline.add(T_VDSslab_ID);
		// VDSline.add(vatRate);
		// VDSline.add(isTariffRate);
		// VDSline.add("Y");// IsReduceRate

		BigDecimal vatRate = (BigDecimal) VDSline.get(1);
		String isTariffRate = String.valueOf(VDSline.get(2));
		;
		String IsReduceRate = String.valueOf(VDSline.get(3));
		BigDecimal totalVDS = Env.ZERO;
		if (vatRate.signum() == 1) {
			if (isTariffRate.compareTo("false") == 0) {
				// =B20/100*15
				totalVDS = (PriceActual.divide((Env.ONEHUNDRED), getPrecision(), BigDecimal.ROUND_HALF_UP))
						.multiply(vatRate);
			} else {
				totalVDS = line.getQtyInvoiced().multiply(vatRate);
			}
			totalVDS = totalVDS.negate().setScale(getPrecision(), BigDecimal.ROUND_HALF_UP);
		}
		line.setVatAmt(totalVDS);
		// line.setT_VDSSlab_ID(T_VDSslab_ID);
		line.setcalculatedVAT_Amt(totalVDS);
		if (line.save(get_TrxName()) == false)
			throw new AdempiereException("Product VDS amount not Saved in C_InvoiceLine. VDS amount: " + totalVDS);
		return totalVDS;

	}//

	public BigDecimal DeductItemVDSIncluding(BigDecimal PriceActual, MInvoiceLine line1) { // done -02 //done b
		MInvoiceLineExt line = new MInvoiceLineExt(Env.getCtx(), line1.get_ID(), get_TrxName());
		Vector<Object> VDSline = new Vector<Object>();
		VDSline = VDSCalculation(PriceActual, line);
		if (VDSline.size() < 1) {
			throw new AdempiereException("No VDS setup Found for C_InvoiceLine. LineNo: " + line.getLine());
		}
		// VDSline.add(T_VDSslab_ID);
		// VDSline.add(vatRate);
		// VDSline.add(isTariffRate);
		// VDSline.add("Y");// IsReduceRate

		BigDecimal vatRate = (BigDecimal) VDSline.get(1);
		String isTariffRate = String.valueOf(VDSline.get(2));
		;
		String IsReduceRate = String.valueOf(VDSline.get(3));
		BigDecimal totalVDS = Env.ZERO;
		if (Supplier_Status.compareTo("M") == 0) {
			IsReduceRate = "N";
		}
		if (vatRate.signum() == 1) {
			if (isTariffRate.compareTo("false") == 0) {
				// =B20/115*15
				totalVDS = (PriceActual.divide((Env.ONEHUNDRED.add(vatRate)), getPrecision(), BigDecimal.ROUND_HALF_UP))
						.multiply(vatRate);
			} else {
				totalVDS = line.getQtyInvoiced().multiply(vatRate);
			}
			totalVDS = totalVDS.negate().setScale(getPrecision(), BigDecimal.ROUND_HALF_UP);
		}
		return totalVDS;

	}//

	public BigDecimal CalculateItemVDSexcluding(BigDecimal PriceActual, MInvoiceLine line1, int T_VDS_ID) {
		MInvoiceLineExt line = new MInvoiceLineExt(Env.getCtx(), line1.get_ID(), get_TrxName());
		// done -03 // done -06
		Vector<Object> VDSline = new Vector<Object>();
		VDSline = VDSCalculation(PriceActual, line);
		if (VDSline.size() < 1) {
			throw new AdempiereException("No VDS setup Found for C_InvoiceLine. LineNo: " + line.getLine());
		}
		// VDSline.add(T_VDSslab_ID);
		// VDSline.add(vatRate);
		// VDSline.add(isTariffRate);
		// VDSline.add("Y");// IsReduceRate

		BigDecimal vatRate = (BigDecimal) VDSline.get(1);
		String isTariffRate = String.valueOf(VDSline.get(2));
		;
		String IsReduceRate = String.valueOf(VDSline.get(3));
		BigDecimal totalVDS = Env.ZERO;
		if (Supplier_Status.compareTo("M") == 0) {
			IsReduceRate = "N";
		}
		if (vatRate.signum() == 1) {
			if (isTariffRate.compareTo("false") == 0) {
				// =B34/100*3
				totalVDS = ((PriceActual.divide(Env.ONEHUNDRED, getPrecision(), BigDecimal.ROUND_HALF_UP))
						.multiply(vatRate));
			} else {
				totalVDS = line.getQtyInvoiced().multiply(vatRate);
			}
			totalVDS = totalVDS.negate().setScale(getPrecision(), BigDecimal.ROUND_HALF_UP);
		}
		if (IsReduceRate.compareTo("Y") == 0) {
			line.setVatAmt(totalVDS);
		} else {
			throw new AdempiereException("VDS Excluding not allowed for Manufacturer/VDS Starndard Rate. ");
		}
		if (totalVDS.signum() != 0) {
			// line.setT_VDSSlab_ID(T_VDSslab_ID);
			line.setcalculatedVAT_Amt(totalVDS);
			line.setPrice((PriceActual.add(totalVDS.negate()))
					.divide(line.getQtyInvoiced(), getPrecision(), BigDecimal.ROUND_HALF_UP)
					.setScale(getPrecision(), BigDecimal.ROUND_HALF_UP));
			line.setPriceList((PriceActual.add(totalVDS.negate()))
					.divide(line.getQtyInvoiced(), getPrecision(), BigDecimal.ROUND_HALF_UP)
					.setScale(getPrecision(), BigDecimal.ROUND_HALF_UP));
			// line.setLineNetAmt(PriceActual.add(totalVDS.negate()).setScale(getPrecision(),
			// BigDecimal.ROUND_HALF_UP));
			// line.setLineTotalAmt(PriceActual.add(totalVDS.negate()).setScale(getPrecision(),
			// BigDecimal.ROUND_HALF_UP));
			line.setLineNetAmt((line.getPriceActual().multiply(line.getQtyInvoiced())).setScale(getPrecision(),
					BigDecimal.ROUND_HALF_UP));
			line.setLineTotalAmt((line.getPriceActual().multiply(line.getQtyInvoiced())).setScale(getPrecision(),
					BigDecimal.ROUND_HALF_UP));
			if (line.save(get_TrxName()) == false)
				throw new AdempiereException("Product VDS amount not Saved in C_InvoiceLine. Tax amount: " + totalVDS);
		}
		return totalVDS;

	}

	private int getTDS_ID(int M_Product_id) {
		int T_ProductTDS_ID = 0;
		StringBuffer sql1 = new StringBuffer("");
		sql1.append(" Select T_TDS_ID from M_Product where M_Product_id= " + M_Product_id + " and T_TDS_ID>1");
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql1.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				T_ProductTDS_ID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql1.toString(), e);
		}
		return T_ProductTDS_ID;
	}

	private String getADOrgTaxID(int orgID) {
		String taxid = "";
		StringBuffer sql1 = new StringBuffer("");

		sql1.append("select taxid  from ad_orginfo where ad_org_id= " + orgID);

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql1.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				taxid = rs.getString(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql1.toString(), e);
		}
		return taxid;
	}

	private void AdempiereException(String string) {
		// TODO Auto-generated method stub

	}

	public void updatec_BPartner_AIT(int c_BPartner_AIT_ID, MInvoiceLine line, String finyr, BigDecimal deduction,
			BigDecimal totalPurchaseAmount, String taxid, int T_TDS_ID) {

		X_C_BPartner_AIT CBpAit = new X_C_BPartner_AIT(getCtx(), c_BPartner_AIT_ID, get_TrxName());
		//CBpAit.setAD_Client_ID(line.getAD_Client_ID());
		CBpAit.setC_BPartner_ID(getC_BPartner_ID());
		CBpAit.setFinancial_Year(finyr);
		CBpAit.setDeduction(deduction);
		CBpAit.setPurchase_Amt(totalPurchaseAmount);
		CBpAit.setOrg_TaxID(taxid);
		CBpAit.setT_TDS_ID(T_TDS_ID);
		Boolean is_Save = CBpAit.save(get_TrxName());
		if (is_Save == false)
			throw new AdempiereException("Data not Inserted in C_BPartner_AIT. LineNo: " + line.getLine());
	}

} // AITCalculation