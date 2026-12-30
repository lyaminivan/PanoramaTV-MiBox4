package com.gathin.tvhome;

import java.io.File;
import java.util.*;

/** One deck per slideshow. Relative paths are assets, absolute paths are cached Wikimedia pictures. */
final class PhotoDeck {
    final List<File> local=new ArrayList<>();
    final Map<File,Integer> ids=new HashMap<>();
    private final Deque<File> round=new ArrayDeque<>();
    private final Set<File> known=new HashSet<>();
    private final Random random=new Random();
    private String last;

    PhotoDeck(int scene){
        for(int id:Saver.album(scene)){
            File file=new File(Saver.file(id/10,id%10));
            ids.put(file,id);
            local.add(file);
        }
    }

    File next(int order,int fixed,List<File> cache){
        if(order==2)return local.get(fixed);
        round.removeIf(f->f.isAbsolute()&&!cache.contains(f));
        if(round.isEmpty()){
            List<File> all=new ArrayList<>(local);
            all.addAll(cache);
            known.clear();
            known.addAll(cache);
            List<File> sequence=order==0?Media.shuffled(all,last,random):all;
            // Lead with a network picture when available, otherwise the built-in cover.
            if(last==null){
                File first=cache.isEmpty()?local.get(0):cache.get(order==0?random.nextInt(cache.size()):cache.size()-1);
                Collections.swap(sequence,0,sequence.indexOf(first));
            }
            round.addAll(sequence);
        }else{
            // Include newly downloaded pictures before the next complete round.
            for(File item:cache)if(known.add(item)){
                if(order==0)round.addFirst(item);else round.addLast(item);
            }
        }
        File result=round.removeFirst();
        last=result.getName();
        return result;
    }
}
