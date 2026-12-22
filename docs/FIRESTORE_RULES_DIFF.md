# Diff đã phát hành ngày 22/12/2026

Dự án scamshieldvn-mmb, database (default), asia-southeast1. Bản trước triển khai lấy từ release cloud.firestore lúc 03:03:26 UTC. Đã phát hành đúng nội dung diff này lúc 07:08:41 UTC sau phê duyệt của Thiên và 18 nhóm test Rules. Không triển khai tài nguyên khác. Đã đối chiếu nội dung tải về với firestore.rules. Xem FIREBASE_SETUP.md để rollback.

Bản cũ từ chối mọi quyền. Bản mới giữ quy tắc mặc định đó và bổ sung các quyền hẹp theo đường dẫn. Nhiều match áp dụng theo phép OR. Email xác minh là điều kiện bắt buộc. Quyền quản trị Admin SDK nằm ngoài các Rules. Không dùng dự án thật để chạy test.

```diff
diff --git a/build/qa/deployed.rules b/firestore.rules
index cd1a434..87d858f 100644
--- a/build/qa/deployed.rules
+++ b/firestore.rules
@@ -1,9 +1,125 @@
 rules_version = '2';
-
 service cloud.firestore {
   match /databases/{database}/documents {
+    // Keep the project's default deny. Only the specific grants below are additive.
     match /{document=**} {
       allow read, write: if false;
     }
+    function verified() {
+      return request.auth != null && request.auth.token.email_verified == true && request.auth.token.email is string;
+    }
+    function uid() { return request.auth.uid; }
+    function validTarget(id) {
+      return id is string && id.matches('(URL|PHONE|BANK_ACCOUNT)_[0-9a-f]{64}');
+    }
+    function validReason(reason) {
+      return reason is string && reason in ['IMPERSONATION','PHISHING','ADVANCE_FEE','INVESTMENT','JOBS','OTHER'];
+    }
+    function rate() {
+      return getAfter(/databases/$(database)/documents/reportLimits/$(uid())).data;
+    }
+    function freshVote(id, reason) {
+      let path = /databases/$(database)/documents/reportLimits/$(uid())/votes/$(id);
+      return !exists(path) && getAfter(path).data.reason == reason;
+    }
+    function paired(id, reason) {
+      let limit = rate();
+      return limit.at == request.time && limit.target == id && limit.reason == reason
+        && freshVote(id, reason);
+    }
+    function advanced(path) {
+      return getAfter(path).data.count == (exists(path) ? get(path).data.count + 1 : 1);
+    }
+    function counter() {
+      return request.resource.data.keys().hasOnly(['count']) && request.resource.data.count is int
+        && request.resource.data.count == (resource == null ? 1 : resource.data.count + 1);
+    }
+    // Admin SDK only. Device tokens and delivery claims must never reach client SDKs.
+    match /pushRegistrations/{owner} {
+      allow read, write: if false;
+    }
+    match /inbox/{owner}/pushClaims/{event} {
+      allow read, write: if false;
+    }
+    match /reportLimits/{user} {
+      allow get: if verified() && user == uid();
+      allow create, update: if verified() && user == uid()
+        && request.resource.data.keys().hasOnly(['target','reason','at'])
+        && request.resource.data.at == request.time
+        && (resource == null || request.time >= resource.data.at + duration.value(60, 's'))
+        && validTarget(request.resource.data.target) && validReason(request.resource.data.reason)
+        && freshVote(request.resource.data.target, request.resource.data.reason);
+      match /votes/{target} {
+        allow get: if verified() && user == uid();
+        allow list: if verified() && user == uid() && request.query.limit <= 10;
+        allow create: if verified() && user == uid() && validTarget(target)
+          && request.resource.data.keys().hasOnly(['reason','at'])
+          && request.resource.data.at == request.time && validReason(request.resource.data.reason)
+          && rate().at == request.time && rate().target == target && rate().reason == request.resource.data.reason
+          && advanced(/databases/$(database)/documents/targets/$(target))
+          && advanced(/databases/$(database)/documents/trends/$(request.resource.data.reason));
+      }
+    }
+    match /targets/{target} {
+      allow get: if verified() && validTarget(target);
+      allow create, update: if verified() && counter() && paired(target, rate().reason);
+    }
+    match /trends/{reason} {
+      allow get: if verified() && validReason(reason);
+      allow create, update: if verified() && counter() && paired(rate().target, reason);
+    }
+    function member(data) {
+      return verified() && uid() in data.members;
+    }
+    function accountCode(id) {
+      return id is string && id.matches('[a-zA-Z0-9_-]{8,128}');
+    }
+    function activeLink(id, other) {
+      let link = getAfter(/databases/$(database)/documents/links/$(id)).data;
+      return link.state == 'active' && uid() in link.members && other in link.members && other != uid();
+    }
+    match /links/{id} {
+      allow get: if member(resource.data);
+      allow list: if member(resource.data) && request.query.limit <= 25;
+      allow create: if verified() && validInvitation(request.resource.data);
+      function validInvitation(d) {
+        let to = d.members[1];
+        let reverse = to + '~' + uid();
+        return d.keys().hasOnly(['members','state','at']) && d.members is list && d.members.size() == 2
+          && d.members[0] == uid() && accountCode(uid()) && accountCode(to) && uid() != to
+          && id == uid() + '~' + to && d.at == request.time && d.state == 'pending'
+          && !existsAfter(/databases/$(database)/documents/links/$(reverse));
+      }
+      allow update: if verified() && resource.data.members[1] == uid() && resource.data.state == 'pending'
+        && request.resource.data.diff(resource.data).affectedKeys().hasOnly(['state'])
+        && request.resource.data.state == 'active';
+      allow delete: if member(resource.data);
+    }
+    match /inbox/{recipient}/alerts/{event} {
+      allow get: if verified() && recipient == uid();
+      allow list: if verified() && recipient == uid() && request.query.limit <= 20;
+      allow create: if verified() && alert(request.resource.data);
+      function alert(d) {
+        let stamp = getAfter(/databases/$(database)/documents/inbox/$(recipient)/limits/$(uid())).data;
+        return d.keys().hasOnly(['link','at','read','sender']) && d.sender == uid() && d.read == false
+          && d.at == request.time && stamp.at == request.time && stamp.event == event
+          && d.link is string && (d.link == uid() + '~' + recipient || d.link == recipient + '~' + uid())
+          && activeLink(d.link, recipient);
+      }
+      allow update: if verified() && uid() == recipient && resource.data.read == false
+        && request.resource.data.diff(resource.data).affectedKeys().hasOnly(['read'])
+        && request.resource.data.read == true;
+    }
+    match /inbox/{recipient}/limits/{sender} {
+      allow create, update: if verified() && sender == uid()
+        && request.resource.data.keys().hasOnly(['event','at'])
+        && request.resource.data.at == request.time && request.resource.data.event.matches('[a-zA-Z0-9]{20}')
+        && (resource == null || request.time >= resource.data.at + duration.value(60, 's'))
+        && validEvent(request.resource.data.event);
+      function validEvent(event) {
+        let path = /databases/$(database)/documents/inbox/$(recipient)/alerts/$(event);
+        return !exists(path) && getAfter(path).data.sender == uid();
+      }
+    }
   }
-}
\ No newline at end of file
+}
```
