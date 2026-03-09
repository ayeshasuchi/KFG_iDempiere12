package org.eevolution.process;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.logging.Level;

import org.compiere.model.X_T_RawMaterialPurchase;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.compiere.util.Env;


/**
 * @author shyamal@sysnova.com
 * created on 08-10-15
 *
 */

public class RawMaterialPurchaseScheduler extends SvrProcess{

	private int			p_AD_Org_ID = 0;
	int counter=0;
	
	@Override 
	protected void prepare()
	{
	for (ProcessInfoParameter para : getParameter()) 
    {
        String name = para.getParameterName(); 
        if (para.getParameter() == null) 
        {
                log.fine("Null Parameter: " + name); 
        } 
        else if (name.equals("AD_Org_ID")) 
        {
        	p_AD_Org_ID = para.getParameterAsInt(); 
        } 
        else 
        {
                log.log(Level.SEVERE, "Unknown Parameter: " + name); 
        } 
    }

	}	//	prepare


	/**
	 * 	Process
	 *	@return message
	 *	@throws Exception
	 */
	@Override 
	protected String doIt() throws Exception
	{
		int AD_ClientID=Env.getAD_Client_ID(getCtx());
		int delete = DB.executeUpdate("DELETE FROM T_RawMaterialPurchase where ad_org_id="+p_AD_Org_ID+"");
		
		
	String sql="select datepromised,m_product_id,product,prdValue,forcastqty,storeqty,need,"
		+" bom_product_id,bom_value,bom_name,qtybom,bomneed,"
		+"	onpurchasebom onpurchase,bomstoreqty qtyonhand,currentbomqty,"//(bomneedfinal)bomneedfinal,purdate"
		+"	case when (bomneedfinal)>0 then 0 else bomneedfinal end as bomneedfinal,purdate"
		+"	from "
		+"	("
		+"	select datepromised,m_product_id,product,prdValue,forcastqty,storeqty,need,"
		+"	cumforcastqty,availablestore,"
		+"	bom_product_id,bom_value,bom_name,qtybom,bomneed,cumbomneedqty,"
		+"	onpurchasebom,bomstoreqty,avilbomqty,currentbomqty,purdate::Timestamp as purdate,"
		+"	(currentbomqty-bomneed) as bomneedfinal"
		+"	from "
		+"	("
		+"	select a.m_product_id,product,prdValue,datepromised,forcastqty,storeqty,"
		+"	cumforcastqty,availablestore,need1 as need,"
		+"	bom_product_id,bom_value,bom_name,qtybom,bomneed,cumbomneedqty,"
		+"	onpurchasebom,bomstoreqty,avilbomqty,"
		+"	coalesce(case when (avilbomqty-(cumbomneedqty-bomneed))<0 then 0" 
		+"	else (avilbomqty-(cumbomneedqty-bomneed)) end,0) as currentbomqty,"
		+"	(datepromised::date-coalesce(guaranteedaysmin,0)) purdate "
		+"	from "
		+"	(select k.m_product_id,product,prdValue,datepromised,forcastqty,storeqty,"
		+"	cumforcastqty,availablestore,need1,"
		+"	bom_product_id,bom_value,bom_name,coalesce(qtybom,0)qtybom,coalesce(bomneed,0)bomneed,"
		+"	coalesce(cumbomneedqty,0)cumbomneedqty,"
		+"	onpurchasebom,coalesce(sum(ss.qtyonhand),0)bomstoreqty,"
		+"	(onpurchasebom+coalesce(sum(ss.qtyonhand),0))avilbomqty"
		+"	from" 
		+"	(select p.m_product_id,product,prdValue,datepromised,forcastqty,storeqty,"
		+"	cumforcastqty,availablestore,need1,bom_product_id,bom_value,bom_name,qtybom,bomneed,"
		+"	coalesce(qtyremain,0)onpurchasebom,cumbomneedqty"
		+"	from "
		+"	(select m_product_id,product,prdValue,datepromised,forcastqty,storeqty,"
		+"	cumforcastqty,availablestore,abs(need1)need1,"
		+"	bom_product_id,bom_value,bom_name,qtybom,bomneed,"
		+"	sum(bomneed) over(partition by bom_value order by sl) cumbomneedqty" //sum(bomneed) over(partition by m_product_id,bom_value order by datepromised) cumbomneedqty",
		+"	from "
		+"	("
			//---------forcast to bomneed---------
		+"	select row_number() over (order by 1) sl,m_product_id,product,prdValue,datepromised,forcastqty,storeqty,"
		+"	cumforcastqty,availablestore,abs(need1)need1,"
		+"	bom_product_id,bom_value,bom_name,qtybom,(abs(need1)*qtybom) bomneed"
		+"	from "
		+"	("
		+"	select distinct m.m_product_id,m.product,m.prdValue,m.datepromised,m.forcastqty,m.storeqty,"
		+"	m.cumforcastqty,m.availablestore,m.need1,"
		+"	n.bom_product_id,bom_value,bom_name,sum(n.qtybom)qtybom"
		+"	from "
			//----------Finish product calculation-----------
		+"	("
		+"	select m_product_id,product,prdValue,datepromised,forcastqty,storeqty,"
		+"	cumforcastqty,availablestore,case when need1>0 then 0 else need1 end as need1" ///need1
		+"	from "
		+"	("
		+"	select m_product_id,product,prdValue,datepromised,forcastqty,storeqty,"
		+"	cumforcastqty,availablestore, (availablestore-forcastqty)as need1"
		+"	from "
		+"	("
		+"	select distinct m_product_id,product,prdValue,datepromised ,forcastqty,storeqty,cumforcastqty,"
		+"	case when (storeqty-(cumforcastqty-forcastqty))<0 then 0 else (storeqty-(cumforcastqty-forcastqty)) end as availablestore"
		+"	from "
		+"	("
		+"	select distinct p.m_product_id,p.product,p.prdValue,datepromised ,p.forcastqty,sum(coalesce(s.qtyonhand,0)) storeqty,"
		+"	sum(p.forcastqty) over(partition by p.m_product_id order by datepromised) cumforcastqty"
		+"	from "
		+"	( select m_product_id,product,prdValue,sum(qty-coalesce((dayqty*expdays),0)) forcastqty,datepromised" 
		+"	from "
		+"	(select m_product_id,product,prdValue,qty,nowmnt,entrymnt,numdays,extract(days from expdays)expdays," 
		+"	(case when nowmnt=entrymnt then qty/numdays else 0 end )as dayqty,datepromised "
		+"	from "
		+"	(select fl.m_product_id,mp.name as product,mp.value as prdValue,fl.qty ,extract(month from now()::date) nowmnt,"
		+"	extract(month from datepromised)entrymnt,datepromised, (select ((enddate::date-startdate::date)+1)numdays "
		+"	from c_period where now()::date between startdate and enddate and ad_client_id="+AD_ClientID+") as numdays, "
		+"	(select (now()::date-startdate) expdays "
		+"	from c_period where now()::date between startdate and enddate and ad_client_id="+AD_ClientID+") expdays" 
		+"	from "
		+"	M_ForecastLine fl join M_Forecast f on(fl.M_Forecast_ID=f.M_Forecast_ID)" 
		+"	join m_product mp on(fl.m_product_id=mp.m_product_id) "
		+"	where f.ad_client_id="+AD_ClientID+" and f.ad_org_id="+p_AD_Org_ID+" and fl.isactive='Y' and f.isactive='Y'"
			//--and fl.m_product_id in(1001502)" //
		+"	and datepromised between trunc(now())::date and (select ((select (extract (year from now()::date)||'-12-31')::date)+'6 months'::interval)::date) "
		+"	group by fl.m_product_id,fl.qty,datepromised,product,prdValue order by datepromised) as p "
		+"	) as m group by m_product_id,datepromised,product,prdValue order by datepromised) as p "
		+"	left join m_storage s on(p.m_product_id=s.m_product_id) "
		+"	group by datepromised,p.m_product_id,p.product,p.prdValue,p.forcastqty"
		+"	order by datepromised,p.m_product_id"
		+"	) as p order by datepromised,p.m_product_id"
		+"	) as q order by datepromised,m_product_id"
		+"	) as r " ///where need1<0"
		+"	) as m"
			//----------Finish product calculation-end----------
			//------recursive bom retriving for the product---------
		+"	left join ( WITH RECURSIVE included_productbom(m_product_id, value, name, pp_product_bom_id, bom_product_id," 
		+"	bom_value, bom_name, qtybom, isbom) AS ( select p.m_product_id, p.value, p.name, pb.pp_product_bom_id, "
		+"	pbl.m_product_id as bom_product_id, pp.value as bom_value, pp.name as bom_name, pbl.qtybom, pp.isbom "
		+"	from "
		+"	m_product p" 
		+"	join pp_product_bom pb on(p.m_product_id = pb.m_product_id)" 
		+"	join pp_product_bomline pbl on(pb.pp_product_bom_id = pbl.pp_product_bom_id)" 
		+"	join m_product pp on(pbl.m_product_id = pp.m_product_id) "
		+"	where p.isbom = 'Y'"
		+"	UNION ALL select p.m_product_id, p.value, p.name, pb.pp_product_bom_id, pbl.m_product_id as bom_product_id," 
		+"	pp.value as bom_value, pp.name as bom_name, (p.qtybom*pbl.qtybom) as qtybom, pp.isbom "
		+"	from included_productbom p "
		+"	join pp_product_bom pb on(p.bom_product_id = pb.m_product_id)" 
		+"	join pp_product_bomline pbl on(pb.pp_product_bom_id = pbl.pp_product_bom_id)" 
		+"	join m_product pp on(pbl.m_product_id = pp.m_product_id) ) "
		+"	select m_product_id, value, name, pp_product_bom_id, bom_product_id, bom_value,bom_name, qtybom, isbom" 
		+"	from included_productbom rec where isbom = 'N' "
		+"	order by m_product_id, bom_value desc )"
			//----end--recursive bom retriving for the product---------
		+"	 as n on(m.m_product_id=n.m_product_id)"
			//--where datepromised='2016-04-01 00:00:00'"
		+"	group by m.m_product_id,m.product,m.prdValue,m.datepromised,m.forcastqty,m.storeqty,"
		+"	m.cumforcastqty,m.availablestore,m.need1,n.bom_product_id,bom_value,bom_name"
		+"	order by m.datepromised,m.m_product_id,n.bom_product_id,bom_value,bom_name"
		+"	) as a"
		//+"	order by m_product_id,datepromised,bom_value,bom_name"
			//-----end----forcat to bomneed---------
		+"	) as b order by datepromised,m_product_id,bom_value,bom_name"
		+"	) as p"
			//-------on purchase -------
		+"	left join (select ol.m_product_id,sum(qtyordered)qtyordered,sum(qtydelivered) qtydelivered," 
		+"	coalesce((sum(qtyordered)-sum(qtydelivered)),0) qtyremain "
		+"	from c_order o "
		+"	join c_orderline ol on(o.c_order_id=ol.c_order_id)" 
		+"	where o.docstatus='CO' and o.issotrx='N' "
		+"	and o.dateordered<=(select (extract (year from now()::date)||'-12-31')::date)" 
		+"	and (qtyordered-qtydelivered)>0 "
		+"	and o.ad_org_id="+p_AD_Org_ID+" "
		+"	group by ol.m_product_id ) as q on(p.bom_product_id=q.m_product_id)" 
		+"	order by datepromised,m_product_id,bom_value,bom_name"
			//-----end--onpurchase -------
		+"	) as k"
		+"	left join m_storage ss on(k.bom_product_id=ss.m_product_id and ad_org_id="+p_AD_Org_ID+")"
		+"	group by k.m_product_id,product,prdValue,datepromised,forcastqty,storeqty,cumforcastqty,availablestore,"
		+"	need1,bom_product_id,bom_value,bom_name,qtybom,bomneed,onpurchasebom,cumbomneedqty"
		+"	order by datepromised,k.m_product_id,bom_value,bom_name"
		+"	) as a"
		+"	left join m_product p on(a.bom_product_id=p.m_product_id)"
		+"	order by datepromised,a.m_product_id,bom_value,bom_name"
		+"	) as f "///where (currentbomqty-bomneed)<0 "
		+"  order by m_product_id,datepromised,bom_value,bom_name"
		+" ) as final order by datepromised,m_product_id,bom_value,bom_name";

	PreparedStatement pstmt = null;
	ResultSet rs = null;
	try
	{
		pstmt = DB.prepareStatement(sql,get_TrxName());
        rs = pstmt.executeQuery();
		while (rs.next ())
		{
			int m_product_id=rs.getInt("m_product_id");
			String prdValue=rs.getString("prdValue");
			String product=rs.getString("product");
			BigDecimal forcastqty=rs.getBigDecimal("forcastqty");
			BigDecimal storeqty=rs.getBigDecimal("storeqty");
			BigDecimal need=rs.getBigDecimal("need");
			int bom_product_id=rs.getInt("bom_product_id");
			String bom_value=rs.getString("bom_value");
			String bom_name=rs.getString("bom_name");
			BigDecimal qtybom=rs.getBigDecimal("qtybom");
			BigDecimal qtyonhand=rs.getBigDecimal("qtyonhand");
			BigDecimal bomneed=rs.getBigDecimal("bomneed");
			BigDecimal bomneedfinal=rs.getBigDecimal("bomneedfinal");
			BigDecimal onpurchase=rs.getBigDecimal("onpurchase");
			Timestamp datepromised=rs.getTimestamp("datepromised");
			Timestamp purdate=rs.getTimestamp("purdate"); 
			BigDecimal currentbomqty=rs.getBigDecimal("currentbomqty");
			
			X_T_RawMaterialPurchase rmps=new X_T_RawMaterialPurchase(getCtx(), 0, get_TrxName());
			rmps.setAD_Org_ID(p_AD_Org_ID);
			rmps.setM_Product_ID(m_product_id);
			rmps.setProductValue(prdValue);
			rmps.setProduct(product);
			rmps.setForecastQty(forcastqty);
			rmps.setStoreQty(storeqty);
			rmps.setProductNeedQty(need);
			rmps.setBOM_Product_ID(bom_product_id);
			rmps.setBomProductValue(bom_value);
			rmps.setBomName(bom_name);
			rmps.setQtyBOM(qtybom);
			rmps.setOnHandBomQty(qtyonhand);
			rmps.setBomNeed(bomneed);
			rmps.setBomNeedFinalQty(bomneedfinal);
			rmps.setOnPurchasedQty(onpurchase);
			rmps.setDatePromised(datepromised);
			rmps.setPurchaseScheduleDate(purdate);
			rmps.setDescription(currentbomqty.toString());
			rmps.setValue("Test");
			rmps.save();
			counter++;
		}
	}catch (Exception e) {
		// TODO: handle exception
		
		System.out.println(e.getCause());
	
	}
	finally
	{
		if(rs !=null) rs.close ();
		rs=null;
		if(pstmt !=null) pstmt.close ();
		pstmt = null;
	}
		return "Inserted:"+counter;
	}
}