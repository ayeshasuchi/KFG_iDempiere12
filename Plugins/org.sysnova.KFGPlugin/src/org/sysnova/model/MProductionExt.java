package org.sysnova.model;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Properties;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.exceptions.DBException;
import org.compiere.acct.Doc;
import org.compiere.acct.Doc_Production;
import org.compiere.model.I_M_ProductionPlan;
import org.compiere.model.MAcctSchema;
import org.compiere.model.MCostElement;
import org.compiere.model.MCostVariance;
import org.compiere.model.MOrg;
import org.compiere.model.MProduction;
import org.compiere.model.MProductionLine;
import org.compiere.model.MProductionPlan;
import org.compiere.model.MSequence;
import org.compiere.model.ModelValidationEngine;
import org.compiere.model.ModelValidator;
import org.compiere.model.Query;
import org.compiere.model.X_M_Production;
import org.compiere.model.X_M_ProductionLine;
import org.compiere.process.DocAction;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Util;

public class MProductionExt extends MProduction{

	public MProductionExt(Properties ctx, int M_Production_ID, String trxName) {
		super(ctx, M_Production_ID, trxName);
		// TODO Auto-generated constructor stub
	}
	
	public MProductionExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}

 	@Override
	public String completeIt()
	{
		super.completeIt();
		
		//===ayesha for std cost
		/**
		 *****Rifat********CNV-0001******Added*********
		 * Rifat Added For Production Variance
		 * Date 17 jan 2019
		 */
		Query planQuery = new Query(Env.getCtx(), I_M_ProductionPlan.Table_Name, "M_ProductionPlan.M_Production_ID=?", get_TrxName());
		List<MProductionPlan> plans = planQuery.setParameters(getM_Production_ID()).list();
		for(MProductionPlan plan : plans) {
			//Rifat added 18 Feb 2023 for : Kazi Farms Trading_Product Cost Calculation
			String retValue="";
			MOrg ad_org=new MOrg(Env.getCtx(),plan.getAD_Org_ID(),get_TrxName());
			if(ad_org.getName().equals("Trading-Chilled Chicken Meat") || ad_org.getName().equals("Nijmawna Slaughtering House")) {
				retValue=createVariance();// from KFIL
			}
			else {
				retValue=createVariance(plan);
			}// rifat end Kazi Farms Trading_Product Cost Calculation
			//String retValue=createVariance(plan);// rifat blocked 18 feb 2023
			if(retValue.compareTo("@OK@")!=0)
			{
				m_processMsg = retValue;
				return DocAction.STATUS_Invalid;
			}
		}
		
		/****Rifat********CNV-0001******End*********/
		//end ayesha 
		
		return DocAction.STATUS_Completed;
	}

 	@Override
 	public String validateEndProduct(int M_Product_ID) {
		//===ayesha for std cost
		if(getAD_Org_ID()>1){//rifat added . no need to check bom Product. No bom for meet, flock marge
			return null;
		}
		//eend 
		
		return super.validateEndProduct(M_Product_ID);
 	}
 	
	
	//##################### Start: T20 ##################

	
	public String completeIt1() throws Exception {

		String msg = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_BEFORE_COMPLETE);
		if (msg != null)
			return msg;

		//====Added by shusmita on 2020-06-23
		Doc_Production doc = getDoc(this);
		doc.loadDocumentDetails();
		//====End
		
		// All Production Lines
		String sql = " SELECT pl.M_ProductionLine_ID, pl.AD_Client_ID, pl.AD_Org_ID,p.MovementDate, "
				+ " pl.M_Product_ID, pl.M_AttributeSetInstance_ID, pl.MovementQty,pl.M_Locator_ID "
				+ " FROM M_Production p" 
				+"	join M_ProductionPlan pp on(p.M_Production_ID=pp.M_Production_ID)"
				+"	join M_ProductionLine pl on(pp.M_ProductionPlan_ID=pl.M_ProductionPlan_ID)"
				+ " WHERE  "
				+ " p.M_Production_ID= "
				+  getM_Production_ID()
				+ " ORDER BY pp.Line, pl.Line";

		PreparedStatement CUR_PL_Post = null;

		CUR_PL_Post = DB.prepareStatement(sql, get_TrxName());
		ResultSet pl = CUR_PL_Post.executeQuery();
		while (pl.next()) {
			sql = " select bomQtyOnHand (" + pl.getInt("M_Product_ID")
					+ ", null," + pl.getInt("M_Locator_ID") + ") FROM DUAL";
			PreparedStatement cnsql = null;
			cnsql = DB.prepareStatement(sql, get_TrxName());
			ResultSet cs = cnsql.executeQuery();
			int countTo = 0;
			if (cs.next())
				countTo = cs.getInt(1);
			cs.close();
			cnsql.close();
			cnsql = null;

			//Muntasim 30 April code blocked
			
			/*
			//	Check Stock levels for reductions
			if ((pl.getInt("MovementQty") < 0)
					&& ((countTo) + pl.getInt("MovementQty") < 0))

			{

				DB.rollback(true, get_TrxName());

				sql = " SELECT '@NotEnoughStocked@: ' || Name	"//INTO
						// Message
						+ " FROM M_Product WHERE M_Product_ID="
						+ pl.getInt("M_Product_ID");
				PreparedStatement cnMess = null;
				cnMess = DB.prepareStatement(sql, get_TrxName());
				ResultSet cm = cnMess.executeQuery();
				String varmess = null;
				if (cm.next())
					varmess = cm.getString(1);
				cm.close();
				cnMess.close();
				cnMess = null;
				return varmess;

			}
			 */
			/**
			 * Rifat added 12 April 2023
			 * Mail: Happening negative inventory in KFG ERP.
			 * Negative Quantity checking before m_storageonhand update
			 */
			BigDecimal qtyonhand=Env.ZERO;
			StringBuffer sql1 = new StringBuffer("");
			sql1.append(" select COALESCE(qtyonhand,0) from m_storageonhand where M_Locator_ID="+pl.getInt("M_Locator_ID")
					+ " and M_Product_ID="+pl.getInt("M_Product_ID")
					+ " and M_AttributeSetInstance_ID=COALESCE("
					+ pl.getInt("M_AttributeSetInstance_ID") + ",0)");
			PreparedStatement pstmt1 = null;
			ResultSet rs = null;
			try {
				pstmt1 = DB.prepareStatement(sql1.toString(), get_TrxName());
				rs = pstmt1.executeQuery();
				while (rs.next()) {
					qtyonhand=rs.getBigDecimal(1);
				}
			} catch (SQLException e) {
				log.log(Level.SEVERE, sql1.toString(), e);
			}
			finally {
				DB.close(rs, pstmt1);
				rs = null;
				pstmt1 = null;
			}
			BigDecimal totalQty=qtyonhand.add(pl.getBigDecimal("MovementQty"));
			if(totalQty.signum()==-1) {
				return "M_StorageOnHand Negative Not Allow For M_Product_ID="+pl.getInt("M_Product_ID")+" AND M_Locator_ID="+pl.getInt("M_Locator_ID")+ ""
						+ " and M_AttributeSetInstance_ID ="+pl.getInt("M_AttributeSetInstance_ID");
			}
			// rifat end
			//	Adjust Quantity at Location
			//String sqlupd = " UPDATE M_Storage " + " SET	QtyOnHand = QtyOnHand + "
			String sqlupd = " UPDATE M_StorageOnHand " + " SET	QtyOnHand = QtyOnHand + "
					//+ pl.getInt("MovementQty") + ","
					+ pl.getBigDecimal("MovementQty") + "," //Muntasim 01 July 09
					+ " Updated = SysDate " + " WHERE	M_Locator_ID = "
					+ pl.getInt("M_Locator_ID")
					+ " AND	M_Product_ID =" + pl.getInt("M_Product_ID")
					+ " AND   M_AttributeSetInstance_ID = COALESCE("
					+ pl.getInt("M_AttributeSetInstance_ID") + ",0)"
					;
			int no = DB.executeUpdate(sqlupd, get_TrxName());
			if (no == -1)
				return "Failed to Adjust Quantity at Location";

			//    Product not on Stock yet
			if (no == 0) {
				//String sqlins = "INSERT INTO M_Storage "
				//=========Added by Shusmita on 2020-06-16
				Timestamp dateMPolicy = new Timestamp(new Date().getTime());		
				dateMPolicy = Util.removeTime(dateMPolicy);
				//======End by shusmita
				
				String sqlins = "INSERT INTO M_StorageOnHand "
						+ " (M_Product_ID, M_Locator_ID, M_AttributeSetInstance_ID, "
						+ " AD_Client_ID, AD_Org_ID, IsActive, Created, CreatedBy, Updated, UpdatedBy, "
						+ " QtyOnHand,datematerialpolicy) "
						+ " VALUES " + "(" + pl.getInt("M_Product_ID")
						+ "," + pl.getInt("M_Locator_ID") + ", COALESCE("
						+ pl.getInt("M_AttributeSetInstance_ID") + ",0), "
						+ pl.getInt("AD_Client_ID") + ","
						+ pl.getInt("AD_Org_ID")
						+ ", 'Y', SysDate, 0, SysDate, 0, "
						//+ pl.getInt("MovementQty") + ", 0, 0)";
						+ pl.getBigDecimal("MovementQty") + ", '"+dateMPolicy+"')";
				no = DB.executeUpdate(sqlins, get_TrxName());
				if (no == -1)
					return " Product not on Stock yet";
			}

			//    Create Transaction Entry
			int nextNo = MSequence.getNextID(pl.getInt("AD_Org_ID"),
					"M_Transaction", get_TrxName());
			String sqlins = " INSERT INTO M_Transaction"
					+ " (M_Transaction_ID, M_ProductionLine_ID,"
					+ " AD_Client_ID, AD_Org_ID, IsActive, Created, CreatedBy, Updated, UpdatedBy,"
					+ " MovementType, M_Locator_ID, M_Product_ID, M_AttributeSetInstance_ID,"
					+ " MovementDate, MovementQty)" + " VALUES "
					+ "(?,?,?,?,'Y',SysDate,0,SysDate,0,"
					+ "'P+',?,?,COALESCE(?,0)," // not distinguishing
					// between
					// assemby/disassembly
					+ "?,?)";
			PreparedStatement pstmt = null;
			try
			{
				pstmt = DB.prepareStatement(sqlins,
						ResultSet.TYPE_SCROLL_INSENSITIVE,
						ResultSet.CONCUR_UPDATABLE, get_TrxName());
				pstmt.setInt(1, nextNo);
				pstmt.setInt(2, pl.getInt("M_ProductionLine_ID"));
				pstmt.setInt(3, pl.getInt("AD_Client_ID"));
				pstmt.setInt(4, pl.getInt("AD_Org_ID"));
				pstmt.setInt(5, pl.getInt("M_Locator_ID"));
				pstmt.setInt(6, pl.getInt("M_Product_ID"));
				pstmt.setInt(7, pl.getInt("M_AttributeSetInstance_ID"));
				pstmt.setTimestamp(8, pl.getTimestamp("MovementDate"));
				pstmt.setDouble(9, pl.getDouble("MovementQty"));
				no = pstmt.executeUpdate();
				//
				if (no == -1)
					return "Failed to Create Transaction Entry";

				//    Update M_ProductionLine
				sqlupd = " UPDATE M_ProductionLine " + " SET Processed='Y' "
						+ " WHERE M_ProductionLine_ID="
						+ pl.getInt("M_ProductionLine_ID");
				no = DB.executeUpdate(sqlupd, get_TrxName());
				if (no == -1)
					return "Failed to Update M_ProductionLine ";

				X_M_ProductionLine pline = new X_M_ProductionLine(getCtx(), pl.getInt("M_ProductionLine_ID"), get_TrxName());
				//===========blocked by shusmita on 2020-06-23
				//Doc_Production doc = getDoc(this);
				//doc.loadDocumentDetails();
				//=====End
				if (!doc.createCostDetail(pline))
				{
					return "Failed to create cost detail for production line "+ pline.getLine() + " - " + pline;
				}
			}
			finally
			{
				DB.close(pstmt);
			}

		}
		pl.close();
		CUR_PL_Post.close();
		CUR_PL_Post = null;

		msg = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_AFTER_COMPLETE);
		if (msg != null)
			return msg;

		//	Indicate that we are done
		String sqlupd = "UPDATE	M_Production " + "SET Processed='Y' "
				+ "WHERE	M_Production_ID=" + getM_Production_ID();
		int no = DB.executeUpdate(sqlupd, get_TrxName());
		if (no == -1)
			return "Failed to set the processed flag";

		sqlupd = " UPDATE M_ProductionPlan " + " SET Processed='Y' "
				+ " WHERE M_Production_ID=" + getM_Production_ID();
		no = DB.executeUpdate(sqlupd, get_TrxName());
		if (no == -1)
			return "Failed to Update the indicator of Processed in M_ProductionPlan";

		return null;
	}
	
	private Doc_Production getDoc(X_M_Production production)
	{
		// Get Account Schemas to create MCostDetail
		MAcctSchema[] ass = MAcctSchema.getClientAcctSchema(getCtx(), getAD_Client_ID());
		Doc_Production doc = (Doc_Production) Doc.get(ass, X_M_Production.Table_ID, production.getM_Production_ID(), false, production.get_TrxName());
		return doc;
	}
	
	//##################### End: T20 ####################
	
	//====by ayesha for std cost
	
	/****Rifat********CNV-0001******Added*********/
	
	public String createVariance(MProductionPlan plan ) {
		String Error="@OK@";
		ArrayList data = new ArrayList();
		
		MProduction pp=new MProduction (getCtx(), getM_Production_ID(), get_TrxName());
		int M_YeildCostElement_ID=getUsageVariancID(pp.getAD_Client_ID(), get_TrxName(),"Yeild Variance");
		int M_FOHCostElement_ID=getUsageVariancID(pp.getAD_Client_ID(), get_TrxName(),"Factory Overhead Absorption");
		BigDecimal previoustotalYeildCost = Env.ZERO;
		if(M_FOHCostElement_ID<1 ){
			return "Factory Overhead Absorption Cost Element Not Found";
		}
		if(M_YeildCostElement_ID<1 ){
			return "Yeild Variance Cost Element Not Found";
		}
		//-------------------All Purchase variance---------------------
		StringBuffer sql = new StringBuffer("");
		sql.append(" select COALESCE(m_costelement_id,0),COALESCE(sum(amt*qty*(-1)),0) from T_CostVariancedetail cd"
				+ " where amt!=0 and m_productionLine_id in ( "
				+ " select m_productionLine_id from m_productionLine "
				//+ " where m_production_id="+getM_Production_ID() // block for multiple plan
				+ " where m_productionplan_ID="+plan.get_ID()
				+ " and movementqty<0 ) group by m_costelement_id ");
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				if(M_YeildCostElement_ID==rs.getInt(1)){
					previoustotalYeildCost=previoustotalYeildCost.add(rs.getBigDecimal(2));
				}
				else{
					Vector<Object> line = new Vector<Object>();
					
					line.add(rs.getInt(1));
					line.add(rs.getBigDecimal(2));
					data.add(line);
				}
				
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		//if(data.size()<1){
		//	return Error;
		//}
		BigDecimal totOutputStdAmt=Env.ZERO;
		ArrayList producestdCost = new ArrayList();
		sql = new StringBuffer("");
		/*
		
		sql.append(" select m_productionLine_id,sum(amt),M_product_id from m_Costdetail cd"
				+ " where m_costelement_id!="+M_FOHCostElement_ID
				+ " and m_productionLine_id in"//1000016=factory overhead
				+ " ( select m_productionLine_id from m_productionLine"
				+ " where m_productionplan_id in ( select m_productionplan_id from m_productionplan"
				+ "  where m_production_id="+getM_Production_ID()
				+ " ) and movementqty>0  ) group by m_productionLine_id,M_product_id");
		sql.append(" select  m_productionLine_id,COALESCE(sum(p.movementqty*mc.CurrentCostPrice),0),p.M_product_id from m_productionLine p "
				+ " join m_cost mc on  (mc.m_product_ID=p.m_product_ID and mc.ad_org_id=p.ad_org_id) "
				+ " where M_CostElement_ID=1000000 and "
				+ " p.m_productionLine_id in ( select m_productionLine_ID from m_productionLine "
				+ " where m_productionplan_id in ( select m_productionplan_id from m_productionplan "
				+ " where m_production_id="+getM_Production_ID()
				+ " ) and movementqty>0  ) group by m_productionLine_id,p.M_product_id ");
				*/
		sql.append(" select m_productionLine_id,sum(amt),M_product_id from m_Costdetail cd"
				+ " where "
				//+ " m_costelement_id!="+M_FOHCostElement_ID
				//+ " and "
				+ " m_productionLine_id in"
				+ " ( select m_productionLine_id from m_productionLine"
				//+ " where m_productionplan_id in ( select m_productionplan_id from m_productionplan"
				//+ "  where m_production_id="+getM_Production_ID()
				+ " where m_productionplan_id ="+plan.get_ID()
				+ " and movementqty>0  ) group by m_productionLine_id,M_product_id");
		
		try {
			pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector<Object> line = new Vector<Object>();
				line.add(rs.getInt(1));
				line.add(rs.getBigDecimal(2));
				line.add(rs.getInt(3));
				producestdCost.add(line);
				totOutputStdAmt=totOutputStdAmt.add(rs.getBigDecimal(2));
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		if(producestdCost.size()<1 || totOutputStdAmt.signum()<1){
			return "No Standerd Cost Found for All Produce Product.";
		}
		
		for(int j=0;j<producestdCost.size(); j++){
			Vector productLine=(Vector)producestdCost.get(j);				
			int m_productionLine_id=Integer.valueOf( productLine.get(0)+"").intValue();
			BigDecimal stdAmt=(BigDecimal)productLine.get(1);
			int M_product_id=Integer.valueOf( productLine.get(2)+"").intValue();
			for(int i=0;i<data.size(); i++){
				Vector productLine1=(Vector)data.get(i);				
				int M_CostElement_ID=Integer.valueOf( productLine1.get(0)+"").intValue();
				BigDecimal amt=(BigDecimal)productLine1.get(1);
				BigDecimal div=totOutputStdAmt.subtract(stdAmt);
				BigDecimal varamt=amt;
				if(div.signum()!=0)
					varamt=amt.divide(totOutputStdAmt, 20, BigDecimal.ROUND_HALF_UP).multiply(stdAmt);
				
				if(varamt.compareTo(Env.ZERO)==0){
					continue;
				}
				//////////////////////////////////////////////////////////////////////

				MCostVariance mCostVariance=new MCostVariance (getCtx(), 0, get_TrxName());	
				MProductionLine ppc=new MProductionLine (getCtx(), m_productionLine_id, get_TrxName());
				if(M_CostElement_ID<1){
					continue;
				}

				BigDecimal currentcostprice=varamt.divide(ppc.getMovementQty(), 20, BigDecimal.ROUND_HALF_UP);
				String retValue=mCostVariance.createCostVariancedetail (ppc.getAD_Org_ID(),ppc.getM_Product_ID(),ppc.getM_AttributeSetInstance_ID(),
						ppc.get_ID(),M_CostElement_ID,currentcostprice,ppc.getMovementQty(),"M_ProductionLine_ID",ppc.get_TrxName(),"N","");
				if(retValue.compareTo("@OK@")!=0)
				{
					MCostElement cl=new MCostElement(Env.getCtx(), M_CostElement_ID, get_TrxName());
					String m_processMsg1 = cl.getName()+" not Saved <br>"+retValue;
					return m_processMsg1;
				}

				retValue="";
				//locator
				retValue=mCostVariance.Savecostvariance_average(get_TrxName(), ppc.getAD_Org_ID(),
						currentcostprice,ppc.getMovementQty(), ppc.getM_AttributeSetInstance_ID(),
						M_CostElement_ID, ppc.getM_Product_ID());
				if(retValue.compareTo("@OK@")!=0){
					MCostElement cl=new MCostElement(Env.getCtx(), M_CostElement_ID, get_TrxName());
					String m_processMsg1 = cl.getName()+" not Saved for Org_ID="+ppc.getAD_Org_ID()
							+ "<br>"+retValue;
					return m_processMsg1;
				}
			}
		}
		
		//-------------------Yeild Variance---------------------
		BigDecimal inputStdCost=Env.ZERO;
		sql = new StringBuffer("");
		sql.append(" select COALESCE(sum(amt)*(-1),0) from m_Costdetail cd"
				+ " where m_productionLine_id in"
				+ " ( select m_productionLine_id from m_productionLine"
				+ " where m_productionplan_id in ( select m_productionplan_id from m_productionplan"
				+ "  where m_productionplan_id="+plan.get_ID()
				+ " ) and movementqty<0  ) ");
		/*
		sql.append(" select COALESCE(sum(amt)*(-1),0) from m_Costdetail cd"
				+ " where m_productionLine_id in"
				+ " ( select m_productionLine_id from m_productionLine"
				+ " where m_productionplan_id in ( select m_productionplan_id from m_productionplan"
				+ "  where m_production_id="+getM_Production_ID()
				+ " ) and movementqty<0  ) ");
		
		sql.append(" select  COALESCE(sum(p.movementqty*mc.CurrentCostPrice*(-1)),0) from m_productionLine p "
				+ " join m_cost mc on  (mc.m_product_ID=p.m_product_ID and mc.ad_org_id=p.ad_org_id) "
				+ " where M_CostElement_ID=1000000 and "
				+ " p.m_productionLine_id in ( select m_productionLine_ID from m_productionLine "
				+ " where m_productionplan_id in ( select m_productionplan_id from m_productionplan "
				+ " where m_production_id="+getM_Production_ID()
				+ " ) and movementqty<0  ) "); */
		
		try {
			pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			rs = pstmt.executeQuery();
			if (rs.next()) {
				
				inputStdCost=rs.getBigDecimal(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		if(inputStdCost.signum()==0){
			return "No Standerd Cost Found for All Input Product.";
		}
		inputStdCost=inputStdCost.add(previoustotalYeildCost);
		BigDecimal factor=inputStdCost.subtract(totOutputStdAmt);
		factor=factor.divide(totOutputStdAmt, 20, BigDecimal.ROUND_UP);
		
		for(int j=0;j<producestdCost.size(); j++){
			Vector productLine=(Vector)producestdCost.get(j);				
			int m_productionLine_id=Integer.valueOf( productLine.get(0)+"").intValue();
			BigDecimal stdAmt=(BigDecimal)productLine.get(1);
			int M_product_id=Integer.valueOf( productLine.get(2)+"").intValue();
			BigDecimal varamt=stdAmt.multiply(factor);
			if(varamt.compareTo(Env.ZERO)==0){
				continue;
			}
			MProductionLine ppc=new MProductionLine (getCtx(), m_productionLine_id, get_TrxName());
			int M_CostElement_ID=getUsageVariancID(ppc.getAD_Client_ID(), get_TrxName(),"Yeild Variance");
			//////////////////////////////////////////////////////////////////////
			
			MCostVariance mCostVariance=new MCostVariance (getCtx(), 0, get_TrxName());	
			
			if(M_CostElement_ID<1){
				continue;
			}
			String retValue="";
			BigDecimal currentcostprice=varamt.divide(ppc.getMovementQty(), 20, BigDecimal.ROUND_HALF_UP);
			
			int record_ID=mCostVariance.Find_costvariance_average_NEW (ppc.get_TrxName(), ppc.getAD_Org_ID(),
					ppc.getM_AttributeSetInstance_ID(),M_CostElement_ID, ppc.getM_Product_ID());
			if(record_ID>1){
				retValue=mCostVariance.costvariance_average_cost_collector(ppc.get_TrxName(), ppc.getAD_Org_ID(),
						varamt,Env.ZERO, ppc.getM_AttributeSetInstance_ID(),
						M_CostElement_ID, ppc.getM_Product_ID());
			}
			else {
				retValue=mCostVariance.Savecostvariance_average(get_TrxName(), ppc.getAD_Org_ID(),currentcostprice,ppc.getMovementQty(), ppc.getM_AttributeSetInstance_ID(),
						M_CostElement_ID, ppc.getM_Product_ID());
				//retValue=mCostVariance.createCostVariancedetail (ppc.getAD_Org_ID(),ppc.getM_Product_ID(),ppc.getM_AttributeSetInstance_ID(),
				//		ppc.get_ID(),M_CostElement_ID,currentcostprice,ppc.getMovementQty(),"M_ProductionLine_ID",ppc.get_TrxName(),"N","");
			}
			
			if(retValue.compareTo("@OK@")!=0)
			{
				MCostElement cl=new MCostElement(Env.getCtx(), M_CostElement_ID, get_TrxName());
				String m_processMsg1 = cl.getName()+" not Saved <br>"+retValue;
				return m_processMsg1;
			}
			
			retValue="";
			//locator
			//retValue=mCostVariance.Savecostvariance_average(get_TrxName(), ppc.getAD_Org_ID(),currentcostprice,ppc.getMovementQty(), ppc.getM_AttributeSetInstance_ID(),
			//												M_CostElement_ID, ppc.getM_Product_ID());
			retValue=mCostVariance.createCostVariancedetail (ppc.getAD_Org_ID(),ppc.getM_Product_ID(),ppc.getM_AttributeSetInstance_ID(),
					ppc.get_ID(),M_CostElement_ID,currentcostprice,ppc.getMovementQty(),"M_ProductionLine_ID",ppc.get_TrxName(),"N","");
			if(retValue.compareTo("@OK@")!=0){
				MCostElement cl=new MCostElement(Env.getCtx(), M_CostElement_ID, get_TrxName());
				String m_processMsg1 = cl.getName()+" not Saved for Org_ID="+ppc.getAD_Org_ID()
									+ "<br>"+retValue;
				return m_processMsg1;
			}
		
		}

		return Error;
		
	}
	
	public String createVariance( ) {
		String Error="@OK@";
		ArrayList data = new ArrayList();
		
		MProduction pp=new MProduction (getCtx(), getM_Production_ID(), get_TrxName());
		int M_YeildCostElement_ID=getUsageVariancID(pp.getAD_Client_ID(), get_TrxName(),"Yeild Variance");
		int M_FOHCostElement_ID=getUsageVariancID(pp.getAD_Client_ID(), get_TrxName(),"Factory Overhead Absorption");
		BigDecimal previoustotalYeildCost = Env.ZERO;
		if(M_FOHCostElement_ID<1 ){
			return "Factory Overhead Absorption Cost Element Not Found";
		}
		//-------------------All Purchase variance---------------------
		StringBuffer sql = new StringBuffer("");
		sql.append(" select COALESCE(m_costelement_id,0),COALESCE(sum(amt*qty*(-1)),0) from T_CostVariancedetail cd"
				+ " where amt!=0 and m_productionLine_id in ( "
				+ " select m_productionLine_id from m_productionLine "
				+ " where m_production_id="+getM_Production_ID()
				+ " and movementqty<0 ) group by m_costelement_id ");
		
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				if(M_YeildCostElement_ID==rs.getInt(1)){
					previoustotalYeildCost=previoustotalYeildCost.add(rs.getBigDecimal(2));
				}
				else{
					Vector<Object> line = new Vector<Object>();
					
					line.add(rs.getInt(1));
					line.add(rs.getBigDecimal(2));
					data.add(line);
				}
				
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		if(data.size()<1){
			return Error;
		}
		BigDecimal totOutputStdAmt=Env.ZERO;
		ArrayList producestdCost = new ArrayList();
		sql = new StringBuffer("");
		
		sql.append(" select m_productionLine_id,sum(amt),M_product_id from m_Costdetail cd"
				+ " where m_costelement_id!="+M_FOHCostElement_ID
				+ " and m_productionLine_id in"//1000016=factory overhead
				+ " ( select m_productionLine_id from m_productionLine"
				+ " where m_productionplan_id in ( select m_productionplan_id from m_productionplan"
				+ "  where m_production_id="+getM_Production_ID()
				+ " ) and movementqty>0  ) group by m_productionLine_id,M_product_id");
		/*
		sql.append(" select  m_productionLine_id,COALESCE(sum(p.movementqty*mc.CurrentCostPrice),0),p.M_product_id from m_productionLine p "
				+ " join m_cost mc on  (mc.m_product_ID=p.m_product_ID and mc.ad_org_id=p.ad_org_id) "
				+ " where M_CostElement_ID=1000000 and "
				+ " p.m_productionLine_id in ( select m_productionLine_ID from m_productionLine "
				+ " where m_productionplan_id in ( select m_productionplan_id from m_productionplan "
				+ " where m_production_id="+getM_Production_ID()
				+ " ) and movementqty>0  ) group by m_productionLine_id,p.M_product_id ");
				*/
		
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector<Object> line = new Vector<Object>();
				line.add(rs.getInt(1));
				line.add(rs.getBigDecimal(2));
				line.add(rs.getInt(3));
				producestdCost.add(line);
				totOutputStdAmt=totOutputStdAmt.add(rs.getBigDecimal(2));
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		if(producestdCost.size()<1 || totOutputStdAmt.signum()<1){
			return "No Standerd Cost Found for All Produce Product.";
		}
		
		for(int j=0;j<producestdCost.size(); j++){
			Vector productLine=(Vector)producestdCost.get(j);				
			int m_productionLine_id=Integer.valueOf( productLine.get(0)+"").intValue();
			BigDecimal stdAmt=(BigDecimal)productLine.get(1);
			int M_product_id=Integer.valueOf( productLine.get(2)+"").intValue();
			for(int i=0;i<data.size(); i++){
				Vector productLine1=(Vector)data.get(i);				
				int M_CostElement_ID=Integer.valueOf( productLine1.get(0)+"").intValue();
				BigDecimal amt=(BigDecimal)productLine1.get(1);
				BigDecimal div=totOutputStdAmt.subtract(stdAmt);
				BigDecimal varamt=amt;
				if(div.signum()!=0)
					varamt=amt.divide(totOutputStdAmt, 20, BigDecimal.ROUND_HALF_UP).multiply(stdAmt);
				
				if(varamt.compareTo(Env.ZERO)==0){
					continue;
				}
				//////////////////////////////////////////////////////////////////////

				MCostVariance mCostVariance=new MCostVariance (getCtx(), 0, get_TrxName());	
				MProductionLine ppc=new MProductionLine (getCtx(), m_productionLine_id, get_TrxName());
				if(M_CostElement_ID<1){
					continue;
				}

				BigDecimal currentcostprice=varamt.divide(ppc.getMovementQty(), 20, BigDecimal.ROUND_HALF_UP);
				String retValue=mCostVariance.createCostVariancedetail (ppc.getAD_Org_ID(),ppc.getM_Product_ID(),ppc.getM_AttributeSetInstance_ID(),
						ppc.get_ID(),M_CostElement_ID,currentcostprice,ppc.getMovementQty(),"M_ProductionLine_ID",ppc.get_TrxName(),"N","");
				if(retValue.compareTo("@OK@")!=0)
				{
					MCostElement cl=new MCostElement(Env.getCtx(), M_CostElement_ID, get_TrxName());
					String m_processMsg1 = cl.getName()+" not Saved <br>"+retValue;
					return m_processMsg1;
				}

				retValue="";
				//locator
				retValue=mCostVariance.Savecostvariance_average(get_TrxName(), ppc.getAD_Org_ID(),
						currentcostprice,ppc.getMovementQty(), ppc.getM_AttributeSetInstance_ID(),
						M_CostElement_ID, ppc.getM_Product_ID());
				if(retValue.compareTo("@OK@")!=0){
					MCostElement cl=new MCostElement(Env.getCtx(), M_CostElement_ID, get_TrxName());
					String m_processMsg1 = cl.getName()+" not Saved for Org_ID="+ppc.getAD_Org_ID()
							+ "<br>"+retValue;
					return m_processMsg1;
				}
			}
		}
		
		//-------------------Yeild Variance---------------------
		BigDecimal inputStdCost=Env.ZERO;
		sql = new StringBuffer("");
		
		sql.append(" select COALESCE(sum(amt)*(-1),0) from m_Costdetail cd"
				+ " where m_productionLine_id in"
				+ " ( select m_productionLine_id from m_productionLine"
				+ " where m_productionplan_id in ( select m_productionplan_id from m_productionplan"
				+ "  where m_production_id="+getM_Production_ID()
				+ " ) and movementqty<0  ) ");
		/*
		sql.append(" select  COALESCE(sum(p.movementqty*mc.CurrentCostPrice*(-1)),0) from m_productionLine p "
				+ " join m_cost mc on  (mc.m_product_ID=p.m_product_ID and mc.ad_org_id=p.ad_org_id) "
				+ " where M_CostElement_ID=1000000 and "
				+ " p.m_productionLine_id in ( select m_productionLine_ID from m_productionLine "
				+ " where m_productionplan_id in ( select m_productionplan_id from m_productionplan "
				+ " where m_production_id="+getM_Production_ID()
				+ " ) and movementqty<0  ) "); */
		
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				
				inputStdCost=rs.getBigDecimal(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		if(inputStdCost.signum()==0){
			return "No Standerd Cost Found for All Input Product.";
		}
		inputStdCost=inputStdCost.add(previoustotalYeildCost);
		BigDecimal factor=inputStdCost.subtract(totOutputStdAmt);
		factor=factor.divide(totOutputStdAmt, 20, BigDecimal.ROUND_UP);
		
		for(int j=0;j<producestdCost.size(); j++){
			Vector productLine=(Vector)producestdCost.get(j);				
			int m_productionLine_id=Integer.valueOf( productLine.get(0)+"").intValue();
			BigDecimal stdAmt=(BigDecimal)productLine.get(1);
			int M_product_id=Integer.valueOf( productLine.get(2)+"").intValue();
			BigDecimal varamt=stdAmt.multiply(factor);
			if(varamt.compareTo(Env.ZERO)==0){
				continue;
			}
			MProductionLine ppc=new MProductionLine (getCtx(), m_productionLine_id, get_TrxName());
			int M_CostElement_ID=getUsageVariancID(ppc.getAD_Client_ID(), get_TrxName(),"Yeild Variance");
			//////////////////////////////////////////////////////////////////////
			
			MCostVariance mCostVariance=new MCostVariance (getCtx(), 0, get_TrxName());	
			
			if(M_CostElement_ID<1){
				continue;
			}
			
			BigDecimal currentcostprice=varamt.divide(ppc.getMovementQty(), 20, BigDecimal.ROUND_HALF_UP);
			String retValue=mCostVariance.createCostVariancedetail (ppc.getAD_Org_ID(),ppc.getM_Product_ID(),ppc.getM_AttributeSetInstance_ID(),
			ppc.get_ID(),M_CostElement_ID,currentcostprice,ppc.getMovementQty(),"M_ProductionLine_ID",ppc.get_TrxName(),"N","");
			if(retValue.compareTo("@OK@")!=0)
			{
				MCostElement cl=new MCostElement(Env.getCtx(), M_CostElement_ID, get_TrxName());
				String m_processMsg1 = cl.getName()+" not Saved <br>"+retValue;
				return m_processMsg1;
			}
			
			retValue="";
			//locator
			retValue=mCostVariance.Savecostvariance_average(get_TrxName(), ppc.getAD_Org_ID(),
			currentcostprice,ppc.getMovementQty(), ppc.getM_AttributeSetInstance_ID(),
			M_CostElement_ID, ppc.getM_Product_ID());
			if(retValue.compareTo("@OK@")!=0){
				MCostElement cl=new MCostElement(Env.getCtx(), M_CostElement_ID, get_TrxName());
				String m_processMsg1 = cl.getName()+" not Saved for Org_ID="+ppc.getAD_Org_ID()
				+ "<br>"+retValue;
				return m_processMsg1;
			}
		
		}

		return Error;
		
	}
	protected int  getUsageVariancID(int AD_Client_ID, String trxName,String name) {
		int M_CostElement_ID=0;
		String sql = (
				  " select M_CostElement_ID from M_CostElement"
				+ " where isactive='Y' AND Name='"+name
				+ "' AND ad_client_id="+AD_Client_ID
				);
			
			PreparedStatement pstmt = null;
			ResultSet rs = null;
			try
			{
				pstmt = DB.prepareStatement (sql, trxName);
				rs = pstmt.executeQuery ();
				while (rs.next ())
				{
					M_CostElement_ID=rs.getInt(1);
					
				}
			}
			catch (SQLException e)
			{
				throw new DBException(e, sql.toString());
			}
			finally
			{
				DB.close(rs, pstmt);
				rs = null; pstmt = null;
			}
		return M_CostElement_ID;
	}
	
	/****Rifat********CNV-0001******End*********/
	//end
}
