package org.sysnova.process;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Vector;
import java.util.logging.Level;

import org.sysnova.model.MICComplianceIssues;
import org.sysnova.model.MICFireExtinguisher;
import org.sysnova.model.MICFireExtinguisherItems;
import org.sysnova.model.MICFireFighting;
import org.sysnova.model.MICFirstAid;
import org.sysnova.model.MICGeneral;
import org.sysnova.model.MICLicense;
import org.sysnova.model.MICManpower;
import org.sysnova.model.MICRegulatoryRegisters;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.compiere.util.Env;

public class IntegratedCompliancePeriod extends SvrProcess{
	
	private int	p_C_PERIOD_ID = 0;
	ArrayList runIDs=new ArrayList();
	ArrayList manpowerID=new ArrayList();
	ArrayList licenseID=new ArrayList();
	ArrayList fireextinguisherID=new ArrayList();
	ArrayList fireextinguisheritemsID=new ArrayList();
	ArrayList firefightingID=new ArrayList();
	ArrayList firstaidID=new ArrayList();
	ArrayList iccomplianceID=new ArrayList();
	ArrayList icregisterID=new ArrayList();

	@Override
	protected void prepare() {
		ProcessInfoParameter[] para = getParameter();
		for (int i = 0; i < para.length; i++){
			String name = para[i].getParameterName();
			if (para[i].getParameter() == null);
			else if (name.equals("C_Period_ID"))
				p_C_PERIOD_ID = para[i].getParameterAsInt();
			else
				log.log(Level.SEVERE, "Unknown Parameter: " + name);
		}
	}  //	prepare

	@Override
	protected String doIt() throws Exception {
		int T_Icgeneral_ID = 0, periodno = 0, C_Period_ID = 0, C_Year_ID = 0, T_ICManpower_ID = 0, T_ICLicense_ID = 0;
		int T_ICFire_Extinguisher_ID = 0, T_FireExtiguisher_Items_ID = 0, t_icfire_fighting_id= 0, t_ICFirst_aid_ID = 0;
		int T_ICCompliance_Issues_ID = 0, t_icregulatory_registers_id = 0;
		PreparedStatement pstmt = null, pstmttwo = null;
		ResultSet rs = null, rstwo = null;
		boolean iscommit = true, iscommitman = true, iscommitlic = true, iscommitfir = true, iscommitfiritems = true;
		boolean iscommitfirefig = true, iscommitaid = true, iscommitcom = true, iscommitreg = true;
		
		//validation 1 :- Same Period can't be given twice
		String sql ="select ti.t_icgeneral_id ,* from t_icgeneral ti where c_period_id in ("+p_C_PERIOD_ID+")";
		
		try{
			pstmt = DB.prepareStatement (sql.toString(), null);			
			rs = pstmt.executeQuery ();
			
			while (rs.next ()){
				T_Icgeneral_ID = rs.getInt(1);
			}
		}
		catch (Exception e){
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally{
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		
		if(T_Icgeneral_ID > 0) {
			System.out.print(String.valueOf(T_Icgeneral_ID));
			throw new IllegalArgumentException("This Period is already added...");
		}
		//validation 1 :- Same Period can't be given twice
		
		//validation 2 :- Previous Period should be enter first
        String query1 = "SELECT periodno,C_Year_ID, C_Period_ID, * FROM C_Period p  where C_Period_ID = '" + p_C_PERIOD_ID+ "'";
        
        try{
			pstmttwo = DB.prepareStatement (query1.toString(), null);			
			rstwo = pstmttwo.executeQuery ();
			
			while (rstwo.next ()){
				periodno = rstwo.getInt(1);
				C_Year_ID = rstwo.getInt(2);
			}
		}
		catch (Exception e){
			log.log(Level.SEVERE, query1.toString(), e);
		}
		finally{
			DB.close(rstwo, pstmttwo);
			rstwo = null;
			pstmttwo = null;
		}
        
        String query2 = "SELECT C_Period_ID, periodno, * FROM C_Period p  where periodno = '" + (periodno -1)+ "' and C_Year_ID = '" + C_Year_ID + "'";
        
        try{
			pstmttwo = DB.prepareStatement (query2.toString(), null);			
			rstwo = pstmttwo.executeQuery ();
			
			while (rstwo.next ()){
				C_Period_ID = rstwo.getInt(1);
			}
		}
		catch (Exception e){
			log.log(Level.SEVERE, query2.toString(), e);
		}
		finally{
			DB.close(rstwo, pstmttwo);
			rstwo = null;
			pstmttwo = null;
		}
		
        System.out.print("C_Period_ID ================="+ C_Period_ID);
        
        getICGenerelID(C_Period_ID);
		//validation 2 :- Previous Period should be enter first
        
        System.out.print("vectorline ================="+ runIDs.size());

        try{
        	for (int i = 0; i < runIDs.size(); i++){
        		
				Vector icgenerelline=(Vector)runIDs.get(i);
				T_Icgeneral_ID = ((Integer)icgenerelline.get(0));
			
				if(T_Icgeneral_ID > 0)
				{
					 MICGeneral prevIC = new MICGeneral(Env.getCtx(), T_Icgeneral_ID, get_TrxName());
					 
					 MICGeneral newIC = new MICGeneral(Env.getCtx(), 0, get_TrxName());
					 
					 newIC.setAD_Org_ID(prevIC.getAD_Org_ID());
					 newIC.setHR_Employee_ID(prevIC.getHR_Employee_ID());
					 newIC.setHR_Job_ID(prevIC.getHR_Job_ID());
					 newIC.setIsActive(prevIC.isActive());
					 newIC.setMobileNumber(prevIC.getMobileNumber());
					 newIC.setNoofChemStore(prevIC.getNoofChemStore());
					 newIC.setNOofGenStore(prevIC.getNOofGenStore());
					 newIC.setNOofOfficeRoom(prevIC.getNOofOfficeRoom());
					 newIC.setNoofProductionRoom(prevIC.getNoofProductionRoom());
					 newIC.setOpenSpace(prevIC.getOpenSpace());
					 newIC.setregister_date(prevIC.getregister_date());
					 newIC.setSupervisor_ID(prevIC.getSupervisor_ID());
					 newIC.setValue(prevIC.getValue());
					 newIC.setC_Period_ID(p_C_PERIOD_ID);
					 newIC.setC_DocType_ID(prevIC.getC_DocType_ID());
					 newIC.setCreatedBy(prevIC.getCreatedBy());	
					 newIC.setDescription("Copy");			 
					 prevIC.setProcessed(true);				
					 
					 prevIC.save();
					 
					 if(!newIC.save()) {
						 iscommit= false;
							throw new IllegalArgumentException("IC general is not saved");

					 }else {
						 System.out.println("IC General is Saved");
						 
						 getICManpower(prevIC.get_ID());
						 
						 try {
							 for (int j = 0; j < manpowerID.size(); j++){
								 
								 Vector manpowerline=(Vector)manpowerID.get(j);
								 T_ICManpower_ID = ((Integer)manpowerline.get(0));
								
								 if(T_ICManpower_ID > 0){
									 
									 MICManpower prevman = new MICManpower(Env.getCtx(), T_ICManpower_ID, get_TrxName());
										 
									 MICManpower newman = new MICManpower(Env.getCtx(), 0, get_TrxName());
									
									 newman.setAD_Org_ID(prevman.getAD_Org_ID());
									 newman.setIsActive(prevman.isActive());
									 newman.setmen(prevman.getmen());
									 newman.setselect_type(prevman.getselect_type());
									 newman.setT_ICGeneral_ID(newIC.getT_ICGeneral_ID());
									 newman.settotalmenwomen(prevman.gettotalmenwomen());
									 newman.setwomen(prevman.getwomen());
										 
									 if(!newman.save()) {
										 
										 iscommitman= false;
										 throw new IllegalArgumentException("IC Manpower not saved");
									 }else {
										 System.out.print("IC Manpower Saved\n");
									 }
								}									
							}
						}catch(Exception ex){
								
								System.out.println(ex.getMessage());
						}finally{
							
							if(manpowerID.size()>0){
								manpowerID.clear();
							}
					    }
						 
					    getICLicense(prevIC.get_ID());
					    
					    try {
							 for (int k = 0; k < licenseID.size(); k++){
								 
								 Vector licenseline=(Vector)licenseID.get(k);
								 T_ICLicense_ID = ((Integer)licenseline.get(0));
								
								 if(T_ICLicense_ID > 0){
									 
									 MICLicense prevlic = new MICLicense(Env.getCtx(), T_ICLicense_ID, get_TrxName());
										 
									 MICLicense newlic = new MICLicense(Env.getCtx(), 0, get_TrxName());
									
									  
									 newlic.setAD_Org_ID(prevlic.getAD_Org_ID());
									 newlic.setIsActive(prevlic.isActive());
									 newlic.setlicense_name(prevlic.getlicense_name());
									 newlic.setlicense_number(prevlic.getlicense_number());
									 newlic.setlicense_renewaldate(prevlic.getlicense_renewaldate());
									 newlic.setlicense_yesno(prevlic.getlicense_yesno());
									 newlic.setOrgType(prevlic.getOrgType());
									 newlic.setT_ICGeneral_ID(newIC.getT_ICGeneral_ID());
									 
									 if(!newlic.save()) {
										 
										 iscommitlic= false;
										 throw new IllegalArgumentException("IC License not saved");
									 }else {
										 System.out.print("IC License Saved\n");
									 }
								}									
							}
						}catch(Exception ex){
								
								System.out.println(ex.getMessage());
						}finally{
							
							if(licenseID.size()>0){
								licenseID.clear();
							}
					    }
					    
					    getICFireExtinguisher(prevIC.get_ID());
					    
					    try {
					        for (int l = 0; l < fireextinguisherID.size(); l++){
								 
								Vector extinguisger=(Vector)fireextinguisherID.get(l);
								T_ICFire_Extinguisher_ID = ((Integer)extinguisger.get(0));
								
								if(T_ICFire_Extinguisher_ID > 0){
									 
									MICFireExtinguisher prevfir = new MICFireExtinguisher(Env.getCtx(), T_ICFire_Extinguisher_ID, get_TrxName());
										 
									MICFireExtinguisher newfir = new MICFireExtinguisher(Env.getCtx(), 0, get_TrxName());		
									  
								    newfir.setAD_Org_ID(prevfir.getAD_Org_ID());
								    newfir.setIsActive(prevfir.isActive());
								    newfir.setlocation(prevfir.getlocation());
								    newfir.setloc_type(prevfir.getloc_type());
								    newfir.setT_ICGeneral_ID(newIC.getT_ICGeneral_ID());
								    
								    if(!newfir.save()) {
										 
								    	iscommitfir= false;
									    throw new IllegalArgumentException("IC Fire Extinguisher not saved");
									}else {
										System.out.print("IC Fire Extinguisher Saved\n");
										
										getICFireExtinguisherItems(prevfir.get_ID());
										
										try {
									        for (int m = 0; m < fireextinguisheritemsID.size(); m++){
												 
												Vector extinguisgeritems=(Vector)fireextinguisheritemsID.get(m);
												T_FireExtiguisher_Items_ID = ((Integer)extinguisgeritems.get(0));
												
												if(T_FireExtiguisher_Items_ID > 0){
													 
													MICFireExtinguisherItems prevfiritems = new MICFireExtinguisherItems(Env.getCtx(), T_FireExtiguisher_Items_ID, get_TrxName());
														 
													MICFireExtinguisherItems newfiritems = new MICFireExtinguisherItems(Env.getCtx(), 0, get_TrxName());		
													
													newfiritems.setAD_Org_ID(prevfiritems.getAD_Org_ID());
													newfiritems.setexpired_date(prevfiritems.getexpired_date());
													newfiritems.setext_number(prevfiritems.getext_number());
													newfiritems.setIsActive(prevfiritems.isActive());
													newfiritems.setT_ICFire_Extinguisher_ID(newfir.getT_ICFire_Extinguisher_ID());
												    
												    if(!newfiritems.save()) {
														 
												    	iscommitfiritems= false;
													    throw new IllegalArgumentException("IC Fire Extinguisher not saved");
													}else {
														System.out.print("IC Fire Extinguisher Saved\n");
													}
												}									
											}
										}catch(Exception ex){
												
												System.out.println(ex.getMessage());
										}finally{
											
											if(fireextinguisherID.size()>0){
												fireextinguisherID.clear();
											}
									    }
									}
								}									
							}
						}catch(Exception ex){
								
								System.out.println(ex.getMessage());
						}finally{
							
							if(fireextinguisherID.size()>0){
								fireextinguisherID.clear();
							}
					    }
					    
					    getICFireFighting(prevIC.get_ID());
					    
					    try {
							 for (int n = 0; n < firefightingID.size(); n++){
								 
								 Vector firefightingline=(Vector)firefightingID.get(n);
								 t_icfire_fighting_id = ((Integer)firefightingline.get(0));
								
								 if(t_icfire_fighting_id > 0){
									 
									 MICFireFighting prevfig = new MICFireFighting(Env.getCtx(), t_icfire_fighting_id, get_TrxName());
										 
									 MICFireFighting newfig = new MICFireFighting(Env.getCtx(), 0, get_TrxName());
									
									 newfig.setAD_Org_ID(prevfig.getAD_Org_ID());
									 newfig.setIsActive(prevfig.isActive());
									 newfig.setfirefighting_items(prevfig.getfirefighting_items());
									 newfig.setremarks(prevfig.getremarks());
									 newfig.setyes_no(prevfig.getyes_no());
									 newfig.setT_ICGeneral_ID(newIC.getT_ICGeneral_ID());
									 
									 if(!newfig.save()) {
										 
										 iscommitfirefig= false;
										 throw new IllegalArgumentException("IC Fire Fighting not saved");
									 }else {
										 System.out.print("IC Fire Fighting Saved\n");
									 }
								}									
							}
						}catch(Exception ex){
								
								System.out.println(ex.getMessage());
						}finally{
							
							if(firefightingID.size()>0){
								firefightingID.clear();
							}
					    }
					    
					    getICFirstAid(prevIC.get_ID());
					    
					    try {
							 for (int o = 0; o < firstaidID.size(); o++){
								 
								 Vector firstaid=(Vector)firstaidID.get(o);
								 t_ICFirst_aid_ID = ((Integer)firstaid.get(0));
								
								 if(t_ICFirst_aid_ID > 0){
									 
									 MICFirstAid prevaid = new MICFirstAid(Env.getCtx(), t_ICFirst_aid_ID, get_TrxName());
										 
									 MICFirstAid newaid = new MICFirstAid(Env.getCtx(), 0, get_TrxName());
									
									 newaid.setAD_Org_ID(prevaid.getAD_Org_ID());
									 newaid.setIsActive(prevaid.isActive());
									 newaid.setexpired_date(prevaid.getexpired_date());
									 newaid.setfirstaid_item(prevaid.getfirstaid_item());
									 newaid.setremarks(prevaid.getremarks());
									 newaid.setyes_no(prevaid.getyes_no());
									 newaid.setT_ICGeneral_ID(newIC.getT_ICGeneral_ID());
									 
									 if(!newaid.save()) {
										 
										 iscommitaid= false;
										 throw new IllegalArgumentException("IC First Aid not saved");
									 }else {
										 System.out.print("IC First Aid Saved\n");
									 }
								}									
							}
						}catch(Exception ex){
								
								System.out.println(ex.getMessage());
						}finally{
							
							if(firstaidID.size()>0){
								firstaidID.clear();
							}
					    }
					    
					    getICComplianceIssues(prevIC.get_ID());
					    
					    try {
							 for (int p = 0; p < iccomplianceID.size(); p++){
								 
								 Vector iccompliance=(Vector)iccomplianceID.get(p);
								 T_ICCompliance_Issues_ID = ((Integer)iccompliance.get(0));
								
								 if(T_ICCompliance_Issues_ID > 0){
									 
									 MICComplianceIssues prevcom = new MICComplianceIssues(Env.getCtx(), T_ICCompliance_Issues_ID, get_TrxName());
										 
									 MICComplianceIssues newcom = new MICComplianceIssues(Env.getCtx(), 0, get_TrxName());

									 newcom.setAD_Org_ID(prevcom.getAD_Org_ID());
									 newcom.setIsActive(prevcom.isActive());
									 newcom.setremarks(prevcom.getremarks());
									 newcom.setrequirement(prevcom.getrequirement());
									 newcom.setyes_no(prevcom.getyes_no());
									 newcom.setT_ICGeneral_ID(newIC.getT_ICGeneral_ID());
									 
									 if(!newcom.save()) {
										 
										 iscommitcom= false;
										 throw new IllegalArgumentException("IC Compliance Issue is not Saved");
									 }else {
										 System.out.print("IC Compliance Issue is Saved\n");
									 }
								}									
							}
						}catch(Exception ex){
								
								System.out.println(ex.getMessage());
						}finally{
							
							if(firstaidID.size()>0){
								firstaidID.clear();
							}
					    }
					    
					    getICRegulatoryRegisters(prevIC.get_ID());
					    
					    try {
							 for (int p = 0; p < icregisterID.size(); p++){
								 
								 Vector icregister=(Vector)icregisterID.get(p);
								 t_icregulatory_registers_id = ((Integer)icregister.get(0));
								
								 if(t_icregulatory_registers_id > 0){
									 
									 MICRegulatoryRegisters prevreg = new MICRegulatoryRegisters(Env.getCtx(), t_icregulatory_registers_id, get_TrxName());
										 
									 MICRegulatoryRegisters newreg = new MICRegulatoryRegisters(Env.getCtx(), 0, get_TrxName());
				
									 newreg.setAD_Org_ID(prevreg.getAD_Org_ID());
									 newreg.setIsActive(prevreg.isActive());
									 newreg.setremarks(prevreg.getremarks());
									 newreg.setregisters_keeping(prevreg.getregisters_keeping());
									 newreg.setregisters_name(prevreg.getregisters_name());
									 newreg.setT_ICGeneral_ID(newIC.getT_ICGeneral_ID());
									 
									 if(!newreg.save()) {
										 
										 iscommitreg= false;
										 throw new IllegalArgumentException("IC Regulatory Registers is not Saved");
									 }else {
										 System.out.print("IC Regulatory Registers is Saved\n");
									 }
								}									
							}
						}catch(Exception ex){
								
								System.out.println(ex.getMessage());
						}finally{
							
							if(icregisterID.size()>0){
								icregisterID.clear();
							}
					    }
					}
				}
			}
		}catch(Exception ex){
			
			System.out.println(ex.getMessage());
		}finally{
			
			if(runIDs.size()>0){
				runIDs.clear();
			}
		}                
        
		return "";
	}
	
	private void getICRegulatoryRegisters(int t_icgeneral_id) {
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		int regulatory_registers_id = 0;
		
		String query ="select t_icregulatory_registers_id , isactive , registers_keeping , registers_name , remarks\n"
				    + "from T_ICRegulatory_Registers ti where ti.t_icgeneral_id  =  "+t_icgeneral_id+"";
		
		try{
			pstmt = DB.prepareStatement (query.toString(), null);			
			rs = pstmt.executeQuery ();
			
			while (rs.next ()){
				regulatory_registers_id = rs.getInt(1);
				
				Vector<Object> line = new Vector<Object>();
				line.add(rs.getInt(1));
				line.add(rs.getString(2));
				line.add(rs.getString(3));
				line.add(rs.getString(4));
				line.add(rs.getString(5));
				
				icregisterID.add(line);
			}
			if(rs != null)
				rs.close();
			if(pstmt != null)
				pstmt.close();
		}
		catch (Exception e){
			log.log(Level.SEVERE, query.toString(), e);
		}
		finally{
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
	}
	
	private void getICComplianceIssues(int t_icgeneral_id) {
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		int ic_compliance_id = 0;
		
		String query ="select t_iccompliance_issues_id , isactive , remarks , requirement , yes_no\n"
				    + "from T_ICCompliance_Issues ti where ti.t_icgeneral_id  =  "+t_icgeneral_id+"";
		
		try{
			pstmt = DB.prepareStatement (query.toString(), null);			
			rs = pstmt.executeQuery ();
			
			while (rs.next ()){
				ic_compliance_id = rs.getInt(1);
				
				Vector<Object> line = new Vector<Object>();
				line.add(rs.getInt(1));
				line.add(rs.getString(2));
				line.add(rs.getString(3));
				line.add(rs.getString(4));
				line.add(rs.getString(5));
				
				iccomplianceID.add(line);
			}
			if(rs != null)
				rs.close();
			if(pstmt != null)
				pstmt.close();
		}
		catch (Exception e){
			log.log(Level.SEVERE, query.toString(), e);
		}
		finally{
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
	}
	
	private void getICFirstAid(int t_icgeneral_id) {
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		int first_aid_id = 0;
		
		String query ="select t_icfirst_aid_id , expired_date , firstaid_item , isactive , remarks , yes_no   \n"
				    + "from t_icfirst_aid ti where ti.t_icgeneral_id  =  "+t_icgeneral_id+"";
		
		try{
			pstmt = DB.prepareStatement (query.toString(), null);			
			rs = pstmt.executeQuery ();
			
			while (rs.next ()){
				first_aid_id = rs.getInt(1);
				
				Vector<Object> line = new Vector<Object>();
				line.add(rs.getInt(1));
				line.add(rs.getTimestamp(2));
				line.add(rs.getString(3));
				line.add(rs.getString(4));
				line.add(rs.getString(5));
				line.add(rs.getString(6));
				
				firstaidID.add(line);
			}
			if(rs != null)
				rs.close();
			if(pstmt != null)
				pstmt.close();
		}
		catch (Exception e){
			log.log(Level.SEVERE, query.toString(), e);
		}
		finally{
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
	}
	
	private void getICFireFighting(int t_icgeneral_id) {
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		int fire_fighting_id = 0;
		
		String query ="select t_icfire_fighting_id ,firefighting_items , isactive , remarks , yes_no  \n"
				    + "from t_icfire_fighting ti  where ti.t_icgeneral_id  =  "+t_icgeneral_id+"";
		
		try{
			pstmt = DB.prepareStatement (query.toString(), null);			
			rs = pstmt.executeQuery ();
			
			while (rs.next ()){
				fire_fighting_id = rs.getInt(1);
				
				Vector<Object> line = new Vector<Object>();
				line.add(rs.getInt(1));
				line.add(rs.getString(2));
				line.add(rs.getString(3));
				line.add(rs.getString(4));
				line.add(rs.getString(5));
				
				firefightingID.add(line);
			}
			if(rs != null)
				rs.close();
			if(pstmt != null)
				pstmt.close();
		}
		catch (Exception e){
			log.log(Level.SEVERE, query.toString(), e);
		}
		finally{
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
	}
	
	private void getICFireExtinguisherItems(int t_icfireext_id) {
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		int fire_extinguisher_id = 0;
		
		String query ="select t_fire_extinguisher_items_id , expired_date , ext_number , isactive  \n"
				    + "from t_fire_extinguisher_items ti  where ti.t_icfire_extinguisher_id  =  "+t_icfireext_id+"";
		
		try{
			pstmt = DB.prepareStatement (query.toString(), null);			
			rs = pstmt.executeQuery ();
			
			while (rs.next ()){
				fire_extinguisher_id = rs.getInt(1);
				
				Vector<Object> line = new Vector<Object>();
				line.add(rs.getInt(1));
				line.add(rs.getTimestamp(2));
				line.add(rs.getString(3));
				line.add(rs.getString(4));
				
				fireextinguisheritemsID.add(line);
			}
			if(rs != null)
				rs.close();
			if(pstmt != null)
				pstmt.close();
		}
		catch (Exception e){
			log.log(Level.SEVERE, query.toString(), e);
		}
		finally{
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
	}
	
	private void getICFireExtinguisher(int t_icgeneral_id) {
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		int fire_extinguisher_id = 0;
		
		String query ="select t_icfire_extinguisher_id ,ad_org_id , isactive , location, loc_type \n"
				    + "from t_icfire_extinguisher ti  where ti.t_icgeneral_id  =  "+t_icgeneral_id+"";
		
		try{
			pstmt = DB.prepareStatement (query.toString(), null);			
			rs = pstmt.executeQuery ();
			
			while (rs.next ()){
				fire_extinguisher_id = rs.getInt(1);
				
				Vector<Object> line = new Vector<Object>();
				line.add(rs.getInt(1));
				line.add(rs.getInt(2));
				line.add(rs.getString(3));
				line.add(rs.getString(4));
				line.add(rs.getString(5));
				
				fireextinguisherID.add(line);
			}
			if(rs != null)
				rs.close();
			if(pstmt != null)
				pstmt.close();
		}
		catch (Exception e){
			log.log(Level.SEVERE, query.toString(), e);
		}
		finally{
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
	}
	
	private void getICLicense(int t_icgeneral_id) {
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		int license_id = 0;
		
		String query ="select t_iclicense_id , ad_org_id , isactive , license_name , license_number , license_renewaldate , license_yesno , orgtype\n"
				    + "from t_iclicense ti  where ti.t_icgeneral_id  =  "+t_icgeneral_id+"";
		
		try{
			pstmt = DB.prepareStatement (query.toString(), null);			
			rs = pstmt.executeQuery ();
			
			while (rs.next ()){
				license_id = rs.getInt(1);
				
				Vector<Object> line = new Vector<Object>();
				line.add(rs.getInt(1));
				line.add(rs.getInt(2));
				line.add(rs.getString(3));
				line.add(rs.getString(4));
				line.add(rs.getString(5));
				line.add(rs.getTimestamp(6));
				line.add(rs.getString(7));
				line.add(rs.getString(8));
				
				licenseID.add(line);
			}
			if(rs != null)
				rs.close();
			if(pstmt != null)
				pstmt.close();
		}
		catch (Exception e){
			log.log(Level.SEVERE, query.toString(), e);
		}
		finally{
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
	}
	
	private void getICManpower(int t_icgeneral_id) {
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		int manpower_id = 0;
		
		String query ="select t_icmanpower_id , isactive , men , select_type , ad_org_id ,totalmenwomen , value , women  \n"
				    + "from t_icmanpower ti  where ti.t_icgeneral_id  =  "+t_icgeneral_id+"";
		
		try{
			pstmt = DB.prepareStatement (query.toString(), null);			
			rs = pstmt.executeQuery ();
			
			while (rs.next ()){
				manpower_id = rs.getInt(1);
				
				Vector<Object> line = new Vector<Object>();
				line.add(rs.getInt(1));
				line.add(rs.getString(2));
				line.add(rs.getInt(3));
				line.add(rs.getString(4));
				line.add(rs.getInt(5));
				line.add(rs.getInt(6));
				line.add(rs.getString(7));
				line.add(rs.getInt(8));
				
				manpowerID.add(line);
			}
			if(rs != null)
				rs.close();
			if(pstmt != null)
				pstmt.close();
		}catch (Exception e){
			log.log(Level.SEVERE, query.toString(), e);
		}finally{
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
	}
	
	private void getICGenerelID(int C_Period_ID) {
		
		int icgeneral_id = 0;
		PreparedStatement pstmtthree = null;
		ResultSet rsthree = null;
		
		String query ="select ti.t_icgeneral_id ,ti.ad_org_id ,createdby ,hr_employee_id , hr_job_id , isactive "
        		+ ", mobilenumber , noofchemstore , noofgenstore , noofofficeroom , noofproductionroom ,openspace , "
        		+ "register_date , supervisor_id , updatedby , value, c_period_id  from t_icgeneral ti where c_period_id in ("+C_Period_ID+")";
        
        try{
			pstmtthree = DB.prepareStatement (query.toString(), null);			
			rsthree = pstmtthree.executeQuery ();
			
			while (rsthree.next ()){
				icgeneral_id = rsthree.getInt(1);
				
				Vector<Object> line = new Vector<Object>();
				line.add(rsthree.getInt(1));
				line.add(rsthree.getInt(2));
				line.add(rsthree.getInt(3));
				line.add(rsthree.getInt(4));
				line.add(rsthree.getInt(5));
				line.add(rsthree.getString(6));
				line.add(rsthree.getString(7));
				line.add(rsthree.getInt(8));
				line.add(rsthree.getInt(9));
				line.add(rsthree.getInt(10));
				line.add(rsthree.getInt(11));
				line.add(rsthree.getString(12));
				line.add(rsthree.getTimestamp(13));
				line.add(rsthree.getInt(14));
				line.add(rsthree.getInt(15));
				line.add(rsthree.getString(16));
				
				runIDs.add(line);
			}
			if(rsthree != null)
				rsthree.close();
			if(pstmtthree != null)
				pstmtthree.close();
		}
		catch (Exception e){
			log.log(Level.SEVERE, query.toString(), e);
		}
		finally{
			DB.close(rsthree, pstmtthree);
			rsthree = null;
			pstmtthree = null;
		}
        
        if(icgeneral_id > 0) {
        	System.out.print("Got T_ICGeneral_ID ");
        	
        }else {
        	throw new IllegalArgumentException("Previous Period is not added...");
        }
	}
}
