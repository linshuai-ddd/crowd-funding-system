// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

contract CrowdfundingPlatform {
    struct Campaign {
        address payable creator; // 发起人
        uint goal;               // 目标金额 (Wei)
        uint pledged;            // 已筹金额
        uint32 startAt;          // 开始时间
        uint32 endAt;            // 结束时间
        bool claimed;            // 是否已提款
    }

    uint public count;
    mapping(uint => Campaign) public campaigns;
    mapping(uint => mapping(address => uint)) public pledgedAmount;

    event Launch(uint id, address indexed creator, uint goal, uint32 startAt, uint32 endAt);
    event Pledge(uint indexed id, address indexed caller, uint amount);
    event Claim(uint id);
    event Refund(uint id, address indexed caller, uint amount);

    // 1. 发起众筹
    function launch(uint _goal, uint32 _startAt, uint32 _endAt) external {
        require(_startAt >= block.timestamp, "Start at < now");
        require(_endAt > _startAt, "End at < start at");
        require(_endAt <= block.timestamp + 90 days, "End at > max duration");

        count += 1;
        campaigns[count] = Campaign({
            creator: payable(msg.sender),
            goal: _goal,
            pledged: 0,
            startAt: _startAt,
            endAt: _endAt,
            claimed: false
        });

        emit Launch(count, msg.sender, _goal, _startAt, _endAt);
    }

    // 2. 支持项目
    function pledge(uint _id) external payable {
        Campaign storage campaign = campaigns[_id];
        require(block.timestamp >= campaign.startAt, "Not started");
        require(block.timestamp <= campaign.endAt, "Ended");

        campaign.pledged += msg.value;
        pledgedAmount[_id][msg.sender] += msg.value;

        emit Pledge(_id, msg.sender, msg.value);
    }

    // 3. 项目成功，发起人提款 (使用 call 避免 gas 限制)
    function claim(uint _id) external {
        Campaign storage campaign = campaigns[_id];
        require(msg.sender == campaign.creator, "Not creator");
        require(block.timestamp > campaign.endAt, "Not ended");
        require(campaign.pledged >= campaign.goal, "Pledged < goal");
        require(!campaign.claimed, "Claimed");

        campaign.claimed = true;
        
        // 【修改点】使用 call 替代 transfer，更安全
        (bool success, ) = campaign.creator.call{value: campaign.pledged}("");
        require(success, "Transfer failed");

        emit Claim(_id);
    }

    // 4. 项目失败，用户退款 (使用 call 避免 gas 限制)
    function refund(uint _id) external {
        Campaign storage campaign = campaigns[_id];
        require(block.timestamp > campaign.endAt, "Not ended");
        require(campaign.pledged < campaign.goal, "Pledged >= goal");

        uint bal = pledgedAmount[_id][msg.sender];
        require(bal > 0, "No pledge to refund"); // 增加余额检查
        
        pledgedAmount[_id][msg.sender] = 0;
        
        // 【修改点】使用 call 替代 transfer
        (bool success, ) = payable(msg.sender).call{value: bal}("");
        require(success, "Transfer failed");

        emit Refund(_id, msg.sender, bal);
    }
}