package com.lostfound.dao;

import com.lostfound.entity.Claim;
import com.lostfound.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 认领申请数据访问对象（ClaimDao）
 *
 * 认领流程（涉及多表更新时使用事务）：
 *   1. 用户提交认领申请 -> t_claim 插入记录（status=0），并给发布人发消息；
 *   2. 发布人审核通过 -> 事务内：claim.status=1，post.status=2（已归还），
 *      并给申请人发"认领通过"消息；
 *   3. 发布人审核拒绝 -> claim.status=2，并给申请人发"认领被拒"消息。
 */
public class ClaimDao {

    /**
     * 提交认领申请（事务：插入申请 + 通知发布人）
     */
    public int insert(Claim claim, int postOwnerId, String postTitle) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            // 开启手动事务
            conn.setAutoCommit(false);

            // 1. 插入认领申请
            String sql = "INSERT INTO t_claim (post_id, applicant_id, message, contact, status) VALUES (?, ?, ?, ?, 0)";
            ps = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);
            ps.setInt(1, claim.getPostId());
            ps.setInt(2, claim.getApplicantId());
            ps.setString(3, claim.getMessage() == null ? "" : claim.getMessage());
            ps.setString(4, claim.getContact() == null ? "" : claim.getContact());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            int claimId = keys.next() ? keys.getInt(1) : 0;

            // 2. 给发布人发送消息通知
            ps = conn.prepareStatement(
                    "INSERT INTO t_message (user_id, type, title, content, post_id) VALUES (?, 'claim', ?, ?, ?)");
            ps.setInt(1, postOwnerId);
            ps.setString(2, "收到新的认领申请");
            ps.setString(3, "您的帖子《" + postTitle + "》收到一条新的认领申请，请及时登录查看并审核。");
            ps.setInt(4, claim.getPostId());
            ps.executeUpdate();

            conn.commit();
            return claimId;
        } catch (SQLException e) {
            try { if (conn != null) conn.rollback(); } catch (SQLException ignored) { }
            throw new RuntimeException("提交认领申请失败", e);
        } finally {
            try { if (conn != null) conn.setAutoCommit(true); } catch (SQLException ignored) { }
            DBUtil.close(ps, conn);
        }
    }

    /**
     * 发布人审核：通过认领申请（事务：申请置为已通过 + 帖子置为已归还 + 通知申请人）
     *
     * @param claimId   申请ID
     * @param applicantId 申请人ID（用于发消息）
     * @param postTitle 帖子标题（用于消息内容）
     */
    public void auditApprove(Integer claimId, Integer applicantId, String postTitle) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);

            // 1. 认领申请 -> 已通过
            ps = conn.prepareStatement("UPDATE t_claim SET status = 1 WHERE id = ?");
            ps.setInt(1, claimId);
            ps.executeUpdate();

            // 2. 帖子 -> 已归还
            ps = conn.prepareStatement("UPDATE t_post SET status = 2 WHERE id = "
                    + "(SELECT post_id FROM t_claim WHERE id = ?)");
            ps.setInt(1, claimId);
            ps.executeUpdate();

            // 3. 通知申请人认领通过
            ps = conn.prepareStatement(
                    "INSERT INTO t_message (user_id, type, title, content, post_id) " +
                    "VALUES (?, 'claim', ?, ?, (SELECT post_id FROM t_claim WHERE id = ?))");
            ps.setInt(1, applicantId);
            ps.setString(2, "认领申请已通过");
            ps.setString(3, "您对帖子《" + postTitle + "》的认领申请已通过，请与发布人联系确认归还事宜。");
            ps.setInt(4, claimId);
            ps.executeUpdate();

            conn.commit();
        } catch (SQLException e) {
            try { if (conn != null) conn.rollback(); } catch (SQLException ignored) { }
            throw new RuntimeException("审核通过失败", e);
        } finally {
            try { if (conn != null) conn.setAutoCommit(true); } catch (SQLException ignored) { }
            DBUtil.close(ps, conn);
        }
    }

    /**
     * 发布人审核：拒绝认领申请（事务：申请置为已拒绝 + 通知申请人）
     */
    public void auditReject(Integer claimId, Integer applicantId, String postTitle) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);

            // 1. 认领申请 -> 已拒绝
            ps = conn.prepareStatement("UPDATE t_claim SET status = 2 WHERE id = ?");
            ps.setInt(1, claimId);
            ps.executeUpdate();

            // 2. 通知申请人被拒绝
            ps = conn.prepareStatement(
                    "INSERT INTO t_message (user_id, type, title, content, post_id) " +
                    "VALUES (?, 'claim', ?, ?, (SELECT post_id FROM t_claim WHERE id = ?))");
            ps.setInt(1, applicantId);
            ps.setString(2, "认领申请未通过");
            ps.setString(3, "您对帖子《" + postTitle + "》的认领申请未通过审核，如有疑问可联系发布人。");
            ps.setInt(4, claimId);
            ps.executeUpdate();

            conn.commit();
        } catch (SQLException e) {
            try { if (conn != null) conn.rollback(); } catch (SQLException ignored) { }
            throw new RuntimeException("审核拒绝失败", e);
        } finally {
            try { if (conn != null) conn.setAutoCommit(true); } catch (SQLException ignored) { }
            DBUtil.close(ps, conn);
        }
    }

    /**
     * 查询某帖子的全部认领申请（发布人审核用），按时间倒序
     */
    public List<Claim> findByPostId(Integer postId) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<Claim> list = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT cl.*, u.nickname AS applicant_nickname, p.title AS post_title " +
                    "FROM t_claim cl " +
                    "LEFT JOIN t_user u ON cl.applicant_id = u.id " +
                    "LEFT JOIN t_post p ON cl.post_id = p.id " +
                    "WHERE cl.post_id = ? ORDER BY cl.create_time DESC";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, postId);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("查询认领申请列表失败", e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }

    /**
     * 查询某用户提交的全部认领申请（我的申请记录），按时间倒序
     */
    public List<Claim> findByApplicant(Integer userId) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<Claim> list = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT cl.*, u.nickname AS applicant_nickname, p.title AS post_title " +
                    "FROM t_claim cl " +
                    "LEFT JOIN t_user u ON cl.applicant_id = u.id " +
                    "LEFT JOIN t_post p ON cl.post_id = p.id " +
                    "WHERE cl.applicant_id = ? ORDER BY cl.create_time DESC";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("查询我的认领申请失败", e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }

    /**
     * 根据ID查询认领申请
     */
    public Claim findById(Integer id) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT cl.*, u.nickname AS applicant_nickname, p.title AS post_title " +
                    "FROM t_claim cl " +
                    "LEFT JOIN t_user u ON cl.applicant_id = u.id " +
                    "LEFT JOIN t_post p ON cl.post_id = p.id " +
                    "WHERE cl.id = ?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            rs = ps.executeQuery();
            if (rs.next()) {
                return mapRow(rs);
            }
            return null;
        } catch (SQLException e) {
            throw new RuntimeException("查询认领申请失败", e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }

    /**
     * 查询结果集 -> Claim 实体映射
     */
    private Claim mapRow(ResultSet rs) throws SQLException {
        Claim claim = new Claim();
        claim.setId(rs.getInt("id"));
        claim.setPostId(rs.getInt("post_id"));
        claim.setApplicantId(rs.getInt("applicant_id"));
        claim.setMessage(rs.getString("message"));
        claim.setContact(rs.getString("contact"));
        claim.setStatus(rs.getInt("status"));
        claim.setCreateTime(rs.getTimestamp("create_time"));
        claim.setApplicantNickname(rs.getString("applicant_nickname"));
        claim.setPostTitle(rs.getString("post_title"));
        return claim;
    }
}
