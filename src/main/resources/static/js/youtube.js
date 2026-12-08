
//게시물 저장
const saveBtn = document.getElementById('save-button');


if(saveBtn) {

    saveBtn.addEventListener('click',

        (event) => {
            event.preventDefault();
            console.log("클릭!");
            const musicDataArray = Array.from(
              document.querySelectorAll("#selectedMusicContainer #playItem a")
            ).map(anchor => ({
              href: anchor.getAttribute("href"),
              text: anchor.textContent
            }));
const latitudeStr = document.querySelector('#latitude').innerHTML;
const longitudeStr = document.querySelector('#longitude').innerHTML;
            console.log(latitudeStr);
            console.log(longitudeStr);
            console.log(JSON.stringify(musicDataArray));
            console.log(document.querySelector('#lotNumberAddress').innerHTML);
            let addressStr=document.querySelector('#lotNumberAddress').innerHTML;
            let playLists=playlists;
             body = JSON.stringify({
                        latitude: Number(latitudeStr),
                        longitude: Number(longitudeStr),
                        address: addressStr,
                        tagList: hashtags,
                        songList: playlists
                    });
                     function success() {
                        alert('등록 완료되었습니다.');
                        alert(body);

                        location.replace('/playlist/all');
                    };
                    function fail() {
                        alert('등록 실패했습니다.');
                        alert(body);
                        location.replace('/playlist/all');
                    };

                    httpRequest('POST',"/map/location/music/add", body, success, fail);


        }
    )
}


function getCookie(key) {
    var result = null;
    var cookie = document.cookie.split(';');
    cookie.some(function (item) {
        item = item.replace(' ', '');

        var dic = item.split('=');

        if (key === dic[0]) {
            result = dic[1];
            return true;
        }
    });

    return result;
}



// HTTP 요청을 보내는 함수
function httpRequest(method, url, body, success, fail) {
    fetch(url, {
        method: method,
        headers: { // 로컬 스토리지에서 액세스 토큰 값을 가져와 헤더에 추가
            Authorization: 'Bearer ' + localStorage.getItem('access_token'),
            'Content-Type': 'application/json',
        },
        body: body,
    }).then(response => {
        if (response.status === 200 || response.status === 201) {
            return success();
        }
        const refresh_token = getCookie('refresh_token');
        if (response.status === 401 && refresh_token) {
            fetch('/api/token', {
                method: 'POST',
                headers: {
                    Authorization: 'Bearer ' + localStorage.getItem('access_token'),
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify({
                    refreshToken: getCookie('refresh_token'),
                }),
            })
                .then(res => {
                    if (res.ok) {
                        return res.json();
                    }
                })
                .then(result => { // 재발급이 성공하면 로컬 스토리지값을 새로운 액세스 토큰으로 교체
                    localStorage.setItem('access_token', result.accessToken);
                    httpRequest(method, url, body, success, fail);
                })
                .catch(error => fail());
        } else {
            return fail();
        }
    });
}


// 음악(유튜브 링크) 추가 기능
const playlistInput = document.getElementById("playlists");
const playlistContainer = document.getElementById("playlist-container");
const hiddenPlaylistInput = document.getElementById("playlists-hidden");
const hiddenExistPlaylistInput = document.getElementById("existPlaylists-hidden");

let playlists = [];
let existPlaylist = [];


if (hiddenExistPlaylistInput && hiddenExistPlaylistInput.value) {
    try {
        existPlaylist = JSON.parse(hiddenExistPlaylistInput.value);
    } catch (error) {
        console.error("JSON.parse 에러:", error.message);
    }
}

// 유튜브 제목 가져오기 (실패하면 링크를 그대로 표시)
async function fetchYoutubeTitle(url) {
    try {
        const res = await fetch(
            "https://www.youtube.com/oembed?format=json&url=" + encodeURIComponent(url)
        );
        if (!res.ok) throw new Error("oEmbed 실패: " + res.status);
        const data = await res.json();
        return data.title || url;
    } catch (e) {
        console.warn("제목을 가져오지 못했습니다:", e.message);
        return url;
    }
}

async function addPlaylist(url) {
    if (playlists.some((item) => item.href === url)) {
        alert("이미 추가된 링크입니다.");
        return;
    }

    const title = await fetchYoutubeTitle(url);

    const p = document.createElement("p");
    p.classList.add("playlist-item");

    const link = document.createElement("a");
    link.href = url;
    link.target = "_blank";
    link.rel = "noopener noreferrer";
    link.className = "btn btn-dark playlist-link";
    link.textContent = title;          // 버튼에 보이는 텍스트
    link.title = url;                  // 마우스 올리면 원본 링크 표시

    const removeBtn = document.createElement("button");
    removeBtn.type = "button";
    removeBtn.className = "btn btn-default playlist-remove-btn";
    removeBtn.dataset.tag = url;
    removeBtn.innerHTML = '<i class="bi bi-x-square-fill"></i>';

    p.appendChild(link);
    p.appendChild(removeBtn);
    playlistContainer.appendChild(p);

    playlists.push({ href: url, text: title });
    syncPlaylistHidden();
}

// 1) hidden 동기화
function syncPlaylistHidden() {
    if (hiddenPlaylistInput) hiddenPlaylistInput.value = JSON.stringify(playlists);
}

// 2) 서버가 그린 기존 항목 읽기 (제목은 버튼 텍스트에서)
playlistContainer.querySelectorAll(".playlist-item").forEach((item) => {
    const link = item.querySelector(".playlist-link");
    const btn = item.querySelector(".playlist-remove-btn");
    if (link && btn && !playlists.some((p) => p.href === btn.dataset.tag)) {
        playlists.push({ href: btn.dataset.tag, text: link.textContent.trim() });
    }
});
syncPlaylistHidden();

// 3) 삭제
playlistContainer.addEventListener("click", (e) => {
    const btn = e.target.closest(".playlist-remove-btn");
    if (!btn) return;
    btn.closest("p").remove();
    playlists = playlists.filter((p) => p.href !== btn.dataset.tag);
    syncPlaylistHidden();
});


if (playlistInput) {
    playlistInput.addEventListener("keydown", (e) => {
        if (e.key !== "Enter") return;
        e.preventDefault(); // 폼 submit 방지

        const url = playlistInput.value.trim();
        if (!url) return;

        if (!isYoutubeUrl(url)) {
            alert("유튜브 링크만 추가할 수 있어요.");
            return;
        }
        addPlaylist(url);
        playlistInput.value = "";
    });
}

if (playlistInput) {
    playlistInput.addEventListener("keydown", (e) => {
        if (e.key !== "Enter") return;
        e.preventDefault(); // 폼 submit 방지

        const url = playlistInput.value.trim();
        if (!url) return;

        if (!isYoutubeUrl(url)) {
            alert("유튜브 링크만 추가할 수 있어요.");
            return;
        }
        addPlaylist(url);
        playlistInput.value = "";
    });
}

// 유튜브 링크인지 검사
function isYoutubeUrl(value) {
    try {
        const u = new URL(value);
        if (u.protocol !== "https:" && u.protocol !== "http:") return false;
        const host = u.hostname.replace(/^www\./, "").replace(/^m\./, "");
        return host === "youtube.com" || host === "youtu.be" || host === "music.youtube.com";
    } catch (e) {
        return false;
    }
}

//function syncPlaylistHidden() {
//    if (hiddenPlaylistInput) hiddenPlaylistInput.value = playlists.join(",");
//}
//
//function addPlaylist(url) {
//    if (playlists.includes(url)) {
//        alert("이미 추가된 링크입니다.");
//        return;
//    }
//
//    const p = document.createElement("p");
//    p.classList.add("playlist-item");
//
//    const link = document.createElement("a");
//    link.href = url;
//    link.target = "_blank";
//    link.rel = "noopener noreferrer";
//    link.className = "btn btn-dark playlist-link";
//    link.textContent = url;
//
//    const removeBtn = document.createElement("button");
//    removeBtn.type = "button";
//    removeBtn.className = "btn btn-default playlist-remove-btn";
//    removeBtn.dataset.tag = url;
//    removeBtn.innerHTML = '<i class="bi bi-x-square-fill"></i>';
//
//    p.appendChild(link);
//    p.appendChild(removeBtn);
//    playlistContainer.appendChild(p);
//
//    playlists.push(url);
//    syncPlaylistHidden();
//}
//
//if (playlistInput && playlistContainer) {
//    // 서버가 그린 기존 항목을 배열에 반영
//    playlistContainer.querySelectorAll(".playlist-remove-btn").forEach((btn) => {
//        const tag = btn.dataset.tag;
//        if (tag && !playlists.includes(tag)) playlists.push(tag);
//    });
//    syncPlaylistHidden();
//
//    // Enter로 추가
//    playlistInput.addEventListener("keydown", (e) => {
//        if (e.key !== "Enter") return;
//        e.preventDefault(); // form submit 방지
//
//        const url = playlistInput.value.trim();
//        if (!url) return;
//
//        if (!isYoutubeUrl(url)) {
//            alert("유튜브 링크만 추가할 수 있어요.");
//            return;
//        }
//        addPlaylist(url);
//        playlistInput.value = "";
//    });
//
//    // X 버튼 삭제 (서버가 그린 항목 + JS로 추가한 항목 모두 처리)
//    playlistContainer.addEventListener("click", (e) => {
//        const btn = e.target.closest(".playlist-remove-btn");
//        if (!btn) return;
//
//        const url = btn.dataset.tag;
//        btn.closest("p").remove();
//        playlists = playlists.filter((u) => u !== url);
//        syncPlaylistHidden();
//    });
//}




//해시태그 기능
const hashtagsInput = document.getElementById("hashtags");
const hashtagsContainer = document.getElementById("hashtags-container");
const hiddenHashtagsInput = document.getElementById("hashtags-hidden");

const existTagInput=document.getElementById("existTag");
const existHashtagsEditInput = document.getElementById("tags-view");
const hiddenExistHashInput=document.getElementById("existTags-hidden");

const nowHashtags=document.getElementById("existHashtags");
let existHashList=[];
let beforeTag=[];

if(hiddenExistHashInput!==null&&hiddenExistHashInput.value!==null){

    let existHash=hiddenExistHashInput.value;
    console.log(typeof existHash);

    try {
           let existHashString = existHash.replace(/\[([^\]]+)\]/, function(match, content) {
                                         return '["' + content.split(',').map(s => s.trim()).join('","') + '"]';
         });

          existHashList = JSON.parse(existHashString);
          console.log("existHashList"+existHashList);
    }

    catch(error){
           console.error("JSON.parse 에러:", error.message);
           console.error("에러 발생 위치:", error.stack);
     }

}


let hashtags=[];
if(hashtagsInput!=null){  hashtagsInput.addEventListener("keydown", (event) => {
                                       if (event.key === 'Enter') {
                                           event.preventDefault();
                                           const tag = hashtagsInput.value.trim();
                                           console.log("enter 클릭!");
                                           console.log(tag);
                                           if (tag) {
                                               addHashtag(tag);
                       //                        hashtagsInput.value = "";
                                              document.getElementById('hashtags').value = "";
                                           }
                                       }
                                   });
                               }


function removeTag(button, tagName) {
    // 버튼의 부모 <p> 요소 찾아서 제거
    const tagElement = button.closest('p');
    if (tagElement) {
        tagElement.remove();
        tags.delete(tagName);
        updateHiddenInput();
    }
}


function removeBtn(button) {
    const tag = button.getAttribute('data-tag');
    const p = button.closest('p');

    if (p) {
        hashtagsContainer.removeChild(p);
        hashtags = hashtags.filter((hashtag) => hashtag !== tag);
        hiddenHashtagsInput.value = hashtags.join(",");
    }
}

function addHashtag(tag) {
       console.log(tag);
               tag = tag.replace(/[\[\]]/g, '').trim();
                if(tag && !hashtags.includes(tag)) {
                    const p = document.createElement("p");
                    p.innerHTML = `
                       <a type="button">
                           <button class="btn btn-dark">${tag}</button>
                       </a>
                        <a type="button">
                                <button id="remove-btn"  type="button" class="btn btn-default" onclick="removeBtn(this)"
                                                           data-tag="${tag}">
                                    <i class="bi bi-x-square-fill"></i>
                                </button>

                       </a>
                    `;



                    p.classList.add("hashtag");

                    hashtagsContainer.appendChild(p);
                    hashtags.push(tag);
                    hiddenHashtagsInput.value = hashtags.join(",");

                }

}

