package lt.smartiptv.player;
import java.io.*;
public class PlaylistTest {
 public static void main(String[] args) throws Exception {
  String sample="\ufeff#EXTM3U x-tvg-url=\"https://example.org/epg.xml\"\n#EXTINF:-1 tvg-id=\"lt1\" tvg-logo=\"logos/a.png\" group-title=\"Lietuva, HD\",Kanalas 1\nhttps://example.org/live/1.m3u8\n#EXTINF:-1 tvg-name=\"Test\",Kanalas 2\n#EXTGRP:Sportas\n/live/2.ts\n#EXTINF:-1,Netinkamas\nfile:///etc/passwd\n";
  Playlist.Result result=Playlist.parse(new StringReader(sample),"https://example.org/playlist.m3u");
  require(result.channels.size()==2); require(result.channels.get(0).name.equals("Kanalas 1")); require(result.channels.get(0).group.equals("Lietuva, HD"));require(result.channels.get(0).logo.equals("https://example.org/logos/a.png"));require(result.channels.get(1).group.equals("Sportas"));require(result.channels.get(1).url.equals("https://example.org/live/2.ts"));require(result.epg.equals("https://example.org/epg.xml"));
  require(Playlist.resolve("https://example.org/list.m3u", "").isEmpty());
  reject("#EXTM3U\n#EXT-X-TARGETDURATION:5\n#EXTINF:5,\nhttps://example.org/a.ts\n");reject("#EXTM3U\n#EXTINF:-1,X\nfile:///etc/passwd\n");
  System.out.println("PASS: M3U parsing, quoted commas, groups, relative URLs, logos, EPG metadata, invalid and HLS rejection.");
 }
 static void require(boolean b){if(!b)throw new AssertionError();}
 static void reject(String s)throws Exception{try{Playlist.parse(new StringReader(s),"https://example.org/list.m3u");throw new AssertionError("Invalid playlist accepted");}catch(IOException expected){}}
}
