package com.example.secondproject.dto;

import com.example.secondproject.entity.Comment;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;
import jakarta.validation.constraints.NotBlank;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@ToString

public class CommentDto {
    private Long id; // 댓글의 id
    private Long articleId; // 댓글의 부모 id

    @NotBlank(message = "닉네임을 입력해 주세요.")
    @Size(max=20, message = "닉네임은 20자 이하로 입력해 주세요.")
    private String nickname; // 댓글의 작성자

    @NotBlank(message = "댓글 내용을 입력해 주세요.")
    @Size(max=255, message = "댓글은 255자 이하로 입력해 주세요.")
    private String body; // 댓글 본문

    public static CommentDto createCommentDto(Comment comment) {
        return new CommentDto(
                comment.getId(),    // 댓글 엔티티의 id
                comment.getArticle().getId(), // 댓글 엔티티가 속한 부모 게시글의 id
                comment.getNickname(), // 댓글 엔티티의 nickname
                comment.getBody() // 댓글 엔티티의 body
        );
    }
}
