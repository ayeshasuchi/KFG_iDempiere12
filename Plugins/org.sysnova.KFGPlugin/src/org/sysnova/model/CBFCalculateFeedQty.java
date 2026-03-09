package org.compiere.model;

import java.math.BigDecimal;

import org.compiere.util.CLogger;
import org.compiere.util.Env;

/*
 	@Ayesha-101 
	1. 0-14 533g  ; Broiler Stater Gold ; 1040
	2. 15-28 1529g ; Broiler Grower Gold Pellet ; 1055
	3. 29-... ; Broiler Finisher Gold (will start from 153g ); 1060  
		for finisher subtract 29 from rearing day , for each day add 5g with default standard finisher feed 
		int iter_time = day-29;
	change to Bag 
	------------------------------------------------------------------	
	new change @10sep2025@
	1 -12 : 405g  ; Broiler Stater Gold ; 1040
	13-21 : 749g  ; Broiler Grower Gold Crumble ; 1050
	22-27 : 761g  ; Broiler Grower Gold Pellet ; 1055
	28-35 : 1326g ; Broiler Finisher Gold (will start from 147g ); 1060  
		for finisher subtract 28 from rearing day , for each day add 5g with default standard finisher feed 
		int iter_time = day-28;
*/

public class CBFCalculateFeedQty {

	/** Logger */
	protected transient CLogger log = CLogger.getCLogger(CBFCalculateFeedQty.class);
	String m_processMsg = "";
	
	public BigDecimal getFeedQty(String trxName, BigDecimal birdQty, String feedtype, int day) {
		
		BigDecimal starter_feed_standard_in_gram = new BigDecimal(405); //0-12 405g
		BigDecimal grower_Crumble_feed_standard_in_gram = new BigDecimal(749); //13-21 749g
		BigDecimal grower_Pellet_feed_standard_in_gram = new BigDecimal(761); //22-27 761g
		BigDecimal finisher_feed_standard_in_gram = new BigDecimal(147); //28-... 147g
		BigDecimal finisher_feed_standard_in_days = new BigDecimal(5);  
		BigDecimal feed_in_bag = new BigDecimal(50);	
		BigDecimal feedQty = Env.ZERO;
		int iter_time = day-28;
		
		if(feedtype.equals("Starter")) {						
			feedQty = birdQty.multiply(starter_feed_standard_in_gram);				
		}else if(feedtype.equals("Grower")) {						
			feedQty = (birdQty.multiply(grower_Crumble_feed_standard_in_gram))
						.add((birdQty.multiply(grower_Pellet_feed_standard_in_gram)));				
		}else if(feedtype.equals("Finisher")) {	
			//get days			
			if(day >= 28) {
				BigDecimal fQty_in_gram = finisher_feed_standard_in_gram ;
				for (int i=0; i<iter_time; i++) {
					finisher_feed_standard_in_gram = finisher_feed_standard_in_gram.add(finisher_feed_standard_in_days);
					fQty_in_gram = fQty_in_gram.add(finisher_feed_standard_in_gram);
				}				
				feedQty = birdQty.multiply(fQty_in_gram);	
			}						
		}
		//
		else if(feedtype.equals("GrowerCrumble")) {	
			feedQty = birdQty.multiply(grower_Crumble_feed_standard_in_gram);							
		}else if(feedtype.equals("GrowerPellet")) {	
			feedQty = birdQty.multiply(grower_Pellet_feed_standard_in_gram);							
		}
		
		//
		feedQty = feedQty.divide(new BigDecimal(1000), 10, BigDecimal.ROUND_HALF_UP); //KG
		feedQty = (feedQty.divide(feed_in_bag, 10, BigDecimal.ROUND_HALF_UP))
				.setScale(0, BigDecimal.ROUND_HALF_UP);	//50 kg per Bag
		feedQty = feedQty.multiply(feed_in_bag).setScale(0, BigDecimal.ROUND_HALF_UP);
		
		////////////////////////////
		if(feedQty  == null)
			feedQty = Env.ZERO;
		return feedQty;
	}
	
}
