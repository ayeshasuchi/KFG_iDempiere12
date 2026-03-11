package org.sysnova.process;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.exceptions.AdempiereException;
import org.adempiere.exceptions.DBException;
import org.sysnova.model.X_T_FishHatchlings_Incentive;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.compiere.util.Env;

public class FishHatchlingsIncentive extends SvrProcess {

	private int p_C_Period_ID = 0;
	private int p_AD_Client_ID = 0;
	private int p_C_Activity_ID = 1000067;
	private boolean isCommit = true;
	private String msg = "";
	//
	private BigDecimal minRange1 = new BigDecimal(100000); // 1 lacs to 1.99 lacs
	private BigDecimal minRange2 = new BigDecimal(200000); // 2 lacs to 3.99 lacs
	private BigDecimal minRange3 = new BigDecimal(400000); // 4 lacs to --

	private BigDecimal takaPerUnit1 = new BigDecimal(.01); // 1 lacs to 1.99 lacs
	private BigDecimal takaPerUnit2 = new BigDecimal(.02); // 2 lacs to 3.99 lacs
	private BigDecimal takaPerUnit3 = new BigDecimal(.03); // 4 lacs to --

	private BigDecimal ZICpercent = new BigDecimal(10); // 10%
	private BigDecimal RSMpercent = new BigDecimal(20); // 20%
	private BigDecimal FTOpercent = new BigDecimal(35); // 35%
	private BigDecimal TICpercent = new BigDecimal(35); // 35%

	private BigDecimal one_hundred = new BigDecimal(100);

	private HashMap TICfinalMap = new HashMap(); // TIC
	private HashMap FTOfinalMap = new HashMap(); // FTO
	private HashMap RSMfinalMap = new HashMap(); // RSM
	private HashMap ZICfinalMap = new HashMap(); // ZIC

	ArrayList FishHatchlingsSalesData = new ArrayList();

	@Override
	protected void prepare() {

		ProcessInfoParameter[] para = getParameter();
		for (int i = 0; i < para.length; i++) {
			String name = para[i].getParameterName();
			if (para[i].getParameter() == null)
				;
			else if (name.equals("C_Period_ID"))
				p_C_Period_ID = ((BigDecimal) para[i].getParameter()).intValue();
			else
				log.log(Level.SEVERE, "prepare - Unknown Parameter: " + name);
		}
	}

	@Override
	protected String doIt() throws Exception {

		p_AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		TICfinalMap.clear();
		FTOfinalMap.clear();
		RSMfinalMap.clear();
		ZICfinalMap.clear();
		FishHatchlingsSalesData.clear();
		msg = "";

		// check existing record and inactive

		if (p_C_Period_ID <= 0)
			throw new Exception("No period selected");
		
		isCommit = true;
		inActiveExistingRecord();
		
		if(isCommit) {
			FishHatchlingsSalesData = getFishHatchlingsSalesData();
			
			if (FishHatchlingsSalesData.size() <= 0)
				throw new Exception("No record found for Incentive");
			
			calculateIncentive();
			saveData();
		}
	
		if (!isCommit) {
			addLog(msg);
			throw new AdempiereException(msg);
		}

		return "Incentive Calculated for the period; Kindly run the Report to get work sheet..";
	}

	private ArrayList getFishHatchlingsSalesData() {
		ArrayList data = new ArrayList();

		String sql = "select  " + "	territory_id,salesQty " // 1, 2
				+ "	, split_part(region_map_data,'_',2)  terrofficer_id  " // 3
				+ "	, split_part(region_map_data,'_',3)  fishcso_id  " // 4
				+ "	, split_part(region_map_data,'_',4)  salesoffice_id  " // 5
				+ "	, split_part(region_map_data,'_',5)  rsm_id " // 6
				+ "	, split_part(region_map_data,'_',6)  region_id " // 7
				+ "	, split_part(region_map_data,'_',7)  salesmanager_id	 " // 8
				+ "from " + "( " + "select  " + "	periodname,territory_id " + "	"
						+ ",(select  "
				+ "		coalesce (ts.territory_id,0)||'_'||coalesce (ts.terrofficer_id,0) "
				+ "		||'_'||coalesce (ts.fishcso_id,0)||'_'||coalesce (ts.salesoffice_id,0) "
				+ "		||'_'||coalesce (ts.rsm_id,0)||'_'||coalesce (ts.region_id,0)||'_'||coalesce (ts.salesmanager_id,0)" 
				+ "	from  "
				+ "		t_supervisorassignment ts  " + "		join C_Period p on (ts.c_period_id = p.c_period_id) "
				+ "	where   "
				+ "		ts.territory_id = fishSaledata.territory_id and ts.isactive ='Y' and p.isactive ='Y'  "
				+ "		and p.startDate = (Select max(startDate) from T_SupervisorAssignment ssa,C_Period pr  "
				+ "							where pr.C_Period_ID=ssa.C_Period_ID and ssa.territory_ID = fishSaledata.territory_id  "
				+ "							and pr.startDate <= (Select startDate from C_Period where C_Period_ID=  "
				+ p_C_Period_ID + ")) fetch first row only ) region_map_data  " + "	,coalesce (sum(salesQty),0) salesQty  " + "from   "
				+ "(  " + "select   " + "	(Select cp.name from c_period cp where cp.C_period_ID=  " + p_C_Period_ID
				+ ") periodname  "
				+ "	,(select cb.value||'_'|| cb.name from c_bpartner cb where cb.c_bpartner_id =  ci.c_bpartner_id ) customer  "
				+ "	,(select ca.territory_id  from	t_customerassignment ca  "
				+ "	 where ca.c_bpartner_ID = ci.c_bpartner_id and ca.isactive='Y' and   ca.datestart=(Select max(cs.datestart) from T_CustomerAssignment cs where cs.C_BPartner_ID=ca.C_BPartner_ID  "
				+ "					and cs.datestart <= (Select endDate from C_Period where C_period_ID=  "
				+ p_C_Period_ID + "))  "
				+ "		and ca.datestart <= (Select endDate from C_Period where C_period_ID=  " + p_C_Period_ID + ")  "
				+ "	  fetch first row only ) as territory_ID  "
				+ "	,(select mp2.value||'_'|| mp2.name from m_product mp2 where mp2.m_product_id =  ci2.m_product_id ) product  "
				+ "	,ci2.qtyinvoiced salesQty  " + "from   " + "	c_invoice ci   "
				+ "	join c_invoiceline ci2  on (ci2.c_invoice_id = ci.c_invoice_id)  " 
				+ "where    " + "	ci.ad_client_id= " + p_AD_Client_ID + " and ci.docstatus in('CO','CL') "
				+ " and ci.issotrx = 'Y' and ci2.isActive ='Y' and ci2.line < 9000000  "
				+ " and ci2.linenetamt > 0 "
				+ "	and (ci.dateacct::Date between (Select startDate from C_Period where C_period_ID=  "
				+ p_C_Period_ID + ")   " + "			and (Select endDate from C_Period where C_period_ID=  "
				+ p_C_Period_ID + ")) " + "	and ci.C_Activity_ID=  " + p_C_Activity_ID + ")fishSaledata  "
				//+ " where territory_id > 0 "
				+ "group by   " + "	periodname,territory_id						  " + ")fishSaleDataWithMapping ";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				int terr_ID = rs.getInt(1);
				if ( terr_ID > 0) {
					Vector line = new Vector();
					line.add(terr_ID); // territory_id 0
					line.add(rs.getBigDecimal(2)); // salesQty 1
					line.add(rs.getInt(3)); // terrofficer_id 2
					line.add(rs.getInt(4)); // fishcso_id 3
					line.add(rs.getInt(5)); // salesoffice_id 4
					line.add(rs.getInt(6)); // rsm_id 5
					line.add(rs.getInt(7)); // region_id 6
					line.add(rs.getInt(8)); // salesmanager_id 7
					data.add(line);
				}
			}
		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return data;
	}

	private void calculateIncentive() {

		BigDecimal applicabletakaPerUnit = Env.ZERO;
		BigDecimal Incentive_Amount = Env.ZERO;
		BigDecimal TIC_Incentive_Amount = Env.ZERO;
		BigDecimal FTO_Incentive_Amount = Env.ZERO;
		BigDecimal RSM_Incentive_Amount = Env.ZERO;
		BigDecimal ZIC_Incentive_Amount = Env.ZERO;

		String TIC_key = "";
		String FTO_key = "";
		String RSM_key = "";
		String ZIC_key = "";
		String ref = "";

		for (int i = 0; i < FishHatchlingsSalesData.size(); i++) {

			applicabletakaPerUnit = Env.ZERO;
			Incentive_Amount = Env.ZERO;
			TIC_Incentive_Amount = Env.ZERO;
			FTO_Incentive_Amount = Env.ZERO;
			RSM_Incentive_Amount = Env.ZERO;
			ZIC_Incentive_Amount = Env.ZERO;

			Vector terr_line = (Vector) FishHatchlingsSalesData.get(i);
			int territory_id = (Integer) terr_line.get(0);
			BigDecimal salesQty = (BigDecimal) terr_line.get(1);
			int terrofficer_id = (Integer) terr_line.get(2);
			int fishcso_id = (Integer) terr_line.get(3);
			int salesoffice_id = (Integer) terr_line.get(4);
			int rsm_id = (Integer) terr_line.get(5);
			int region_id = (Integer) terr_line.get(6);
			int salesmanager_id = (Integer) terr_line.get(7);
			//System.out.println("salesQty: " + salesQty);

			// incentive percent for territory depend on salesQty
			if (salesQty.compareTo(minRange3) >= 0) { // 4 lacs to --
				applicabletakaPerUnit = takaPerUnit3;
			} else if (salesQty.compareTo(minRange2) >= 0) { // 2 lacs to 3.99 lacs
				applicabletakaPerUnit = takaPerUnit2;
			} else if (salesQty.compareTo(minRange1) >= 0) { // 1 lacs to 1.99 lacs
				applicabletakaPerUnit = takaPerUnit1;
			} else {
				applicabletakaPerUnit = Env.ZERO;
			}

			applicabletakaPerUnit = applicabletakaPerUnit.setScale(2, RoundingMode.HALF_UP);
			
			//System.out.println("applicabletakaPerUnit: " + applicabletakaPerUnit);
			Incentive_Amount = (salesQty.multiply(applicabletakaPerUnit)).setScale(2, RoundingMode.HALF_UP); //avail incentive amount for territory

			TIC_Incentive_Amount = (Incentive_Amount.multiply(TICpercent.divide(one_hundred))).setScale(2,
					RoundingMode.HALF_UP);
			FTO_Incentive_Amount = (Incentive_Amount.multiply(FTOpercent.divide(one_hundred))).setScale(2,
					RoundingMode.HALF_UP);
			RSM_Incentive_Amount = (Incentive_Amount.multiply(RSMpercent.divide(one_hundred))).setScale(2,
					RoundingMode.HALF_UP);
			ZIC_Incentive_Amount = (Incentive_Amount.multiply(ZICpercent.divide(one_hundred))).setScale(2,
					RoundingMode.HALF_UP);

			TIC_key = territory_id + "_" + terrofficer_id+ "_" +region_id+ "_"+salesoffice_id;
			FTO_key = territory_id + "_" + fishcso_id+ "_" +region_id+ "_"+salesoffice_id;
			RSM_key = salesoffice_id + "_" + rsm_id+ "_" +region_id;
			ZIC_key = region_id + "_" + salesmanager_id;
			ref = territory_id + "|" + terrofficer_id + "|" + fishcso_id + "|" + salesoffice_id + "|" + rsm_id + "|"
					+ region_id + "|" + salesmanager_id;

			// TIC
			if (TICfinalMap.containsKey(TIC_key)) {

				Vector sline = (Vector) TICfinalMap.get(TIC_key);

				BigDecimal existingsalesQty = (BigDecimal) sline.get(1);
				existingsalesQty = existingsalesQty.add(salesQty);

				BigDecimal existingIncentive_Amount = (BigDecimal) sline.get(2);
				existingIncentive_Amount = existingIncentive_Amount.add(Incentive_Amount);

				BigDecimal existingTIC_Incentive_Amount = (BigDecimal) sline.get(4);
				existingTIC_Incentive_Amount = existingTIC_Incentive_Amount.add(TIC_Incentive_Amount);

				sline.set(1, existingsalesQty);
				sline.set(2, existingIncentive_Amount);
				sline.set(4, existingTIC_Incentive_Amount);

				TICfinalMap.put(TIC_key, sline);

			} else {
				Vector sline = new Vector();
				sline.add(terrofficer_id); // 0 bp
				sline.add(salesQty); // 1 totalsale
				sline.add(Incentive_Amount); // 2 Incentive_Amount
				sline.add(TICpercent); // 3 percent
				sline.add(TIC_Incentive_Amount); // 4 finalIncentive_Amount
				sline.add("TIC"); // 5 type
				sline.add(applicabletakaPerUnit); // 6 applicabletakaPerUnit
				sline.add(ref); // 7 ref
				sline.add(territory_id); // 8 location_ID
				sline.add(region_id); // 9 region_id
				sline.add(salesoffice_id); // 10 salesoffice_id
								
				TICfinalMap.put(TIC_key, sline);
			}

			applicabletakaPerUnit = Env.ZERO;
			ref = "";
			// FTO
			if (FTOfinalMap.containsKey(FTO_key)) {

				Vector sline = (Vector) FTOfinalMap.get(FTO_key);

				BigDecimal existingsalesQty = (BigDecimal) sline.get(1);
				existingsalesQty = existingsalesQty.add(salesQty);

				BigDecimal existingIncentive_Amount = (BigDecimal) sline.get(2);
				existingIncentive_Amount = existingIncentive_Amount.add(Incentive_Amount);

				BigDecimal existingFTO_Incentive_Amount = (BigDecimal) sline.get(4);
				existingFTO_Incentive_Amount = existingFTO_Incentive_Amount.add(FTO_Incentive_Amount);

				sline.set(1, existingsalesQty);
				sline.set(2, existingIncentive_Amount);
				sline.set(4, existingFTO_Incentive_Amount);

				FTOfinalMap.put(FTO_key, sline);

			} else {
				Vector sline = new Vector();
				sline.add(fishcso_id); // 0 bp
				sline.add(salesQty); // 1 totalsale
				sline.add(Incentive_Amount); // 2 Incentive_Amount
				sline.add(FTOpercent); // 3 percent
				sline.add(FTO_Incentive_Amount); // 4 finalIncentive_Amount
				sline.add("FTO"); // 5 type
				sline.add(applicabletakaPerUnit); // 6 applicabletakaPerUnit
				sline.add(ref); // 7 ref
				sline.add(territory_id); // 8 location_ID
				sline.add(region_id); // 9 region_id
				sline.add(salesoffice_id); // 10 salesoffice_id

				FTOfinalMap.put(FTO_key, sline);
			}

			// RSM
			if (RSMfinalMap.containsKey(RSM_key)) {

				Vector sline = (Vector) RSMfinalMap.get(RSM_key);

				BigDecimal existingsalesQty = (BigDecimal) sline.get(1);
				existingsalesQty = existingsalesQty.add(salesQty);

				BigDecimal existingIncentive_Amount = (BigDecimal) sline.get(2);
				existingIncentive_Amount = existingIncentive_Amount.add(Incentive_Amount);

				BigDecimal existingRSM_Incentive_Amount = (BigDecimal) sline.get(4);
				existingRSM_Incentive_Amount = existingRSM_Incentive_Amount.add(RSM_Incentive_Amount);

				sline.set(1, existingsalesQty);
				sline.set(2, existingIncentive_Amount);
				sline.set(4, existingRSM_Incentive_Amount);

				RSMfinalMap.put(RSM_key, sline);

			} else {
				Vector sline = new Vector();
				sline.add(rsm_id); // 0 bp
				sline.add(salesQty); // 1 totalsale
				sline.add(Incentive_Amount); // 2 Incentive_Amount
				sline.add(RSMpercent); // 3 percent
				sline.add(RSM_Incentive_Amount); // 4 finalIncentive_Amount
				sline.add("RSM"); // 5 type
				sline.add(applicabletakaPerUnit); // 6 applicabletakaPerUnit
				sline.add(ref); // 7 ref
				sline.add(salesoffice_id); // 8 location_ID
				sline.add(region_id); // 9 region_id

				RSMfinalMap.put(RSM_key, sline);
			}

			// ZIC
			if (ZICfinalMap.containsKey(ZIC_key)) {

				Vector sline = (Vector) ZICfinalMap.get(ZIC_key);

				BigDecimal existingsalesQty = (BigDecimal) sline.get(1);
				existingsalesQty = existingsalesQty.add(salesQty);

				BigDecimal existingIncentive_Amount = (BigDecimal) sline.get(2);
				existingIncentive_Amount = existingIncentive_Amount.add(Incentive_Amount);

				BigDecimal existingZIC_Incentive_Amount = (BigDecimal) sline.get(4);
				existingZIC_Incentive_Amount = existingZIC_Incentive_Amount.add(ZIC_Incentive_Amount);

				sline.set(1, existingsalesQty);
				sline.set(2, existingIncentive_Amount);
				sline.set(4, existingZIC_Incentive_Amount);

				ZICfinalMap.put(ZIC_key, sline);

			} else {
				Vector sline = new Vector();
				sline.add(salesmanager_id); // 0 bp
				sline.add(salesQty); // 1 totalsale
				sline.add(Incentive_Amount); // 2 Incentive_Amount
				sline.add(ZICpercent); // 3 percent
				sline.add(ZIC_Incentive_Amount); // 4 finalIncentive_Amount
				sline.add("ZIC"); // 5 type
				sline.add(applicabletakaPerUnit); // 6 applicabletakaPerUnit
				sline.add(ref); // 7 ref
				sline.add(region_id); // 8 location_ID

				ZICfinalMap.put(ZIC_key, sline);
			}
		}
	}

	private boolean saveData() {
		//isCommit = true;
		
		if (isCommit) {
			saveMapData(TICfinalMap);
		}
		if (isCommit) {
			saveMapData(FTOfinalMap);
		}
		if (isCommit) {
			saveMapData(RSMfinalMap);
		}
		if (isCommit) {
			saveMapData(ZICfinalMap);
		}
		return isCommit;
	}

	private void saveMapData(HashMap finalMap) {

		int bp_ID = 0;
		BigDecimal salesQty = Env.ZERO;
		BigDecimal Incentive_Amount = Env.ZERO;
		BigDecimal percent = Env.ZERO;
		BigDecimal finalIncentive_Amount = Env.ZERO;
		String type = "" ;
		BigDecimal applicabletakaPerUnit = Env.ZERO;
		String ref = "" ;
		int location_ID = 0;		
		int region_id = 0;
		int salesoffice_id = 0;
		
		Set entrie = finalMap.entrySet();
		Iterator it1 = entrie.iterator();
		while (it1.hasNext() && isCommit) {
			Map.Entry entry1 = (Map.Entry) it1.next();
			String key = ""+entry1.getKey();
			Vector sline = (Vector) entry1.getValue();
			
			bp_ID = (Integer) sline.get(0);
			salesQty =(BigDecimal) sline.get(1);
			Incentive_Amount =(BigDecimal) sline.get(2);
			percent =(BigDecimal) sline.get(3);
			finalIncentive_Amount =(BigDecimal) sline.get(4);
			type = ""+ sline.get(5);
			applicabletakaPerUnit =(BigDecimal) sline.get(6);
			ref = ""+ sline.get(7);
			location_ID = (Integer) sline.get(8);			
			region_id = 0;
			salesoffice_id = 0;
						
			if (type.equals("TIC") || type.equals("FTO")) {
				region_id= (Integer) sline.get(9);
				salesoffice_id = (Integer) sline.get(10);				
			}else if(type.equals("RSM")) {
				region_id= (Integer) sline.get(9);
				salesoffice_id = location_ID;	
			}else { //ZIC
				region_id= location_ID;
			}
						
			X_T_FishHatchlings_Incentive sIncentive = new X_T_FishHatchlings_Incentive(Env.getCtx(),0,get_TrxName());
			//sIncentive.setAD_Org_ID(0);
			sIncentive.setC_BPartner_ID(bp_ID);
			sIncentive.setSoldQty(salesQty);
			sIncentive.setTotalAmt(Incentive_Amount); //avail incentive amount for territory
			sIncentive.setPercent(percent);
			sIncentive.setincentiveamt(finalIncentive_Amount);
			sIncentive.setrecord_type(type);
			sIncentive.setPrice(applicabletakaPerUnit);
			sIncentive.setReferenceNo(ref);
			sIncentive.setC_Period_ID(p_C_Period_ID);
			sIncentive.setC_Activity_ID(p_C_Activity_ID);
			sIncentive.setPay_Location_ID(location_ID); 
			sIncentive.setsalesOffice_ID(salesoffice_id);//salesoffice
			sIncentive.setregion_id(region_id);//region
			
			if(!sIncentive.save())  // if does not save then
			{
				isCommit =false;
				msg = type+" record not saved. ";
			}			
		}
	}
	

	private void inActiveExistingRecord() throws SQLException {
		
		String sql =  "select 1 from T_FishHatchlings_Incentive where C_Period_ID = "+p_C_Period_ID+" and isActive='Y' ";
		int rec_ID = DB.getSQLValue(get_TrxName(), sql);
		
		if(rec_ID > 0) {
			sql = " Update T_FishHatchlings_Incentive set isActive='N' where C_Period_ID = "+p_C_Period_ID+" and isActive='Y' ";
			
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			int a=pstmt.executeUpdate();
			
			if(a<=0){
				isCommit =false;
				msg = "Existing record not updated. ";
			}	
		}			
	}

}
