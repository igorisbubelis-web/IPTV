package lt.smartiptv.player;

import java.io.*;
import java.net.URI;
import java.util.*;
import java.util.regex.*;

final class Playlist {
    static final class Channel {
        final String name, url, logo, group, tvgId;
        Channel(String n,String u,String l,String g,String id){name=n;url=u;logo=l;group=g;tvgId=id;}
        String key(){return tvgId.isEmpty()?name+"|"+group:tvgId+"|"+name+"|"+group;}
    }
    static final class Result {
        final List<Channel> channels; final String epg;
        Result(List<Channel> c,String e){channels=c;epg=e;}
    }
    private static final Pattern ATTR=Pattern.compile("([\\w-]+)\\s*=\\s*(?:\"([^\"]*)\"|'([^']*)'|([^\\s,]+))");
    static Map<String,String> attrs(String s){Map<String,String> m=new HashMap<>();Matcher a=ATTR.matcher(s);while(a.find())m.put(a.group(1).toLowerCase(Locale.ROOT),a.group(2)!=null?a.group(2):a.group(3)!=null?a.group(3):a.group(4));return m;}
    static int comma(String s){char quote=0;for(int i=0;i<s.length();i++){char c=s.charAt(i);if(quote!=0){if(c==quote)quote=0;}else if(c=='\"'||c=='\'')quote=c;else if(c==',')return i;}return -1;}
    static String resolve(String base,String url){try{if(url==null||url.trim().isEmpty())return "";URI u=URI.create(url.trim());if(!u.isAbsolute()&&base!=null&&!base.isEmpty())u=URI.create(base).resolve(u);String scheme=u.getScheme();return "http".equalsIgnoreCase(scheme)||"https".equalsIgnoreCase(scheme)?u.toString():"";}catch(Exception e){return "";}}
    static Result parse(Reader reader,String base) throws IOException {
        BufferedReader br=new BufferedReader(reader);List<Channel> out=new ArrayList<>();String epg="",name="",group="",logo="",id="",line;boolean pending=false, hls=false;
        while((line=br.readLine())!=null){line=line.trim();if(line.startsWith("\ufeff"))line=line.substring(1);if(line.isEmpty())continue;
            if(line.startsWith("#EXTM3U")){Map<String,String> a=attrs(line);epg=resolve(base,a.getOrDefault("x-tvg-url",a.getOrDefault("url-tvg","" )).split(",")[0]);if(epg.equals(base))epg="";}
            else if(line.startsWith("#EXT-X-"))hls=true;
            else if(line.startsWith("#EXTINF:")){int c=comma(line);Map<String,String> a=attrs(c<0?line:line.substring(0,c));name=c<0?a.getOrDefault("tvg-name",""):line.substring(c+1).trim();group=a.getOrDefault("group-title","");String rawLogo=a.getOrDefault("tvg-logo","");logo=rawLogo.isEmpty()?"":resolve(base,rawLogo);id=a.getOrDefault("tvg-id","");pending=true;}
            else if(line.startsWith("#EXTGRP:")&&pending)group=line.substring(8).trim();
            else if(!line.startsWith("#")&&pending){String u=resolve(base,line);if(!u.isEmpty())out.add(new Channel(name.isEmpty()?"Kanalas "+(out.size()+1):name,u,logo,group.isEmpty()?"Kiti":group,id));pending=false;if(out.size()>50000)throw new IOException("Per daug kanalų");}
        }
        if(hls)throw new IOException("Reikia kanalų grojaraščio, ne atskiro HLS srauto");
        if(out.isEmpty())throw new IOException("Nerasta tinkamų kanalų");return new Result(out,epg);
    }
}
