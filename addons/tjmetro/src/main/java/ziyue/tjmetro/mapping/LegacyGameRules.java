package ziyue.tjmetro.mapping;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

/** Decodes historical rule names before the native registry codec. New-format values win. */
public final class LegacyGameRules {
    private static final Map<String,String> ALIASES=Map.of(
        "preventBlockFalling","tjmetro:prevent_block_falling",
        "playerDetectRange","tjmetro:player_detect_range",
        "smokeAlarmRange","tjmetro:smoke_alarm_range"
    );
    public static <T> T migrate(DynamicOps<T> ops,T input) {
        var map=ops.getMapValues(input).result();
        if(map.isEmpty())return input;
        var entries=map.get().toList();
        Map<String,T> existing=new LinkedHashMap<>();
        for(var entry:entries)ops.getStringValue(entry.getFirst()).result().ifPresent(key->existing.put(key,entry.getSecond()));
        var result=new ArrayList<Pair<T,T>>();
        for(var entry:entries) {
            String key=ops.getStringValue(entry.getFirst()).result().orElse(null);
            String alias=key==null?null:ALIASES.get(key.startsWith("minecraft:")?key.substring(10):key);
            if(alias==null){result.add(entry);continue;}
            if(existing.containsKey(alias))continue;
            T value=entry.getSecond();
            String text=ops.getStringValue(value).result().orElse(null);
            if(text!=null) {
                if(alias.endsWith("prevent_block_falling")) {
                    if(text.equalsIgnoreCase("true")||text.equalsIgnoreCase("false"))value=ops.createBoolean(Boolean.parseBoolean(text));
                } else {
                    try{value=ops.createInt(Integer.parseInt(text));}catch(NumberFormatException ignored){/* Let the native codec report invalid values. */}
                }
            }
            result.add(Pair.of(ops.createString(alias),value));
        }
        return ops.createMap(result.stream());
    }
    public static <A> Codec<A> wrap(Codec<A> original) {
        return new Codec<>() {
            @Override public <T> DataResult<Pair<A,T>> decode(DynamicOps<T> ops,T input){return original.decode(ops,migrate(ops,input));}
            @Override public <T> DataResult<T> encode(A value,DynamicOps<T> ops,T prefix){return original.encode(value,ops,prefix);}
        };
    }
    private LegacyGameRules(){}
}
