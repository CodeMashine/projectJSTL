App.sendQuestToServer = async (questId, questName, questXml, questJson) => {
    const params = new URLSearchParams();
    params.append('questName', questName);
    params.append('questXml', questXml);
    params.append('questJson', questJson);

    if (questId) {
        params.append('questId', questId);
    }

    try {
        const response = await fetch(`${contextPath}/save-quest`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8'
            },
            body: params
        });

        if (response.ok) {
            console.log('Quest saved');
            window.location.href = response.url;
        } else {
            console.error('Error quest save:', response.statusText);
        }
    } catch (error) {
        console.error('Network error:', error);
    }
}