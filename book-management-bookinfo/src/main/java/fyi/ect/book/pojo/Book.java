package fyi.ect.book.pojo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

@Schema(description = "书籍信息数据")
@Data
@AllArgsConstructor
public class Book {
    @Schema(description = "书籍ID，更新时需要，新增时忽略", example = "1")
    private int id;
    @Schema(description = "书籍名称", example = "水浒传")
    private String title;
    @Schema(description = "作者", example = "施耐庵")
    private String author;
    @Schema(description = "总存量", example = "25")
    private int totalCopies;
    @Schema(description = "可借出存量，新增时忽略", example = "20")
    private int availableCopies;
}
