package com.commerce.util;
import org.springframework.stereotype.Component;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

@Component
class IntentUtil {

    private static final Set<String> GOODS_KEY = new HashSet<>(
            Arrays.asList("商品","价格","发货","物流","订单","退款","质量","售后","快递","库存")
    );


    public boolean isGoodsRelated(String question){
        for(String key : GOODS_KEY){
            if(question.contains(key)){
                return true;
            }
        }
        return false;
    }
}