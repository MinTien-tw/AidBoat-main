import axios from './api'

const API_USER_OTHERDONATION_URL = '/user/otherDonations';


export async function findAllCharity() {
    try {
        const response = await axios.get(`${API_USER_OTHERDONATION_URL}/findAllCharity`)
        return response.data;
    } catch (error) {
        console.error('errorfindAllCharity', error);
        throw error;
    }
}

// 這個函式現在負責發送整個捐贈提交 (包含多筆明細和圖片)
export async function submitFullDonation(formData) {
    try {
        const response = await axios.post(`${API_USER_OTHERDONATION_URL}/submitDonation/2`, formData, {
            headers: {
                'Content-Type': 'application/form-data'

            }
        });
        return response.data;
    } catch (error) {
        console.error('Error submitting full donation:', error);
        throw error;
    }
}

export async function findDonationsByUserAndType() {
    try {
        const response = await axios.get(`${API_USER_OTHERDONATION_URL}/findDonationsByUserAndType/2`)
        return response.data;

    } catch (error) {
        console.error('error find donations by user and type:', error);
        throw error;
    }
}

export async function findOtherDonationsDetailsById(id) {
    try {
        const response = await axios.get(`${API_USER_OTHERDONATION_URL}/findOtherDonationsDetailsById/${id}`)
        return response.data;
    } catch (error) {
        console.error('error', error);
        throw error;
    }
}

export async function updateOtherDonationsById(id, upateData) {
    try {

        const response = await axios.post(`${API_USER_OTHERDONATION_URL}/updateOtherDonationsById/${id}`, upateData, {
            headers: {
                'Content-Type': 'application/form-data'
            }
        });
        return response.data;
    } catch (error) {
        console.error('error', error);
        throw error;
    }
}

export async function deleteOtherDonationsById(id) {
    try {
        const response = await axios.get(`${API_USER_OTHERDONATION_URL}/deleteOtherDonationsById/${id}`)
        return response.data;
    } catch (error) {
        console.error('error', error);
        throw error;
    }
}



