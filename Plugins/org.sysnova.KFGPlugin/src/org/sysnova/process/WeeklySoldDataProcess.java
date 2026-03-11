package org.sysnova.process;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Vector;
import java.util.logging.Level;

import org.sysnova.model.X_T_WeeklyData;
import org.sysnova.model.X_T_WeeklyDataTmp;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.compiere.util.Env;

public class WeeklySoldDataProcess extends SvrProcess
{
	String msg="";
	ArrayList ProductionList=new ArrayList();
	private	ArrayList data=new ArrayList();
	Boolean is_commit = true;
	String info="";
	int tmp_count=0;

	@Override
	protected void prepare() {
		// TODO Auto-generated method stub
		
	}

	@Override
	protected String doIt() throws Exception {
		// TODO Auto-generated method stub
		ProductionList.clear();
		
		try{
			ProductionList = getProductiondata();
			
			if(ProductionList.size() > 0 )
			{
				for (int i = 0; i < ProductionList.size() && (is_commit==true); i++)
				{
					int T_WeeklyData_ID = 0; 
					Vector productionLine=(Vector)ProductionList.get(i);
					//lastProductionSeq = (Integer)productionLine.get(0);
					
									
					int m_locator_id = (Integer)productionLine.get(2);
					int ad_org_id = (Integer)productionLine.get(3);
					String category = (String)productionLine.get(27);
					String flock=(String)productionLine.get(25);
					Timestamp movementDate = (Timestamp) productionLine.get(24);
					
					if (is_commit == true)
					{
						 
						//=========save data in T_Weeklydatatmp table for Meat category product============//
						
						
						int cons_productID = (Integer)productionLine.get(36);
						String cons_value = (String)productionLine.get(37);
						String product_value=(String)productionLine.get(4);
						int productId = (Integer)productionLine.get(6);

						try
						{
							if(cons_value.endsWith("999") || product_value.endsWith("444") || product_value.endsWith("333"))
							{
								if(!cons_value.endsWith("999"))
								{
									cons_value = product_value;
									cons_productID = productId;
									
								}
								
								
								//==============================Data save in temporary table=============================//
								int T_WeeklyDataTmp_ID = 0;
								BigDecimal Sold_Qty = ((BigDecimal)productionLine.get(23)).multiply(new BigDecimal(-1));
								
								X_T_WeeklyDataTmp WeeklyDataTmp = new X_T_WeeklyDataTmp(Env.getCtx(),T_WeeklyDataTmp_ID,get_TrxName());
								WeeklyDataTmp.setflock_no(flock);
								WeeklyDataTmp.setweek_startdate(movementDate);
								WeeklyDataTmp.setM_Locator_ID(m_locator_id);
								WeeklyDataTmp.setM_Product_ID(cons_productID);
								WeeklyDataTmp.setDescription((String)productionLine.get(26));
								WeeklyDataTmp.setAD_Org_ID(ad_org_id);
								WeeklyDataTmp.setsold_qty(Sold_Qty);
								WeeklyDataTmp.setName("Meat-Sold");
								WeeklyDataTmp.setValue(cons_value);
								
								Boolean is_save = WeeklyDataTmp.save();
								if(is_save==false){
									is_commit = false;	
									info=info+" Could not Save in T_WeeklyDataTmp for [ Locator ID : "+m_locator_id+" flock : "+flock+" productID :"+cons_productID+" ]";
									return "@Error@";
								}
								else
									tmp_count = tmp_count + 1;
								
								
							}
						}
						catch (Exception e)
						{
							return "@Error@";	
						}
					}
	
				}
				
			}
			if (is_commit == true)
				ProcessInternalDataUse();
			
			if(is_commit == false)
			{
				return "@Error@";	
			}
			else{
				commitEx();
			}
		}
		
		catch (Exception e)
		{
			log.log(Level.SEVERE, e.getMessage(), e);
			return "@Error@";	
		}	
		
		return msg;
	}
	
	
	private ArrayList getProductiondata() throws Exception 
	{
		data.clear();
		StringBuffer sql = new StringBuffer("");
		
		PreparedStatement pstmt =  null;
		ResultSet rs =  null;
		sql.append(
					" Select " +
					" distinct tmp.m_production_ID,tmp.m_productionplan_ID," +
					//==========================m_locator_id,ad_org_id,week(for Bird Category)==================//
					" m_locator_id,ad_org_id," +
					" tmp.provalue,week,tmp.productId,product,grouping," +
					//==========================seperate product_id=============================================//
					" case when gender = 'FLF' then tmp.productId else 0 end as FLF_productId, " +
					" case when gender = 'FLM' then tmp.productId else 0 end as FLM_productId, " +
					" case when gender = 'MLF' then tmp.productId else 0 end as MLF_productId, " +
					" case when gender = 'MLM' then tmp.productId else 0 end as MLM_productId, " +
					" case when gender = 'production' then tmp.productId else 0 end as egg_productId, " +
					//==========================bird quantity===================================================//
					" case when gender = 'FLF'  then sum(COALESCE(bird_qty,0)) else 0 end as FLF_bird_qty, " +
					" case when gender = 'FLM'  then sum(COALESCE(bird_qty,0)) else 0 end as FLM_bird_qty, " +
					" case when gender = 'MLF'  then sum(COALESCE(bird_qty,0)) else 0 end as MLF_bird_qty, " +
					" case when gender = 'MLM'  then sum(COALESCE(bird_qty,0)) else 0 end as MLM_bird_qty, " +
					//==========================hatched egg qty=================================================//
					" case when grouping = 1 and CAST(substr(tmp.provalue, 3, 1) AS INT) = 5 and orgtype like '%Hatchery%' "+ 
					" then sum(COALESCE(hatched_egg,0)) "+ 
					" when grouping = 1 and CAST(substr(tmp.provalue, 3, 1) AS INT) = 5 and gender = 'production'"+ 
					" then sum(COALESCE(bird_qty,0))"+ 
					//==========================Not For GP======================================================//
					" when grouping != 1 and orgtype like '%Hatchery%' then sum(COALESCE(hatched_egg,0)) " +
					" when grouping != 1 and gender = 'production'  then sum(COALESCE(bird_qty,0)) else 0 end as egg_qty, " + 
					//==========================feed consumption================================================//
					" sum(case when cons_category like '%Feed%' and (gender = 'FLF' or gender = 'production') then " +
					" feed_qty else 0 end ) as FLF_feed_consmtn, " +
					" sum(case when cons_category " +
					" like '%Feed%' and gender = 'FLM' then feed_qty else 0 end) as FLM_feed_consmtn, " +
					" sum(case when cons_category " +
					" like '%Feed%' and gender = 'MLF' then feed_qty else 0 end) as MLF_feed_consmtn, " +
					" sum(case when cons_category " +
					" like '%Feed%' and gender = 'MLM' then feed_qty else 0 end) as MLM_feed_consmtn, " +
					//===========================bom_qty,movementdate,flock,description1,category===============//
					" sum(bom_qty) as bom_qty,movementdate, " +
					" CAST(split_part(tmp1.description1,'_',1)as varchar) as flock,tmp1.description1," +
					" case when category is null then  cons_pcategory else category end as category " +
					//===========================body weight====================================================//
					" ,case when gender = 'production' then split_part(tmp1.description1,'_',10) " +
					" when gender = 'FLF' then bdywgt1 else '0' end as FLF_bdywgt, " +
					" case when gender = 'production' then split_part(tmp1.description1,'_',12) " +
					" when gender = 'FLM' then bdywgt1 else '0' end as FLM_bdywgt, " +
					" case when gender = 'MLF' then bdywgt1 else '0' end as MLF_bdywgt, " +
					" case when gender = 'MLM' then bdywgt1 else '0' end as MLM_bdywgt " +
					//===========================uniformity=====================================================//
					" ,case when gender = 'production' then split_part(tmp1.description1,'_',11) " +
					" when gender = 'FLF' then uniformity else '0' end as FLF_uniformity, " +
					" case when gender = 'production' then split_part(tmp1.description1,'_',13) " +
					" when gender = 'FLM' then uniformity else '0' end as FLM_uniformity, " +
					" case when gender = 'MLF' then uniformity else '0' end as MLF_uniformity, " +
					" case when gender = 'MLM' then uniformity else '0' end as MLM_uniformity " +
					//===========================tmp1.consID,org====================================================//
					" ,max(tmp.consID) as consID,max(tmp.consValue) as consValue,tmp.orgtype as orgtype " +
					" ,case when grouping = 2 and CAST(substr(max(EggconsValue), 3, 1) AS INT) = 5 then sum(chicks_qty) "+
					" when grouping != 2 then "+
					" sum(chicks_qty) else 0 end as chicks_qty, " + 
					//===========================GP=======================================//
					" case when grouping = 1 and CAST(substr(tmp.provalue, 3, 1) AS INT) = 6 and orgtype like '%Hatchery%' "+
					" then sum(COALESCE(hatched_egg,0)) "+
					" when grouping = 1 and CAST(substr(tmp.provalue, 3, 1) AS INT) = 6 and gender = 'production'"+
					" then sum(COALESCE(bird_qty,0)) else 0 end as m_eggqty,"+
					" case when grouping = 2 and CAST(substr(max(EggconsValue), 3, 1) AS INT) = 6 then sum(COALESCE(chicks_qty,0))"+
					" else 0 end as mchicks_qty "+
					" from " +
					//===============================qry1=======================================================//
					" (select " +
					" p.m_production_ID,pp.m_productionplan_ID,pl.m_productionline_ID, " +
					" prod.m_product_id as productId,prod.value as provalue,prod.name as product, " +
					//===========================case for fixed gender==========================================//
					" case when CAST(substr(prod.value, 4, 3) AS INT) = 777 or orgtype.description like '%Hatchery%' then 'production'" +
					" when CAST(substr(prod.value, 1, 1) AS INT) = 1 and CAST(substr(prod.value, 3, 1) AS INT) = 1 then 'FLF' " +
					" when CAST(substr(prod.value, 1, 1) AS INT) = 1 and CAST(substr(prod.value, 3, 1) AS INT) = 2 then 'FLM' " +
					" when CAST(substr(prod.value, 1, 1) AS INT) = 1 and CAST(substr(prod.value, 3, 1) AS INT) = 3 then 'MLF' " +
					" when CAST(substr(prod.value, 1, 1) AS INT) = 1 and CAST(substr(prod.value, 3, 1) AS INT) = 4 then 'MLM' " +
					" when CAST(substr(prod.value, 1, 1) AS INT) = 2 and CAST(substr(prod.value, 3, 1) AS INT) = 5 then 'FLF' " +
					" when CAST(substr(prod.value, 1, 1) AS INT) = 2 and CAST(substr(prod.value, 3, 1) AS INT) = 6 then 'FLM' " +
					" when CAST(substr(prod.value, 1, 1) AS INT) = 3 and CAST(substr(prod.value, 3, 1) AS INT) = 0 then 'FLF' " +
					" when CAST(substr(prod.value, 1, 1) AS INT) = 3 and CAST(substr(prod.value, 3, 1) AS INT) = 5 then 'FLF' " +
	                " when CAST(substr(prod.value, 1, 1) AS INT) = 3 and CAST(substr(prod.value, 3, 1) AS INT) = 6 then 'FLM' end as gender, " +
					
					//============================movementqty,bird_qty,consID,cons_category=====================//
					" CAST(substr(prod.value, 1, 1) AS INT) as grouping,pl.movementqty, " +
					" case when pl.movementqty>0 then pl.movementqty else 0 end as bird_qty, " +
					" case when pl.movementqty<=0 then pl.m_product_id end as consID, " +
					" case when pl.movementqty<=0 then pcat_parent.name end as cons_category, " +
					" pl.m_attributesetinstance_id, " +
					" CAST(split_part(att.description,'_',1) as varchar) as flock, " +
					//============================week==========================================================//
					" case when substr(prod.value, 4, 3) != '999' and substr(prod.value,4, 3) != '333' " +
					" and substr(prod.value, 4, 3) != '444' and substr(prod.value, 4, 3) != '777' " +
					" then ((CAST(substr(prod.value, 4, 3) AS INT)-1)/7)+1 end as week, " +
					" p.ad_org_id, pl.m_locator_id,p.movementdate , " +
					//=============================bom qty======================================================//
					" case when (case when pl.movementqty<=0 then pcat_parent.name end) like 'Bird' " +
					" then pl.movementqty else 0 end as bom_qty, " +
					//" case when pl.movementqty>0 then " +
					//" att.description else null end as description, " +
					" pcat_parent1.name as category " +
					//=============================feed qty======================================================//
					" ,case when (case when pl.movementqty<=0 then pcat_parent.name end) like '%Feed%' "+
					" then pl.movementqty else 0 end as feed_qty "+
					" ,case when (case when pl.movementqty<=0 then pcat_parent.name end) like 'Bird'" +
					" and pl.movementqty<=0 then prod1.value end as consValue "+
					" ,orgtype.description as orgtype,case when orgtype.description like '%Hatchery%' and   pl.movementqty<=0  then " +
					" pl.movementqty else 0 end as hatched_egg" +
					" ,case when orgtype.description like '%Hatchery%' and " +
					" pl.movementqty>=0  then  pl.movementqty else 0 end as chicks_qty " +
					" ,case when (case when pl.movementqty<=0 then "+ 
					" pcat_parent.name end) like 'Egg' and pl.movementqty<=0 then prod1.value end as EggconsValue " +
					" from  " +
					//=============================table join======================================================//
					" m_production p join m_productionplan pp on (p.m_production_id=pp.m_production_id) " +
					" join m_productionline pl on (pp.m_productionplan_id=pl.m_productionplan_id) " +
					" LEFT join m_attributesetinstance att on (att.m_attributesetinstance_id=pl.m_attributesetinstance_id) " +
					" join m_product prod on (prod.m_product_id=pp.m_product_id) " +
					" join m_product_category pcat on (prod.m_product_category_id=pcat.m_product_category_id) " +
					" left join m_product_category pcat_parent1 on (pcat_parent1.m_product_category_id=pcat.m_product_category_parent_id) " +
					" left join m_product prod1 on (prod1.m_product_id=pl.m_product_id) " +
					" left join m_product_category pcat1 on (prod1.m_product_category_id=pcat1.m_product_category_id) " +
					" left join m_product_category pcat_parent on (pcat_parent.m_product_category_id=pcat1.m_product_category_parent_id) " +
					" left join ad_org org on (org.ad_org_id = p.ad_org_id) " +
					" left join ad_orginfo orginfo on (orginfo.ad_org_id = org.ad_org_id) " +
					" left join ad_orgtype orgtype on (orgtype.ad_orgtype_id = orginfo.ad_orgtype_id) " +
					" where " +
					//" p.m_production_ID in (1044425) " +
					//" p.m_production_ID between "+1035000 +" and " +1045000 +
					//" p.m_production_ID between "+currentnext +" and " +nextProduction_ID+
					//" and "+
					//" CAST(split_part(att.description,'_',1) as varchar) = '88' "+
					" cast(movementdate as date) between '2018-06-01' and '2018-11-02'"+
					" and  p.processed = 'Y'  " +
					" and (pcat.name like ('%Meat%'))" +
					" order by p.m_production_ID,pp.m_productionplan_ID,pl.m_productionline_ID)as tmp " +
					" left join " +
					//==============================qry2(return attribute set instance description,bdywgt,uniformity)======//
					" (select p.m_production_ID,pp.m_productionplan_ID,prod.m_product_id as productId, " +
					" prod.value as provalue, " +
					//===============================attribute set description=============================================//
					" case when ((pcat.name like ('%Meat%') or pcat1.name like ('Bird')) " + 
					" and pl.movementqty < 0)  then  att.description when (pcat_parent1.name in ('Egg','Bird') " +
					" and pl.movementqty > 0 ) then  att.description  else null end as description1, " +
					//================================bdywgt,uniformity===========================================================//
					" case when pcat_parent1.name in ('Egg','Bird') then " +
					" split_part(att.description,'_',8)  else '0' end as bdywgt1"+
					" ,case when pcat_parent1.name in ('Egg','Bird') then split_part(att.description,'_',9) else '0' end as uniformity " +
					" ,pcat.name as cons_pcategory" +
					" from " +
					//================================table join==========================================================//
					" m_production p join m_productionplan pp on (p.m_production_id=pp.m_production_id) " +
					" join m_productionline pl on (pp.m_productionplan_id=pl.m_productionplan_id) " +
					" LEFT join m_attributesetinstance att on (att.m_attributesetinstance_id=pl.m_attributesetinstance_id) " +
					" join m_product prod on (prod.m_product_id=pp.m_product_id) " +
					" join m_product_category pcat on (prod.m_product_category_id=pcat.m_product_category_id) " +
					" left join m_product_category pcat_parent1 on (pcat_parent1.m_product_category_id=pcat.m_product_category_parent_id) " +
					" left join m_product prod1 on (prod1.m_product_id=pl.m_product_id) " +
					" left join m_product_category pcat1 on (prod1.m_product_category_id=pcat1.m_product_category_id) " +
					" left join m_product_category pcat_parent on (pcat_parent.m_product_category_id=pcat1.m_product_category_id) " +
					" where " +
					//" p.m_production_ID in (1044425) " +
					//" p.m_production_ID between "+currentnext +" and " +nextProduction_ID+
					//" p.m_production_ID between "+1035000 +" and " +1045000+
					//" and "+
					//" CAST(split_part(att.description,'_',1) as varchar) = '88' "+
					" cast(movementdate as date) between '2018-05-24' and '2018-11-02'" +
					" and  "+
					//" ((pcat_parent1.name in ('Egg','Bird') and pl.movementqty > 0 ) or" +
					"  ((pcat.name like ('%Meat%') or pcat1.name like ('Bird')) and pl.movementqty < 0) " +
					" and  p.processed = 'Y' " +
					" order by p.m_production_ID,pp.m_productionplan_ID,pl.m_productionline_ID " +
					" ) as tmp1 " +
					" on (tmp.m_productionplan_ID =tmp1.m_productionplan_ID and tmp.productId = tmp1.productId) " +
					" group by tmp.m_production_ID,tmp.m_productionplan_ID,tmp.productId,gender,week ,m_locator_id,ad_org_id,product,movementdate,grouping " +
					" ,description1,category,tmp.provalue,bdywgt1,uniformity,cons_pcategory,orgtype " +
					//" having CAST(split_part(tmp1.description1,'_',1)as varchar) = '88' " +
					" order by tmp.m_production_ID, " +
					" tmp.m_productionplan_ID,week,flock " +
					" ");
		log.fine("ProductionSQL=" + sql.toString());
		System.out.println("ProductionSQL=" + sql.toString());
			try
			{
				pstmt = DB.prepareStatement(sql.toString(), null);
				rs = pstmt.executeQuery();
				String subStr="X";
				while (rs.next())
				{
					Vector<Object> line = new Vector<Object>();
					line.add(rs.getInt(1));  			//==== production_ID
					line.add(rs.getInt(2));  			//==== m_productionplan_ID
					line.add(rs.getInt(3));				//==== m_locator_id 	
					line.add(rs.getInt(4)); 			//==== ad_org_id 
					line.add(rs.getString(5)); 			//==== provalue
					line.add(rs.getInt(6)); 			//==== week
					line.add(rs.getInt(7)); 			//==== productId
					line.add(rs.getString(8)); 			//==== product
					line.add(rs.getInt(9)); 			//==== grouping
					line.add(rs.getInt(10));			//==== FLF_productId
					line.add(rs.getInt(11));			//==== FLM_productId
					line.add(rs.getInt(12)); 			//==== MLF_productId
					line.add(rs.getInt(13));			//==== MLM_productId
					line.add(rs.getInt(14));			//==== egg_productId
					
					line.add(rs.getBigDecimal(15));		//==== FLF_bird_qty
					line.add(rs.getBigDecimal(16));		//==== FLM_bird_qty
					line.add(rs.getBigDecimal(17));		//==== MLF_bird_qty
					line.add(rs.getBigDecimal(18));		//==== MLM_bird_qty
					line.add(rs.getBigDecimal(19));		//==== egg_qty
					
					
					line.add(rs.getBigDecimal(20));		//==== FLF_feed_consmtn
					line.add(rs.getBigDecimal(21));		//==== FLM_feed_consmtn
					line.add(rs.getBigDecimal(22));		//==== MLF_feed_consmtn
					line.add(rs.getBigDecimal(23));		//==== MLM_feed_consmtn
					
					line.add(rs.getBigDecimal(24));		//==== bom_qty
					line.add(rs.getTimestamp(25));		//==== movementDate
					line.add(rs.getString(26)); 		//==== flock
					line.add(rs.getString(27)); 		//==== description
					line.add(rs.getString(28)); 		//==== category
					
					
					
//					line.add(rs.getInt(7));				//==== FLF_productId
//					
//					
					line.add(rs.getString(29));		//==== FLF_bdywgt
					line.add(rs.getString(30));		//==== FLM_bdywgt
					line.add(rs.getString(31));		//==== MLF_bdywgt
					line.add(rs.getString(32));		    //==== MLM_bdywgt
//					
//					line.add(rs.getBigDecimal(23));		//==== bom_qty
//					
//					line.add(rs.getBigDecimal(25));		//==== FLF_mortality_qty
//					line.add(rs.getBigDecimal(26));		//==== FLM_mortality_qty
//					line.add(rs.getBigDecimal(27));		//==== MLF_mortality_qty
//					line.add(rs.getBigDecimal(28));		//==== MLM_mortality_qty
					line.add(rs.getString(33));		//==== FLF_Uniformity
					line.add(rs.getString(34));		//==== FLM_Uniformity
					line.add(rs.getString(35));		//==== MLF_Uniformity
					line.add(rs.getString(36));		//==== MLM_Uniformity
					
					line.add(rs.getInt(37)); 	    //==== ConsID
					line.add(rs.getString(38));		//==== Consvalue
					line.add(rs.getString(39));		//==== orgtype
					line.add(rs.getBigDecimal(40)); //==== chicks_qty
					line.add(rs.getBigDecimal(41)); //==== male egg qty
					line.add(rs.getBigDecimal(42)); //==== male chicks qty
					
					
					data.add(line);
				}
				//rs.close();
				//pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally
		{
			if (rs!= null)
			{
				rs.close();
				rs = null;
			}
			if (pstmt!= null)
			{
				pstmt.close();
				pstmt = null;
			}
			
		}
		return data;
	}
	
	
	
	private String ProcessInternalDataUse()
	{
		StringBuffer sql = new StringBuffer("");
		sql.append(" Select flock_no,COALESCE(bird_qty,0) as bird_qty,m_locator_id,m_product_id,CAST(substr(value, 3, 1) AS INT) as a " +
				   " ,week_startdate,t_weeklydatatmp_id,name,COALESCE(sold_qty,0) as sold_qty " +
				   " ,m_locatorto_id,m_attributesetinstance_id,m_attributesetinstanceto_id,flock_to_no,COALESCE(egg_qty,0) as egg_qty,help " +
				   " from t_weeklydatatmp where Iscommit = 'N' " +
				   " and name like  'Meat-Sold' " +
				   " "); 
		log.fine("SQL=" + sql.toString());
		System.out.println("SQL=" + sql.toString());
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			while(rs.next())
			{
				String flock_no = rs.getString(1);
				int m_locator_id = rs.getInt(3);
				Timestamp week_startdate = rs.getTimestamp(6);
				BigDecimal bird_qty = rs.getBigDecimal(2);
				int t_weeklydatatmp_id = rs.getInt(7);
				String name = rs.getString(8);
				BigDecimal sold_qty = rs.getBigDecimal(9);
				int m_locatorto_id = rs.getInt(10);
				int m_attributesetinstance_id = rs.getInt(11);
				int m_attributesetinstanceto_id = rs.getInt(12);
				String flock_to_no = rs.getString(13);
				boolean FoundData = true;
				BigDecimal EggQty = rs.getBigDecimal(14);
				int week_no  = 0;
				int T_Weeklydata_id = 0;
				String old_flock = null;
				if(rs.getString(15) != null)
				{
					week_no = Integer.parseInt(rs.getString(15));
					
				}
				PreparedStatement pstmt1 = null;
				ResultSet rs1 = null;
				//start,changed by priyanka,19june,2017
				old_flock = flock_no;
				
				//end
				
				//====================search t_weeklydata_id according to flock_no,m_locator_id=============//
				if(EggQty.compareTo(Env.ZERO)==0)
				{
				sql = new StringBuffer("");
				sql.append(" Select t_weeklydata_id,week_startdate,flock_no,week_no,m_locator_id" +
						   " from t_weeklydata where flock_no = '"+flock_no+"' " +
						   " and m_locator_id = '"+m_locator_id+"' " +
						   " and '"+week_startdate+"' between week_startdate and week_startdate+6");
				
				log.fine("SQL=" + sql.toString());
				
				
				//============================update t_weeklydata table records with internal use===========//
				pstmt1 = DB.prepareStatement(sql.toString(), get_TrxName());
				rs1 = pstmt1.executeQuery();
				if(rs1.next())	
				{
					T_Weeklydata_id = rs1.getInt(1);
				}
				if(name.contains("Movement") && EggQty.compareTo(Env.ZERO)==0)
				{
					if(T_Weeklydata_id == 0 && is_commit == true )
					{	
						//==============for shipment and movement merge==============//
						FoundData = false;
						m_locator_id = m_locatorto_id;
						flock_no = flock_to_no;
						if(rs1 != null)
						{
							rs1 = null;
						}
						
						//====================search t_weeklydata_id according to flock_no,m_locator_id=============//
						sql = new StringBuffer("");
						sql.append(" Select t_weeklydata_id,week_startdate,flock_no,week_no,m_locator_id" +
								   " from t_weeklydata where flock_no = '"+flock_no+"' " +
								   " and m_locator_id = '"+m_locator_id+"' " +
								   " and '"+week_startdate+"' between week_startdate and week_startdate+6");
						
						log.fine("SQL=" + sql.toString());
						pstmt1 = DB.prepareStatement(sql.toString(), get_TrxName());
						rs1 = pstmt1.executeQuery();
						if(rs1.next())	
						{
							T_Weeklydata_id = rs1.getInt(1);
						}
					}
					
					}
				}
				
				
				
				if(EggQty.compareTo(Env.ZERO)==1)
				{
					sql = new StringBuffer("");
					sql.append(" select t_weeklydata_id " +
							   " from t_weeklydata where flock_no = '"+flock_no+"' " +
							   " and week_no = '"+week_no+"' and description = 'Hatchery' " +
							   " ");
					
					log.fine("SQL=" + sql.toString());
					pstmt1 = DB.prepareStatement(sql.toString(), get_TrxName());
					rs1 = pstmt1.executeQuery();
					if(rs1.next())	
					{
						T_Weeklydata_id = rs1.getInt(1);
					}
					
				}

				//===== 'rs1 != null &&' is added by Shusmita on 28 Feb 2016 to avoid null pointer exception 
				if( T_Weeklydata_id != 0 && is_commit == true )
				{
					
					//int week_no = 0;
					X_T_WeeklyData WeeklyData1 = null;
					
					
					
					
					
					X_T_WeeklyData WeeklyData = new X_T_WeeklyData(Env.getCtx(),T_Weeklydata_id,get_TrxName());
					if(rs.getInt(5)== 1 || rs.getInt(5)== 5 || rs.getInt(5)== 0)
					{
						//==================================FLF=============================================//
						WeeklyData.setFLF_M_Product_ID(rs.getInt(4));
						

						
						//=========================update sold qty from meat category=======================// 
						if(name.contains("Meat-Sold"))
							WeeklyData.setFLF_SoldQty(WeeklyData.getFLF_SoldQty().add(sold_qty));

						
						
					}
					else if(rs.getInt(5)== 2 || rs.getInt(5)== 6)
					{
						//==================================FLM=============================================//
						WeeklyData.setFLM_M_Product_ID(rs.getInt(4));
						
						//=========================update sold qty from meat category=======================// 
						if(name.contains("Meat-Sold"))
							WeeklyData.setFLM_SoldQty(WeeklyData.getFLM_SoldQty().add(sold_qty));
						
					
					}
					else if(rs.getInt(5)== 3)
					{
						//==================================MLF=============================================//
						WeeklyData.setMLF_M_Product_ID(rs.getInt(4));

						//=========================update sold qty from meat category=======================// 
						if(name.contains("Meat-Sold"))
							WeeklyData.setMLF_SoldQty(WeeklyData.getMLF_SoldQty().add(sold_qty));
						
						
					}
					else if(rs.getInt(5)== 4)
					{
						//==================================MLM=============================================//
						WeeklyData.setMLM_M_Product_ID(rs.getInt(4));
						
						//=========================update sold qty from meat category=======================// 
						if(name.contains("Meat-Sold"))
							WeeklyData.setMLM_SoldQty(WeeklyData.getMLM_SoldQty().add(sold_qty));
	
					}
					
					Boolean is_save = WeeklyData.save();
					if(is_save==false)
					{
						is_commit = false;
					}
					else
					{
						X_T_WeeklyDataTmp WeeklyDatatmp = new X_T_WeeklyDataTmp(Env.getCtx(),t_weeklydatatmp_id,get_TrxName());
						WeeklyDatatmp.setiscommit(true);//=========update temp table===============//
						
						if(!WeeklyDatatmp.save()){
							is_commit = false;
						}

						
					}
					
				}
				//pstmt1.close();
				//rs1.close();
				

				if (rs1!= null)
				{
					rs1.close();
					rs1 = null;
				}
				if (pstmt1!= null)
				{
					pstmt1.close();
					pstmt1 = null;
				}
				
			}

			if (rs!= null)
			{
				rs.close();
				rs = null;
			}
			if (pstmt!= null)
			{
				pstmt.close();
				pstmt = null;
			}
		}
		catch (Exception e)
		{
			log.log(Level.SEVERE, e.getMessage(), e);
			is_commit = false;
			return "@Error@";	
			
		}
		
		
		return "";
	}
	
	

}
