package com.zfdang.zsmth_android.newsmth;

import com.zfdang.zsmth_android.models.Board;

import org.junit.Test;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.List;

import okhttp3.MediaType;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class FavoriteBoardsParserTest {

    @Test
    public void mapsFolderPathsToNForumFavoriteRoots() {
        assertEquals("list-favor", SMTHHelper.toFavoriteRoot(null));
        assertEquals("list-favor", SMTHHelper.toFavoriteRoot(""));
        assertEquals("list-favor", SMTHHelper.toFavoriteRoot("list-favor"));
        assertEquals("f-1", SMTHHelper.toFavoriteRoot("1"));
        assertEquals("f-2", SMTHHelper.toFavoriteRoot("f-2"));
    }

    @Test
    public void parsesFoldersBoardsAndSectionsFromFlistJson() {
        String json = "["
                + "{\"t\":\"<a href=\\\"javascript:void(0)\\\">次常用版面</a>\",\"id\":\"f-1\"},"
                + "{\"t\":\"<a href=\\\"/nForum/board/AutoWorld\\\" title=\\\"汽车世界\\\">汽车世界</a>\"},"
                + "{\"t\":\"<a href=\\\"/nForum/board/Instrumental.Music\\\" title=\\\"器乐\\\">器乐</a>\"},"
                + "{\"t\":\"<a href=\\\"/nForum/section/SecondHand\\\" title=\\\"二手货交易\\\">二手货交易</a>\",\"id\":\"sec-SecondHand\"}"
                + "]";

        List<Board> boards = SMTHHelper.ParseFavoriteBoardsFromNForumJson(json);
        assertEquals(4, boards.size());

        assertTrue(boards.get(0).isFolder());
        assertEquals("f-1", boards.get(0).getFolderID());
        assertEquals("次常用版面", boards.get(0).getFolderName());

        assertTrue(boards.get(1).isBoard());
        assertEquals("AutoWorld", boards.get(1).getBoardEngName());
        assertEquals("汽车世界", boards.get(1).getBoardChsName());

        assertTrue(boards.get(2).isBoard());
        assertEquals("Instrumental.Music", boards.get(2).getBoardEngName());
        assertEquals("器乐", boards.get(2).getBoardChsName());

        assertTrue(boards.get(3).isSection());
        assertEquals("SecondHand", boards.get(3).getSectionID());
        assertEquals("二手货交易", boards.get(3).getSectionName());
    }

    @Test
    public void decodesGbkAndUtf8FlistResponses() {
        String sample = "[{\"t\":\"<a href=\\\"/nForum/board/Test\\\">测试版面</a>\"}]";

        byte[] gbkBytes = sample.getBytes(Charset.forName("GB18030"));
        assertEquals(sample, SMTHHelper.decodeNForumJsonResponse(
                gbkBytes, MediaType.parse("application/json; charset=gbk")));

        byte[] utf8Bytes = sample.getBytes(StandardCharsets.UTF_8);
        assertEquals(sample, SMTHHelper.decodeNForumJsonResponse(
                utf8Bytes, MediaType.parse("application/json; charset=utf-8")));
    }
}
