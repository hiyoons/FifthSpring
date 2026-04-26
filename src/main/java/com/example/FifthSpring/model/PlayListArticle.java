package com.example.FifthSpring.model;


import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.util.Date;
import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
@Builder
public class PlayListArticle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonIgnore
    private Long id;

    private String address; //지역

    private double latitude;
    private double longitude;

    private int viewCnt;
    private int likeCnt;
    @CreatedDate
    private Date created;
    @LastModifiedDate
    private Date updated;

    @ManyToOne
    @JoinColumn(name="member_id")
    private Member member;

    @OneToMany(mappedBy = "playListArticle",orphanRemoval = true,cascade = CascadeType.ALL,fetch = FetchType.EAGER)
    @JsonManagedReference
    private List<PostLike> likeList;

    @OneToMany(mappedBy = "playListArticle",orphanRemoval = true,cascade = CascadeType.ALL,fetch = FetchType.LAZY)
    @Setter
    private List<TagPlaylistMap> tagList;

    @OneToMany(mappedBy = "playListArticle",orphanRemoval = true,cascade = CascadeType.ALL,fetch = FetchType.LAZY)
    @Setter
    private List<SongPlaylistMap> songList;




    //낙관적락
    @Version
    private int version;

    public void decreaseLike(){
        if(this.likeCnt <=0){
            throw new IllegalStateException("likeCnt는 0 이하가 될 수 없습니다.");
        }
        this.likeCnt--;
    }
//
//    @OneToMany(mappedBy = "playListArticle",orphanRemoval = true,cascade = CascadeType.ALL,fetch = FetchType.LAZY)
//    @Setter
//    private List<Comment> commentList;
}
